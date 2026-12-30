package org.example;

public class TCPParser {

    public static void parse(byte[] frame, int offset, int length) {

        // Минимальная длина TCP-заголовка — 20 байт
        if (offset < 0 || length < 20 ||
                offset > frame.length ||
                length > frame.length - offset) {
            System.out.println("Invalid TCP segment");
            return;
        }

        int sourcePort = read16(frame, offset);
        int destinationPort = read16(frame, offset + 2);

        long sequenceNumber = read32(frame, offset + 4);
        long acknowledgmentNumber = read32(frame, offset + 8);

        // Data Offset — старшие 4 бита 12-го байта
        int dataOffset = (frame[offset + 12] & 0xFF) >>> 4;
        int headerLength = dataOffset * 4;

        if (dataOffset < 5 || headerLength > length) {
            System.out.println("Invalid TCP header length");
            return;
        }

        // 9 бит флагов TCP: NS, CWR, ECE, URG, ACK, PSH, RST, SYN, FIN
        int flags = ((frame[offset + 12] & 0x01) << 8)
                | (frame[offset + 13] & 0xFF);

        int windowSize = read16(frame, offset + 14);
        int checksum = read16(frame, offset + 16);
        int urgentPointer = read16(frame, offset + 18);

        int payloadLength = length - headerLength;

        System.out.println("\n===== TCP =====");
        System.out.println("Source port: " + sourcePort);
        System.out.println("Destination port: " + destinationPort);
        System.out.println("Sequence number: " + sequenceNumber);
        System.out.println("Acknowledgment number: " + acknowledgmentNumber);
        System.out.println("Header length: " + headerLength + " bytes");

        System.out.println("NS: " + isFlagSet(flags, 0x100));
        System.out.println("CWR: " + isFlagSet(flags, 0x080));
        System.out.println("ECE: " + isFlagSet(flags, 0x040));
        System.out.println("URG: " + isFlagSet(flags, 0x020));
        System.out.println("ACK: " + isFlagSet(flags, 0x010));
        System.out.println("PSH: " + isFlagSet(flags, 0x008));
        System.out.println("RST: " + isFlagSet(flags, 0x004));
        System.out.println("SYN: " + isFlagSet(flags, 0x002));
        System.out.println("FIN: " + isFlagSet(flags, 0x001));

        System.out.println("Window size: " + windowSize);
        System.out.printf("Checksum: 0x%04X%n", checksum);
        System.out.println("Urgent pointer: " + urgentPointer);
        System.out.println("Payload length: " + payloadLength);
    }

    private static int read16(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 8)
                | (data[offset + 1] & 0xFF);
    }

    private static long read32(byte[] data, int offset) {
        return ((long) (data[offset] & 0xFF) << 24)
                | ((long) (data[offset + 1] & 0xFF) << 16)
                | ((long) (data[offset + 2] & 0xFF) << 8)
                | (long) (data[offset + 3] & 0xFF);
    }

    private static boolean isFlagSet(int flags, int mask) {
        return (flags & mask) != 0;
    }
}