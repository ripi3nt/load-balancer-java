import java.util.Map;

public class HttpRequest {
    public String url;
    public String method;
    public Map<String, String> headers;

    public HttpRequest(String url, String method,  Map<String, String> headers) {
       this.url = url;
       this.method = method;
       this.headers = headers;
    }
}
