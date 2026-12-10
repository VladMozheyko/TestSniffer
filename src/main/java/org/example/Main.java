package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        EthernetParser parser = new EthernetParser();
        byte[] Test2=new byte[14];
        for (byte i =0; i< Test2.length; i++){
            Test2[i]= (byte) (i+(byte)2);
        }
        byte[] Test3=new byte[14];
        for (byte i =0; i< Test2.length; i++){
            Test3[i]= (byte) (i+(byte)50);
        }
        byte[] test = new byte[14];
        for (byte i = 0; i < test.length; i++) {
            test[i] = i;
        }
        EthernetParser.parse(test);
        EthernetParser.parse(Test2);
        EthernetParser.parse(Test3);
    }
}