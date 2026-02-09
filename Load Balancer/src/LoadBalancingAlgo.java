import java.util.AbstractList;

public interface LoadBalancingAlgo {
    ServerInfo chooseServer(AbstractList<ServerInfo> servers);
}
