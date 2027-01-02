package org.example;
import static org.example.PacketUtils.*;

public final class ICMPParser {

    private ICMPParser() {
    }

    public static void parse(
            byte[] frame,
            int offset,
            int length,
            boolean ipv6) {

        if (!valid(frame, offset, length) || length < 4) {
            System.out.println("Invalid ICMP message");
            return;
        }

        int type = u8(frame, offset);
        int code = u8(frame, offset + 1);
        int checksum = read16(frame, offset + 2);

        System.out.println(
                ipv6 ? "\n===== ICMPv6 =====" : "\n===== ICMP =====");

        System.out.println("Type: " + type);
        System.out.println("Code: " + code);
        System.out.printf("Checksum: 0x%04X%n", checksum);

        String name;

        if (ipv6) {
            name = switch (type) {
                case 1 -> "Destination Unreachable";
                case 2 -> "Packet Too Big";
                case 3 -> "Time Exceeded";
                case 128 -> "Echo Request";
                case 129 -> "Echo Reply";
                case 133 -> "Router Solicitation";
                case 134 -> "Router Advertisement";
                case 135 -> "Neighbor Solicitation";
                case 136 -> "Neighbor Advertisement";
                default -> "Other ICMPv6 message";
            };
        } else {
            name = switch (type) {
                case 0 -> "Echo Reply";
                case 3 -> "Destination Unreachable";
                case 8 -> "Echo Request";
                case 11 -> "Time Exceeded";
                default -> "Other ICMP message";
            };
        }

        System.out.println("Message: " + name);

        boolean echo = ipv6
                ? (type == 128 || type == 129)
                : (type == 8 || type == 0);

        if (echo && length >= 8) {
            int identifier = read16(frame, offset + 4);
            int sequence = read16(frame, offset + 6);

            System.out.println("Identifier: " + identifier);
            System.out.println("Sequence: " + sequence);
        }

        // Для остальных типов структура зависит от сообщения
        if (echo && length > 8) {
            printPayload(frame, offset + 8, length - 8);
        }
    }
}