package request;

import static response.HttpResponse.APPLICATION_OCTET_STREAM;
import static response.HttpResponse.GZIP;
import static response.HttpResponse.TEXT_PLAIN;

import java.io.IOException;

import java.util.Arrays;

import file.FileHandler;
import file.GzipHandler;
import response.HttpResponse;

public class HttpRequestHandler {

    private static final String ECHO_PATH = "/echo/";
    private static final String FILES_PATH = "/files/";
    private static final String USER_AGENT_PATH = "/user-agent";
    private static final String USER_AGENT_HEADER = "user-agent";
    private static final String ACCEPT_ENCODING_HEADER = "accept-encoding";
    private static final String SLASH = "/";
    private static final String GET_METHOD = "GET";
    private static final String POST_METHOD = "POST";

    private final FileHandler fileHandler;
    private final GzipHandler gzipHandler;

    public HttpRequestHandler(final FileHandler fileHandler, final GzipHandler gzipHandler) {

        this.fileHandler = fileHandler;
        this.gzipHandler = gzipHandler;
    }

    public HttpResponse handle(final HttpRequest httpRequest) throws IOException {

        final var target = httpRequest.target();

        if (SLASH.equals(target)) {
            return HttpResponse.builder().ok().contentLength(0).build();
        }
        if (target.startsWith(ECHO_PATH)) {
            return handleEcho(httpRequest);
        }
        if (target.startsWith(USER_AGENT_PATH)) {
            return handleUserAgent(httpRequest);
        }
        if (target.startsWith(FILES_PATH)) {
            return handleFile(httpRequest);
        }
        return HttpResponse.builder().notFound().build();
    }

    private HttpResponse handleEcho(final HttpRequest httpRequest) throws IOException {

        final var str = httpRequest.target().substring(ECHO_PATH.length());
        final var acceptEncodingHeader = httpRequest.headers().get(ACCEPT_ENCODING_HEADER);
        if (acceptEncodingHeader != null && !acceptEncodingHeader.isEmpty()) {
            final var acceptedEncodedValues = acceptEncodingHeader.split(", ");
            if (Arrays.stream(acceptedEncodedValues).anyMatch(GZIP::equalsIgnoreCase)) {
                final byte[] gzipContent = gzipHandler.gzip(str);
                return HttpResponse.builder()
                                   .ok()
                                   .contentType(TEXT_PLAIN)
                                   .contentEncoding(GZIP)
                                   .contentLength(gzipContent.length)
                                   .content(gzipContent)
                                   .build();
            }
        }
        return HttpResponse.builder()
                           .ok()
                           .contentType(TEXT_PLAIN)
                           .contentLength(str.length())
                           .content(str.getBytes())
                           .build();
    }

    private HttpResponse handleUserAgent(final HttpRequest httpRequest) {

        final var userAgentHeader = httpRequest.headers().get(USER_AGENT_HEADER);
        if (userAgentHeader != null && !userAgentHeader.isEmpty()) {
            return HttpResponse.builder()
                               .ok()
                               .contentType(TEXT_PLAIN)
                               .contentLength(userAgentHeader.length())
                               .content(userAgentHeader.getBytes())
                               .build();
        }
        return HttpResponse.builder().badRequest().build();
    }

    private HttpResponse handleFile(final HttpRequest httpRequest) {

        if (httpRequest.method().equals(GET_METHOD)) {
            return handleFileGet(httpRequest);
        }
        if (httpRequest.method().equals(POST_METHOD)) {
            return handleFilePost(httpRequest);
        }
        return HttpResponse.builder()
                           .methodNotAllowed(GET_METHOD, POST_METHOD)
                           .build();
    }

    private HttpResponse handleFileGet(final HttpRequest httpRequest) {

        final var filename = httpRequest.target().substring(FILES_PATH.length());
        final var fileContents = fileHandler.getFileContentsIfExists(filename);
        if (fileContents.isEmpty()) {
            return HttpResponse.builder().notFound().build();
        }
        return HttpResponse.builder()
                           .ok()
                           .contentType(APPLICATION_OCTET_STREAM)
                           .contentLength(fileContents.get().length)
                           .content(fileContents.get())
                           .build();
    }

    private HttpResponse handleFilePost(final HttpRequest httpRequest) {

        final var filename = httpRequest.target().substring(FILES_PATH.length());
        fileHandler.createFile(filename, httpRequest.body());
        return HttpResponse.builder().created().build();
    }
}
