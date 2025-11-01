package Main;

import java.nio.file.Paths;

public class MiniWebServer {

    public static void main(String[] args) throws Exception {
        int port = 8081;
        int threads = 32;
        if (args.length >= 1)
            port = Integer.parseInt(args[0]);
        if (args.length >= 2)
            threads = Integer.parseInt(args[1]);

        HttpServer server = new HttpServer(port, threads);
        // register routes
        server.getRouter().addRoute("GET", "/", (req) -> {
            return HttpResponse.okText("Hello from MiniWebServer!\n");
        });

        server.getRouter().addRoute("GET", "/hello", (req) -> {
            String name = req.queryParams.getOrDefault("name", "stranger");
            return HttpResponse.okText("Hello, " + name + "!");
        });

        server.getRouter().addRoute("POST", "/echo", (req) -> {
            String body = new String(req.body == null ? new byte[0] : req.body);
            return HttpResponse.okText("You posted:\n" + body);
        });

        // static files under ./public
        server.setStaticDir(Paths.get("public"));
        server.start();
    }
}
