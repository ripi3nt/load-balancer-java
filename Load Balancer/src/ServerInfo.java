public class ServerInfo {
    final public String address;
    final public int port;
    private boolean active; //maybe use volatile instead of synchronization?

    public ServerInfo(String address, int port) {
        this.address = address;
        this.port = port;
        active = true;

    }

    public synchronized boolean isActive() {
        return active;
    }

    public synchronized void setActive(boolean active) {
        this.active = active;
    }


}
