#ifndef CRYPTO_H
#define CRYPTO_H
#include "common.h"

class AESKey {
public:
	AESKey(Array<char> *password, Array<char> *salt, int iterationCount, int keyLength);
	~AESKey();
private:
	Array<char> * key;
};

#endif
