// Le e escreve os bytes dos arquivos do Jinwoo.
const fs = require('fs');
class R {
  constructor(b) { this.b = b; this.n = 0; } u8() { return this.b[this.n++]; } i32() { this.n += 4; return this.b.readInt32BE(this.n - 4); } f() { this.n += 4; return this.b.readFloatBE(this.n - 4); }
  v() { let x = 0, k = 0, q; do { q = this.b[this.n++]; x += (q & 127) * 2 ** k; k += 7; } while (q & 128); return x; } z() { const u = this.v(); return u & 1 ? -(u + 1) / 2 : u / 2; }
  s() { const l = this.v(); this.n += l; return this.b.toString('utf8', this.n - l, this.n); } raw(l) { this.n += l; return this.b.subarray(this.n - l, this.n); }
}
class W {
  constructor() { this.b = Buffer.alloc(1 << 16); this.n = 0; } g(k) { if (this.n + k > this.b.length) { const c = Buffer.alloc(Math.max(this.b.length * 2, this.n + k)); this.b.copy(c, 0, 0, this.n); this.b = c; } }
  u8(v) { this.g(1); this.b[this.n++] = v & 255; } i32(v) { this.g(4); this.b.writeInt32BE(v | 0, this.n); this.n += 4; } f(v) { this.g(4); this.b.writeFloatBE(v, this.n); this.n += 4; }
  v(v) { do { const x = v % 128; v = Math.floor(v / 128); this.u8(v ? x | 128 : x); } while (v); } z(v) { this.v(v < 0 ? -v * 2 - 1 : v * 2); } s(t) { const q = Buffer.from(t, 'utf8'); this.v(q.length); this.raw(q); }
  raw(q) { this.g(q.length); Buffer.from(q.buffer, q.byteOffset, q.byteLength).copy(this.b, this.n); this.n += q.length; } end() { return Buffer.from(this.b.subarray(0, this.n)); }
}
module.exports = { R, W };
