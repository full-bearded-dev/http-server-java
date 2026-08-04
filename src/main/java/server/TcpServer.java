package server;

import java.io.IOException;

import java.net.ServerSocket;

import request.HttpRequestHandler;
import request.HttpRequestParser;

public class TcpServer {

    private static final int PORT_4221 = 4221;

    public TcpServer(final HttpRequestParser httpRequestParser,
                     final HttpRequestHandler httpRequestHandler) throws IOException {

        try (ServerSocket serverSocket = new ServerSocket(PORT_4221)) {
            System.out.println("TCP server started on port: " + serverSocket.getLocalPort());

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            while (true) {
                final var socket = serverSocket.accept();
                final var tcpServerThread = new TcpServerThread(socket, httpRequestParser, httpRequestHandler);
                final var thread = new Thread(tcpServerThread);
                thread.start();
            }
        }
    }
}
