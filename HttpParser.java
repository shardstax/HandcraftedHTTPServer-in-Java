package Main;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

class HttpParser {
    // Parse request from InputStream. Returns null if end-of-stream
    public static HttpRequest parse(InputStream in) throws IOException {
        // Read headers until CRLFCRLF
        ByteArrayOutputStream headerBytes = new ByteArrayOutputStream();
        int prev = -1, cur;
        boolean lastWasCRLFCRLF = false;
        int state = 0; // track \r\n\r\n
        while ((cur = in.read()) != -1) {
            headerBytes.write(cur);
            if (state == 0 && cur == '\r')
                state = 1;
            else if (state == 1 && cur == '\n')
                state = 2;
            else if (state == 2 && cur == '\r')
                state = 3;
            else if (state == 3 && cur == '\n') {
                lastWasCRLFCRLF = true;
                break;
            } else
                state = (cur == '\r') ? 1 : 0;
            // defensive: limit header size
            if (headerBytes.size() > 64 * 1024)
                throw new IOException("Headers too large");
        }
        if (headerBytes.size() == 0 && cur == -1)
            return null; // socket closed cleanly

        String headerStr = headerBytes.toString("UTF-8");
        String[] parts = headerStr.split("\r\n\r\n", 2);
        String headerBlock = parts[0];
        String[] lines = headerBlock.split("\r\n");
        String requestLine = lines[0];
        String[] rl = requestLine.split(" ", 3);
        if (rl.length < 3)
            throw new IOException("Invalid request line: " + requestLine);
        String method = rl[0].trim();
        String pathAndQuery = rl[1].trim();
        String httpVersion = rl[2].trim();

        String path = pathAndQuery;
        String queryString = "";
        if (pathAndQuery.contains("?")) {
            int idx = pathAndQuery.indexOf('?');
            path = pathAndQuery.substring(0, idx);
            queryString = pathAndQuery.substring(idx + 1);
        }

        Map<String, String> headers = new HashMap<>();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            int colon = line.indexOf(':');
            if (colon > 0) {
                String name = line.substring(0, colon).trim().toLowerCase();
                String val = line.substring(colon + 1).trim();
                headers.put(name, val);
            }
        }

        int contentLength = 0;
        if (headers.containsKey("content-length")) {
            try {
                contentLength = Integer.parseInt(headers.get("content-length"));
            } catch (NumberFormatException ignored) {
            }
        }

        byte[] body = null;
        if (contentLength > 0) {
            body = new byte[contentLength];
            int read = 0;
            while (read < contentLength) {
                int r = in.read(body, read, contentLength - read);
                if (r == -1)
                    throw new IOException("Unexpected end of stream");
                read += r;
            }
        }

        Map<String, String> queryParams = parseQueryParams(queryString);
        return new HttpRequest(method, path, httpVersion, headers, queryParams, body);
    }

    private static Map<String, String> parseQueryParams(String qs) {
        Map<String, String> map = new HashMap<>();
        if (qs == null || qs.isEmpty())
            return map;
        String[] pairs = qs.split("&");
        for (String p : pairs) {
            String[] kv = p.split("=", 2);
            try {
                String k = URLDecoder.decode(kv[0], "UTF-8");
                String v = kv.length > 1 ? URLDecoder.decode(kv[1], "UTF-8") : "";
                map.put(k, v);
            } catch (UnsupportedEncodingException ignored) {
            }
        }
        return map;
    }
}
