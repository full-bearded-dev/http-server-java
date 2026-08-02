package request;

import java.util.Map;

public record HttpRequest(
        String method,
        String target,
        String version,
        Map<String, String> headers,
        byte[] body
) {}