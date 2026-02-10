import java.io.IOException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws IOException {
        String serverScaleString = System.getenv("WORKER_SCALE");

        int serverScale = 1;
        if (serverScaleString != null) {
            serverScale = Integer.parseInt(serverScaleString);
        }

        ArrayList<ServerInfo> servers = new ArrayList<>();
        for (int i = 1; i <= serverScale ;i++) {
            servers.add(new ServerInfo("loadbalancer-worker-" + i, 8080));
        }
        //servers.add(new ServerInfo("localhost", 5001));

       LoadBalancingAlgo rr = new RoundRobin();
       Proxy proxy = new Proxy(8080, rr, servers, 10000);

       proxy.listen();
    }
}
