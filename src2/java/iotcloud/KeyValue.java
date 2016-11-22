package iotcloud;
import java.nio.ByteBuffer;

/**
 * KeyValue entry for Slot.
 * @author Brian Demsky <bdemsky@uci.edu>
 * @version 1.0
 */

class KeyValue { /*extends Entry */
	private IoTString key;
	private IoTString value;

	public KeyValue(IoTString _key, IoTString _value) {
		key = _key;
		value = _value;
	}

	public IoTString getKey() {
		return key;
	}

	public IoTString getValue() {
		return value;
	}

	static KeyValue decode(ByteBuffer bb) {
		int keylength = bb.getInt();
		int valuelength = bb.getInt();
		byte[] key = new byte[keylength];
		byte[] value = new byte[valuelength];
		bb.get(key);
		bb.get(value);
		return new KeyValue(IoTString.shallow(key), IoTString.shallow(value));
	}

	public void encode(ByteBuffer bb) {
		bb.putInt(key.length());
		bb.putInt(value.length());
		bb.put(key.internalBytes());
		bb.put(value.internalBytes());
	}

	public int getSize() {
		return 2 * Integer.BYTES + key.length() + value.length();
	}

	public String toString() {
		return value.toString();
	}

	public KeyValue getCopy() {
		return new KeyValue(key, value);
	}
}
