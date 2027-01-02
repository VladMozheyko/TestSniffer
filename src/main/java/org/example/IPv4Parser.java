package org.example;


import static org.example.PacketUtils.*;

public final class IPv4Parser {

    private IPv4Parser() {
    }

    public static void parse(byte[] frame, int offset) {

        if (!valid(frame, offset, 20)) {
            System.out.println("Invalid IPv4 header");
            return;
        }

        int firstByte = u8(frame, offset);
        int version = firstByte >>> 4;
        int ihl = firstByte & 0x0F;
        int headerLength = ihl * 4;

        if (version != 4 || ihl < 5
                || !valid(frame, offset, headerLength)) {
            System.out.println("Invalid IPv4 version or IHL");
            return;
        }

        int totalLength = read16(frame, offset + 2);

        if (totalLength < headerLength
                || !valid(frame, offset, totalLength)) {
            System.out.println("Invalid IPv4 total length");
            return;
        }

        int identification = read16(frame, offset + 4);
        int flagsAndOffset = read16(frame, offset + 6);

        boolean df = (flagsAndOffset & 0x4000) != 0;
        boolean mf = (flagsAndOffset & 0x2000) != 0;
        int fragmentOffset = flagsAndOffset & 0x1FFF;

        int ttl = u8(frame, offset + 8);
        int protocol = u8(frame, offset + 9);
        int checksum = read16(frame, offset + 10);

        String source = ipv4(frame, offset + 12);
        String destination = ipv4(frame, offset + 16);

        System.out.println("\n===== IPv4 =====");
        System.out.println("Version: " + version);
        System.out.println("Header length: " + headerLength);
        System.out.println("Total length: " + totalLength);
        System.out.println("Identification: " + identification);
        System.out.println("DF: " + df);
        System.out.println("MF: " + mf);
        System.out.println(
                "Fragment offset: " + fragmentOffset * 8 + " bytes");
        System.out.println("TTL: " + ttl);
        System.out.println("Protocol number: " + protocol);
        System.out.printf("Checksum: 0x%04X%n", checksum);
        System.out.println("Source IP: " + source);
        System.out.println("Destination IP: " + destination);

        int payloadOffset = offset + headerLength;
        int payloadLength = totalLength - headerLength;

        // Не пытаемся разбирать отдельные IP-фрагменты
        if (mf || fragmentOffset != 0) {
            System.out.println(
                    "Fragmented IPv4 packet: reassembly required");
            return;
        }

        switch (protocol) {
            case 6 -> TCPParser.parse(
                    frame, payloadOffset, payloadLength);
            case 17 -> UdpParser.parse(
                    frame, payloadOffset, payloadLength);
            case 1 -> ICMPParser.parse(
                    frame, payloadOffset, payloadLength, false);
            default -> {
                System.out.println("Unsupported IPv4 protocol");
                printPayload(
                        frame, payloadOffset, payloadLength);
            }
        }
    }
}