#ifndef RANDOM_H
#define RANDOM_H
#include <stdlib.h>
class Random {
public:
	Random();
	int32_t nextInt() {
		return random();
	}
	int32_t nextInt(int32_t val) {
		return random() % val;
	}
};
#endif
