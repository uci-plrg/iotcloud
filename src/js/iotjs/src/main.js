/* jshint devel:true */
"use strict";
console.log('Welcome to iotjs-www','\n\n');

// set up the base line..
// Using browserify to set up browser exports
var crypto = require('crypto-js');
var hash = require('object-hash');
var _ = require('underscore');
var ByteBuffer = require("bytebuffer");


(function() {
    
    var root = this;


    // iot namespace main constructor
    var iot = function(obj) {
        if (obj instanceof iot) return obj;
        if (!(this instanceof iot)) return new iot(obj);
        this.iot = obj;
    };
    
    // export iot to the global exports
    if (typeof exports !== 'undefined') {
        if (typeof module !== 'undefined' && module.exports) {
            exports = module.exports = iot;
        }
        exports.iot = iot;
    } else {
        root.iot = iot;
    }

    iot.baselinetest = function(){
    	// baseline test
        console.log('its alive!!!');
        console.log();

        //local hash test
        console.log(hash('hello man'));
        console.log(typeof hash('hello man'));
        console.log();

        //Pair test
        var p = new Pair(1,2);
        console.log(p.toString());
        console.log();

        //iotstring test
        var i = new IoTString('hello');
        console.log(i.length());
        console.log();
    }

    










}())