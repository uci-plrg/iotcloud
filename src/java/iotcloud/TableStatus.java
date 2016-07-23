package iotcloud;
import java.nio.ByteBuffer;

class TableStatus extends Entry {
	int maxslots;
	
	TableStatus(int _maxslots) {
		maxslots=_maxslots;
	}
	
	static Entry decode(ByteBuffer bb) {
		int maxslots=bb.getInt();
		return new TableStatus(maxslots);
	}

	void encode(ByteBuffer bb) {
		bb.put(Entry.TypeTableStatus);
		bb.putInt(maxslots);
	}

	int getSize() {
		return Integer.BYTES+Byte.BYTES;
	}
	
	byte getType() {
		return Entry.TypeTableStatus;
	}
}
