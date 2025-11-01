package Main;

import java.util.Map;

class HttpRequest {
    final String method;
    final String path;
    final String httpVersion;
    final Map<String, String> headers;
    final Map<String, String> queryParams;
    final byte[] body;

    HttpRequest(String method, String path, String httpVersion,
            Map<String, String> headers, Map<String, String> queryParams, byte[] body) {
        this.method = method;
        this.path = path;
        this.httpVersion = httpVersion;
        this.headers = headers;
        this.queryParams = queryParams;
        this.body = body;
    }
}
