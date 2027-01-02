package org.example;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.Arrays;

import static org.example.PacketUtils.*;

public final class IPv6Parser {

    private IPv6Parser() {
    }

    public static void parse(byte[] frame, int offset) {

        if (!valid(frame, offset, 40)) {
            System.out.println("Invalid IPv6 header");
            return;
        }

        int version = u8(frame, offset) >>> 4;

        if (version != 6) {
            System.out.println("Invalid IPv6 version");
            return;
        }

        int payloadLength = read16(frame, offset + 4);
        int nextHeader = u8(frame, offset + 6);
        int hopLimit = u8(frame, offset + 7);

        if (!valid(frame, offset + 40, payloadLength)) {
            System.out.println("Truncated IPv6 packet");
            return;
        }

        String source = readAddress(frame, offset + 8);
        String destination = readAddress(frame, offset + 24);

        System.out.println("\n===== IPv6 =====");
        System.out.println("Version: " + version);
        System.out.println("Payload length: " + payloadLength);
        System.out.println("Next header: " + nextHeader);
        System.out.println("Hop limit: " + hopLimit);
        System.out.println("Source IP: " + source);
        System.out.println("Destination IP: " + destination);

        int dataOffset = offset + 40;

        switch (nextHeader) {
            case 6 -> TCPParser.parse(
                    frame, dataOffset, payloadLength);
            case 17 -> UdpParser.parse(
                    frame, dataOffset, payloadLength);
            case 58 -> ICMPParser.parse(
                    frame, dataOffset, payloadLength, true);
            default -> System.out.println(
                    "IPv6 extension or unsupported next header: "
                            + nextHeader);
        }
    }

    private static String readAddress(byte[] frame, int offset) {
        try {
            byte[] address = Arrays.copyOfRange(
                    frame, offset, offset + 16);

            InetAddress ip = Inet6Address.getByAddress(
                    null, address, -1);

            return ip.getHostAddress();

        } catch (Exception e) {
            return "Invalid IPv6 address";
        }
    }
}