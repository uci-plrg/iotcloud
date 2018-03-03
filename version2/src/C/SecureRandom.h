#ifndef SECURERANDOM_H
#define SECURERANDOM_H
#include "common.h"

class SecureRandom {
 public:
	SecureRandom();
	void nextBytes(Array<char> *array);
	int32_t nextInt(int32_t val);
 private:
};
#endif
