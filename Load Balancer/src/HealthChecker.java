import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HealthChecker {
    final private ExecutorService pool;
    final private AbstractList<ServerInfo> servers;
    final private int timeout;

    public HealthChecker(AbstractList<ServerInfo> servers, int timeout) {
        pool = Executors.newFixedThreadPool(servers.size());
        this.servers = servers;
        this.timeout = timeout;
    }

    public void run() {
        AbstractList<String> message = new ArrayList<String>();
        message.add("GET /health HTTP/1.1");
        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            for (ServerInfo server : servers) {
                pool.submit(() -> {
                    try {
                        boolean healthy = isHealthy(server, message);
                        server.setActive(healthy);
                    } catch (Exception _) {
                        server.setActive(false);
                    }
                });
            }
        }
    }

    boolean isHealthy(ServerInfo server, AbstractList<String> message) throws IOException {
        Socket forwardSocket = new Socket();
        try {
            forwardSocket.connect(new InetSocketAddress(server.address, server.port), timeout);
        } catch (Exception e) {
            return false;
        }
        writeToSocket(forwardSocket, message);
        AbstractList<String> rawRes = readFromSocket(forwardSocket);

        forwardSocket.close();
        if (rawRes.isEmpty()) {
            return false;
        } else {
            switch (rawRes.getFirst().split(" ")[1]) {
                case "200":
                    return true;
                default:
                    return false;
            }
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

        return lines;
    }

    private void writeToSocket(Socket socket, AbstractList<String> lines) throws IOException {
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        for (String l : lines) {
            out.write(l + "\r\n");
        }
        out.write("\r\n");
        out.flush();
    }
}
