package Main;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;
import java.util.Map;

class ResponseWriter {
    public static void write(OutputStream out, HttpResponse res) throws IOException {
        String statusLine = "HTTP/1.1 " + res.status + " " + res.reason + "\r\n";
        out.write(statusLine.getBytes());
        // add Server header
        res.headers.putIfAbsent("Server", "MiniWebServer/0.1");
        res.headers.putIfAbsent("Date", new Date().toString());
        if (res.body == null)
            res.body = new byte[0];
        res.headers.putIfAbsent("Content-Length", Integer.toString(res.body.length));
        for (Map.Entry<String, String> e : res.headers.entrySet()) {
            String h = e.getKey() + ": " + e.getValue() + "\r\n";
            out.write(h.getBytes());
        }
        out.write("\r\n".getBytes());
        out.write(res.body);
        out.flush();
    }
}

