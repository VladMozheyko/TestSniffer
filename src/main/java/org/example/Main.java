package org.example;

import java.util.HexFormat;

public class Main {

    public static void main(String[] args) throws Throwable {

        if (args.length == 0 || hasArg(args, "--help")) {
            printHelp();
            return;
        }

        if (hasArg(args, "--demo")) {
            runDemo();
            return;
        }

        String interfaceName = null;
        int count = 10;

        for (int i = 0; i < args.length; i++) {

            switch (args[i]) {
                case "--interface", "-i" -> {
                    if (i >= args.length) {
                        throw new IllegalArgumentException(
                                "Missing interface name");
                    }
                    interfaceName = args[i];
                }

                case "--count", "-c" -> {
                    if (++i >= args.length) {
                        throw new IllegalArgumentException(
                                "Missing packet count");
                    }
                    count = Integer.parseInt(args[i]);
                }

                default -> throw new IllegalArgumentException(
                        "Unknown argument: " + args[i]);
            }
        }

        if (interfaceName == null || interfaceName.isBlank()) {
            throw new IllegalArgumentException(
                    "Specify --interface");
        }

        if (count < 0) {
            throw new IllegalArgumentException(
                    "Packet count must be >= 0");
        }

        LinuxRawSocket.capture(interfaceName, count);
    }

    private static boolean hasArg(String[] args, String arg) {
        for (String value : args) {
            if (value.equals(arg)) return true;
        }
        return false;
    }

    private static void runDemo() {

        String hex =
                // Ethernet
                "001122334455"
                        + "66778899AABB"
                        + "0800"

                        // IPv4
                        + "4500"
                        + "002D"
                        + "1234"
                        + "4000"
                        + "4006"
                        + "0000"
                        + "C0A83866"
                        + "C0A83865"

                        // TCP
                        + "C350"
                        + "1F90"
                        + "000003E9"
                        + "00001389"
                        + "5018"
                        + "2000"
                        + "0000"
                        + "0000"

                        // HELLO
                        + "48454C4C4F";

        byte[] frame = HexFormat.of().parseHex(hex);

        System.out.println("testSniffer demo");
        System.out.println("Synthetic frame: " + frame.length + " bytes");

        EthernetParser.parse(frame);
    }

    private static void printHelp() {
        System.out.println("""
                testSniffer 1.0

                Usage:
                  java -jar test-sniffer-1.0.0.jar --demo
                  java -jar test-sniffer-1.0.0.jar -i enp0s8 -c 10

                Options:
                  --demo              Run synthetic packet test
                  -i, --interface     Network interface
                  -c, --count         Packet count (0 = unlimited)
                  --help              Show this help
                """);
    }
}