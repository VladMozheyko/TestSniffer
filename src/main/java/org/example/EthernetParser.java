package org.example;

public class EthernetParser {

    /**
     * Метод для парсинга фреймов протокола Ethernet
     * @param frame - массив байтов
     */
    public static void parse(byte[] frame){
        if(frame.length < 14){
            System.out.println("Неправильная длина фрейма");
            return;            // Прекращаем исполнение метода
        }

        String destination = readMac(frame, 0);
        String source = readMac(frame, 6);

        int etherType = ((frame[12] & 0xFF) << 8) | (frame[13] & 0xFF);

        System.out.println("====== Ethernet ========");
        System.out.println("Source MAC: " + source);
        System.out.println("Destination MAC: " + destination);

        System.out.printf("EtherType 0x%04X%n", etherType);

        switch (etherType){
            case 0x0800:
                System.out.println("Protocol: IPv4");
                break;
            case 0x0806:
                System.out.println("Protocol: ARP");
                break;
            case 0x86DD:
                System.out.println("Protocol: IPv6");
                break;
            default:
                System.out.println("Protocol: Unknown");
        }

        System.out.println("Frame size: " + frame.length);

        printHex(frame);


    }

    private static void printHex(byte[] frame) {
        int length = Math.min(frame.length, 64);

        for (int i = 0; i < length; i++) {
            if(i % 16 == 0){
                System.out.printf("%04X ", i);
            }

            System.out.printf("%02X ", frame[i] & 0xff);

            if(i % 16 == 15 || i == length -1){
                System.out.println();
            }
        }
    }

    private static String readMac(byte[] frame, int offset) {
        StringBuilder result = new StringBuilder(); // Класс для сборки строки. В отличие от String работает эффективнее, если нужно часто менять строку

        for (int j = 0; j < 6; j++) {
            if(j > 0){
                result.append(":");
            }
            result.append(String.format("%02X", frame[offset + j] & 0xFF));//перевод в 16ричный формат нашего Mac адреса
        }
        return result.toString();//вывод результата
    }
    public static int calculateChecksum(
            byte[] data, int offset, int headerLength) {

        long sum = 0;

        for (int i = 0; i < headerLength; i += 2) {

            int word;

            // При вычислении контрольной суммы
            // поле Checksum временно считаем нулевым.
            if (i == 10) {
                word = 0;
            } else {
                word = ((data[offset + i] & 0xFF) << 8)
                        | (data[offset + i + 1] & 0xFF);
            }

            sum += word;

            // Перенос из старших 16 бит прибавляем к младшим.
            sum = (sum & 0xFFFF) + (sum >>> 16);
        }

        // Дополнительно обрабатываем возможный перенос.
        while ((sum >>> 16) != 0) {
            sum = (sum & 0xFFFF) + (sum >>> 16);
        }

        // Инвертируем все 16 бит.
        return (int) (~sum) & 0xFFFF;
    }


    public static boolean isChecksumValid(
            byte[] data, int offset, int headerLength) {

        long sum = 0;

        for (int i = 0; i < headerLength; i += 2) {

            int word = ((data[offset + i] & 0xFF) << 8)
                    | (data[offset + i + 1] & 0xFF);

            sum += word;

            sum = (sum & 0xFFFF) + (sum >>> 16);
        }

        while ((sum >>> 16) != 0) {
            sum = (sum & 0xFFFF) + (sum >>> 16);
        }

        // При корректной сумме результат должен быть 0xFFFF.
        return (sum & 0xFFFF) == 0xFFFF;
    }
}
