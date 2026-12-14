// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

/** Recover and append the chunk list used by a resumed download. */
final class FirmwareChunkLog {
    /** Recover only bytes that still exist in the part file. */
    static void load(File list, long partLength, long size, long chunkSize, long[] got)
            throws IOException {
        long end;
        try (RandomAccessFile log = new RandomAccessFile(list, "r")) {
            end = completeEnd(log);
        }
        // Records contain a decimal index and an optional decimal byte count.
        byte[] record = new byte[48];
        int length = 0;
        try (InputStream in = new BufferedInputStream(new FileInputStream(list))) {
            for (long left = end; left > 0; left--) {
                int ch = in.read();
                if (ch < 0) throw new IOException("firmware chunk log was truncated while reading");
                if (ch == '\n') {
                    if (length <= record.length) {
                        parse(new String(record, 0, length, StandardCharsets.US_ASCII),
                                partLength, size, chunkSize, got);
                    }
                    length = 0;
                } else if (length < record.length) {
                    record[length++] = (byte) ch;
                } else {
                    length = record.length + 1;
                }
            }
        }
    }

    private static void parse(String line, long partLength, long size, long chunkSize, long[] got) {
        try {
            int plus = line.indexOf('+');
            int i = Integer.parseInt(plus < 0 ? line : line.substring(0, plus));
            if (i < 0 || i >= got.length) return;
            long start = i * chunkSize;
            long expected = Math.min(chunkSize, size - start);
            long available = Math.max(0, Math.min(expected, partLength - start));
            long n = plus < 0 ? expected : Long.parseLong(line.substring(plus + 1));
            if (n >= 0 && n <= expected) got[i] = Math.max(got[i], Math.min(n, available));
        } catch (NumberFormatException ignored) {
            // Ignore a record that could not have been produced by the downloader.
        }
    }

    private static long completeEnd(RandomAccessFile log) throws IOException {
        long end = log.length();
        byte[] block = new byte[4096];
        while (end > 0) {
            int n = (int) Math.min(end, block.length);
            long from = end - n;
            log.seek(from);
            log.readFully(block, 0, n);
            for (int i = n - 1; i >= 0; i--) {
                if (block[i] == '\n') return from + i + 1;
            }
            end = from;
        }
        return 0;
    }

    static FileOutputStream append(File list) throws IOException {
        // chunksGot ignores an unfinished line. Discard it before the workers start:
        // a torn "1" followed by "2\n" would otherwise mark chunk 12 complete.
        try (RandomAccessFile log = new RandomAccessFile(list, "rw")) {
            long end = completeEnd(log);
            if (end != log.length()) {
                log.setLength(end);
                log.getFD().sync();
            }
        }
        return new FileOutputStream(list, true);
    }
}
