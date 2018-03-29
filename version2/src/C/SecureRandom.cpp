#include "SecureRandom.h"
#include <stdlib.h>
#include <bsd/stdlib.h>

SecureRandom::SecureRandom() {
}

void SecureRandom::nextBytes(Array<char> *array) {
	arc4random_buf(array->internalArray(), array->length());
}

int32_t SecureRandom::nextInt(int32_t val) {
	return arc4random_uniform(val);
}
