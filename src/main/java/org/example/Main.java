package org.example;
import java.util.HexFormat;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final HexFormat HEX = HexFormat.of();

    public static void main(String[] args) {
        testTCP("SYN + ACK",
                "1F90" +       // Source port = 8080
                        "C350" +       // Destination port = 50000
                        "00001388" +   // Sequence Number = 5000
                        "000003E9" +   // ACK Number = 1001
                        "5012" +       // Data Offset = 5, SYN + ACK
                        "4000" +       // Window Size = 16384
                        "0000" +       // Checksum (placeholder)
                        "0000");      // Urgent Pointer = 0

        testTCP("PSH + ACK with data",
                "C350" +       // Source port = 50000
                        "1F90" +       // Destination port = 8080
                        "000003E9" +   // Sequence Number = 1001
                        "00001389" +   // ACK Number = 5001
                        "5018" +       // Data Offset = 5, PSH + ACK
                        "2000" +       // Window Size = 8192
                        "0000" +       // Checksum (placeholder)
                        "0000" +       // Urgent Pointer = 0
                        "48454C4C4F"); // Payload = HELLO

        testTCP("FIN + ACK",
                "C350" +
                        "1F90" +
                        "000003EE" +   // Sequence Number = 1006
                        "00001389" +   // ACK Number = 5001
                        "5011" +       // FIN + ACK
                        "4000" +
                        "0000" +
                        "0000");

        testTCP("URG + ACK",
                "C350" +
                        "1F90" +
                        "000007D0" +   // Sequence Number = 2000
                        "00000BB8" +   // ACK Number = 3000
                        "5020" +       // URG (ACK is NOT set)
                        "1000" +
                        "0000" +
                        "0005" +       // Urgent Pointer = 5
                        "414243444546"); // Payload = ABCDEF
    }
    private static void testTCP(String name, String hex) {
        System.out.println("\n========== " + name + " ==========");

        byte[] segment = HEX.parseHex(hex);

        TCPParser.parse(segment, 0, segment.length);
    }
    }
