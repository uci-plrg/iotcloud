


import java.util.Scanner;
import iotcloud.*;

import java.util.Scanner;
import iotcloud.*;

import java.util.Scanner;
import iotcloud.*;
class Filler {
    public static void main(String[] args) throws Exception {


        Table t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", 400, -1);
        t1.rebuild(); // update

        String valueA = "on";
        String valueB = "off";
        IoTString iValueA = new IoTString(valueA);
        IoTString iValueB = new IoTString(valueB);


        System.out.println("Starting System");
        Scanner keyboard = new Scanner(System.in);

        for (int i = 0; i < 10; i++) {


            String a1 = "bulb" + (i % 100);
            IoTString ia1 = new IoTString(a1);



            t1.update();
            t1.startTransaction();
            t1.addKV(ia1, iValueB);
            t1.commitTransaction();



        }
    }
}