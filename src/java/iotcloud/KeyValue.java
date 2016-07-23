package iotcloud;
import java.nio.ByteBuffer;

class KeyValue extends Entry {
	byte[] key;
	byte[] value;
	KeyValue(byte[] _key, byte[] _value) {
		key=_key;
		value=_value;
	}
	
	static Entry decode(ByteBuffer bb) {
		int keylength=bb.getInt();
		int valuelength=bb.getInt();
		byte[] key=new byte[keylength];
		byte[] value=new byte[valuelength];
		bb.get(key);
		bb.get(value);
		return new KeyValue(key, value);
	}

	void encode(ByteBuffer bb) {
		bb.put(Entry.TypeKeyValue);
		bb.putInt(key.length);
		bb.putInt(value.length);
		bb.put(key);
		bb.put(value);
	}

	int getSize() {
		return 2*Integer.BYTES+key.length+value.length+Byte.BYTES;
	}

	byte getType() {
		return Entry.TypeKeyValue;
	}
}
