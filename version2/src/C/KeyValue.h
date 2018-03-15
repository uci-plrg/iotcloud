#ifndef KEYVALUE_H
#define KEYVALUE_H
#include "common.h"
#include "IoTString.h"

/**
 * KeyValue entry for Slot.
 * @author Brian Demsky <bdemsky@uci.edu>
 * @version 1.0
 */

class KeyValue {/*extends Entry */
private:
	IoTString *key;
	IoTString *value;

public:
	KeyValue(IoTString *_key, IoTString *_value) :
		key(_key),
		value(_value) {
	}
	~KeyValue();

	IoTString *getKey() { return key; }
	IoTString *getValue() { return value; }
	void encode(ByteBuffer *bb);
	int32_t getSize();
	KeyValue *getCopy();
};

KeyValue *KeyValue_decode(ByteBuffer *bb);

inline unsigned int hashKeyValue(KeyValue *a) {
	return a->getKey()->hashValue();
}

inline bool KeyValueEquals(KeyValue *a, KeyValue *b) {
	return a->getKey()->equals(b->getKey());
}
#endif
