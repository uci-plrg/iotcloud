

class TimingSingleton {
    static TimingSingleton singleton = new TimingSingleton( );
    static int64_t startTime = 0;

    static int64_t totalTime = 0;

    TimingSingleton() {

    }

    static TimingSingleton getInstance( ) {
        return singleton;
    }


    static void startTime( ) {
        startTime = System.nanoTime();
    }

    static void endTime( ) {
        totalTime += System.nanoTime() - startTime;

    }

    static int64_t getTime( ) {
        return totalTime;
    }


}
