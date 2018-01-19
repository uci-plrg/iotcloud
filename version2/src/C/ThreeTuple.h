#ifndef THREETUPLE_H
#define THREETUPLE_H

template<typename A, typename B, typename C>
	class ThreeTuple {
 private:
	A a;
	B b;
	C c;

 public:
 ThreeTuple(A _a, B _b, C _c) :
	a(_a),
		b(_b),
		c(_c) {
		}
	A getFirst() {
		return a;
	}
	B getSecond() {
		return b;
	}
	C getThird() {
		return c;
	}
};
#endif
