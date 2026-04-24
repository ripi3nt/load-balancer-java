import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoadTester {
    private static int balancerPort = 8080;
    private static String balancerAddr = "127.0.0.1";

    public static void main(String[] args) {
        int threadCount = 1;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-p": {
                    try {
                        balancerPort = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid entry for balancer port. Quitting...");
                        return;
                    }
                }
                case "-a": {
                    balancerAddr = args[++i];
                }
                case "-t": {
                    try {
                        threadCount = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid entry for thread count. Quitting...");
                        return;
                    }
                }
            }
        }

        System.out.println("Starting LoadTester...");
        System.out.println("Using " + threadCount + " threads on load balancer at " +  balancerAddr + ":" + balancerPort);
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        long start = System.currentTimeMillis();
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    sendRequests(1000);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        executorService.close();
        long end = System.currentTimeMillis();
        System.out.println("LoadTester finished in " + (end - start)/1000 + " s");
    }

    static private void sendRequests(int count) {
        long start = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            if(!sendRequest()) {
                System.out.println("Sending request failed. Quitting...");
                return;
            }
        }
        long end = System.currentTimeMillis();
        System.out.println("Sending requests took " + (end - start) + "ms");
    }

    static private boolean sendRequest() {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress("127.0.0.1", 8080), 1000);
        } catch (Exception e) {
            return false;
        }

        ArrayList<String> messages = new ArrayList<>();
        messages.add("GET /work HTTP/1.1");
        try {
            writeToSocket(socket, messages);

            try {
                AbstractList<String> rawRes = readFromSocket(socket);
                if(!rawRes.getFirst().endsWith("200 OK")) return false;
            } catch (IOException e) {
                System.out.printf("Error reading from socket");
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error writing to socket");
        }

        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing socket");
        }

        return true;
    }

    static private void writeToSocket(Socket socket, AbstractList<String> lines) throws IOException {
         BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        for(String l : lines) {
            out.write(l + "\r\n");
        }
        out.write("\r\n");
        out.flush();
    }

    static private AbstractList<String> readFromSocket(Socket socket) throws IOException {
        socket.setSoTimeout(0);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        ArrayList<String> lines = new ArrayList<>();
        String line;
        while (!in.ready());
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            lines.add(line);
        }

        return  lines;
    }

}