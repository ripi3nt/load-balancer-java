import java.util.Map;

public class HttpResponse {
    public StatusCode statusCode;
    public Map<String, String> headers;

    public HttpResponse(StatusCode statusCode, Map<String, String> headers) {
        this.statusCode = statusCode;
        this.headers = headers;
    }
}
