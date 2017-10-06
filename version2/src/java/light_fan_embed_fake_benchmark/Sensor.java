import iotcloud.*;
import java.util.*;
import java.lang.*;
import java.io.*;

class Sensor {
    public static void main(String[] args) throws Exception {


        long pstart = System.currentTimeMillis();


        Table t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", 361, -1);

        try {
            Thread.sleep(5000);
        } catch (Exception e) {

        }

        long start = System.currentTimeMillis();
        t1.rebuild();


        System.out.println("Sleeping......");

        try {
            Thread.sleep(10000);
        } catch (Exception e) {

        }

        System.out.println("Pulling......");
        long stop1 = System.currentTimeMillis();





        System.out.println(stop1 - pstart);
        t1.update();




        Runtime runTime = Runtime.getRuntime();
        // Process proc = runTime.exec("/opt/vc/bin/vcgencmd measure_temp | tr -d 'temp=' |  tr -d \"'C\"");
        Process proc = runTime.exec("/opt/vc/bin/vcgencmd measure_temp");
        BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
        String line = null;
        String dat = "";
        while ((line = reader.readLine()) != null) {
            System.out.println(line);
            dat = line;
        }
        reader.close();



        // String pingTimer = Long.toString(System.currentTimeMillis());
        // IoTString ipingTimer = new IoTString(pingTimer);



        String a1 = "bulb1";
        IoTString ia1 = new IoTString(a1);



        IoTString senDat = new IoTString(dat);

        t1.update();
        t1.startTransaction();
        t1.addKV(ia1, senDat);
        t1.commitTransaction();














        long stop2 = System.currentTimeMillis();

        System.out.println("Done......");
        System.out.println(stop1 - start);
        System.out.println(stop2 - stop1);

        // t1.startTransaction();
        // t1.addKV(ipingTimerKey, ipingTimer);
        // t1.addKV(ia1, senDat);
        // t1.commitTransaction();





        // String pingTimerKey = "sensorController";
        // IoTString ipingTimerKey = new IoTString(pingTimerKey);

        // String a1 = "sensor";
        // IoTString ia1 = new IoTString(a1);


        // System.out.println("Starting System");




        // while (true) {
        //     try {



        //         // Runtime runTime = Runtime.getRuntime();
        //         // // Process proc = runTime.exec("/opt/vc/bin/vcgencmd measure_temp | tr -d 'temp=' |  tr -d \"'C\"");
        //         // Process proc = runTime.exec("/opt/vc/bin/vcgencmd measure_temp");
        //         // BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
        //         // String line = null;
        //         // String dat = "";
        //         // while ((line = reader.readLine()) != null) {
        //         //     System.out.println(line);
        //         //     dat = line;
        //         // }
        //         // reader.close();



        //         // String pingTimer = Long.toString(System.currentTimeMillis());
        //         // IoTString ipingTimer = new IoTString(pingTimer);


        //         IoTString senDat = new IoTString(dat);

        //         t1.update();
        //         t1.startTransaction();
        //         t1.addKV(ipingTimerKey, ipingTimer);
        //         t1.addKV(ia1, senDat);
        //         t1.commitTransaction();







        //         Thread.sleep(5000);

        //     } catch (Error e) {
        //         e.printStackTrace();

        //         Runtime runTime = Runtime.getRuntime();
        //         runTime.exec("gpio mode 4 out");


        //         while (true) {
        //             runTime.exec("gpio write 4 1");
        //             Thread.sleep(500);
        //             runTime.exec("gpio write 4 0");
        //             Thread.sleep(500);
        //         }
        //     }
        // }
    }
}