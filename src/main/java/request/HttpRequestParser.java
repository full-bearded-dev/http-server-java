package request;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HttpRequestParser {

    public HttpRequest readRequest(final InputStream input) throws IOException {

        var reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.US_ASCII)
        );

        final String[] requestLineParts = getRequestLine(reader);
        final Map<String, String> headers = getHeaders(reader);
        final char[] body = getBody(headers, reader);

        return new HttpRequest(
                requestLineParts[0],
                requestLineParts[1],
                requestLineParts[2],
                headers,
                new String(body).getBytes(StandardCharsets.UTF_8)
        );
    }

    private char[] getBody(final Map<String, String> headers, final BufferedReader reader) throws IOException {
        int contentLength = Integer.parseInt(
                headers.getOrDefault("content-length", "0")
        );

        char[] body = new char[contentLength];
        int offset = 0;

        while (offset < contentLength) {
            int count = reader.read(body, offset, contentLength - offset);

            if (count == -1) {
                throw new EOFException("Request body ended unexpectedly");
            }

            offset += count;
        }
        return body;
    }

    private Map<String, String> getHeaders(final BufferedReader reader) throws IOException {

        Map<String, String> headers = new HashMap<>();

        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            int separator = line.indexOf(':');

            if (separator <= 0) {
                throw new IOException("Invalid HTTP header: " + line);
            }

            final var name = line.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            final var value = line.substring(separator + 1).trim();

            headers.put(name, value);
        }
        return headers;
    }

    // Request line example: GET /hello HTTP/1.1
    private String[] getRequestLine(final BufferedReader reader) throws IOException {

        final var requestLine = reader.readLine();
        if (requestLine == null || requestLine.isBlank()) {
            throw new EOFException("Client sent no HTTP request");
        }

        final var parts = requestLine.split(" ", 3);

        if (parts.length != 3) {
            throw new IOException("Invalid HTTP request line: " + requestLine);
        }
        return parts;
    }
}
