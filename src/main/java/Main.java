import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");

        // TODO: Uncomment the code below to pass the first stage

        try {
            ServerSocket serverSocket = new ServerSocket(4221);

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            final Socket accept = serverSocket.accept();// Wait for connection from client.
            final var in = new BufferedReader(new InputStreamReader(accept.getInputStream()));

            final String requestLine = in.readLine();
            final String[] requestLineAsStringArray = requestLine.split("\\s+");
            final String requestTarget = requestLineAsStringArray[1];

            final var pattern = Pattern.compile("^/echo/(.+)$");
            final var matcher = pattern.matcher(requestTarget);

            if ("/".equals(requestTarget)) {
                accept.getOutputStream().write("HTTP/1.1 200 OK\r\n\r\n".getBytes());
            } else if(matcher.matches()) {

                final var str = matcher.group(1);
                final var response = String.format("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: %d\r\n\r\n%s", str.length(), str);
                accept.getOutputStream().write(response.getBytes());
            }
            else {
                accept.getOutputStream().write("HTTP/1.1 404 Not Found\r\n\r\n".getBytes());
            }
            System.out.println("accepted new connection");
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());

        }
    }
}
