package iotcloud;

class Slot {
	long seqnum;
	byte[] bytes;
	
	Slot(long _seqnum, byte[] _bytes) {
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
