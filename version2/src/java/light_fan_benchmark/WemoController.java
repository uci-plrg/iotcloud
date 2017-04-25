class WemoController {
    public static void main(String[] args) throws Exception {
        IoTDeviceAddress devAddr = new IoTDeviceAddress("192.168.1.5", 49153, 49153, false, false);
        Wemo wemo = new Wemo(devAddr);

        wemo.turnOn();
    }

}