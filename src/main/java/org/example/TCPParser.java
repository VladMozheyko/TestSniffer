package org.example;

import static org.example.PacketUtils.*;

public final class TCPParser {

    private TCPParser() {
    }

    public static void parse(
            byte[] frame, int offset, int length) {

        if (!valid(frame, offset, length) || length < 20) {
            System.out.println("Invalid TCP segment");
            return;
        }

        int sourcePort = read16(frame, offset);
        int destinationPort = read16(frame, offset + 2);

        long seq = read32(frame, offset + 4);
        long ack = read32(frame, offset + 8);

        int dataOffset = u8(frame, offset + 12) >>> 4;
        int headerLength = dataOffset * 4;

        if (dataOffset < 5 || headerLength > length) {
            System.out.println("Invalid TCP header length");
            return;
        }

        int flags = ((u8(frame, offset + 12) & 1) << 8)
                | u8(frame, offset + 13);

        int windowSize = read16(frame, offset + 14);
        int checksum = read16(frame, offset + 16);
        int urgentPointer = read16(frame, offset + 18);

        System.out.println("\n===== TCP =====");
        System.out.println("Source port: " + sourcePort);
        System.out.println("Destination port: " + destinationPort);
        System.out.println("Sequence number: " + seq);

        if ((flags & 0x010) != 0) {
            System.out.println("Acknowledgment number: " + ack);
        } else {
            System.out.println(
                    "Acknowledgment number: not valid (ACK=0)");
        }

        System.out.println("Header length: " + headerLength);

        System.out.println("NS: " + hasFlag(flags, 0x100));
        System.out.println("CWR: " + hasFlag(flags, 0x080));
        System.out.println("ECE: " + hasFlag(flags, 0x040));
        System.out.println("URG: " + hasFlag(flags, 0x020));
        System.out.println("ACK: " + hasFlag(flags, 0x010));
        System.out.println("PSH: " + hasFlag(flags, 0x008));
        System.out.println("RST: " + hasFlag(flags, 0x004));
        System.out.println("SYN: " + hasFlag(flags, 0x002));
        System.out.println("FIN: " + hasFlag(flags, 0x001));

        System.out.println("Window size (raw): " + windowSize);
        System.out.printf("Checksum: 0x%04X%n", checksum);

        if (hasFlag(flags, 0x020)) {
            System.out.println("Urgent pointer: " + urgentPointer);
        } else {
            System.out.println("Urgent pointer: ignored (URG=0)");
        }

        if (headerLength > 20) {
            System.out.println("TCP options:");
            printPayload(frame, offset + 20, headerLength - 20);
        }

        int payloadOffset = offset + headerLength;
        int payloadLength = length - headerLength;

        System.out.println("TCP payload bytes: " + payloadLength);
        printPayload(frame, payloadOffset, payloadLength);
    }

    private static boolean hasFlag(int flags, int mask) {
        return (flags & mask) != 0;
    }
}