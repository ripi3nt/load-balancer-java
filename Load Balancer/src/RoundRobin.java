import java.util.AbstractList;

public class RoundRobin implements LoadBalancingAlgo {
    private int current;

    @Override
    public ServerInfo chooseServer(AbstractList<ServerInfo> servers) {
        int start = current++;
        while(!servers.get(current % servers.size()).active || current == start) current++;
        return servers.get(current);
    }
}
