package response;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public record HttpResponse(String statusLine, Map<String, String> headers, String content) {

    public static final String TEXT_PLAIN = "text/plain";
    public static final String APPLICATION_OCTET_STREAM = "application/octet-stream";
    public static final String GZIP = "gzip";

    private static final String CRLF = "\r\n";

    public static HttpResponseBuilder builder() {

        return new HttpResponseBuilder();
    }

    public static class HttpResponseBuilder {

        private String statusLine;
        private final Map<String, String> headers = new HashMap<>();
        private String content;

        HttpResponseBuilder() {}

        public HttpResponseBuilder ok() {

            this.statusLine = "HTTP/1.1 200 OK" + CRLF;
            return this;
        }

        public HttpResponseBuilder created() {

            this.statusLine = "HTTP/1.1 201 Created" + CRLF;
            return this;
        }

        public HttpResponseBuilder badRequest() {

            this.statusLine = "HTTP/1.1 400 Bad Request" + CRLF;
            return this;
        }

        public HttpResponseBuilder notFound() {

            this.statusLine = "HTTP/1.1 404 Not Found" + CRLF;
            return this;
        }

        public HttpResponseBuilder methodNotAllowed(String... allowedMethods) {

            this.statusLine = "HTTP/1.1 405 Method Not Allowed" + CRLF;
            this.headers.put("contentLength", "Content-Length: " + 0 + CRLF);
            this.headers.put("allow", "Allow: " + String.join(", ", allowedMethods) + CRLF);
            return this;
        }

        public HttpResponseBuilder contentType(final String contentType) {

            this.headers.put("contentType", "Content-Type: " + contentType + CRLF);
            return this;
        }

        public HttpResponseBuilder contentLength(final String content) {

            this.headers.put("contentLength", "Content-Length: " + content.length() + CRLF);
            return this;
        }

        public HttpResponseBuilder contentEncoding(final String contentEncoding) {

            this.headers.put("contentEncoding", "Content-Encoding: " + contentEncoding + CRLF);
            return this;
        }

        public HttpResponseBuilder content(final String content) {

            this.content = content;
            return this;
        }

        public HttpResponse build() {

            return new HttpResponse(this.statusLine, this.headers, this.content);
        }
    }

    public String toString() {

        final var sb = new StringBuilder();
        sb.append(statusLine);
        headers.values().forEach(sb::append);
        sb.append(CRLF).append(content);
        return sb.toString();
    }

    public byte[] toBytes() {

        return toString().getBytes();
    }
}
