package Main;

interface Handler {
    HttpResponse handle(HttpRequest req) throws Exception;
}
