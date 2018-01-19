#ifndef BYTEBUFFER_H
#define BYTEBUFFER_H
#include "common.h"

class ByteBuffer {
public:
	void put(char c);
	void putLong(int64_t l);
	int64_t getLong();
	char get();
private:
};
#endif
