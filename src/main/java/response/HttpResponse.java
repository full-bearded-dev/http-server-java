package response;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public record HttpResponse(String statusLine, Map<String, String> headers, byte[] content) {

    public HttpResponse {

        headers = Map.copyOf(headers);
        content = content == null ? null : content.clone();
    }

    public static final String TEXT_PLAIN = "text/plain";
    public static final String APPLICATION_OCTET_STREAM = "application/octet-stream";
    public static final String GZIP = "gzip";

    private static final String CRLF = "\r\n";

    public static HttpResponseBuilder builder() {

        return new HttpResponseBuilder();
    }

    public HttpResponseBuilder toBuilder() {

        return new HttpResponseBuilder(this);
    }

    public static class HttpResponseBuilder {

        private String statusLine;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private byte[] content;

        HttpResponseBuilder() {}

        private HttpResponseBuilder(HttpResponse response) {

            this.statusLine = response.statusLine();
            this.headers.putAll(response.headers());
            this.content = response.content() == null
                    ? null
                    : response.content().clone();
        }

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

        public HttpResponseBuilder header(String name, String value) {

            this.headers.put(
                    name.toLowerCase(Locale.ROOT),
                    name + ": " + value + CRLF
            );
            return this;
        }

        public HttpResponseBuilder contentType(final String contentType) {

            return header("Content-Type", contentType);
        }

        public HttpResponseBuilder contentLength(final int contentLength) {

            return header("Content-Length", String.valueOf(contentLength));
        }

        public HttpResponseBuilder contentEncoding(final String contentEncoding) {

            return header("Content-Encoding", contentEncoding);
        }

        public HttpResponseBuilder close() {

            return header("Connection", "close");
        }

        public HttpResponseBuilder content(final byte[] content) {

            this.content = content;
            return this;
        }

        public HttpResponse build() {

            if (statusLine == null) {
                throw new IllegalStateException("HTTP status line is required");
            }
            return new HttpResponse(this.statusLine, this.headers, this.content);
        }
    }

    public byte[] headerBytes() {

        final var sb = new StringBuilder();
        sb.append(statusLine);
        headers.values().forEach(sb::append);
        sb.append(CRLF);
        return sb.toString().getBytes();
    }
}
