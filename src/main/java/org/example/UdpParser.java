package org.example;

public class UdpParser {
    private static final int UDP_LENGHT = 8;
    public static void parse(byte[] data, int offset, int availableLength) {

        // UDP-заголовок занимает минимум 8 байт
        if (availableLength != UDP_LENGHT) {
            System.out.println("Invalid UDP packet: header is too short");
            return;
        }

        // Читаем поля UDP-заголовка
        int sourcePort = read16(data, offset);
        int destinationPort = read16(data, offset + 2);
        int udpLength = read16(data, offset + 4);
        int checksum = read16(data, offset + 6);

        // Проверяем длину UDP
        if (udpLength < UDP_LENGHT) {
            System.out.println("Invalid UDP packet: length is less than 8");
            return;
        }

        if (udpLength > availableLength) {
            System.out.println("Invalid UDP packet: declared length exceeds available data");
            return;
        }

        int payloadLength = udpLength - UDP_LENGHT;

        System.out.println("----- UDP -----");
        System.out.println("Source port: " + sourcePort);
        System.out.println("Destination port: " + destinationPort);
        System.out.println("UDP length: " + udpLength);
        System.out.printf("UDP checksum: 0x%04X%n", checksum);
        System.out.println("Payload length: " + payloadLength);

        // Определяем распространённые службы по порту назначения
        System.out.println("Destination service: "
                + getServiceName(destinationPort));
    }

    private static int read16(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << UDP_LENGHT)
                | (data[offset + 1] & 0xFF);
    }

    private static String getServiceName(int port) {
        return switch (port) {
            case 53 -> "DNS";
            case 67 -> "DHCP Server";
            case 68 -> "DHCP Client";
            case 123 -> "NTP";
            case 161 -> "SNMP";
            case 443 -> "QUIC / HTTPS";
            default -> "Unknown";
        };
    }
}