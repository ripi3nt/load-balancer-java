import java.util.AbstractList;
import java.util.ArrayList;

public interface LoadBalancingAlgo {
    public ServerInfo chooseServer(AbstractList<ServerInfo> servers);
}
