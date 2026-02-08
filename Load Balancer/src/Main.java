import java.io.IOException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws IOException {
       LoadBalancingAlgo rr = new RoundRobin();
       Proxy proxy = new Proxy(8080, rr, new ArrayList<>());

       proxy.listen();
    }
}
