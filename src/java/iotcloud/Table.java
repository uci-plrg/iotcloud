package iotcloud;
import java.util.HashMap;
import java.util.Arrays;
import javax.crypto.spec.*;
import javax.crypto.*;

public class Table {
	int numslots;
	HashMap<IoTString, IoTString> table=new HashMap<IoTString, IoTString>();
	SlotBuffer buffer;
	CloudComm cloud;
	private Mac hmac;
	long sequencenumber;
	
	public Table(String baseurl, String password) {
		initCloud(baseurl, password);
		buffer = new SlotBuffer();
		sequencenumber = 1;
	}

	private void initCloud(String baseurl, String password) {
		try {
			SecretKeySpec secret=getKey(password);
			Cipher encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			encryptCipher.init(Cipher.ENCRYPT_MODE, secret);
			Cipher decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			decryptCipher.init(Cipher.DECRYPT_MODE, secret);
			hmac = Mac.getInstance("HmacSHA256");
			hmac.init(secret);
			cloud=new CloudComm(baseurl, encryptCipher, decryptCipher, hmac);
		} catch (Exception e) {
			throw new Error("Failed To Initialize Ciphers");
		}
	}

	private SecretKeySpec getKey(String password) {
		try {
			PBEKeySpec keyspec = new PBEKeySpec(password.toCharArray());
			SecretKey key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(keyspec);
			SecretKeySpec secret = new SecretKeySpec(key.getEncoded(), "AES");
			return secret;
		} catch (Exception e) {
			throw new Error("Failed generating key.");
		}
	}

	public void update() {
		Slot[] newslots=cloud.getSlots(sequencenumber);
		validateandupdate(newslots);
	}

	void validateandupdate(Slot[] newslots) {
		//The cloud communication layer has checked slot HMACs already
		//before decoding

		if (newslots.length==0)
			return;

		long firstseqnum=newslots[0].getSequenceNumber();
		if (firstseqnum < sequencenumber)
			throw new Error("Server sent older slots!");

		checkHMACChain(newslots);
		
		if (firstseqnum == (buffer.getNewestSeqNum()+1)) {
			//contiguous update
		} else {
			//non-contiguous update
		}

		
	}

	void checkHMACChain(Slot[] newslots) {
		if (newslots[0].getSequenceNumber() == (buffer.getNewestSeqNum()+1)) {
			Slot prevslot=buffer.getSlot(buffer.getNewestSeqNum());
			Slot currslot=newslots[0];
			if (!Arrays.equals(prevslot.getHMAC(), currslot.getPrevHMAC()))
				throw new Error("Error in HMAC Chain");
		}

		for(int i=1; i < newslots.length; i++) {
			Slot prevslot=newslots[i-1];
			Slot currslot=newslots[i];
			if (!Arrays.equals(prevslot.getHMAC(), currslot.getPrevHMAC()))
				throw new Error("Error in HMAC Chain");
		}
	}
	
}
