class Slot{
	constructor(seqnum,machineid,prevhmac,hmac){
		this.SLOT_SIZE=2048;
		this.RESERVED_SPACE=64;
		this.HMAC_SIZE=32;
		(typeof seqnum === "number")? this.seqnum = seqnum : throw new Error("seqnum should be a number");
		(typeof machineid === "number")? this.machineid = seqnum : throw new Error("seqnum should be a number");

	}
}