'use strict';

var _createClass = function () { function defineProperties(target, props) { for (var i = 0; i < props.length; i++) { var descriptor = props[i]; descriptor.enumerable = descriptor.enumerable || false; descriptor.configurable = true; if ("value" in descriptor) descriptor.writable = true; Object.defineProperty(target, descriptor.key, descriptor); } } return function (Constructor, protoProps, staticProps) { if (protoProps) defineProperties(Constructor.prototype, protoProps); if (staticProps) defineProperties(Constructor, staticProps); return Constructor; }; }();

function _classCallCheck(instance, Constructor) { if (!(instance instanceof Constructor)) { throw new TypeError("Cannot call a class as a function"); } }

function _possibleConstructorReturn(self, call) { if (!self) { throw new ReferenceError("this hasn't been initialised - super() hasn't been called"); } return call && (typeof call === "object" || typeof call === "function") ? call : self; }

function _inherits(subClass, superClass) { if (typeof superClass !== "function" && superClass !== null) { throw new TypeError("Super expression must either be null or a function, not " + typeof superClass); } subClass.prototype = Object.create(superClass && superClass.prototype, { constructor: { value: subClass, enumerable: false, writable: true, configurable: true } }); if (superClass) Object.setPrototypeOf ? Object.setPrototypeOf(subClass, superClass) : subClass.__proto__ = superClass; }

var TableStatus = function (_Entry) {
	_inherits(TableStatus, _Entry);

	function TableStatus(slot, _maxslots) {
		_classCallCheck(this, TableStatus);

		var _this = _possibleConstructorReturn(this, Object.getPrototypeOf(TableStatus).call(this, slot));

		_this.maxslots = _maxslots;
		return _this;
	}

	_createClass(TableStatus, [{
		key: 'getMaxSlots',
		value: function getMaxSlots() {
			return this.maxslots;
		}
	}, {
		key: 'encode',
		value: function encode(bb) {
			bb.writeByte(Entry.TypeTableStatus);
			bb.writeInt8(this.maxslots);
		}
	}, {
		key: 'getSize',
		value: function getSize() {
			return 4 + 1;
		}
	}, {
		key: 'getType',
		value: function getType() {
			return Entry.TypeTableStatus;
		}
	}, {
		key: 'getcopy',
		value: function getcopy(s) {
			if (!(s instanceof Slot)) {
				throw new Error('Argument Error: s is not an instanceof Slot');
			}
			return new TableStatus(s, this.maxslots);
		}
	}], [{
		key: 'decode',
		value: function decode(slot, bb) {
			//bb is an object of the type bytebuffer See main.js file and its require section 
			//for more details
			if (!(bb instanceof ByteBuffer && slot instanceof Slot)) {
				throw new Error('Argument Error: bb is not an instanceof Bytebuffer');
			}
			this.maxslots = bb.readByte();
			return new TableStatus(slot, this.maxslots);
		}
	}]);

	return TableStatus;
}(Entry);