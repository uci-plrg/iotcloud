#ifndef SECURERANDOM_H
#define SECURERANDOM_H
class SecureRandom {
public:
	SecureRandom();
	void nextBytes(Array<char> * array);
};
#endif
