package file;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class GzipHandler {

    public byte[] gzip(final String content) throws IOException {

        final var byteStream = new ByteArrayOutputStream();
        try (final var gzipStream = new GZIPOutputStream(byteStream)) {
            gzipStream.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return byteStream.toByteArray();
    }
}
