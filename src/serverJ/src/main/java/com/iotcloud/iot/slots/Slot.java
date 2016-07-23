package com.iotcloud.iot.slots;

/**
 * Created by joel on 7/22/16.
 */

import org.json.JSONException;
import org.json.JSONObject;
public class Slot {


    //int is not a good choice for sequenceNumber I believe;

    int sequenceNumber;
    String slotValue;

    public Slot(int sequenceNumber, String slotValue) {
        this.sequenceNumber = sequenceNumber;
        this.slotValue = slotValue;
    }

    public String toJsonString() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put(Integer.toString(this.sequenceNumber),this.slotValue);
        return obj.toString();
    }

}
