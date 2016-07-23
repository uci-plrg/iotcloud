package iotcloud;
import java.util.Vector;

class Slot {
	long seqnum;
	byte[] bytes;
	Vector<Entry> entries;

	Slot() {
		entries=new Vector();
	}
	
	Slot(long _seqnum, byte[] _bytes) {
		this();
		seqnum=_seqnum;
		bytes=_bytes;
	}
	
	long getSequenceNumber() {
		return seqnum;
	}

	byte[] getBytes() {
		return bytes;
	}
	
	public String toString() {
		return "<"+getSequenceNumber()+", "+new String(getBytes())+">";
	}
}
