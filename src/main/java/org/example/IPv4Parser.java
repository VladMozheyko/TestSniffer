package org.example;


public class IPv4Parser {

    public static void parse(byte[] frame, int offset) {

        // Минимальная длина IPv4-заголовка — 20 байт
        if (frame == null || offset < 0 ||
                offset > frame.length ||
                frame.length - offset < 20) {
            System.out.println("Invalid IPv4 header");
            return;
        }

        // Первый байт: Version (4 бита) + IHL (4 бита)
        int firstByte = frame[offset] & 0xFF;

        int version = (firstByte >>> 4) & 0x0F;
        int ihl = firstByte & 0x0F;
        int headerLength = ihl * 4;

        // Проверяем версию IPv4 и длину заголовка
        if (version != 4 || ihl < 5 || headerLength > 60) {
            System.out.println("Invalid IPv4 version or IHL");
            return;
        }

        // Проверяем, что заголовок целиком помещается в массив
        if (frame.length - offset < headerLength) {
            System.out.println("Truncated IPv4 header");
            return;
        }

        // Общая длина IPv4-пакета, включая заголовок
        int totalLength = read16(frame, offset + 2);

        if (totalLength < headerLength ||
                totalLength > frame.length - offset) {
            System.out.println("Invalid or truncated IPv4 packet");
            return;
        }

        // Идентификатор IPv4-пакета
        int identification = read16(frame, offset + 4);

        // Флаги и смещение фрагмента
        int flagsAndOffset = read16(frame, offset + 6);

        int flags = (flagsAndOffset >>> 13) & 0x07;
        int fragmentOffset = flagsAndOffset & 0x1FFF;

        boolean dontFragment = (flagsAndOffset & 0x4000) != 0;
        boolean moreFragments = (flagsAndOffset & 0x2000) != 0;

        // TTL, протокол и контрольная сумма
        int ttl = frame[offset + 8] & 0xFF;
        int protocol = frame[offset + 9] & 0xFF;
        int checksum = read16(frame, offset + 10);

        // IPv4-адреса отправителя и получателя
        String sourceIP = readIP(frame, offset + 12);
        String destinationIP = readIP(frame, offset + 16);

        // Выводим IPv4-заголовок
        System.out.println("\n===== IPv4 =====");
        System.out.println("Version: " + version);
        System.out.println("IHL: " + ihl);
        System.out.println("Header length: " + headerLength);
        System.out.println("Total length: " + totalLength);
        System.out.println("Identification: " + identification);

        System.out.println("Flags: " + flags);
        System.out.println("Don't Fragment: " + dontFragment);
        System.out.println("More Fragments: " + moreFragments);
        System.out.println("Fragment offset: " + fragmentOffset);
        System.out.println("Fragment offset bytes: " + fragmentOffset * 8);

        System.out.println("TTL: " + ttl);
        System.out.println("Protocol: " + protocolName(protocol));
        System.out.printf("Header checksum: 0x%04X%n", checksum);
        System.out.println("Source IP: " + sourceIP);
        System.out.println("Destination IP: " + destinationIP);

        // Определяем расположение полезных данных IPv4
        int payloadOffset = offset + headerLength;
        int payloadLength = totalLength - headerLength;

        System.out.println("Payload offset: " + payloadOffset);
        System.out.println("Payload length: " + payloadLength);

        // Передаём данные соответствующему парсеру
        if (protocol == 6) {

            // Пока обрабатываем только нефрагментированные TCP-пакеты
            if (fragmentOffset == 0 && !moreFragments) {

                TCPParser.parse(
                        frame,
                        payloadOffset,
                        payloadLength
                );

            } else {
                System.out.println(
                        "Fragmented TCP packet: reassembly required"
                );
            }
        }
    }

    private static int read16(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 8)
                | (data[offset + 1] & 0xFF);
    }

    private static String readIP(byte[] data, int offset) {
        return (data[offset] & 0xFF) + "." +
                (data[offset + 1] & 0xFF) + "." +
                (data[offset + 2] & 0xFF) + "." +
                (data[offset + 3] & 0xFF);
    }

    private static String protocolName(int protocol) {
        return switch (protocol) {
            case 1 -> "ICMP (1)";
            case 6 -> "TCP (6)";
            case 17 -> "UDP (17)";
            default -> "Unknown (" + protocol + ")";
        };
    }
}