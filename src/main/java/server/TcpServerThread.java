package server;

import java.io.IOException;
import java.io.OutputStream;

import java.net.Socket;

import request.HttpRequest;
import request.HttpRequestHandler;
import request.HttpRequestParser;
import response.HttpResponse;

public class TcpServerThread implements Runnable {

    private static final String CONNECTION_HEADER = "Connection";
    private static final String CLOSE = "close";
    private final Socket socket;
    private final HttpRequestParser httpRequestParser;
    private final HttpRequestHandler httpRequestHandler;

    public TcpServerThread(final Socket socket,
                           final HttpRequestParser httpRequestParser,
                           final HttpRequestHandler httpRequestHandler) {

        this.socket = socket;
        this.httpRequestParser = httpRequestParser;
        this.httpRequestHandler = httpRequestHandler;
    }

    @Override
    public void run() {

        System.out.println("Accepted new connection");
        try (socket; var input = socket.getInputStream(); var output = socket.getOutputStream()) {
            while (true) {
                final var httpRequest = httpRequestParser.readRequest(input);
                if (httpRequest == null) {
                    break;
                }

                final var httpResponse = httpRequestHandler.handle(httpRequest);
                if (shouldCloseConnection(httpRequest)) {
                    final var closeHttpResponse = httpResponse.toBuilder().close().build();
                    write(output, closeHttpResponse);
                    break;
                }
                write(output, httpResponse);
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    private boolean shouldCloseConnection(final HttpRequest request) {

        return CLOSE.equalsIgnoreCase(request.headers().get(CONNECTION_HEADER));
    }

    private void write(final OutputStream output, final HttpResponse httpResponse) throws IOException {

        output.write(httpResponse.headerBytes());
        if (httpResponse.content() != null) {
            output.write(httpResponse.content());
        }
        output.flush();
    }
}
