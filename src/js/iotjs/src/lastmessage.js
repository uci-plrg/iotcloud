'use strict';

var _createClass = function () { function defineProperties(target, props) { for (var i = 0; i < props.length; i++) { var descriptor = props[i]; descriptor.enumerable = descriptor.enumerable || false; descriptor.configurable = true; if ("value" in descriptor) descriptor.writable = true; Object.defineProperty(target, descriptor.key, descriptor); } } return function (Constructor, protoProps, staticProps) { if (protoProps) defineProperties(Constructor.prototype, protoProps); if (staticProps) defineProperties(Constructor, staticProps); return Constructor; }; }();

function _classCallCheck(instance, Constructor) { if (!(instance instanceof Constructor)) { throw new TypeError("Cannot call a class as a function"); } }

function _possibleConstructorReturn(self, call) { if (!self) { throw new ReferenceError("this hasn't been initialised - super() hasn't been called"); } return call && (typeof call === "object" || typeof call === "function") ? call : self; }

function _inherits(subClass, superClass) { if (typeof superClass !== "function" && superClass !== null) { throw new TypeError("Super expression must either be null or a function, not " + typeof superClass); } subClass.prototype = Object.create(superClass && superClass.prototype, { constructor: { value: subClass, enumerable: false, writable: true, configurable: true } }); if (superClass) Object.setPrototypeOf ? Object.setPrototypeOf(subClass, superClass) : subClass.__proto__ = superClass; }

var LastMessage = function (_Entry) {
	_inherits(LastMessage, _Entry);

	function LastMessage(slot, _machineid, _seqnum) {
		_classCallCheck(this, LastMessage);

		var _this = _possibleConstructorReturn(this, Object.getPrototypeOf(LastMessage).call(this, slot));

		_this.machineid = _machineid;
		_this.seqnum = _seqnum;
		return _this;
	}

	_createClass(LastMessage, [{
		key: 'getMachineID',
		value: function getMachineID() {
			return this.machineid;
		}
	}, {
		key: 'getSequenceNumber',
		value: function getSequenceNumber() {
			return this.seqnum;
		}
	}, {
		key: 'decode',
		value: function decode(slot, bb) {
			//slot and bb are instancesof Slot and ByteBuffer
			if (!(slot instanceof Slot && bb instanceof ByteBuffer)) {
				throw new Error('Problem with the Arguments');
			}
			var machineid = bb.readByte();
			var seqnum = bb.readByte();
			return new LastMessage(slot, machineid, seqnum);
		}
	}, {
		key: 'encode',
		value: function encode(bb) {
			bb.writeByte(Entry.TypeLastMessage);
			bb.writeByte(this.machineid);
			bb.writeByte(this.seqnum);
		}
	}, {
		key: 'getSize',
		value: function getSize() {
			return 2 * (1 + 1);
		}
	}, {
		key: 'getType',
		value: function getType() {
			return Entry.TypeLastMessage;
		}
	}, {
		key: 'getCopy',
		value: function getCopy(s) {
			if (!(s instanceof Slot)) {
				throw new Error('Argument must be a slot object');
			}
			return new LastMessage(s, this.machineid, this.seqnum);
		}
	}]);

	return LastMessage;
}(Entry);