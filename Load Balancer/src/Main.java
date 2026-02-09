import java.io.IOException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws IOException {
       LoadBalancingAlgo rr = new RoundRobin();

        ArrayList<ServerInfo> servers = new ArrayList<>();


        //servers.add(new ServerInfo("localhost", 5001));

        for (int i = 1; i <= 4 ;i++) {
            servers.add(new ServerInfo("loadbalancer-worker-" + i, 8080));
        }

       Proxy proxy = new Proxy(8080, rr, servers, 10000);


       proxy.listen();
    }
}
