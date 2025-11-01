package Main;

import java.util.HashMap;
import java.util.Map;

class HttpResponse {
    int status;
    String reason;
    Map<String, String> headers = new HashMap<>();
    byte[] body;

    public static HttpResponse okText(String text) {
        HttpResponse r = new HttpResponse();
        r.status = 200;
        r.reason = "OK";
        r.body = text.getBytes();
        r.headers.put("Content-Type", "text/plain; charset=utf-8");
        r.headers.put("Content-Length", Integer.toString(r.body.length));
        return r;
    }

    public static HttpResponse okBytes(byte[] data, String contentType) {
        HttpResponse r = new HttpResponse();
        r.status = 200;
        r.reason = "OK";
        r.body = data;
        r.headers.put("Content-Type", contentType);
        r.headers.put("Content-Length", Integer.toString(data.length));
        return r;
    }

    public static HttpResponse notFound(String message) {
        HttpResponse r = new HttpResponse();
        r.status = 404;
        r.reason = "Not Found";
        r.body = message.getBytes();
        r.headers.put("Content-Type", "text/plain; charset=utf-8");
        r.headers.put("Content-Length", Integer.toString(r.body.length));
        return r;
    }

    public static HttpResponse internalError(String message) {
        HttpResponse r = new HttpResponse();
        r.status = 500;
        r.reason = "Internal Server Error";
        r.body = message.getBytes();
        r.headers.put("Content-Type", "text/plain; charset=utf-8");
        r.headers.put("Content-Length", Integer.toString(r.body.length));
        return r;
    }
}
