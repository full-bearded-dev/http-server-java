package response;

public class HttpResponseHandler {

    private static final String HTTP_OK_200_STATUS_LINE = "HTTP/1.1 200 OK\r\n";
    private static final String HTTP_CREATED_201_STATUS_LINE = "HTTP/1.1 201 Created\r\n";
    private static final String HTTP_NOT_FOUND_404_STATUS_LINE = "HTTP/1.1 404 Not Found\r\n";
    private static final String HTTP_BAD_REQUEST_400_STATUS_LINE = "HTTP/1.1 400 Bad Request\r\n";
    private static final String HTTP_METHOD_NOT_ALLOWED_405_STATUS_LINE = "HTTP/1.1 405 Method Not Allowed\r\n";
    private static final String CONTENT_TYPE_TEXT_PLAIN = "Content-Type: text/plain";
    private static final String CONTENT_TYPE_APPLICATION_OCTET_STREAM = "Content-Type: application/octet-stream";
    private static final String CONTENT_LENGTH = "Content-Length: ";
    private static final String ALLOW = "Allow: ";
    private static final String CRLF = "\r\n";

    public String okPlainTextResponse(final String content) {

        return HTTP_OK_200_STATUS_LINE +
                CONTENT_TYPE_TEXT_PLAIN +
                CRLF +
                CONTENT_LENGTH +
                content.length() +
                CRLF +
                CRLF +
                content;
    }

    public String okOctetStreamResponse(final String content) {

        return HTTP_OK_200_STATUS_LINE +
                CONTENT_TYPE_APPLICATION_OCTET_STREAM +
                CRLF +
                CONTENT_LENGTH +
                content.length() +
                CRLF +
                CRLF +
                content;
    }

    public String methodNotAllowedResponse(final String... methods) {

        final String allowedMethods = String.join(", ", methods);
        return HTTP_METHOD_NOT_ALLOWED_405_STATUS_LINE +
                CONTENT_LENGTH +
                0 +
                CRLF +
                ALLOW +
                allowedMethods +
                CRLF;
    }

    public String okResponse() {

        return HTTP_OK_200_STATUS_LINE + CRLF;
    }

    public String createdResponse() {

        return HTTP_CREATED_201_STATUS_LINE + CRLF;
    }

    public String notFoundResponse() {

        return HTTP_NOT_FOUND_404_STATUS_LINE + CRLF;
    }

    public String badRequestResponse() {

        return HTTP_BAD_REQUEST_400_STATUS_LINE + CRLF;
    }
}
