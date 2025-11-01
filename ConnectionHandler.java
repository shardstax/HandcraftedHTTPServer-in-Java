package Main;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;

class ConnectionHandler implements Runnable {
    private final Socket socket;
    private final Router router;
    private final Path staticDir;

    public ConnectionHandler(Socket socket, Router router, Path staticDir) {
        this.socket = socket;
        this.router = router;
        this.staticDir = staticDir;
    }

    @Override
    public void run() {
        try (Socket s = socket;
                InputStream in = s.getInputStream();
                OutputStream out = s.getOutputStream()) {

            // simple loop to support keep-alive
            boolean keepAlive = false;
            do {
                HttpRequest req = HttpParser.parse(in);
                if (req == null)
                    break; // client closed

                // route
                Handler handler = router.match(req.method, req.path);
                HttpResponse res = null;

                if (handler != null) {
                    try {
                        res = handler.handle(req);
                    } catch (Exception ex) {
                        res = HttpResponse.internalError("Handler exception: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                } else if (staticDir != null) {
                    // try static file
                    Path file = staticDir.resolve(req.path.substring(1)).normalize();
                    if (file.startsWith(staticDir) && Files.exists(file) && !Files.isDirectory(file)) {
                        byte[] data = Files.readAllBytes(file);
                        res = HttpResponse.okBytes(data, guessContentType(file));
                    }
                }

                if (res == null) {
                    res = HttpResponse.notFound("Not found: " + req.path);
                }

                // determine connection header
                String connHdr = req.headers.getOrDefault("connection", "");
                if ("keep-alive".equalsIgnoreCase(connHdr)
                        || ("HTTP/1.1".equals(req.httpVersion) && !"close".equalsIgnoreCase(connHdr))) {
                    keepAlive = true;
                    res.headers.put("Connection", "keep-alive");
                } else {
                    keepAlive = false;
                    res.headers.put("Connection", "close");
                }

                // write response
                ResponseWriter.write(out, res);

                // if keepAlive then loop to parse next request on same connection
            } while (keepAlive);

        } catch (SocketTimeoutException ste) {
            // client idle
        } catch (IOException ioe) {
            // connection issue
        }
    }

    private String guessContentType(Path file) {
        try {
            String t = Files.probeContentType(file);
            return t == null ? "application/octet-stream" : t;
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }
}
