

import java.util.Scanner;
import iotcloud.*;

class BulbSwitch {
    public static void main(String[] args) throws Exception {


        System.out.println(Integer.parseInt(args[0]));

        Table t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", Integer.parseInt(args[0]), -1);
        t1.update();


        String a = "bulb";
        IoTString ia = new IoTString(a);
        t1.createNewKey(ia, 321);


        String valueA = "on";
        IoTString iValueA = new IoTString(valueA);


        String valueB = "off";
        IoTString iValueB = new IoTString(valueB);

        System.out.println("Starting System");

        Scanner keyboard = new Scanner(System.in);


        while (true) {


            System.out.println("Enter 0 for off, 1 for on");
            int myint = keyboard.nextInt();

            if (myint == 0) {
                t1.update();
                t1.startTransaction();
                t1.addKV(ia, iValueB);
                t1.commitTransaction();

            } else {
                t1.update();
                t1.startTransaction();
                t1.addKV(ia, iValueA);
                t1.commitTransaction();

            }

        }
    }
}