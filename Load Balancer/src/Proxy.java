import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Proxy {
    private final ServerSocket serverSocket;
    private final LoadBalancingAlgo algo;
    private final AbstractList<ServerInfo> servers;
    private final int timeout;
    private final ExecutorService executor;
    private final HealthChecker healthChecker;
    private final Logger logger;

    public Proxy(int port, LoadBalancingAlgo algo, AbstractList<ServerInfo> servers, int timeout) throws IOException {
        serverSocket = new ServerSocket(port);
        this.algo = algo;
        this.servers = servers;
        this.timeout = timeout;
        healthChecker = new HealthChecker(servers, 1000);
        executor = Executors.newCachedThreadPool();
        logger = Logger.getLogger(Proxy.class.getName());
        logger.setLevel(Level.SEVERE);
    }

    public void listen() throws IOException {
        executor.submit(() -> {healthChecker.run();});
        while (true) {
            Socket socket = serverSocket.accept();
            logger.info("Accepted connection from " + socket.getInetAddress().getHostName());
            try {
                executor.submit(() -> {
                    try {
                        handleRequest(socket);
                    } catch (IOException e) {
                        try {
                            socket.close();
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }
                });
            } catch (RejectedExecutionException e) {
                socket.close();
            }

            //handleRequest(socket);
        }
    }

    private AbstractList<String> readFromSocket(Socket socket) throws IOException {
        socket.setSoTimeout(timeout);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        ArrayList<String> lines = new ArrayList<>();
        String line;
        try {
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                lines.add(line);
            }
        } catch (SocketTimeoutException _) {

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
    }

    private void handleRequest(Socket socket) throws IOException {
        logger.log(Level.INFO, "Handling request from " + socket.getInetAddress().getHostName());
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
                    logger.log(Level.INFO, "Working on " + req.url);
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
        socket.close();
    }

    HttpResponse handleWork(AbstractList<String> message) throws IOException {
        ServerInfo server = algo.chooseServer(servers);
        logger.log(Level.INFO, "Choose server " + server.address);
        Socket forwardSocket = new Socket(server.address, server.port);
        writeToSocket(forwardSocket, message);
        AbstractList<String> rawRes = readFromSocket(forwardSocket);

        String[] resInfo = rawRes.getFirst().split(" ");
        logger.log(Level.INFO, "Received response from " + forwardSocket.getInetAddress().getHostName());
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

    HttpResponse handleHealth(AbstractList<String> message) {
        for (ServerInfo server : servers) {
            if(server.isActive()) return new HttpResponse(StatusCode.OK, new HashMap<>());
        }

        return new HttpResponse(StatusCode.UNAVAILABLE, new HashMap<>());
    }

}
