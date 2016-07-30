class Slot {
    constructor(seqnum, machineid, prevhmac, hmac) {
        this.SLOT_SIZE = 2048;
        this.RESERVED_SPACE = 64;
        this.HMAC_SIZE = 32;
        (typeof seqnum === "number") ? this.seqnum = seqnum: throw new Error("seqnum should be a number");
        (typeof machineid === "number") ? this.machineid = seqnum: throw new Error("machine should be a number");
        this.livecount = 1;
        this.seqnumlive = true;
        (prevhmac && prevhmac instanceof Uint8Array) ? this.prevhmac = prevhmac: this.prevhmac = new Uint8Array(this.HMAC_SIZE));
	    (hmac && hmac instanceof Uint8Array) ? this.hmac = hmac: this.hmac = null;
    	this.entries = [];
    	this.freespace = this.SLOT_SIZE - getBaseSize(); //???????
	}
	getHMAC() {
    	return this.hmac;
	}
	getPrevHmac() {
    	return this.prevhmac;
	}
	addEntry(entry) {
	    if (entry && entry instanceof Entry) {
	        var obj;
	        this.entries.push(_.extend(obj, entry));
	        this.livecount++;
	        freespace -= entry.getSize();
	    }
	}
	addShallowEntry(entry){
		if(entry && entry instanceof Entry){
			this.entries.push(entry);
			this.livecount++;
	        freespace -= entry.getSize();
		}
	}
	hasSpace(entry){
		var newfreespace = this.freespace - entry.getSize();
		return newfreespace > this.RESERVED_SPACE;
	}
	canFit(entry){
		var newfreespace = this.freespace - entry.getSize();
		return newfreespace >= 0; 
	}
	getEntries(){
		return this.entries;
	}
	static decode(array){
		var cond1 = (array && array instanceof Uint8Array);
		if(cond1){
		}
	}
}