package org.deri.tarql;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class InputStreamSourceTest {

    private static final String CSV =
            "id,name\n1,Ivan\n2,Maria\n";

    private byte[] compress(String data) throws IOException {
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try (GZIPOutputStream gzip =
                new GZIPOutputStream(output)) {
            gzip.write(data.getBytes(StandardCharsets.UTF_8));
        }

        return output.toByteArray();
    }

    private String read(InputStreamSource source)
            throws IOException {
        try (InputStream input = source.open()) {
            return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8);
        }
    }

    @Test
    public void testCompressedBytes() throws IOException {
        assertEquals(CSV, read(
                InputStreamSource.fromBytes(compress(CSV))));
    }

    @Test
    public void testUncompressedBytes() throws IOException {
        assertEquals(CSV, read(
                InputStreamSource.fromString(CSV)));
    }

    @Test
    public void testCompressedFile() throws IOException {
        Path file = Files.createTempFile("tarql-", ".csv.gz");

        try {
            Files.write(file, compress(CSV));

            InputStreamSource source =
                    InputStreamSource.fromFilenameOrIRI(
                            file.toUri().toString());

            assertEquals(CSV, read(source));
            assertEquals(CSV, read(source));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void testEmptyInput() throws IOException {
        assertEquals("", read(
                InputStreamSource.fromBytes(new byte[0])));
    }

    @Test
    public void testSingleByteInput() throws IOException {
        assertEquals("x", read(
                InputStreamSource.fromString("x")));
    }
}