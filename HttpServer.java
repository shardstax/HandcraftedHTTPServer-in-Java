package Main;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class HttpServer {
    private final int port;
    private final ExecutorService pool;
    private final Router router = new Router();
    private volatile boolean running = false;
    private final int SO_TIMEOUT_MS = 30_000; // socket read timeout
    private ServerSocket serverSocket;
    private Path staticDir = null;

    public HttpServer(int port, int threads) {
        this.port = port;
        this.pool = Executors.newFixedThreadPool(threads);
    }

    public Router getRouter() {
        return router;
    }

    public void setStaticDir(Path dir) {
        this.staticDir = dir;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        running = true;
        System.out.println("Listening on port " + port);
        while (running) {
            try {
                Socket client = serverSocket.accept();
                client.setSoTimeout(SO_TIMEOUT_MS);
                pool.submit(new ConnectionHandler(client, router, staticDir));
            } catch (SocketException se) {
                if (!running)
                    break;
                throw se;
            }
        }
        shutdownPool();
    }

    public void stop() throws IOException {
        running = false;
        if (serverSocket != null)
            serverSocket.close();
        shutdownPool();
    }

    private void shutdownPool() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
