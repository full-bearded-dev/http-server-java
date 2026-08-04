package request;

import java.util.Optional;

import file.FileHandler;
import response.HttpResponseHandler;

public class HttpRequestHandler {

    private static final String ECHO_PATH = "/echo/";
    private static final String FILES_PATH = "/files/";
    private static final String USER_AGENT_PATH = "/user-agent";
    private static final String USER_AGENT_HEADER = "user-agent";
    private static final String SLASH = "/";

    private final HttpResponseHandler httpResponseHandler;
    private final FileHandler fileHandler;

    public HttpRequestHandler(final HttpResponseHandler httpResponseHandler,
                              final FileHandler fileHandler) {
        this.httpResponseHandler = httpResponseHandler;
        this.fileHandler = fileHandler;
    }

    public String handle(final HttpRequest httpRequest) {

        final var target = httpRequest.target();

        if (SLASH.equals(target)) {
            return httpResponseHandler.okResponse();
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
        return httpResponseHandler.notFoundResponse();
    }

    private String handleEcho(final HttpRequest httpRequest) {

        final var str = httpRequest.target().substring(ECHO_PATH.length());
        return httpResponseHandler.okPlainTextResponse(str);
    }

    private String handleUserAgent(final HttpRequest httpRequest) {

        final var userAgentHeader = httpRequest.headers().get(USER_AGENT_HEADER);
        if (userAgentHeader != null && !userAgentHeader.isEmpty()) {

            return httpResponseHandler.okPlainTextResponse(userAgentHeader);
        }
        return httpResponseHandler.badRequestResponse();
    }

    private String handleFile(final HttpRequest httpRequest) {

        final var filename = httpRequest.target().substring(FILES_PATH.length());
        final Optional<String> fileContents = fileHandler.getFileContentsIfExists(filename);
        if (fileContents.isEmpty()) {
            return httpResponseHandler.notFoundResponse();
        }
        return httpResponseHandler.okOctetStreamResponse(fileContents.get());
    }
}
