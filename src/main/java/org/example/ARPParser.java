package org.example;
import static org.example.PacketUtils.*;

public final class ARPParser {

    private ARPParser() {
    }

    public static void parse(byte[] frame, int offset) {

        if (!valid(frame, offset, 8)) {
            System.out.println("Invalid ARP header");
            return;
        }

        int hardwareType = read16(frame, offset);
        int protocolType = read16(frame, offset + 2);
        int hardwareLength = u8(frame, offset + 4);
        int protocolLength = u8(frame, offset + 5);
        int operation = read16(frame, offset + 6);

        System.out.println("\n===== ARP =====");
        System.out.println("Hardware type: " + hardwareType);
        System.out.printf("Protocol type: 0x%04X%n", protocolType);
        System.out.println("Operation: " + operation);

        if (hardwareType != 1
                || protocolType != 0x0800
                || hardwareLength != 6
                || protocolLength != 4) {
            System.out.println("Unsupported ARP address format");
            return;
        }

        if (!valid(frame, offset, 28)) {
            System.out.println("Truncated ARP packet");
            return;
        }

        String senderMac = mac(frame, offset + 8);
        String senderIP = ipv4(frame, offset + 14);
        String targetMac = mac(frame, offset + 18);
        String targetIP = ipv4(frame, offset + 24);

        System.out.println(
                "Operation name: " + switch (operation) {
                    case 1 -> "Request";
                    case 2 -> "Reply";
                    default -> "Other";
                });

        System.out.println("Sender MAC: " + senderMac);
        System.out.println("Sender IP: " + senderIP);
        System.out.println("Target MAC: " + targetMac);
        System.out.println("Target IP: " + targetIP);
    }
}