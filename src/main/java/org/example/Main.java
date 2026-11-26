package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        EthernetParser parser = new EthernetParser();

        byte[] test = new byte[14];
        for (byte i = 0; i < test.length; i++) {
            test[i] = i;
        }
        EthernetParser.parse(test);
    }
}