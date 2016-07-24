package iotcloud;

public class Test {
	public static void main(String[] args) {
		TestCloudComm cc=new TestCloudComm();
		Table t1=new Table(cc, 6513);
		t1.initTable();
		Table t2=new Table(cc, 6512);
		t2.update();
		for(int i=0;i<100;i++) {
			String a="STR"+i;
			String b="ABR"+i;
			IoTString ia=new IoTString(a);
			IoTString ib=new IoTString(b);
			t1.put(ia, ia);
			t2.put(ib, ib);
			t1.update();
			System.out.println(ib+"->"+t1.get(ib));
			System.out.println(ia+"->"+t2.get(ia));
		}
	}
}
