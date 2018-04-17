import iotcloud.*;
import java.util.Set;
import java.util.HashSet;

class Read {
    public static void main(String[] args) throws Exception {


        Table t1 = new Table("http://dc-6.calit2.uci.edu/test.iotcloud/", "reallysecret", 41567, -1);
        // t1.initTable();
        t1.rebuild();

		Set<IoTString> keySet = t1.getKeys();
		for(IoTString key : keySet) {
			System.out.print("Key: " + key.toString() + " -> ");
	        IoTString val = t1.getCommitted(key);
			System.out.println("Value: " + val.toString());	        
		}
    }
}
