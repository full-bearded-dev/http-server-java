package server;

import java.io.IOException;

import java.net.Socket;

import request.HttpRequestHandler;
import request.HttpRequestParser;

public class TcpServerThread implements Runnable {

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

        try {
            System.out.println("Accepted new connection");
            final var httpRequest = httpRequestParser.readRequest(socket.getInputStream());
            final var httpResponse = httpRequestHandler.handle(httpRequest);
            socket.getOutputStream().write(httpResponse.headerBytes());
            if (httpResponse.content() != null) {
                socket.getOutputStream().write(httpResponse.content());
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
}
