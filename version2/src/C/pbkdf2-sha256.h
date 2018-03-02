#ifndef PBKDF2_SHA256_H
#define PBKDF2_SHA256_H

void PKCS5_PBKDF2_HMAC(unsigned char *password, size_t plen,
											 unsigned char *salt, size_t slen,
											 const unsigned long iteration_count, const unsigned long key_length,
											 unsigned char *output);

#endif
