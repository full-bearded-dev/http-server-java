package server;

import static constants.Constants.CRLF;
import static constants.Constants.ECHO_PATH;
import static constants.Constants.HTTP_NOT_FOUND_404_STATUS_LINE;
import static constants.Constants.HTTP_OK_200_STATUS_LINE;
import static constants.Constants.USER_AGENT_PATH;

import java.io.IOException;

import java.net.Socket;

import request.HttpRequest;
import request.HttpRequestParser;

public class TcpServerThread implements Runnable {

    private final Socket socket;
    private final HttpRequestParser httpRequestParser;

    public TcpServerThread(final Socket socket, final HttpRequestParser httpRequestParser) {

        this.socket = socket;
        this.httpRequestParser = httpRequestParser;
    }

    @Override
    public void run() {

        try {
            final var httpRequest = httpRequestParser.readRequest(socket.getInputStream());
            if ("/".equals(httpRequest.target())) {
                writeTo(socket, (HTTP_OK_200_STATUS_LINE + CRLF));
            } else if (httpRequest.target().startsWith(ECHO_PATH)) {
                handleEcho(httpRequest, socket);
            } else if (httpRequest.target().startsWith(USER_AGENT_PATH)) {
                handleUserAgent(httpRequest, socket);
            } else {
                final var response = HTTP_NOT_FOUND_404_STATUS_LINE + CRLF;
                writeTo(socket, response);
            }
            System.out.println("Accepted new connection");
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    private static void handleEcho(final HttpRequest httpRequest, final Socket socket) throws IOException {

        final var str = httpRequest.target().substring(ECHO_PATH.length());
        final var response = buildResponse(str);
        writeTo(socket, response);
    }

    private static void handleUserAgent(final HttpRequest httpRequest, final Socket socket) throws IOException {

        final var userAgentHeader = httpRequest.headers().get("user-agent");
        if (userAgentHeader != null && !userAgentHeader.isEmpty()) {

            final var response = buildResponse(userAgentHeader);
            writeTo(socket, response);
        }
    }

    private static void writeTo(final Socket socket, final String output) throws IOException {

        socket.getOutputStream().write(output.getBytes());
    }

    private static String buildResponse(final String content) {

        return HTTP_OK_200_STATUS_LINE +
                "Content-Type: text/plain" +
                CRLF +
                "Content-Length: " +
                content.length() +
                CRLF +
                CRLF +
                content;
    }
}
