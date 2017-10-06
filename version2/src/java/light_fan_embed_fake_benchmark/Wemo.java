// IoT Packages

//import iotcode.annotation.*;

// Native Java Packages
import java.util.Iterator;
import javax.xml.parsers.*;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.w3c.dom.*;
import org.xml.sax.SAXException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Semaphore;
import java.util.List;
import java.util.ArrayList;

public class Wemo {

    public Wemo() {

    }

    public void turnOff() {
        System.out.println("Turning Off");
    }

    public void turnOn()  {
        System.out.println("Turning On");

    }
}