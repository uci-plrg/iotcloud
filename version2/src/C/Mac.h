#ifndef MAC_H
#define MAC_H
#include "common.h"

class Mac {
public:
	void update(Array<char> *array, int32_t offset, int32_t len);
	Array<char> *doFinal();
	void init(AESKey *key);
};

Mac *Mac_getInstance(const char *);
#endif
