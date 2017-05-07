import iotcloud.*;

class BulbController {
    public static void main(String[] args) throws Exception {


        Table t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", 321, -1);
        t1.initTable();

        String a = "bulb";
        IoTString ia = new IoTString(a);
        t1.createNewKey(ia, 321);





        byte[] bulbMacAdd = new byte[8];
        bulbMacAdd[0] = (byte)0xD0;
        bulbMacAdd[1] = (byte)0x73;
        bulbMacAdd[2] = (byte)0xD5;
        bulbMacAdd[3] = (byte)0x11;
        bulbMacAdd[4] = (byte)0x42;
        bulbMacAdd[5] = (byte)0xE5;
        bulbMacAdd[6] = (byte)0x00;
        bulbMacAdd[7] = (byte)0x00;


        IoTDeviceAddress devAddr = new IoTDeviceAddress("192.168.1.17", 56700, 56700, false, false);
        IoTUDP udp = new IoTUDP(devAddr);
        LightBulb bulb = new LifxLightBulb(udp, bulbMacAdd);


        String valueA = "on";
        IoTString iValueA = new IoTString(valueA);

        System.out.println("Starting System");

        while (true) {
            t1.update();
            Thread.sleep(1000);

            IoTString testValA1 = t1.getCommitted(ia);
            if ((testValA1 != null) && (testValA1.equals(iValueA) == true)) {
                bulb.turnOn();
            } else {
                bulb.turnOff();
            }
        }

        // for(int i = 0; i < 5;i++)
        // {
        //     System.out.println(i);
        //     bulb.turnOff();
        //     Thread.sleep(1000);
        //     bulb.turnOn();

        //     Thread.sleep(1000);
        // }
    }

}