

class TimingSingleton {
    private static TimingSingleton singleton = new TimingSingleton( );
    private static int64_t startTime = 0;

    private static int64_t totalTime = 0;

    private TimingSingleton() {

    }

    public static TimingSingleton getInstance( ) {
        return singleton;
    }


    public static void startTime( ) {
        startTime = System.nanoTime();
    }

    public static void endTime( ) {
        totalTime += System.nanoTime() - startTime;

    }

    public static int64_t getTime( ) {
        return totalTime;
    }


}
