import java.io.IOException;

import java.net.ServerSocket;
import java.net.Socket;

import request.HttpRequest;
import request.HttpRequestParser;

public class Main {

    private static final String HTTP_OK_200_STATUS_LINE = "HTTP/1.1 200 OK\r\n";
    private static final String HTTP_NOT_FOUND_404_STATUS_LINE = "HTTP/1.1 404 Not Found\r\n";
    private static final String CRLF = "\r\n";
    private static final String ECHO_PATH = "/echo/";
    private static final String USER_AGENT_PATH = "/user-agent";

    public static void main(String[] args) {

        System.out.println("Logs from your program will appear here!");

        final var httpRequestParser = new HttpRequestParser();

        try {
            ServerSocket serverSocket = new ServerSocket(4221);

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            try (final var socket = serverSocket.accept()) {

                final var httpRequest = httpRequestParser.readRequest(socket.getInputStream());
                if ("/".equals(httpRequest.target())) {
                    writeTo(socket, (HTTP_OK_200_STATUS_LINE + CRLF));
                } else if (httpRequest.target().startsWith(ECHO_PATH)) {
                    handleEcho(httpRequest, socket);
                } else if (httpRequest.target().startsWith(USER_AGENT_PATH)) {
                    handleUserAgent(httpRequest, socket);
                } else {
                    final String response = HTTP_NOT_FOUND_404_STATUS_LINE + CRLF;
                    writeTo(socket, response);
                }
            }
            System.out.println("accepted new connection");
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
        if(userAgentHeader != null && !userAgentHeader.isEmpty()) {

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
