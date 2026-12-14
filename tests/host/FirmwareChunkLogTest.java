// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

public final class FirmwareChunkLogTest {
    private static void resume(File list, String before, String next, String expected) throws Exception {
        Files.write(list.toPath(), before.getBytes(StandardCharsets.US_ASCII));
        try (OutputStream out = FirmwareChunkLog.append(list)) {
            out.write(next.getBytes(StandardCharsets.US_ASCII));
        }
        String actual = new String(Files.readAllBytes(list.toPath()), StandardCharsets.US_ASCII);
        if (!expected.equals(actual)) throw new AssertionError("after resume: " + actual);
    }

    private static void recover(File list, long partLength, long... expected) throws Exception {
        long[] got = new long[4];
        FirmwareChunkLog.load(list, partLength, 29, 8, got);
        if (!Arrays.equals(expected, got)) throw new AssertionError(Arrays.toString(got));
    }

    public static void main(String[] args) throws Exception {
        File list = File.createTempFile("firmware", ".chunks");
        try {
            resume(list, "0\n1", "2\n", "0\n2\n");
            resume(list, "5\n3+40\n3+6", "7\n", "5\n3+40\n7\n");
            resume(list, "8+", "4+20\n", "4+20\n");
            resume(list, "1\n3+5\n", "3\n", "1\n3+5\n3\n");
            resume(list, "", "1\n", "1\n");

            StringBuilder normal = new StringBuilder();
            for (int i = 0; i < 100_000; i++) normal.append("0\n1+4\n1+5\n3\n");
            Files.write(list.toPath(), normal.toString().getBytes(StandardCharsets.US_ASCII));
            recover(list, 29, 8, 5, 0, 5);
            recover(list, 10, 8, 2, 0, 0);
            recover(list, 0, 0, 0, 0, 0);
        } finally {
            Files.delete(list.toPath());
        }
        System.out.println("FirmwareChunkLogTest passed");
    }
}
