import request.HttpRequestParser;
import server.TcpServer;

void main() {

    final var httpRequestParser = new HttpRequestParser();
    try {
        new TcpServer(httpRequestParser);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
