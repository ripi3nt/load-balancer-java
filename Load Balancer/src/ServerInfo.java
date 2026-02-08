public class ServerInfo {
    public String address;
    public int port;
    public boolean active;

    public ServerInfo(String address, int port) {
        this.address = address;
        this.port = port;
        active = true;
    }
}
