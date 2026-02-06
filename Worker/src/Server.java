import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class Server {
    private ServerSocket serverSocket;
    private Random rand;

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        rand = new Random();
    }

    public void listen() throws IOException {
        while (true) {
            Socket socket = serverSocket.accept();
            handleRequest(socket);
        }
    }

    private void handleRequest(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        ArrayList<String> lines = new ArrayList<>();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            lines.add(line);
        }

        HttpRequest req = HttpParser.parse(lines);

        HttpResponse res;
        if(!req.method.equals("GET")) {
            res = new HttpResponse(StatusCode.NOT_FOUND, new HashMap<String, String>());
        } else {
            switch (req.url) {
                case "/work": {
                    simulateWork();
                    res = new HttpResponse(StatusCode.OK, new HashMap<String, String>());
                    break;
                }
                case "/health": {
                    res = new HttpResponse(StatusCode.OK, new HashMap<String, String>());
                    break;
                }
                default: {
                    res = new HttpResponse(StatusCode.NOT_FOUND, new HashMap<String, String>());
                }
            }
        }

        AbstractList<String> resLines = HttpBuilder.build(res);

        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        for(String l : resLines) {
            out.write(l + "\r\n");
        }
        out.write("\r\n");
        out.flush();
        out.close();
        socket.close();
    }

    private void simulateWork() {
        int num = rand.nextInt();
        long sum = 0;
        for(int i = 1; i <= num; i++) {
            sum += i;
        }
    }


}
