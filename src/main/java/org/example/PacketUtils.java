package org.example;
import java.nio.charset.StandardCharsets;

public final class PacketUtils {

    private PacketUtils() {
    }

    public static int u8(byte[] data, int offset) {
        return data[offset] & 0xFF;
    }

    public static int read16(byte[] data, int offset) {
        return (u8(data, offset) << 8)
                | u8(data, offset + 1);
    }

    public static long read32(byte[] data, int offset) {
        return ((long) u8(data, offset) << 24)
                | ((long) u8(data, offset + 1) << 16)
                | ((long) u8(data, offset + 2) << 8)
                | u8(data, offset + 3);
    }

    public static String mac(byte[] data, int offset) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            if (i > 0) sb.append(":");
            sb.append(String.format("%02X", u8(data, offset + i)));
        }

        return sb.toString();
    }

    public static String ipv4(byte[] data, int offset) {
        return u8(data, offset) + "."
                + u8(data, offset + 1) + "."
                + u8(data, offset + 2) + "."
                + u8(data, offset + 3);
    }

    public static void printPayload(
            byte[] data, int offset, int length) {

        if (length <= 0) return;

        int count = Math.min(length, 64);

        System.out.println("Payload length: " + length);
        System.out.print("Payload HEX: ");

        for (int i = 0; i < count; i++) {
            System.out.printf("%02X ", u8(data, offset + i));
        }

        System.out.println();

        byte[] preview = new byte[count];

        for (int i = 0; i < count; i++) {
            int value = u8(data, offset + i);
            preview[i] = (byte) (
                    value >= 32 && value <= 126
                            ? value : '.'
            );
        }

        System.out.println(
                "Payload ASCII: "
                        + new String(
                        preview,
                        StandardCharsets.US_ASCII)
        );

        if (length > count) {
            System.out.println("... payload truncated for display");
        }
    }

    public static boolean valid(
            byte[] data, int offset, int length) {

        return data != null
                && offset >= 0
                && length >= 0
                && offset <= data.length
                && length <= data.length - offset;
    }
}