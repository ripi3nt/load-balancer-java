import java.util.AbstractList;

public class RoundRobin implements LoadBalancingAlgo {
    private int current;

    @Override
    public synchronized ServerInfo chooseServer(AbstractList<ServerInfo> servers) {
        int start = current;
        current = (current + 1) % servers.size();
        while(!servers.get(current).isActive() || current == start) current++;
        return servers.get(current);
    }
}
