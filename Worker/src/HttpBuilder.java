import java.util.AbstractList;
import java.util.LinkedList;

public class HttpBuilder {
   public static AbstractList<String> build(HttpResponse res) {
       String firstLine;
       String httpVersion = "HTTP/1.1";
       switch (res.statusCode) {
           case OK: firstLine = httpVersion + " 200 OK"; break;
           case NOT_FOUND: firstLine = httpVersion + "HTTP/1.1 404 Not Found"; break;
           default: firstLine = httpVersion + "HTTP/1.1 404 Not Found"; break;
       }
       AbstractList<String> lines = new LinkedList<>();
       lines.add(firstLine);

       for (String key : res.headers.keySet()) {
           lines.add(key + ": " + res.headers.get(key));
       }

       return lines;
   }
}
