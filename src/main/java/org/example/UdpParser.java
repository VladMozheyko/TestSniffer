package org.example;

import static org.example.PacketUtils.*;

public final class UdpParser {

    private UdpParser() {
    }

    public static void parse(
            byte[] frame, int offset, int length) {

        if (!valid(frame, offset, length) || length < 8) {
            System.out.println("Invalid UDP datagram");
            return;
        }

        int sourcePort = read16(frame, offset);
        int destinationPort = read16(frame, offset + 2);
        int udpLength = read16(frame, offset + 4);
        int checksum = read16(frame, offset + 6);

        if (udpLength < 8 || udpLength > length) {
            System.out.println(
                    "Invalid UDP length or unsupported jumbogram");
            return;
        }

        System.out.println("\n===== UDP =====");
        System.out.println("Source port: " + sourcePort);
        System.out.println("Destination port: " + destinationPort);
        System.out.println("UDP length: " + udpLength);
        System.out.printf("Checksum: 0x%04X%n", checksum);

        int payloadOffset = offset + 8;
        int payloadLength = udpLength - 8;

        printPayload(frame, payloadOffset, payloadLength);
    }
}