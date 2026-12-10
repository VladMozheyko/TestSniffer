package org.example;
import java.util.HexFormat;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final HexFormat HEX = HexFormat.of();

    public static void main(String[] args) {

        // TEST 1: UDP packet
        test("IPv4 + UDP",
                "45 00 00 1C 12 34 00 00 40 11 00 00" +
                        " C0 A8 38 66 C0 A8 38 65" +
                        " C3 50 00 35 00 08 00 00");

        // TEST 2: TTL = 1
        test("TTL = 1",
                "45 00 00 14 12 34 00 00 01 06 00 00" +
                        " C0 A8 38 66 C0 A8 38 65");

        // TEST 3: fragmented IPv4 packet
        test("Fragment Offset = 10",
                "45 00 00 1C 12 34 20 0A 40 11 00 00" +
                        " C0 A8 38 66 C0 A8 38 65" +
                        " 01 02 03 04 05 06 07 08");

        // TEST 4: IPv4 header with options
        test("IHL = 6, header length = 24",
                "46 00 00 18 12 34 00 00 40 06 00 00" +
                        " C0 A8 38 66 C0 A8 38 65" +
                        " 01 01 01 01");

        // TEST 5: incorrect Total Length
        test("Invalid Total Length",
                "45 00 00 64 12 34 00 00 40 06 00 00" +
                        " C0 A8 38 66 C0 A8 38 65");
    }

    private static void test(String name, String hex) {

        System.out.println("\n========== " + name + " ==========");

        byte[] ipPacket = HEX.parseHex(
                hex.replaceAll("\\s+", "")
        );

        // Here the array starts directly with IPv4 header.
        IPv4Parser.parse(ipPacket, 0);
    }
}