import java.util.AbstractList;
import java.util.HashMap;
import java.util.Map;

public class HttpParser {
    public static HttpRequest parse(AbstractList<String> lines) {
        String[] firstLine = lines.getFirst().split(" ");
        String method = firstLine[0];
        String url = firstLine[1];
        Map<String, String> headers = getHeaders(lines);

        return new HttpRequest(url, method, headers);
    }

    private static Map<String, String> getHeaders(AbstractList<String> lines) {
        Map<String, String> map = new HashMap<>();
        for(String line : lines.subList(1, lines.size())) {
            String[] fields = line.split(": ");
            String key = fields[0].trim();
            String value = fields[1].trim();

            map.put(key, value);
        }
        return map;
    }

}
