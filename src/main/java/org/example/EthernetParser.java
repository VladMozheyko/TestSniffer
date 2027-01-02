package org.example;

import static org.example.PacketUtils.*;

public final class EthernetParser {

    private EthernetParser() {
    }

    public static void parse(byte[] frame) {

        if (!valid(frame, 0, 14)) {
            System.out.println("Truncated Ethernet frame");
            return;
        }

        String destination = mac(frame, 0);
        String source = mac(frame, 6);

        int etherType = read16(frame, 12);
        int offset = 14;

        System.out.println("\n===== Ethernet =====");
        System.out.println("Source MAC: " + source);
        System.out.println("Destination MAC: " + destination);
        System.out.println("Frame size: " + frame.length);

        // IEEE 802.1Q / 802.1ad VLAN tags
        while (etherType == 0x8100
                || etherType == 0x88A8
                || etherType == 0x9100) {

            if (!valid(frame, offset, 4)) {
                System.out.println("Truncated VLAN header");
                return;
            }

            int tci = read16(frame, offset);
            int vlanId = tci & 0x0FFF;
            int priority = (tci >>> 13) & 0x07;

            System.out.println("VLAN ID: " + vlanId);
            System.out.println("VLAN priority: " + priority);

            etherType = read16(frame, offset + 2);
            offset += 4;
        }

        System.out.printf("EtherType: 0x%04X%n", etherType);

        switch (etherType) {
            case 0x0800 -> IPv4Parser.parse(frame, offset);
            case 0x0806 -> ARPParser.parse(frame, offset);
            case 0x86DD -> IPv6Parser.parse(frame, offset);
            default -> System.out.println(
                    "Unsupported EtherType");
        }
    }
}