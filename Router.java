package Main;

import java.util.HashMap;
import java.util.Map;

class Router {
    private final Map<String, Handler> routes = new HashMap<>();

    public void addRoute(String method, String path, Handler handler) {
        String key = routeKey(method, path);
        routes.put(key, handler);
    }

    public Handler match(String method, String path) {
        String key = routeKey(method, path);
        return routes.get(key);
    }

    private String routeKey(String method, String path) {
        return method.toUpperCase() + " " + path;
    }
}
