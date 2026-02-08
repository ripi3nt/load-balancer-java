import java.io.*;
import java.lang.reflect.Array;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Proxy {
    final private ServerSocket serverSocket;
    private Random rand;
    final private LoadBalancingAlgo algo;
    private AbstractList<ServerInfo> servers;
    private long timeout = 10000000000L;

    public Proxy(int port, LoadBalancingAlgo algo, AbstractList<ServerInfo> servers) throws IOException {
        serverSocket = new ServerSocket(port);
        this.algo = algo;
        this.servers = servers;
    }

    public Proxy(int port, LoadBalancingAlgo algo, AbstractList<ServerInfo> servers, int timeout) throws IOException {
        serverSocket = new ServerSocket(port);
        this.algo = algo;
        this.servers = servers;
        this.timeout = timeout;
    }

    public void addServer(ServerInfo server) throws IOException {
        //check if server is valid
        servers.add(server);
    }

    public void listen() throws IOException {
        while (true) {
            Socket socket = serverSocket.accept();
            handleRequest(socket);
        }
    }

    private AbstractList<String> readFromSocket(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        ArrayList<String> lines = new ArrayList<>();
        String line;
        long startTime = System.nanoTime();
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            if(lines.isEmpty() && System.nanoTime() - startTime > timeout) break;
            lines.add(line);
        }

        return  lines;
    }

    private void writeToSocket(Socket socket, AbstractList<String> lines) throws IOException {
         BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        for(String l : lines) {
            out.write(l + "\r\n");
        }
        out.write("\r\n");
        out.flush();
        out.close();
        socket.close();
    }

    private void handleRequest(Socket socket) throws IOException {
        AbstractList<String> lines = readFromSocket(socket);

        HttpRequest req = null;
        if(!lines.isEmpty()) {
            req = HttpParser.parse(lines);
        }


        HttpResponse res;
        if(req == null || !req.method.equals("GET")) {
            res = new HttpResponse(StatusCode.NOT_FOUND, new HashMap<String, String>());
        } else {
            switch (req.url) {
                case "/work": {
                    res = handleWork(lines);
                    break;
                }
                case "/health": {
                    res = handleHealth(lines);
                    break;
                }
                default: {
                    res = new HttpResponse(StatusCode.NOT_FOUND, new HashMap<String, String>());
                }
            }
        }

        AbstractList<String> resLines = HttpBuilder.build(res);

        writeToSocket(socket, resLines);
    }

    HttpResponse handleWork(AbstractList<String> message) throws IOException {
        ServerInfo server = algo.chooseServer(servers);
        Socket forwardSocket = new Socket(server.address, server.port);
        writeToSocket(forwardSocket, message);
        AbstractList<String> rawRes = readFromSocket(forwardSocket);

        String[] resInfo = rawRes.getFirst().split(" ");
        switch (resInfo[1]) {
            case "200":
            {
                return new HttpResponse(StatusCode.OK, new HashMap<>());
            }
            case "404": {
                return new HttpResponse(StatusCode.NOT_FOUND, new HashMap<>());
            }
            default: {
                return new HttpResponse(StatusCode.NOT_FOUND, new HashMap<>());
            }
        }
    }

    HttpResponse handleHealth(AbstractList<String> message) throws IOException {
        for(ServerInfo server : servers) {
            if(isHealthy(server, message)) {
                return new HttpResponse(StatusCode.OK, new HashMap<>());
            }
        }

        return new HttpResponse(StatusCode.UNAVAILABLE, new HashMap<>());
    }

    boolean isHealthy(ServerInfo server, AbstractList<String> message) throws IOException {
        Socket forwardSocket = new Socket(server.address, server.port);
        writeToSocket(forwardSocket, message);
        AbstractList<String> rawRes = readFromSocket(forwardSocket);

        if(rawRes.isEmpty()) {
            return false;
        } else {
            switch (rawRes.getFirst().split(" ")[1]) {
                case "200": return true;
                default: return false;
            }
        }
    }

}
