// Gerado por tools/mobs/remake/mod/exporta.js a partir da prévia. Não mexer aqui.
var globalThis_ = this;
function _createForOfIteratorHelperLoose(r, e) { var t = "undefined" != typeof Symbol && r[Symbol.iterator] || r["@@iterator"]; if (t) return (t = t.call(r)).next.bind(t); if (Array.isArray(r) || (t = _unsupportedIterableToArray(r)) || e && r && "number" == typeof r.length) { t && (r = t); var o = 0; return function () { return o >= r.length ? { done: !0 } : { done: !1, value: r[o++] }; }; } throw new TypeError("Invalid attempt to iterate non-iterable instance.\nIn order to be iterable, non-array objects must have a [Symbol.iterator]() method."); }
function _unsupportedIterableToArray(r, a) { if (r) { if ("string" == typeof r) return _arrayLikeToArray(r, a); var t = {}.toString.call(r).slice(8, -1); return "Object" === t && r.constructor && (t = r.constructor.name), "Map" === t || "Set" === t ? Array.from(r) : "Arguments" === t || /^(?:Ui|I)nt(?:8|16|32)(?:Clamped)?Array$/.test(t) ? _arrayLikeToArray(r, a) : void 0; } }
function _arrayLikeToArray(r, a) { (null == a || a > r.length) && (a = r.length); for (var e = 0, n = Array(a); e < a; e++) n[e] = r[e]; return n; }
function _regeneratorValues(e) { if (null != e) { var t = e["function" == typeof Symbol && Symbol.iterator || "@@iterator"], r = 0; if (t) return t.call(e); if ("function" == typeof e.next) return e; if (!isNaN(e.length)) return { next: function next() { return e && r >= e.length && (e = void 0), { value: e && e[r++], done: !e }; } }; } throw new TypeError(typeof e + " is not iterable"); }
function _regenerator() { var e, t, r = "function" == typeof Symbol ? Symbol : {}, n = r.iterator || "@@iterator", o = r.toStringTag || "@@toStringTag"; function i(r, n, o, i) { var c = n && n.prototype instanceof Generator ? n : Generator, u = Object.create(c.prototype); return _regeneratorDefine2(u, "_invoke", function (r, n, o) { var i, c, u, f = 0, p = o || [], y = !1, G = { p: 0, n: 0, v: e, a: d, f: d.bind(e, 4), d: function d(t, r) { return i = t, c = 0, u = e, G.n = r, a; } }; function d(r, n) { for (c = r, u = n, t = 0; !y && f && !o && t < p.length; t++) { var o, i = p[t], d = G.p, l = i[2]; r > 3 ? (o = l === n) && (u = i[(c = i[4]) ? 5 : (c = 3, 3)], i[4] = i[5] = e) : i[0] <= d && ((o = r < 2 && d < i[1]) ? (c = 0, G.v = n, G.n = i[1]) : d < l && (o = r < 3 || i[0] > n || n > l) && (i[4] = r, i[5] = n, G.n = l, c = 0)); } if (o || r > 1) return a; throw y = !0, n; } return function (o, p, l) { if (f > 1) throw TypeError("Generator is already running"); for (y && 1 === p && d(p, l), c = p, u = l; (t = c < 2 ? e : u) || !y;) { i || (c ? (c > 1 && (G.n = c < 3 ? -1 : u), d(c, u)) : G.v = u); try { if (f = 2, i) { if (c || (o = "next"), t = i[o]) { if (!(t = t.call(i, u))) throw TypeError("iterator result is not an object"); if (!t.done) return t; u = t.value, c < 2 && (c = 0); } else 1 === c && (t = i.return) && t.call(i), c < 2 && (u = TypeError("The iterator does not provide a '" + o + "' method"), c = 1); i = e; } else if ((t = (y = G.n < 0) ? u : r.call(n, G)) !== a) break; } catch (t) { i = e, c = 1, u = t; } finally { f = 1; } } return { value: t, done: y }; }; }(r, o, i), !0), u; } var a = {}; function Generator() {} function GeneratorFunction() {} function GeneratorFunctionPrototype() {} t = Object.getPrototypeOf; var c = [][n] ? t(t([][n]())) : (_regeneratorDefine2(t = {}, n, function () { return this; }), t), u = GeneratorFunctionPrototype.prototype = Generator.prototype = Object.create(c); function f(e) { return Object.setPrototypeOf ? Object.setPrototypeOf(e, GeneratorFunctionPrototype) : (e.__proto__ = GeneratorFunctionPrototype, _regeneratorDefine2(e, o, "GeneratorFunction")), e.prototype = Object.create(u), e; } return GeneratorFunction.prototype = GeneratorFunctionPrototype, _regeneratorDefine2(u, "constructor", GeneratorFunctionPrototype), _regeneratorDefine2(GeneratorFunctionPrototype, "constructor", GeneratorFunction), GeneratorFunction.displayName = "GeneratorFunction", _regeneratorDefine2(GeneratorFunctionPrototype, o, "GeneratorFunction"), _regeneratorDefine2(u), _regeneratorDefine2(u, o, "Generator"), _regeneratorDefine2(u, n, function () { return this; }), _regeneratorDefine2(u, "toString", function () { return "[object Generator]"; }), (_regenerator = function _regenerator() { return { w: i, m: f }; })(); }
function _regeneratorDefine2(e, r, n, t) { var i = Object.defineProperty; try { i({}, "", {}); } catch (e) { i = 0; } _regeneratorDefine2 = function _regeneratorDefine(e, r, n, t) { function o(r, n) { _regeneratorDefine2(e, r, function (e) { return this._invoke(r, n, e); }); } r ? i ? i(e, r, { value: n, enumerable: !t, configurable: !t, writable: !t }) : e[r] = n : (o("next", 0), o("throw", 1), o("return", 2)); }, _regeneratorDefine2(e, r, n, t); }
function _extends() { return _extends = Object.assign ? Object.assign.bind() : function (n) { for (var e = 1; e < arguments.length; e++) { var t = arguments[e]; for (var r in t) ({}).hasOwnProperty.call(t, r) && (n[r] = t[r]); } return n; }, _extends.apply(null, arguments); }
function _callSpread(a, e, l) { return a.apply(e, l); }
function _inheritsLoose(t, o) { t.prototype = Object.create(o.prototype), t.prototype.constructor = t, _setPrototypeOf(t, o); }
function _setPrototypeOf(t, e) { return _setPrototypeOf = Object.setPrototypeOf ? Object.setPrototypeOf.bind() : function (t, e) { return t.__proto__ = e, t; }, _setPrototypeOf(t, e); }
var THREE = {};
THREE.Vector3 = function () {
  function _class(x, y, z) {
    if (x === void 0) {
      x = 0;
    }
    if (y === void 0) {
      y = 0;
    }
    if (z === void 0) {
      z = 0;
    }
    this.x = x;
    this.y = y;
    this.z = z;
  }
  var _proto = _class.prototype;
  _proto.set = function set(x, y, z) {
    this.x = x;
    this.y = y;
    this.z = z;
    return this;
  };
  _proto.setScalar = function setScalar(k) {
    this.x = this.y = this.z = k;
    return this;
  };
  _proto.clone = function clone() {
    return new THREE.Vector3(this.x, this.y, this.z);
  };
  _proto.copy = function copy(v) {
    this.x = v.x;
    this.y = v.y;
    this.z = v.z;
    return this;
  };
  _proto.add = function add(v) {
    this.x += v.x;
    this.y += v.y;
    this.z += v.z;
    return this;
  };
  _proto.sub = function sub(v) {
    this.x -= v.x;
    this.y -= v.y;
    this.z -= v.z;
    return this;
  };
  _proto.addScaledVector = function addScaledVector(v, k) {
    this.x += v.x * k;
    this.y += v.y * k;
    this.z += v.z * k;
    return this;
  };
  _proto.multiplyScalar = function multiplyScalar(k) {
    this.x *= k;
    this.y *= k;
    this.z *= k;
    return this;
  };
  _proto.lerp = function lerp(v, k) {
    this.x += (v.x - this.x) * k;
    this.y += (v.y - this.y) * k;
    this.z += (v.z - this.z) * k;
    return this;
  };
  _proto.length = function length() {
    return Math.hypot(this.x, this.y, this.z);
  };
  _proto.distanceTo = function distanceTo(v) {
    return Math.hypot(this.x - v.x, this.y - v.y, this.z - v.z);
  };
  _proto.normalize = function normalize() {
    return this.multiplyScalar(1 / (this.length() || 1));
  };
  _proto.toArray = function toArray() {
    return [this.x, this.y, this.z];
  };
  return _class;
}();
THREE.Color = function () {
  function _class2(k) {
    if (k === void 0) {
      k = 0xffffff;
    }
    this.set(k);
  }
  var _proto2 = _class2.prototype;
  _proto2.set = function set(k) {
    if (typeof k == 'object') k = k.getHex();
    if (typeof k == 'string') k = parseInt(k.slice(1), 16);
    this.r = (k >> 16 & 255) / 255;
    this.g = (k >> 8 & 255) / 255;
    this.b = (k & 255) / 255;
    return this;
  };
  _proto2.getHex = function getHex() {
    var f = function f(x) {
      return Math.min(255, Math.max(0, Math.round(x * 255)));
    };
    return f(this.r) * 65536 + f(this.g) * 256 + f(this.b);
  };
  _proto2.getHexString = function getHexString() {
    return (0x1000000 + this.getHex()).toString(16).slice(1);
  };
  _proto2.clone = function clone() {
    return new THREE.Color(this.getHex());
  };
  _proto2.lerp = function lerp(c, k) {
    this.r += (c.r - this.r) * k;
    this.g += (c.g - this.g) * k;
    this.b += (c.b - this.b) * k;
    return this;
  };
  _proto2.multiplyScalar = function multiplyScalar(k) {
    this.r *= k;
    this.g *= k;
    this.b *= k;
    return this;
  };
  return _class2;
}();
var Obj = function () {
  function Obj() {
    this.position = new THREE.Vector3();
    this.rotation = Object.assign(new THREE.Vector3(), {
      order: 'XYZ'
    });
    this.scale = new THREE.Vector3(1, 1, 1);
    this.children = [];
    this.visible = true;
  }
  var _proto3 = Obj.prototype;
  _proto3.add = function add() {
    for (var _len = arguments.length, f = new Array(_len), _key = 0; _key < _len; _key++) {
      f[_key] = arguments[_key];
    }
    for (var _i = 0, _f = f; _i < _f.length; _i++) {
      var o = _f[_i];
      this.children.push(o);
    }
    return this;
  };
  _proto3.remove = function remove() {
    for (var _len2 = arguments.length, f = new Array(_len2), _key2 = 0; _key2 < _len2; _key2++) {
      f[_key2] = arguments[_key2];
    }
    this.children = this.children.filter(function (o) {
      return f.indexOf(o) < 0;
    });
    return this;
  };
  return Obj;
}();
THREE.Group = Obj;
THREE.Mesh = function (_Obj) {
  function _class3(g, m) {
    var _this;
    _this = _Obj.call(this) || this;
    _this.g = g || CUBO;
    _this.material = m;
    return _this;
  }
  _inheritsLoose(_class3, _Obj);
  return _class3;
}(Obj);
var geo = function geo(f) {
  var g = {
    f: f,
    k: 1,
    rotateX: function rotateX() {
      return g;
    },
    scale: function scale() {
      return g;
    },
    translate: function translate() {
      return g;
    }
  };
  return g;
};
THREE.BoxGeometry = function () {
  return geo(0);
};
THREE.IcosahedronGeometry = THREE.SphereGeometry = function () {
  return geo(1);
};
THREE.CircleGeometry = function (r) {
  var g = geo(2);
  g.k = r;
  return g;
};
THREE.MeshBasicMaterial = function (o) {
  return {
    cor: new THREE.Color(o.color),
    luz: 1,
    opacity: o.opacity === undefined ? 1 : o.opacity,
    uniforms: {
      Flash: {
        value: 0
      }
    },
    dispose: function dispose() {}
  };
};
THREE.Matrix4 = function () {
  function _class4() {}
  var _proto4 = _class4.prototype;
  _proto4.makeScale = function makeScale(x, y, z) {
    this.s = [x, y, z];
    this.p = [0, 0, 0];
    return this;
  };
  _proto4.setPosition = function setPosition(x, y, z) {
    this.p = [x, y, z];
    return this;
  };
  return _class4;
}();
THREE.InstancedMesh = function (_Obj2) {
  function _class5(g, m, n) {
    var _this2;
    _this2 = _Obj2.call(this) || this;
    _this2.gg = g;
    return _this2;
  }
  _inheritsLoose(_class5, _Obj2);
  var _proto5 = _class5.prototype;
  _proto5.setMatrixAt = function setMatrixAt(i, M) {
    var _b$position, _b$scale;
    var b = this.children[i] = new THREE.Mesh(this.gg, matBloco(0xffffff));
    _callSpread((_b$position = b.position).set, _b$position, M.p);
    _callSpread((_b$scale = b.scale).set, _b$scale, M.s);
  };
  _proto5.setColorAt = function setColorAt(i, c) {
    this.children[i].material.cor = c.clone();
  };
  _proto5.dispose = function dispose() {};
  return _class5;
}(Obj);
THREE.DoubleSide = 0;
var matBloco = function matBloco(cor) {
    return {
      cor: new THREE.Color(cor),
      luz: 0,
      opacity: 1,
      uniforms: {
        Flash: {
          value: 0
        }
      },
      dispose: function dispose() {}
    };
  },
  CUBO = geo(0);
var V3 = function V3(x, y, z) {
    return new THREE.Vector3(x, y, z);
  },
  clamp = function clamp(x, a, b) {
    if (a === void 0) {
      a = 0;
    }
    if (b === void 0) {
      b = 1;
    }
    return Math.min(b, Math.max(a, x));
  },
  lerp = function lerp(a, b, t) {
    return a + (b - a) * t;
  },
  sst = function sst(a, b, x) {
    x = clamp((x - a) / (b - a));
    return x * x * (3 - 2 * x);
  };
var Efeitos = function () {
  function Efeitos() {
    this.po = 0xd9c39a;
    this.po2 = 0xc9ae80;
    this.terra = [0x9a6a3e, 0x78b845, 0x8a5a34];
    this.p = [];
  }
  var _proto6 = Efeitos.prototype;
  _proto6.solta = function solta(o) {
    if (this.p.length < 220) this.p.push(o);
  };
  _proto6.poeira = function poeira(x, z, n, R, f, cor, y) {
    if (f === void 0) {
      f = 1;
    }
    if (cor === void 0) {
      cor = this.po;
    }
    if (y === void 0) {
      y = .15;
    }
    for (var i = 0; i < n; i++) {
      var a = Math.random() * 6.28,
        k = Math.random() * .5 + .5;
      this.solta({
        x: x + Math.cos(a) * R * .4,
        y: y,
        z: z + Math.sin(a) * R * .4,
        vx: Math.cos(a) * 3.4 * R * k * f,
        vy: (.6 + Math.random() * 1.2) * f,
        vz: Math.sin(a) * 3.4 * R * k * f,
        r: R * (.28 + Math.random() * .28),
        cor: cor,
        v: .5 + Math.random() * .4,
        cresce: 1.4
      });
    }
  };
  _proto6.cubos = function cubos(x, y, z, n, v, cor, t) {
    if (t === void 0) {
      t = .3;
    }
    for (var i = 0; i < n; i++) {
      var a = Math.random() * 6.28,
        k = Math.random();
      this.solta({
        cubo: 1,
        x: x,
        y: y,
        z: z,
        vx: Math.cos(a) * v * k,
        vy: v * (.5 + Math.random() * .8),
        vz: Math.sin(a) * v * k,
        r: t * (.5 + Math.random()),
        cor: Array.isArray(cor) ? cor[Math.floor(Math.random() * cor.length)] : cor,
        v: 1. + Math.random() * .6,
        g: 20
      });
    }
  };
  return Efeitos;
}();
var Ator = function () {
  function Ator(nome, osso) {
    var _this3 = this;
    this.nome = nome;
    this.CL = CLIPS[nome];
    this.cl = null;
    this.cn = null;
    this.ct = 0;
    this.t = Math.random() * 9;
    this.mt = .12;
    this.ser = 0;
    this.mov = [0, 0];
    this.vel = this.olha = this.chifre = this.coice = this.semArma = this.morto = this.yaw = 0;
    this.extra = null;
    this.fase = Math.random();
    this.tx = this.tz = 0;
    var u = {};
    for (var _i2 = 0, _arr = ['Branco', 'Some', 'Var', 'AvisoF']; _i2 < _arr.length; _i2++) {
      var k = _arr[_i2];
      u[k] = {
        value: 0
      };
    }
    u.Aviso = {
      value: {
        set: function set() {}
      }
    };
    this.OB = {};
    var o = osso(nome);
    for (var _k in o) this.OB[_k] = {
      p: _callSpread(V3, void 0, o[_k]),
      r: [0, 0, 0],
      t: [0, 0, 0],
      s: 1
    };
    this.m = {
      u: u,
      o: this.OB,
      g: {
        visible: true,
        scale: {
          setScalar: function setScalar() {}
        },
        position: V3(0, 0, 0),
        rotation: {
          y: 0
        }
      },
      ponto: function ponto(k, x, y, z) {
        var g = _this3.m.g,
          q = _this3.corpo.ponto(k, x, y, z, _this3.cn ? CLIPN[_this3.nome][_this3.cn] : -1, _this3.ct, g.position.x, g.position.y, g.position.z, g.rotation.y);
        return V3(q[0], q[1], q[2]);
      }
    };
  }
  var _proto7 = Ator.prototype;
  _proto7.toca = function toca(n, f) {
    if (f === void 0) {
      f = .1;
    }
    this.mt = f;
    this.cl = n ? this.CL[n] : null;
    this.cn = this.cl ? n : null;
    this.ct = 0;
    this.ser = this.ser + 1 & 127;
  };
  _proto7.tranco = function tranco(x, z) {
    this.tx += x;
    this.tz += z;
  };
  _proto7.passa = function passa(dt) {
    this.t += dt;
    if (this.cl) this.ct += dt;else if (PASSO[this.nome]) {
      var a = this.fase;
      this.fase = (this.fase + this.vel * dt / (PASSO[this.nome].La * .5)) % 1;
      if (this.vel > .3 && this.pisou) {
        if (a > this.fase) this.pisou(1, this.vel);else if (a < .5 && this.fase >= .5) this.pisou(-1, this.vel);
      }
    }
  };
  _proto7.mexe = function mexe(dt) {
    var B = this.OB;
    for (var k in B) {
      var b = B[k];
      b.r[0] = b.r[1] = b.r[2] = 0;
      b.s = 1;
    }
    if (this.extra) this.extra(B, this.t, dt);
  };
  return Ator;
}();
var Boneco = function Boneco() {
  this.g = {};
  this.som = {};
};
var NO = {
    r: 'raiz',
    q: 'quadril',
    t: 'tronco',
    p: 'pescoco',
    c: 'cabeca',
    m: 'mandibula',
    bE: 'bracoE',
    bD: 'bracoD',
    aE: 'anteE',
    aD: 'anteD',
    mE: 'maoE',
    mD: 'maoD',
    c1: 'cauda1',
    c2: 'cauda2',
    c3: 'cauda3',
    c4: 'cauda4'
  },
  CH = [].concat(Object.keys(NO), ['pE', 'pD', 'g', 'h', 'fE', 'fD']),
  IC = Object.fromEntries(CH.map(function (k, i) {
    return [k, i * 6];
  })),
  NP = CH.length * 6,
  G = Math.PI / 180;
var EZ = {
  l: function l(x) {
    return x;
  },
  i: function i(x) {
    return x * x * x;
  },
  o: function o(x) {
    return 1 - Math.pow(1 - x, 3);
  },
  s: function s(x) {
    return x * x * (3 - 2 * x);
  },
  b: function b(x) {
    var c = 1.9;
    return 1 + (c + 1) * Math.pow(x - 1, 3) + c * Math.pow(x - 1, 2);
  },
  h: function h(x) {
    return x >= 1 ? 1 : x * .25;
  }
};
var vet = function vet(p) {
  var v = new Float32Array(NP);
  for (var k in p) {
    var a = p[k],
      i = IC[k];
    for (var j = 0; j < a.length; j++) v[i + j] = a[j];
  }
  return v;
};
var clip = function clip(K) {
  var k = K.map(function (_ref) {
    var t = _ref[0],
      e = _ref[1],
      p = _ref[2];
    return [t, EZ[e] || EZ.s, vet(p)];
  });
  return {
    K: K,
    fim: k[k.length - 1][0],
    em: function em(t, o) {
      if (t <= k[0][0]) {
        o.set(k[0][2]);
        return o;
      }
      for (var i = 1; i < k.length; i++) if (t <= k[i][0]) {
        var a = k[i - 1],
          b = k[i],
          f = b[1]((t - a[0]) / (b[0] - a[0]));
        for (var j = 0; j < NP; j++) o[j] = a[2][j] + (b[2][j] - a[2][j]) * f;
        return o;
      }
      o.set(k[k.length - 1][2]);
      return o;
    }
  };
};
var jt = function jt() {
  for (var _len3 = arguments.length, a = new Array(_len3), _key3 = 0; _key3 < _len3; _key3++) {
    a[_key3] = arguments[_key3];
  }
  return Object.assign.apply(Object, [{}].concat(a));
};
var PRONTO = [.105, .245, .13, 24, 34, 0],
  MIRA = [.265, .525, .04, 0, 2, 0],
  KN = {
    pE: [.05, 0, .75],
    pD: [-.05, .05, -1.05, 62],
    q: [6, 0, 0, 0, -.88, 0]
  };
var BASE = {
  tiranossauro: {
    q: [2, 0, 0, 0, -.12, 0],
    t: [3],
    c: [2],
    m: [5],
    bE: [-8],
    bD: [-8],
    pE: [.05, 0, .12, 0, 8],
    pD: [-.05, 0, -.12, 0, -8]
  },
  raptor: {
    q: [12, 0, 0, 0, -.28, -.05],
    t: [4],
    c: [-13],
    m: [9],
    bE: [-14, 0, 6],
    bD: [-14, 0, -6],
    c1: [-8],
    pE: [.05, 0, .15, 0, 10],
    pD: [-.05, 0, -.1, 0, -10]
  },
  saibaman: {
    q: [22, 0, 0, 0, -.42, -.12],
    t: [16],
    c: [-34],
    bE: [-34, 0, 12],
    bD: [-34, 0, -12],
    aE: [-32],
    aD: [-32],
    pE: [.28, 0, .25, 0, 16],
    pD: [-.28, 0, -.2, 0, -16]
  },
  soldado: {
    q: [3, 8, 0, 0, -.13, 0],
    t: [4, 6],
    c: [-4, -12],
    pE: [.05, 0, .32, 0, 6],
    pD: [-.08, 0, -.28, 0, -22],
    g: PRONTO
  },
  bandido: {
    q: [12, -22, 0, 0, -.34, 0],
    t: [9, -6],
    c: [-16, 26],
    bE: [-66, 0, 8],
    aE: [-52],
    bD: [-34, 0, -26],
    aD: [-92],
    pE: [.12, 0, .55, 0, 10],
    pD: [-.18, 0, -.5, 0, -40]
  },
  chifrudo: {
    q: [0, 0, 0, 0, -.06, 0],
    p: [5],
    c: [6],
    m: [2],
    c1: [4],
    pE: [.05, 0, .1],
    pD: [-.05, 0, -.1],
    fE: [.05, 0, -.05],
    fD: [-.05, 0, .12]
  }
};
var B = BASE,
  S = function S(k) {
    return function (o) {
      if (o === void 0) {
        o = {};
      }
      return jt(B[k], o);
    };
  };
var T = S('tiranossauro'),
  P = S('raptor'),
  Z = S('saibaman'),
  D = S('soldado'),
  W_ = S('bandido'),
  C_ = S('chifrudo');
var ESP = {
    q: [26, -26, 0, 0, -.92, -.25],
    t: [22, -10],
    c: [-38, 32],
    bE: [-78, 0, 6],
    aE: [-22],
    bD: [-182, 0, -12],
    aD: [-26],
    pE: [.2, 0, .8, 0, 10],
    pD: [-.2, 0, -.8, 30, -30]
  },
  RD = {
    q: [18, 26, 0, 0, -.5, .3],
    t: [12, 30],
    c: [-18, -50],
    bD: [-112, 0, 16],
    aD: [-6],
    bE: [-24, 0, 30],
    aE: [-76],
    pD: [-.1, 0, .8],
    pE: [.12, 0, -.3, 30]
  },
  RE = {
    q: [18, -26, 0, 0, -.5, .5],
    t: [12, -30],
    c: [-18, 50],
    bE: [-112, 0, -16],
    aE: [-6],
    bD: [-24, 0, -30],
    aD: [-76],
    pE: [.12, 0, 1.0],
    pD: [-.12, 0, -.4, 34]
  };
var LADO = [0, 0, 86, 1.7, 1.12, 0],
  CH_ = {
    p: [0, 0, -38],
    c: [4, 0, -40],
    c1: [0, 0],
    q: [0]
  },
  chuta = function chuta(k) {
    return {
      fE: [0, .25 + .2 * k, .2 + .7 * k, 10],
      fD: [0, .25 - .2 * k, .2 - .7 * k, 10],
      pE: [0, .25 - .2 * k, -.6 * k, 10],
      pD: [0, .25 + .2 * k, .6 * k, 10]
    };
  };
var CLIPS = {
  tiranossauro: {
    rugido: clip([[0, 's', T()], [.35, 's', T({
      q: [10, 0, 0, 0, -.4, .1],
      t: [14],
      p: [10],
      c: [18],
      m: [0]
    })], [.62, 'o', T({
      q: [-10, 0, 0, 0, -.1, -.25],
      t: [-14],
      p: [-14],
      c: [-16],
      m: [44],
      bE: [-55, 0, 25],
      bD: [-55, 0, -25],
      c1: [-10]
    })], [1.45, 'l', T({
      q: [-6, 0, 0, 0, -.18, .0],
      t: [-8],
      p: [-6],
      c: [-10],
      m: [40],
      bE: [-50, 0, 30],
      bD: [-50, 0, -30],
      c1: [-14]
    })], [1.9, 's', T()]]),
    mordida: clip([[0, 's', T()], [.48, 'o', T({
      q: [-13, 0, 0, 0, -.2, -.45],
      t: [-15],
      p: [-16],
      c: [-8],
      m: [30],
      bE: [-45],
      bD: [-45],
      c1: [8],
      pE: [.05, 0, .5],
      pD: [-.05, 0, -.45]
    })], [.74, 'l', T({
      q: [-16, 0, 0, 0, -.24, -.52],
      t: [-17],
      p: [-18],
      c: [-10],
      m: [40],
      bE: [-52],
      bD: [-52],
      c1: [10],
      pE: [.05, 0, .5],
      pD: [-.05, 0, -.45]
    })], [.88, 'i', T({
      q: [46, 0, 0, 0, -.72, .75],
      t: [22],
      p: [10],
      c: [-30],
      m: [40],
      bE: [20],
      bD: [20],
      c1: [-30],
      c2: [-12],
      pE: [.05, 0, 1.15],
      pD: [-.05, .0, -.55, 25]
    })], [.94, 'o', T({
      q: [50, 0, 0, 0, -.80, .85],
      t: [24],
      p: [12],
      c: [-24],
      m: [2],
      bE: [25],
      bD: [25],
      c1: [-34],
      c2: [-14],
      pE: [.05, 0, 1.15],
      pD: [-.05, 0, -.55, 30]
    })], [1.25, 's', T({
      q: [46, 0, 5, 0, -.80, .7],
      t: [20, 6],
      p: [16],
      c: [-22, 0, 8],
      m: [2],
      bE: [10],
      bD: [10],
      c1: [-30, 8],
      c2: [-12],
      pE: [.05, 0, 1.15],
      pD: [-.05, 0, -.55, 25]
    })], [1.6, 's', T({
      q: [46, 0, -5, 0, -.82, .7],
      t: [21, -6],
      p: [16],
      c: [-22, 0, -8],
      m: [2],
      bE: [10],
      bD: [10],
      c1: [-30, -8],
      c2: [-12],
      pE: [.05, 0, 1.15],
      pD: [-.05, 0, -.55, 25]
    })], [2.0, 's', T({
      q: [44, 0, 0, 0, -.8, .7],
      t: [20],
      p: [14],
      c: [-20],
      m: [4],
      c1: [-28],
      pE: [.05, 0, 1.15],
      pD: [-.05, 0, -.55, 25]
    })], [2.55, 's', T()]]),
    pisao: clip([[0, 's', T()], [.5, 'o', T({
      q: [-9, 0, -11, -.62, -.12, -.1],
      t: [-8, 0, -5],
      c: [10],
      m: [22],
      bE: [-50, 0, 20],
      bD: [-40, 0, -20],
      pE: [.1, 1.45, .75, -14]
    })], [.76, 'l', T({
      q: [-12, 0, -13, -.68, -.08, -.14],
      t: [-10, 0, -6],
      c: [14],
      m: [28],
      bE: [-60, 0, 25],
      bD: [-50, 0, -20],
      pE: [.1, 1.72, .8, -18]
    })], [.88, 'i', T({
      q: [15, 0, 5, .25, -.62, .3],
      t: [12],
      c: [-14],
      m: [42],
      bE: [10, 0, 20],
      bD: [10, 0, -20],
      c1: [-16],
      pE: [.1, 0, .85]
    })], [1.05, 'o', T({
      q: [18, 0, 6, .28, -.74, .34],
      t: [15],
      c: [-16],
      m: [40],
      c1: [-20],
      pE: [.1, 0, .85]
    })], [1.65, 's', T({
      q: [14, 0, 4, .2, -.6, .3],
      t: [10],
      c: [-10],
      m: [18],
      c1: [-14],
      pE: [.1, 0, .85]
    })], [2.15, 's', T()]]),
    rabada: clip([[0, 's', T()], [.5, 'o', T({
      r: [0, 52],
      q: [12, 14, 0, 0, -.4, 0],
      t: [8, 20],
      c: [-4, -40],
      m: [10],
      c1: [8, 16],
      c2: [2, 20],
      c3: [0, 20],
      c4: [0, 14]
    })], [.72, 'l', T({
      r: [0, 60],
      q: [14, 18, 0, 0, -.46, 0],
      t: [8, 24],
      c: [-4, -44],
      m: [14],
      c1: [8, 20],
      c2: [2, 24],
      c3: [0, 22],
      c4: [0, 16]
    })], [1.02, 'i', T({
      r: [0, -170],
      q: [22, -18, 0, 0, -.5, 0],
      t: [10, -22],
      c: [-8, -20],
      m: [30],
      c1: [2, -26],
      c2: [-4, -20],
      c3: [-4, -14],
      c4: [-4, -8],
      pE: [.15, .3, .3]
    })], [1.28, 'o', T({
      r: [0, -360],
      q: [16, -8, 0, 0, -.5, 0],
      t: [8, -12],
      c: [-6, 6],
      m: [16],
      c1: [4, 18],
      c2: [0, 20],
      c3: [0, 18],
      c4: [0, 12]
    })], [1.7, 's', T({
      r: [0, -360],
      q: [12, 0, 0, 0, -.42, 0],
      t: [8],
      m: [12],
      c1: [0, 6]
    })], [2.05, 's', T({
      r: [0, -360]
    })]]),
    raspa: clip([[0, 's', T()], [.28, 'o', T({
      q: [26, 0, 0, 0, -.45, -.2],
      t: [10],
      c: [-24],
      m: [8],
      bE: [10],
      bD: [10],
      c1: [-22],
      pD: [-.05, .35, .5, 0]
    })], [.46, 's', T({
      q: [28, 0, 0, 0, -.5, -.1],
      t: [10],
      c: [-26],
      m: [4],
      c1: [-24],
      pD: [-.05, 0, -.95, 30]
    })], [.72, 'o', T({
      q: [30, 0, 0, 0, -.52, -.3],
      t: [10],
      c: [-24],
      m: [12],
      c1: [-24],
      pD: [-.05, .45, .5, 0]
    })], [.9, 's', T({
      q: [32, 0, 0, 0, -.62, -.35],
      t: [12],
      c: [-28],
      m: [8],
      c1: [-26],
      pD: [-.05, 0, -.95, 30]
    })], [1.1, 'l', T({
      q: [33, 0, 0, 0, -.68, -.45],
      t: [12],
      c: [-30],
      m: [30],
      c1: [-26],
      pD: [-.05, 0, -.95, 30]
    })]]),
    tonto: clip([[0, 'o', T({
      q: [-20, 0, 6, 0, -.3, -.5],
      t: [-22],
      p: [-16],
      c: [-26],
      m: [40],
      bE: [-60, 0, 40],
      bD: [-60, 0, -40],
      c1: [16]
    })], [.35, 's', T({
      q: [12, 0, -8, -.2, -.6, -.2],
      t: [14, 0, -6],
      p: [12],
      c: [18, 0, -14],
      m: [22],
      bE: [6],
      bD: [6]
    })], [.95, 's', T({
      q: [14, 0, 7, .2, -.66, -.1],
      t: [16, 0, 6],
      p: [14, 8],
      c: [20, 10, 14],
      m: [16],
      bE: [6],
      bD: [6]
    })], [1.55, 's', T({
      q: [14, 0, -7, -.2, -.66, -.1],
      t: [16, 0, -6],
      p: [14, -8],
      c: [20, -10, -14],
      m: [18],
      bE: [6],
      bD: [6]
    })], [2.15, 's', T({
      q: [14, 0, 5, .1, -.6, -.1],
      t: [14, 0, 4],
      p: [10, 6],
      c: [14, 6, 10],
      m: [12]
    })], [2.55, 's', T({
      c: [-6, -22],
      m: [8]
    })], [2.75, 's', T({
      c: [-6, 22],
      m: [8]
    })], [3., 's', T()]]),
    freia: clip([[0, 'o', T({
      q: [-14, 0, 0, 0, -.45, -.4],
      t: [-10],
      c: [6],
      m: [20],
      c1: [18],
      pE: [.1, 0, .9, -10],
      pD: [-.1, 0, .6, -10]
    })], [.7, 's', T({
      q: [-10, 0, 0, 0, -.4, -.3],
      t: [-6],
      c: [4],
      m: [14],
      c1: [12],
      pE: [.1, 0, .8, -6],
      pD: [-.1, 0, .5, -6]
    })], [1.15, 's', T()]]),
    morte: clip([[0, 'o', T({
      q: [-14, 0, 0, 0, -.1, -.4],
      t: [-18],
      p: [-14],
      c: [-22],
      m: [42],
      bE: [-70, 0, 30],
      bD: [-70, 0, -30]
    })], [.5, 's', T({
      r: [0, 0, 7],
      q: [4, 0, 6, .3, -.3, 0],
      t: [4],
      c: [10, 0, 10],
      m: [26],
      pD: [-.05, .5, .3]
    })], [1.05, 'i', T({
      r: [0, 0, 84, .2, .92, 0],
      q: [6, 0, 0, 0, -.1, 0],
      t: [6, 0, 6],
      p: [4, 0, 6],
      c: [4, 0, 4],
      m: [26],
      bE: [-30, 0, 40],
      bD: [-20],
      c1: [0, 0],
      pE: [0, .5, .6],
      pD: [.3, .6, .1]
    })], [1.2, 'o', T({
      r: [0, 0, 80, .2, 1.05, 0],
      q: [2],
      t: [2],
      c: [-6, 0, -8],
      m: [30],
      bE: [-46, 0, 50],
      bD: [-30],
      pE: [0, .9, .6],
      pD: [.3, .8, .1]
    })], [1.38, 'i', T({
      r: [0, 0, 86, .2, .92, 0],
      q: [4],
      t: [4],
      c: [4, 0, 6],
      m: [20],
      bE: [-24, 0, 30],
      bD: [-20],
      pE: [0, .4, .5],
      pD: [.3, .5, .1]
    })], [2.4, 's', T({
      r: [0, 0, 86, .2, .90, 0],
      q: [4],
      t: [5],
      c: [5, 0, 7],
      m: [12],
      bE: [-20, 0, 24],
      bD: [-16],
      pE: [0, .3, .5],
      pD: [.3, .45, .1]
    })]])
  },
  raptor: {
    grito: clip([[0, 's', P()], [.22, 's', P({
      q: [24, 0, 0, 0, -.6, 0],
      t: [16],
      c: [6],
      m: [2]
    })], [.42, 'o', P({
      q: [-6, 0, 0, 0, .0, -.1],
      t: [-14],
      p: [-12],
      c: [-28],
      m: [46],
      bE: [-70, 0, 40],
      bD: [-70, 0, -40],
      c1: [16],
      pE: [.1, 0, .3, 14],
      pD: [-.1, 0, 0, 14]
    })], [1.0, 'l', P({
      q: [-3, 0, 0, 0, -.1, 0],
      t: [-10],
      p: [-10],
      c: [-24],
      m: [42],
      bE: [-64, 0, 44],
      bD: [-64, 0, -44],
      c1: [12]
    })], [1.3, 's', P()]]),
    agacha: clip([[0, 's', P()], [.3, 'o', P({
      q: [34, 0, 0, 0, -.92, -.35],
      t: [8],
      p: [-6],
      c: [-34],
      m: [6],
      bE: [20, 0, 20],
      bD: [20, 0, -20],
      c1: [-22],
      c2: [-10],
      pE: [.15, 0, .55],
      pD: [-.15, 0, -.5, 30]
    })], [.40, 's', P({
      q: [36, 0, 7, .12, -.98, -.42],
      t: [8],
      p: [-6],
      c: [-36, 0, -5],
      m: [8],
      bE: [22, 0, 20],
      bD: [22, 0, -20],
      c1: [-24, 16],
      c2: [-10, 16],
      pE: [.15, 0, .55],
      pD: [-.15, 0, -.5, 30]
    })], [.50, 's', P({
      q: [36, 0, -7, -.12, -1.0, -.46],
      t: [8],
      p: [-6],
      c: [-36, 0, 5],
      m: [8],
      bE: [22, 0, 20],
      bD: [22, 0, -20],
      c1: [-24, -16],
      c2: [-10, -16],
      pE: [.15, 0, .55],
      pD: [-.15, 0, -.5, 30]
    })], [.62, 's', P({
      q: [38, 0, 0, 0, -1.05, -.5],
      t: [8],
      p: [-6],
      c: [-38],
      m: [16],
      bE: [26, 0, 20],
      bD: [26, 0, -20],
      c1: [-26],
      c2: [-10],
      pE: [.15, 0, .55],
      pD: [-.15, 0, -.5, 34]
    })]]),
    voa: clip([[0, 'o', P({
      q: [30, 0, 0, 0, .1, .2],
      t: [-4],
      c: [-24],
      m: [40],
      bE: [-70, 0, 26],
      bD: [-70, 0, -26],
      c1: [6],
      pE: [.1, .2, -.7, 60],
      pD: [-.1, .1, -1.0, 65]
    })], [.20, 's', P({
      q: [8, 0, 0, 0, .3, 0],
      t: [2],
      c: [-12],
      m: [52],
      bE: [-95, 0, 34],
      bD: [-95, 0, -34],
      c1: [-12],
      c2: [-10],
      pE: [.2, 1.1, 1.0, -30],
      pD: [-.2, .9, .9, -30]
    })], [.42, 's', P({
      q: [-6, 0, 0, 0, .1, -.1],
      t: [10],
      c: [4],
      m: [46],
      bE: [-90, 0, 30],
      bD: [-90, 0, -30],
      c1: [-20],
      pE: [.25, .5, 1.2, -25],
      pD: [-.25, .35, 1.1, -25]
    })]]),
    pousa: clip([[0, 'o', P({
      q: [26, 0, 0, 0, -.95, 0],
      t: [16],
      c: [-10],
      m: [2],
      bE: [10, 0, 26],
      bD: [10, 0, -26],
      c1: [18],
      pE: [.2, 0, .5],
      pD: [-.2, 0, .1]
    })], [.35, 's', P()]]),
    capota: clip([[0, 'o', P({
      r: [30, 0, 0, 0, .1, 0],
      q: [30, 0, 0, 0, -.5, 0],
      t: [10],
      c: [-30],
      m: [40],
      bE: [-120, 0, 40],
      bD: [-120, 0, -40],
      c1: [-20],
      pE: [.2, .5, -.8, 60],
      pD: [-.2, .3, -.9, 60]
    })], [.16, 'i', P({
      r: [84, 0, 0, 0, .95, -1.6],
      q: [4],
      t: [-6],
      p: [-10],
      c: [-24],
      m: [30],
      bE: [-150, 0, 40],
      bD: [-150, 0, -40],
      c1: [-34],
      c2: [-20],
      pE: [.3, .6, .1, 60],
      pD: [-.3, .3, .0, 60]
    })], [.62, 'o', P({
      r: [86, 0, 6, 0, .90, -1.6],
      q: [0],
      t: [-4],
      p: [-6],
      c: [-10, 0, 14],
      m: [22],
      bE: [-140, 0, 50],
      bD: [-130, 0, -40],
      c1: [-20, 10],
      c2: [-10, 10],
      pE: [.3, .3, .1, 60],
      pD: [-.3, .7, .0, 60]
    })], [1.15, 's', P({
      r: [84, 0, -5, 0, .90, -1.6],
      q: [2],
      t: [-6],
      p: [-10],
      c: [-16, 0, -12],
      m: [14],
      bE: [-110, 0, 40],
      bD: [-120, 0, -40],
      c1: [-24, -10],
      pE: [.3, .5, .1, 60],
      pD: [-.3, .3, .0, 60]
    })], [1.5, 's', P({
      r: [18, 0, 0, 0, 0, -.3],
      q: [26, 0, 0, 0, -.9, 0],
      t: [12],
      c: [-20],
      bE: [-40, 0, 20],
      bD: [-40, 0, -20],
      pE: [.2, 0, .4],
      pD: [-.2, 0, -.5, 30]
    })], [1.68, 's', P({
      q: [16, 0, 0, 0, -.4, 0],
      c: [-8, -30, 8]
    })], [1.82, 's', P({
      q: [16, 0, 0, 0, -.4, 0],
      c: [-8, 30, -8]
    })], [2.0, 's', P()]]),
    cabecada: clip([[0, 's', P()], [.26, 'o', P({
      q: [-8, 16, 0, 0, -.35, -.35],
      t: [-12, 22],
      p: [-10, 12],
      c: [-6, 14],
      m: [28],
      bE: [-30],
      bD: [-30],
      c1: [4, -14],
      pE: [.1, 0, .35],
      pD: [-.1, 0, -.4]
    })], [.36, 'l', P({
      q: [-10, 18, 0, 0, -.38, -.42],
      t: [-14, 25],
      p: [-12, 14],
      c: [-6, 14],
      m: [36],
      c1: [4, -16],
      pE: [.1, 0, .35],
      pD: [-.1, 0, -.4]
    })], [.46, 'i', P({
      q: [28, -14, 0, 0, -.6, .6],
      t: [16, -20],
      p: [10, -10],
      c: [-22, -6],
      m: [4],
      bE: [30],
      bD: [30],
      c1: [-16, 14],
      pE: [.1, 0, .9],
      pD: [-.1, 0, -.5, 35]
    })], [.78, 'o', P({
      q: [30, -16, 0, 0, -.66, .55],
      t: [16, -24],
      p: [10, -12],
      c: [-20, -10],
      m: [8],
      c1: [-16, 16],
      pE: [.1, 0, .9],
      pD: [-.1, 0, -.5, 30]
    })], [1.15, 's', P()]]),
    morte: clip([[0, 'o', P({
      q: [-20, 0, 0, 0, .2, -.3],
      t: [-20],
      c: [-30],
      m: [46],
      bE: [-120, 0, 40],
      bD: [-120, 0, -40],
      pE: [.2, .6, .8, -20],
      pD: [-.2, .4, .6, -20]
    })], [.38, 'i', P({
      r: [-84, 0, 0, 0, .85, 1.7],
      q: [-6],
      t: [-6],
      c: [-20],
      m: [40],
      bE: [-60, 0, 60],
      bD: [-60, 0, -60],
      c1: [-46],
      c2: [-20],
      pE: [.3, .5, .6, -10],
      pD: [-.3, .3, .4, -10]
    })], [.52, 'o', P({
      r: [-78, 0, 0, 0, 1.15, 1.7],
      q: [-2],
      t: [6],
      c: [8],
      m: [30],
      bE: [-90, 0, 60],
      bD: [-90, 0, -60],
      c1: [-40],
      c2: [-20],
      pE: [.3, 1.0, .6, -10],
      pD: [-.3, .8, .4, -10]
    })], [.66, 'i', P({
      r: [-86, 0, 0, 0, .82, 1.7],
      q: [-4],
      t: [-6],
      c: [-16],
      m: [24],
      bE: [-50, 0, 70],
      bD: [-50, 0, -70],
      c1: [-46],
      c2: [-22],
      pE: [.35, .4, .5, -10],
      pD: [-.35, .2, .3, -10]
    })], [1.4, 's', P({
      r: [-86, 0, 0, 0, .80, 1.7],
      q: [-4],
      t: [-6],
      c: [-14, 0, 14],
      m: [16],
      bE: [-40, 0, 74],
      bD: [-40, 0, -74],
      c1: [-46],
      c2: [-22],
      pE: [.4, .2, .4, -10],
      pD: [-.4, .1, .2, -10]
    })]])
  },
  saibaman: {
    surge: clip([[0, 's', Z({
      r: [0, 0, 0, 0, -6.6, 0],
      bE: [-170],
      bD: [-170],
      c: [10]
    })], [.22, 's', Z({
      r: [0, 0, 0, 0, -5.2, 0],
      q: [0],
      t: [0],
      c: [10],
      bE: [-172, 0, 10],
      bD: [-172, 0, -10]
    })], [.42, 'o', Z({
      r: [0, 0, 0, 0, 1.6, 0],
      q: [-8, 0, 0, 0, 0, 0],
      t: [-14],
      c: [-14],
      bE: [-160, 0, 40],
      bD: [-160, 0, -40],
      aE: [-10],
      aD: [-10],
      pE: [.2, .1, -.3, 50],
      pD: [-.2, .1, -.4, 50]
    })], [.62, 'i', Z({
      q: [30, 0, 0, 0, -1.0, 0],
      t: [30],
      c: [-30],
      bE: [-20, 0, 40],
      bD: [-20, 0, -40],
      pE: [.5, 0, .3, 0, 20],
      pD: [-.5, 0, .1, 0, -20]
    })], [1.0, 's', Z()]]),
    garras: clip([[0, 's', Z()], [.28, 'o', Z({
      q: [8, -24, 0, 0, -.5, -.3],
      t: [-4, -40],
      c: [-16, 50],
      bD: [-150, 0, -34],
      aD: [-40],
      bE: [-40, 0, 20],
      pE: [.3, 0, .6],
      pD: [-.3, 0, -.5, 20]
    })], [.38, 'l', Z({
      q: [6, -28, 0, 0, -.52, -.36],
      t: [-6, -45],
      c: [-16, 55],
      bD: [-160, 0, -38],
      aD: [-46],
      bE: [-40, 0, 20],
      pE: [.3, 0, .6],
      pD: [-.3, 0, -.5, 20]
    })], [.46, 'i', Z({
      q: [30, 24, 0, 0, -.7, .4],
      t: [24, 42],
      c: [-36, -50],
      bD: [-46, 0, 34],
      aD: [-6],
      bE: [10, 0, 34],
      pE: [.3, 0, .6],
      pD: [-.3, 0, -.3, 35]
    })], [.64, 's', Z({
      q: [14, 28, 0, 0, -.55, .2],
      t: [4, 44],
      c: [-26, -56],
      bE: [-150, 0, 40],
      aE: [-46],
      bD: [-20, 0, 30],
      pE: [.3, 0, .6],
      pD: [-.3, 0, 1.1]
    })], [.73, 'i', Z({
      q: [32, -24, 0, 0, -.72, .75],
      t: [24, -42],
      c: [-36, 50],
      bE: [-46, 0, -34],
      aE: [-6],
      bD: [10, 0, -34],
      pE: [.3, 0, .6, 30],
      pD: [-.3, 0, 1.3]
    })], [1.05, 'o', Z({
      q: [36, -26, 0, 0, -.8, .8],
      t: [30, -46],
      c: [-34, 40],
      bE: [-36, 0, -44],
      aE: [-6],
      bD: [14, 0, -30],
      pE: [.3, 0, .6, 30],
      pD: [-.3, 0, 1.3]
    })], [1.45, 's', Z({
      q: [30, 0, 0, 0, -.7, .5],
      t: [26],
      c: [-20],
      bE: [-20],
      bD: [-20]
    })], [1.75, 's', Z()]]),
    cuspe: clip([[0, 's', Z()], [.34, 'o', Z({
      q: [0, 0, 0, 0, -.35, -.35],
      t: [-20],
      c: [-34],
      bE: [20, 0, 40],
      bD: [20, 0, -40],
      aE: [-70],
      aD: [-70]
    })], [.52, 'l', Z({
      q: [-4, 0, 0, 0, -.4, -.42],
      t: [-26],
      c: [-40],
      bE: [26, 0, 46],
      bD: [26, 0, -46],
      aE: [-76],
      aD: [-76]
    })], [.60, 'i', Z({
      q: [30, 0, 0, 0, -.55, .3],
      t: [26],
      c: [14],
      bE: [40, 0, 20],
      bD: [40, 0, -20],
      aE: [-20],
      aD: [-20]
    })], [.9, 'o', Z({
      q: [32, 0, 0, 0, -.6, .3],
      t: [28],
      c: [6],
      bE: [36, 0, 20],
      bD: [36, 0, -20]
    })], [1.4, 's', Z()]]),
    pula: clip([[0, 'o', Z({
      q: [20, 0, 0, 0, .1, 0],
      t: [6],
      c: [-34],
      bE: [-120, 0, 40],
      bD: [-120, 0, -40],
      aE: [-20],
      aD: [-20],
      pE: [.3, .1, -.7, 55],
      pD: [-.3, .1, -.9, 55]
    })], [.35, 's', Z({
      q: [0, 0, 0, 0, .2, 0],
      t: [4],
      c: [-20],
      bE: [-100, 0, 50],
      bD: [-100, 0, -50],
      aE: [-10],
      aD: [-10],
      pE: [.7, .9, .8, -20],
      pD: [-.7, .9, .8, -20]
    })]]),
    gruda: clip([[0, 's', Z({
      q: [-6],
      t: [14],
      c: [-10],
      bE: [-82, 0, -26],
      bD: [-82, 0, 26],
      aE: [-40, 0, -40],
      aD: [-40, 0, 40],
      pE: [.5, .6, 1.1, 20],
      pD: [-.5, .6, 1.1, 20]
    })], [.12, 's', Z({
      q: [-2],
      t: [18],
      c: [-4, 8],
      bE: [-84, 0, -28],
      bD: [-84, 0, 28],
      aE: [-44, 0, -42],
      aD: [-44, 0, 42],
      pE: [.5, .6, 1.1, 20],
      pD: [-.5, .6, 1.1, 20]
    })], [.24, 's', Z({
      q: [-6],
      t: [14],
      c: [-10, -8],
      bE: [-82, 0, -26],
      bD: [-82, 0, 26],
      aE: [-40, 0, -40],
      aD: [-40, 0, 40],
      pE: [.5, .6, 1.1, 20],
      pD: [-.5, .6, 1.1, 20]
    })]]),
    ri: clip([[0, 's', Z()], [.2, 's', Z({
      q: [4, 0, 0, 0, -.2, 0],
      t: [-6],
      c: [-26, 0, 10],
      bE: [-70, 0, -10],
      bD: [-70, 0, 10],
      aE: [-80],
      aD: [-80]
    })], [.34, 's', Z({
      q: [8, 0, 0, 0, -.45, 0],
      t: [2],
      c: [-20, 0, 10],
      bE: [-64, 0, -10],
      bD: [-64, 0, 10],
      aE: [-80],
      aD: [-80]
    })], [.48, 's', Z({
      q: [4, 0, 0, 0, -.2, 0],
      t: [-6],
      c: [-26, 0, -10],
      bE: [-70, 0, -10],
      bD: [-70, 0, 10],
      aE: [-80],
      aD: [-80]
    })], [.62, 's', Z({
      q: [8, 0, 0, 0, -.45, 0],
      t: [2],
      c: [-20, 0, -10],
      bE: [-64, 0, -10],
      bD: [-64, 0, 10],
      aE: [-80],
      aD: [-80]
    })], [.76, 's', Z({
      q: [4, 0, 0, 0, -.2, 0],
      t: [-6],
      c: [-26, 0, 10],
      bE: [-70, 0, -10],
      bD: [-70, 0, 10],
      aE: [-80],
      aD: [-80]
    })], [1.05, 's', Z()]]),
    morte: clip([[0, 'o', Z({
      q: [-24, 0, 0, 0, .2, 0],
      t: [-24],
      c: [-10],
      bE: [-60, 0, 80],
      bD: [-60, 0, -80],
      aE: [-10],
      aD: [-10],
      pE: [.3, .5, .8, -20],
      pD: [-.3, .3, .6, -20]
    })], [.36, 'i', Z({
      r: [-86, 0, 0, 0, .55, 1.6],
      q: [0],
      t: [-6],
      c: [-8],
      bE: [-10, 0, 90],
      bD: [-10, 0, -90],
      aE: [-20],
      aD: [-20],
      pE: [.5, .4, .5, -10],
      pD: [-.4, .2, .3, -10]
    })], [.48, 'o', Z({
      r: [-80, 0, 0, 0, .85, 1.6],
      q: [0],
      t: [8],
      c: [16],
      bE: [-40, 0, 80],
      bD: [-40, 0, -80],
      pE: [.5, .9, .5, -10],
      pD: [-.4, .7, .3, -10]
    })], [.60, 'i', Z({
      r: [-87, 0, 0, 0, .52, 1.6],
      q: [0],
      t: [-4],
      c: [-6, 0, 12],
      bE: [0, 0, 96],
      bD: [0, 0, -96],
      aE: [-10],
      aD: [-10],
      pE: [.5, .2, .4, -10],
      pD: [-.4, .1, .2, -10]
    })], [1.2, 's', Z({
      r: [-87, 0, 0, 0, .50, 1.6],
      q: [0],
      t: [-4],
      c: [-6, 0, 16],
      bE: [4, 0, 98],
      bD: [4, 0, -98],
      pE: [.5, .1, .4, -10],
      pD: [-.4, 0, .2, -10]
    })]])
  },
  soldado: {
    mira: clip([[0, 's', D()], [.3, 's', D(jt(KN, {
      t: [4, -10],
      c: [3, 9, -9],
      g: MIRA
    }))], [.8, 'l', D(jt(KN, {
      t: [5, -10],
      c: [4, 9, -10],
      g: MIRA
    }))]]),
    atira: clip([[0, 'l', D(jt(KN, {
      t: [5, -10],
      c: [4, 9, -10],
      g: MIRA
    }))], [.6, 'l', D(jt(KN, {
      t: [3, -10],
      c: [4, 9, -10],
      g: MIRA
    }))]]),
    recarrega: clip([[0, 's', D(jt(KN, {
      t: [5, -10],
      c: [4, 9, -10],
      g: MIRA
    }))], [.3, 's', D(jt(KN, {
      t: [14, 4],
      c: [22, 6],
      g: [.22, .30, .10, -28, 26, 30],
      h: [.20, .92, .20, 1]
    }))], [.62, 's', D(jt(KN, {
      t: [16, 4],
      c: [24, 6],
      g: [.22, .30, .10, -26, 26, 32],
      h: [.22, .90, .16, 1]
    }))], [.88, 's', D(jt(KN, {
      t: [14, 4],
      c: [22, 0],
      g: [.22, .32, .12, -30, 26, 26],
      h: [-.10, .98, .30, 1]
    }))], [.97, 'i', D(jt(KN, {
      t: [12, 4],
      c: [20, 0],
      g: [.22, .35, .12, -34, 26, 24],
      h: [-.12, 1.04, .30, 1]
    }))], [1.2, 's', D(jt(KN, {
      t: [8],
      c: [6],
      g: PRONTO
    }))], [1.5, 's', D()]]),
    coronhada: clip([[0, 's', D()], [.3, 'o', D({
      q: [-2, -26, 0, 0, -.25, -.2],
      t: [-4, -40],
      c: [2, 56],
      g: [.02, .46, .02, -14, -52, 0],
      pE: [.05, 0, .5],
      pD: [-.08, 0, -.45, 0, -22]
    })], [.42, 'l', D({
      q: [-3, -30, 0, 0, -.28, -.26],
      t: [-5, -45],
      c: [2, 62],
      g: [.0, .50, .0, -16, -58, 0],
      pE: [.05, 0, .5],
      pD: [-.08, 0, -.45, 0, -22]
    })], [.52, 'i', D({
      q: [14, 22, 0, 0, -.45, .5],
      t: [12, 38],
      c: [-8, -48],
      g: [.30, .50, .30, -4, 78, 0],
      pE: [.05, 0, 1.0],
      pD: [-.08, 0, -.45, 40]
    })], [.85, 'o', D({
      q: [16, 26, 0, 0, -.5, .5],
      t: [14, 44],
      c: [-8, -52],
      g: [.34, .44, .26, 4, 92, 0],
      pE: [.05, 0, 1.0],
      pD: [-.08, 0, -.45, 35]
    })], [1.3, 's', D()]]),
    granada: clip([[0, 's', D()], [.28, 's', D({
      t: [6, -10],
      c: [16],
      g: [.18, .20, .10, 40, 20, 0],
      h: [.02, 1.16, .26, 1]
    })], [.62, 'o', D({
      q: [-6, 26, 0, 0, -.25, -.35],
      t: [-12, 40],
      c: [0, -56],
      g: [.10, .26, .16, 30, 10, 0],
      h: [.50, 1.62, -.24, 1],
      pE: [.05, 0, -.4, 0, 20],
      pD: [-.08, 0, .55]
    })], [.74, 'l', D({
      q: [-8, 28, 0, 0, -.28, -.42],
      t: [-14, 44],
      c: [0, -60],
      g: [.10, .26, .16, 30, 10, 0],
      h: [.52, 1.60, -.30, 1],
      pE: [.05, 0, -.4, 0, 20],
      pD: [-.08, 0, .55]
    })], [.86, 'i', D({
      q: [16, -20, 0, 0, -.4, .35],
      t: [16, -34],
      c: [-10, 44],
      g: [.12, .22, .02, 30, 10, 0],
      h: [.12, 1.45, .55, 1],
      pE: [.05, .0, -.4, 40],
      pD: [-.08, 0, .8]
    })], [1.1, 'o', D({
      q: [20, -24, 0, 0, -.45, .35],
      t: [22, -40],
      c: [-12, 48],
      g: [.12, .20, .0, 30, 10, 0],
      h: [-.10, 1.02, .42, 1],
      pE: [.05, 0, -.4, 40],
      pD: [-.08, 0, .8]
    })], [1.6, 's', D()]]),
    ordem: clip([[0, 's', D()], [.25, 'o', D({
      q: [0, 10, 0, 0, -.1, 0],
      t: [-6, 14],
      c: [-8, -20],
      g: [.12, .20, .10, 40, 10, 0],
      h: [.30, 1.78, .10, 1]
    })], [.42, 'i', D({
      q: [6, -4, 0, 0, -.2, .1],
      t: [8, -10],
      c: [-6, 10],
      g: [.12, .20, .10, 40, 10, 0],
      h: [.22, 1.36, .58, 1]
    })], [.95, 'l', D({
      q: [6, -4, 0, 0, -.2, .1],
      t: [8, -10],
      c: [-6, 10],
      g: [.12, .20, .10, 40, 10, 0],
      h: [.22, 1.38, .56, 1]
    })], [1.25, 's', D()]]),
    susto: clip([[0, 's', D()], [.16, 'o', D({
      q: [-12, 0, 0, 0, .05, -.2],
      t: [-12],
      c: [-10],
      g: [.10, .30, .24, -30, 20, 20],
      h: [.42, 1.72, .12, 1],
      pE: [.1, 0, -.2, 20],
      pD: [-.1, 0, -.4, 20]
    })], [.6, 's', D({
      q: [-8, 0, 0, 0, -.2, -.2],
      t: [-10],
      c: [-8],
      g: [.10, .30, .24, -30, 20, 20],
      h: [.42, 1.70, .12, 1]
    })]]),
    morte: clip([[0, 'o', D({
      q: [-20, 0, 0, 0, .1, -.1],
      t: [-22],
      c: [-20],
      g: [.10, .50, .20, -50, 20, 20],
      h: [.60, 1.60, .10, 1],
      pE: [.1, .5, .8, -20],
      pD: [-.1, .2, .5, -20]
    })], [.40, 'i', D({
      r: [-86, 0, 0, 0, .42, 2.0],
      q: [0],
      t: [-6],
      c: [-12],
      g: [.02, .40, .16, -40, 40, 40],
      h: [.74, 1.34, -.05, 1],
      pE: [.3, .4, .5, -10],
      pD: [-.3, .2, .3, -10]
    })], [.52, 'o', D({
      r: [-80, 0, 0, 0, .72, 2.0],
      q: [0],
      t: [8],
      c: [14],
      g: [.02, .46, .26, -40, 40, 40],
      h: [.70, 1.40, .15, 1],
      pE: [.3, .9, .5, -10],
      pD: [-.3, .6, .3, -10]
    })], [.66, 'i', D({
      r: [-88, 0, 0, 0, .40, 2.0],
      q: [0],
      t: [-4],
      c: [-8, 0, 12],
      g: [.06, .34, .16, 40, 30, 60],
      h: [.76, 1.30, -.08, 1],
      pE: [.35, .1, .3, -10],
      pD: [-.3, .1, .1, -10]
    })], [1.3, 's', D({
      r: [-88, 0, 0, 0, .39, 2.0],
      q: [0],
      t: [-4],
      c: [-8, 0, 18],
      g: [.08, .32, .14, 72, 20, 80],
      h: [.76, 1.28, -.09, 1],
      pE: [.35, 0, .3, -10],
      pD: [-.3, 0, .1, -10]
    })]])
  },
  bandido: {
    uiva: clip([[0, 's', W_()], [.25, 's', W_({
      q: [20, -10, 0, 0, -.5, 0],
      t: [20],
      c: [4, 8],
      bE: [-10, 0, 14],
      bD: [-10, 0, -14],
      aE: [-30],
      aD: [-30]
    })], [.5, 'o', W_({
      q: [-10, 0, 0, 0, -.1, .1],
      t: [-18],
      c: [-46],
      bE: [14, 0, 44],
      bD: [14, 0, -44],
      aE: [-40],
      aD: [-40]
    })], [1.1, 'l', W_({
      q: [-8, 0, 0, 0, -.14, .1],
      t: [-16],
      c: [-42, 6],
      bE: [10, 0, 48],
      bD: [10, 0, -48],
      aE: [-44],
      aD: [-44]
    })], [1.4, 's', W_()]]),
    chama: clip([[0, 's', W_()], [.2, 's', W_({
      bE: [-88, 0, 4],
      aE: [-10],
      c: [-10, 26, 8],
      q: [6, -26, 0, 0, -.2, 0]
    })], [.36, 's', W_({
      bE: [-84, 0, 4],
      aE: [-74],
      c: [-16, 26, 8],
      q: [6, -26, 0, 0, -.2, 0]
    })], [.52, 's', W_({
      bE: [-88, 0, 4],
      aE: [-10],
      c: [-10, 26, 8],
      q: [6, -26, 0, 0, -.2, 0]
    })], [.68, 's', W_({
      bE: [-84, 0, 4],
      aE: [-74],
      c: [-16, 26, 8],
      q: [6, -26, 0, 0, -.2, 0]
    })], [1., 's', W_()]]),
    areia: clip([[0, 's', W_()], [.36, 'o', W_({
      q: [18, -34, 0, 0, -.4, .1],
      t: [10, -16],
      c: [-20, 44],
      bE: [-50, 0, 40],
      aE: [-20],
      bD: [20, 0, -40],
      aD: [-20],
      pE: [.1, 0, .3, 0, 10],
      pD: [-.2, .2, -1.2, 50]
    })], [.5, 'l', W_({
      q: [21, -38, 0, 0, -.46, .06],
      t: [11, -18],
      c: [-22, 48],
      bE: [-54, 0, 44],
      aE: [-20],
      bD: [26, 0, -44],
      aD: [-20],
      pE: [.1, 0, .3, 0, 10],
      pD: [-.2, .1, -1.3, 55]
    })], [.62, 'i', W_({
      q: [-16, 24, 0, 0, -.2, 0],
      t: [-8, 18],
      c: [6, -34],
      bE: [20, 0, 50],
      aE: [-20],
      bD: [-50, 0, -50],
      aD: [-20],
      pE: [.1, 0, .3, 0, 20],
      pD: [.1, .8, 1.6, -34]
    })], [.84, 'o', W_({
      q: [-14, 26, 0, 0, -.24, 0],
      t: [-6, 20],
      c: [4, -36],
      bE: [16, 0, 54],
      aE: [-20],
      bD: [-44, 0, -54],
      aD: [-20],
      pE: [.1, 0, .3, 0, 20],
      pD: [.1, .7, 1.5, -26]
    })], [1.25, 's', W_({
      q: [8, 0, 0, 0, -.3, .2],
      c: [-14, 0],
      pD: [-.1, 0, .7],
      pE: [.1, 0, .2]
    })], [1.6, 's', W_()]]),
    espreita: clip([[0, 's', W_()], [.34, 'o', W_(ESP)], [.72, 'l', W_(_extends({}, ESP, {
      q: [28, -28, 0, 0, -1.0, -.34],
      c: [-40, 34]
    }))]]),
    lobo: clip([[0, 'l', W_(ESP)], [.11, 'i', W_(RD)], [.25, 'i', W_(RE)], [.39, 'i', W_(_extends({}, RD, {
      q: [20, 26, 0, 0, -.5, .7],
      pD: [-.1, 0, 1.2],
      pE: [.12, 0, 0, 34]
    }))], [.60, 'o', W_({
      q: [4, -8, 0, 0, -.62, -.35],
      t: [-6, -10],
      c: [-6, 16],
      bE: [-24, 0, 20],
      aE: [-124],
      bD: [-24, 0, -20],
      aD: [-124],
      pE: [.14, 0, .6],
      pD: [-.14, 0, -.6, 20]
    })], [.74, 'l', W_({
      q: [2, -10, 0, 0, -.7, -.45],
      t: [-9, -12],
      c: [-4, 20],
      bE: [-18, 0, 24],
      aE: [-130],
      bD: [-18, 0, -24],
      aD: [-130],
      pE: [.14, 0, .6],
      pD: [-.14, 0, -.6, 24]
    })], [.84, 'i', W_({
      q: [34, 0, 0, 0, -.4, .9],
      t: [14],
      c: [-36],
      bE: [-136, 0, -4],
      aE: [-4],
      bD: [-136, 0, 4],
      aD: [-4],
      pE: [.12, 0, 1.4],
      pD: [-.12, .1, -1.0, 60]
    })], [1.02, 'o', W_({
      q: [40, 0, 0, 0, -.5, .95],
      t: [16],
      c: [-40],
      bE: [-140, 0, -4],
      aE: [-4],
      bD: [-140, 0, 4],
      aD: [-4],
      pE: [.12, 0, 1.4],
      pD: [-.12, .1, -1.0, 60]
    })]]),
    volta: clip([[0, 's', W_({
      q: [24, 0, 0, 0, -.5, .5],
      t: [10],
      c: [-26],
      bE: [-80, 0, 10],
      bD: [-80, 0, -10],
      aE: [-40],
      aD: [-40],
      pE: [.12, 0, .8],
      pD: [-.12, 0, -.6, 30]
    })], [.4, 's', W_()]]),
    capota: clip([[0, 'o', W_({
      r: [30, 0, 0, 0, .1, 0],
      q: [30, 0, 0, 0, -.4, 0],
      t: [10],
      c: [-30],
      bE: [-150, 0, 20],
      bD: [-150, 0, -20],
      aE: [0],
      aD: [0],
      pE: [.1, .5, -.6, 60],
      pD: [-.1, .3, -.7, 60]
    })], [.17, 'i', W_({
      r: [87, 0, 0, 0, .52, -1.7],
      q: [0],
      t: [-6],
      c: [-14],
      bE: [-166, 0, 26],
      bD: [-166, 0, -26],
      aE: [-10],
      aD: [-10],
      pE: [.2, .3, -.9, 60],
      pD: [-.2, .1, -.5, 60]
    })], [.32, 'o', W_({
      r: [87, 0, 0, 0, .50, -1.5],
      q: [0],
      t: [-2],
      c: [8],
      bE: [-160, 0, 40],
      bD: [-160, 0, -40],
      aE: [-30],
      aD: [-30],
      pE: [.3, .1, -.2, 60],
      pD: [-.3, .1, -.1, 60]
    })], [.9, 's', W_({
      r: [87, 0, 0, 0, .50, -1.5],
      q: [0],
      t: [-8],
      c: [-8, 0, 14],
      bE: [-120, 0, 50],
      bD: [-120, 0, -50],
      aE: [-70],
      aD: [-70],
      pE: [.3, .1, -.1, 60],
      pD: [-.3, .3, -.5, 60]
    })], [1.25, 's', W_({
      r: [30, 0, 0, 0, .1, -.6],
      q: [26, 0, 0, 0, -.9, 0],
      t: [16],
      c: [-10],
      bE: [-60, 0, 20],
      bD: [-60, 0, -20],
      aE: [-20],
      aD: [-20],
      pE: [.1, 0, .5],
      pD: [-.1, 0, -.5, 40]
    })], [1.42, 's', W_({
      c: [10, 0, 22],
      q: [16, 0, 0, 0, -.4, 0]
    })], [1.55, 's', W_({
      c: [10, 40, -22],
      q: [16, 0, 0, 0, -.4, 0]
    })], [1.75, 's', W_()]]),
    cego: clip([[0, 'o', W_({
      q: [-10, 0, 0, 0, -.1, -.2],
      t: [-10],
      c: [-10],
      bE: [-122, 0, -30],
      aE: [-74],
      bD: [-122, 0, 30],
      aD: [-74],
      pE: [.2, 0, .1],
      pD: [-.2, 0, -.5]
    })], [.4, 's', W_({
      q: [22, 14, 0, 0, -.4, 0],
      t: [20, 10],
      c: [22, 0, 12],
      bE: [-112, 0, -30],
      aE: [-80],
      bD: [-112, 0, 30],
      aD: [-80],
      pE: [.2, 0, .3],
      pD: [-.2, 0, -.2]
    })], [.8, 's', W_({
      q: [20, -14, 0, 0, -.36, 0],
      t: [16, -10],
      c: [20, 0, -12],
      bE: [-116, 0, -30],
      aE: [-74],
      bD: [-116, 0, 30],
      aD: [-74],
      pE: [.2, 0, -.1],
      pD: [-.2, 0, .3]
    })], [1.2, 's', W_({
      q: [22, 10, 0, 0, -.4, 0],
      t: [18, 8],
      c: [22, 0, 10],
      bE: [-112, 0, -30],
      aE: [-80],
      bD: [-112, 0, 30],
      aD: [-80],
      pE: [.2, 0, .3],
      pD: [-.2, 0, -.2]
    })], [1.6, 's', W_()]]),
    susto: clip([[0, 's', W_()], [.16, 'o', W_({
      q: [-12, 0, 0, 0, .05, -.2],
      t: [-12],
      c: [-10],
      bE: [-140, 0, 40],
      aE: [-20],
      bD: [-140, 0, -40],
      aD: [-20],
      pE: [.1, 0, -.2, 20],
      pD: [-.1, 0, -.4, 20]
    })], [.5, 's', W_({
      q: [-8, 0, 0, 0, -.2, -.2],
      t: [-10],
      c: [-8],
      bE: [-136, 0, 44],
      aE: [-20],
      bD: [-136, 0, -44],
      aD: [-20]
    })]]),
    morte: clip([[0, 'o', W_({
      q: [-20, 0, 0, 0, .1, -.1],
      t: [-22],
      c: [-20],
      bE: [-60, 0, 70],
      aE: [-20],
      bD: [-60, 0, -70],
      aD: [-20],
      pE: [.1, .5, .8, -20],
      pD: [-.1, .2, .5, -20]
    })], [.40, 'i', W_({
      r: [-86, 0, 0, 0, .46, 1.9],
      q: [0],
      t: [-4],
      c: [-6],
      bE: [-20, 0, 80],
      aE: [-20],
      bD: [-20, 0, -80],
      aD: [-20],
      pE: [.3, .4, .5, -10],
      pD: [-.3, .2, .3, -10]
    })], [.52, 'o', W_({
      r: [-80, 0, 0, 0, .76, 1.9],
      q: [0],
      t: [8],
      c: [14],
      bE: [-50, 0, 70],
      aE: [-20],
      bD: [-50, 0, -70],
      aD: [-20],
      pE: [.3, .9, .5, -10],
      pD: [-.3, .6, .3, -10]
    })], [.66, 'i', W_({
      r: [-88, 0, 0, 0, .46, 1.9],
      q: [0],
      t: [-2],
      c: [-4, 0, 14],
      bE: [0, 0, 90],
      aE: [-8],
      bD: [0, 0, -84],
      aD: [-8],
      pE: [.35, .1, .3, -10],
      pD: [-.3, .1, .1, -10]
    })], [1.3, 's', W_({
      r: [-88, 0, 0, 0, .45, 1.9],
      q: [0],
      t: [-2],
      c: [-4, 0, 20],
      bE: [2, 0, 94],
      aE: [-6],
      bD: [2, 0, -88],
      aD: [-6],
      pE: [.35, 0, .3, -10],
      pD: [-.3, 0, .1, -10]
    })]])
  },
  chifrudo: {
    pasta: clip([[0, 's', C_()], [.6, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [26],
      c: [8],
      m: [10]
    })], [.9, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [27, 4],
      c: [9, 4],
      m: [0]
    })], [1.2, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [25, 6],
      c: [6, 8],
      m: [12]
    })], [1.5, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [21, 6],
      c: [4, 8],
      m: [0]
    })], [1.75, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [21, 0],
      c: [4, 0],
      m: [10]
    })], [2.0, 's', C_({
      q: [5, 0, 0, 0, -.12, 0],
      t: [6],
      p: [26, -5],
      c: [8, -5],
      m: [0]
    })], [2.6, 's', C_()]]),
    empina: clip([[0, 's', C_()], [.3, 'o', C_({
      q: [7, 0, 0, 0, -.35, -.1],
      t: [4],
      p: [10],
      c: [18]
    })], [.66, 'o', C_({
      q: [-34, 0, 0, 0, .05, -.5],
      t: [-8],
      p: [-8],
      c: [-6],
      m: [30],
      c1: [-14],
      fE: [.1, 1.7, .5, 30],
      fD: [-.1, 1.3, .9, 20],
      pE: [.1, 0, .35],
      pD: [-.1, 0, .1]
    })], [.92, 'l', C_({
      q: [-37, 0, 0, 0, .05, -.5],
      t: [-9],
      p: [-6],
      c: [-10],
      m: [34],
      c1: [-18],
      fE: [.1, 1.4, .9, 20],
      fD: [-.1, 1.8, .5, 30],
      pE: [.1, 0, .35],
      pD: [-.1, 0, .1]
    })], [1.08, 'i', C_({
      q: [8, 0, 0, 0, -.35, .1],
      t: [6],
      p: [14],
      c: [20],
      m: [6],
      c1: [14]
    })], [1.5, 's', C_()]]),
    cisca: clip([[0, 's', C_()], [.28, 'o', C_({
      q: [4, 0, 0, 0, -.14, -.2],
      t: [4, 0, 2],
      p: [10],
      c: [11],
      c1: [16],
      fD: [-.05, .55, .6, -10]
    })], [.46, 's', C_({
      q: [6, 0, 0, 0, -.2, -.1],
      t: [5, 0, 2],
      p: [11],
      c: [13],
      c1: [18],
      fD: [-.05, 0, -.8, 25]
    })], [.70, 'o', C_({
      q: [5, 0, 0, 0, -.18, -.3],
      t: [4, 0, 2],
      p: [10],
      c: [12],
      c1: [18],
      fD: [-.05, .6, .6, -10]
    })], [.88, 's', C_({
      q: [7, 0, 0, 0, -.24, -.25],
      t: [6, 0, 2],
      p: [11],
      c: [13],
      c1: [20],
      fD: [-.05, 0, -.8, 25]
    })], [1.15, 'l', C_({
      q: [8, 0, 0, 0, -.32, -.5],
      t: [6],
      p: [11],
      c: [13],
      m: [14],
      c1: [22],
      fD: [-.05, 0, -.6, 20]
    })]]),
    arremessa: clip([[0, 'l', C_({
      q: [6, 0, 0, 0, -.2, .2],
      t: [5],
      p: [12],
      c: [15]
    })], [.12, 'i', C_({
      q: [-10, 0, 0, 0, -.05, .3],
      t: [-8],
      p: [-22],
      c: [-30],
      m: [22],
      fE: [.05, .4, .5, -10]
    })], [.4, 'o', C_({
      q: [-11, 0, 0, 0, -.05, .2],
      t: [-8],
      p: [-24],
      c: [-32],
      m: [26],
      fE: [.05, .3, .5, -10]
    })], [.8, 's', C_()]]),
    gancho: clip([[0, 's', C_()], [.38, 'o', C_({
      q: [4, 6, 0, 0, -.2, -.45],
      t: [4, 10],
      p: [16, 14],
      c: [22, 16, 14],
      pE: [.05, 0, .3]
    })], [.48, 'l', C_({
      q: [5, 7, 0, 0, -.24, -.55],
      t: [4, 12],
      p: [18, 16],
      c: [24, 18, 16],
      pE: [.05, 0, .3]
    })], [.58, 'i', C_({
      q: [-6, -6, 0, 0, -.1, .55],
      t: [-6, -10],
      p: [-18, -14],
      c: [-26, -18, -16],
      m: [20],
      fE: [.05, .1, .8],
      fD: [-.05, 0, .5]
    })], [.82, 'o', C_({
      q: [-6, -7, 0, 0, -.12, .5],
      t: [-6, -12],
      p: [-18, -16],
      c: [-28, -20, -18],
      m: [22],
      fE: [.05, 0, .8],
      fD: [-.05, 0, .5]
    })], [1.25, 's', C_()]]),
    clava: clip([[0, 's', C_()], [.40, 'o', C_({
      q: [3, 12, 0, 0, -.24, 0],
      t: [2, 10],
      p: [0, -24],
      c: [4, -30],
      c1: [14, 30],
      c2: [4, 26],
      c3: [2, 22],
      c4: [0, 14]
    })], [.54, 'l', C_({
      q: [3, 14, 0, 0, -.28, 0],
      t: [2, 12],
      p: [0, -26],
      c: [4, -34],
      c1: [16, 34],
      c2: [4, 30],
      c3: [2, 24],
      c4: [0, 16]
    })], [.76, 'i', C_({
      r: [0, -44],
      q: [4, -14, 0, 0, -.2, 0],
      t: [2, -8],
      p: [0, 14],
      c: [6, 20],
      c1: [-6, -38],
      c2: [-6, -30],
      c3: [-4, -26],
      c4: [0, -16],
      pE: [.1, .25, .3]
    })], [.96, 'o', C_({
      r: [0, -54],
      q: [4, -14, 0, 0, -.2, 0],
      t: [2, -8],
      p: [0, 16],
      c: [6, 22],
      c1: [-4, -42],
      c2: [-6, -34],
      c3: [-4, -28],
      c4: [0, -18]
    })], [1.45, 's', C_({
      r: [0, -54]
    })]]),
    freia: clip([[0, 'o', C_({
      q: [-8, 0, 0, 0, -.3, -.4],
      t: [-5],
      p: [-4],
      c: [-4],
      m: [18],
      c1: [18],
      fE: [.1, 0, .6, -8],
      fD: [-.1, 0, .45, -8],
      pE: [.1, 0, .7, -6],
      pD: [-.1, 0, .5, -6]
    })], [.75, 's', C_({
      q: [-6, 0, 0, 0, -.24, -.3],
      t: [-4],
      p: [-2],
      c: [0],
      m: [14],
      c1: [12],
      fE: [.1, 0, .5, -4],
      fD: [-.1, 0, .4, -4],
      pE: [.1, 0, .5],
      pD: [-.1, 0, .4]
    })], [1.2, 's', C_()]]),
    tomba: clip([[0, 'o', C_({
      r: [0, 0, 16, .2, .1, 0],
      q: [-6],
      t: [-4],
      p: [-10],
      c: [-20],
      m: [34],
      fE: [.1, .5, .4],
      pE: [.1, .5, .2]
    })], [.30, 'i', C_(_extends({
      r: LADO
    }, CH_, chuta(.6), {
      m: [30]
    }))], [.42, 'o', C_(_extends({
      r: [0, 0, 78, 1.6, 1.34, 0]
    }, CH_, chuta(1), {
      m: [34]
    }))], [.54, 'i', C_(_extends({
      r: LADO
    }, CH_, chuta(.2), {
      m: [20]
    }))], [.8, 's', C_(_extends({
      r: LADO
    }, CH_, chuta(-1), {
      m: [14],
      c1: [0, 14]
    }))], [1.05, 's', C_(_extends({
      r: LADO
    }, CH_, chuta(1), {
      c: [4, 12, -40],
      m: [20],
      c1: [0, -14]
    }))], [1.3, 's', C_(_extends({
      r: LADO
    }, CH_, chuta(-1), {
      c: [4, -12, -40],
      m: [12],
      c1: [0, 14]
    }))], [1.55, 's', C_(_extends({
      r: LADO
    }, CH_, chuta(1), {
      c: [4, 12, -40],
      m: [18],
      c1: [0, -14]
    }))], [1.8, 's', C_(_extends({
      r: LADO
    }, CH_, chuta(-.6), {
      m: [10]
    }))], [2.1, 's', C_(_extends({
      r: [0, 0, 96, 1.8, 1.2, 0]
    }, CH_, chuta(-.2)))], [2.5, 'o', C_({
      r: [0, 0, 18, .3, .1, 0],
      q: [4, 0, 0, 0, -.5, 0],
      p: [10],
      c: [14]
    })], [2.65, 's', C_({
      c: [10, -26, 10]
    })], [2.8, 's', C_({
      c: [10, 26, -10]
    })], [3., 's', C_()]]),
    morte: clip([[0, 'o', C_({
      q: [-10, 0, 0, 0, -.05, -.2],
      t: [-8],
      p: [-18],
      c: [-28],
      m: [36]
    })], [.45, 's', C_({
      r: [0, 0, 6],
      q: [12, 0, 4, 0, -.8, .1],
      t: [6],
      p: [14],
      c: [20],
      m: [16],
      fE: [.1, 0, -.5, 30],
      fD: [-.1, 0, -.3, 30]
    })], [.9, 'i', C_(_extends({
      r: LADO
    }, CH_, {
      c: [10, 0, -34]
    }, chuta(.3), {
      m: [16]
    }))], [1.02, 'o', C_(_extends({
      r: [0, 0, 80, 1.6, 1.28, 0]
    }, CH_, {
      c: [6, 0, -34]
    }, chuta(.5), {
      m: [20]
    }))], [1.16, 'i', C_(_extends({
      r: LADO
    }, CH_, {
      c: [12, 0, -32]
    }, chuta(.1), {
      m: [14]
    }))], [1.9, 's', C_(_extends({
      r: LADO,
      p: [2, 0, -34],
      c: [16, 0, -28]
    }, chuta(0), {
      m: [10]
    }))]])
  }
};
var PASSO = {
  tiranossauro: {
    L: 3.4,
    La: 5.2,
    alt: .55,
    rol: 5,
    lean: 14,
    bob: .10
  },
  raptor: {
    L: 3.0,
    La: 6.2,
    alt: .75,
    rol: 4,
    lean: 16,
    bob: .16
  },
  saibaman: {
    L: 3.0,
    La: 6.0,
    alt: .7,
    rol: 6,
    lean: 16,
    bob: .16
  },
  soldado: {
    L: 2.6,
    La: 5.4,
    alt: .7,
    rol: 3,
    lean: 10,
    bob: .10
  },
  bandido: {
    L: 2.8,
    La: 6.2,
    alt: .75,
    rol: 4,
    lean: 16,
    bob: .14
  },
  chifrudo: {
    L: 2.6,
    La: 7.4,
    alt: .55,
    rol: 3,
    lean: 2,
    bob: .07
  }
};
var POSTURA = {
  ninja: BASE.bandido,
  espada: {
    q: [8, 18, 0, 0, -.26, 0],
    t: [6, 10],
    c: [-12, -26],
    bD: [-38, 0, -16],
    aD: [-34],
    mD: [16],
    bE: [-20, 0, 18],
    aE: [-46],
    pE: [.1, 0, .45, 0, 8],
    pD: [-.16, 0, -.45, 0, -34]
  },
  bruto: {
    q: [10, 0, 0, 0, -.26, 0],
    t: [14],
    c: [-22],
    bE: [-14, 0, 22],
    bD: [-14, 0, -22],
    aE: [-34],
    aD: [-34],
    pE: [.28, 0, .2, 0, 16],
    pD: [-.28, 0, -.15, 0, -16]
  },
  reto: {
    q: [1, 8, 0, 0, -.05, 0],
    t: [1],
    c: [0, -8],
    bE: [-2, 0, 7],
    bD: [-2, 0, -7],
    aE: [-12],
    aD: [-12],
    pE: [.06, 0, .12, 0, 8],
    pD: [-.06, 0, -.12, 0, -14]
  },
  curvo: {
    q: [20, 6, 4, 0, -.36, 0],
    t: [22, 0, 5],
    c: [-34, 0, -12],
    bE: [-34, 0, 10],
    bD: [-16, 0, -14],
    aE: [-20],
    aD: [-44],
    pE: [.14, 0, .2, 0, 12],
    pD: [-.14, 0, -.25, 0, -20]
  },
  luta: {
    q: [7, -18, 0, 0, -.22, 0],
    t: [6, -8],
    c: [-10, 24],
    bE: [-52, 0, 4],
    aE: [-78],
    bD: [-30, 0, -14],
    aD: [-100],
    pE: [.1, 0, .42, 0, 6],
    pD: [-.16, 0, -.42, 0, -36]
  }
};
var fHUM = function fHUM(b) {
  var k = function k(o) {
      if (o === void 0) {
        o = {};
      }
      return jt(b, o);
    },
    fr = {
      pE: [.1, 0, .75],
      pD: [-.14, 0, -.55, 24]
    },
    c = function c() {
      for (var _len4 = arguments.length, K = new Array(_len4), _key4 = 0; _key4 < _len4; _key4++) {
        K[_key4] = arguments[_key4];
      }
      return clip(K.map(function (_ref2) {
        var t = _ref2[0],
          e = _ref2[1],
          o = _ref2[2];
        return [t, e, k(o)];
      }));
    },
    DEITA = function DEITA(s) {
      return {
        r: [s * 88, 0, 0, 0, .46, -1.8 * s],
        q: [0],
        t: [-3],
        c: [-6],
        bE: [-20, 0, 84],
        bD: [-20, 0, -84],
        aE: [-14],
        aD: [-14],
        pE: [.3, .1, .2, s > 0 ? 50 : -10],
        pD: [-.3, .2, .1, s > 0 ? 50 : -10]
      };
    };
  var P = {
    r: [0]
  };
  return {
    corte: c([0, 's'], [.34, 'o', _extends({}, fr, {
      q: [6, -34, 0, 0, -.3, -.2],
      t: [2, -42],
      c: [-6, 62],
      bD: [-96, 0, -62],
      aD: [-52],
      mD: [0],
      bE: [-30, 0, 26]
    })], [.46, 'l', _extends({}, fr, {
      q: [5, -38, 0, 0, -.32, -.26],
      t: [0, -48],
      c: [-6, 68],
      bD: [-100, 0, -70],
      aD: [-58],
      bE: [-34, 0, 30]
    })], [.54, 'i', _extends({}, fr, {
      q: [18, 30, 0, 0, -.46, .5],
      t: [14, 46],
      c: [-16, -62],
      bD: [-84, 0, 40],
      aD: [-6],
      mD: [30],
      bE: [20, 0, 34]
    })], [.86, 'o', _extends({}, fr, {
      q: [20, 36, 0, 0, -.5, .5],
      t: [16, 54],
      c: [-16, -72],
      bD: [-66, 0, 54],
      aD: [-16],
      mD: [30],
      bE: [26, 0, 36]
    })], [1.25, 's']),
    talho: c([0, 's'], [.5, 'o', _extends({}, fr, {
      q: [-12, 0, 0, 0, -.1, -.3],
      t: [-18],
      c: [4],
      bD: [-178, 0, 14],
      aD: [-40],
      bE: [-170, 0, -22],
      aE: [-50]
    })], [.74, 'l', _extends({}, fr, {
      q: [-15, 0, 0, 0, -.08, -.36],
      t: [-22],
      c: [6],
      bD: [-184, 0, 14],
      aD: [-48],
      bE: [-176, 0, -22],
      aE: [-58]
    })], [.84, 'i', _extends({}, fr, {
      q: [30, 0, 0, 0, -.7, .5],
      t: [34],
      c: [-34],
      bD: [-64, 0, 18],
      aD: [-4],
      mD: [54],
      bE: [-64, 0, -22],
      aE: [-10]
    })], [.94, 'o', _extends({}, fr, {
      q: [33, 0, 0, 0, -.78, .5],
      t: [36],
      c: [-36],
      bD: [-58, 0, 18],
      aD: [-4],
      mD: [58],
      bE: [-58, 0, -22],
      aE: [-10]
    })], [1.3, 's', _extends({}, fr, {
      q: [26, 0, 0, 0, -.74, .2],
      t: [26, 6],
      c: [-20, 8],
      bD: [-74, 0, 18],
      aD: [-14],
      mD: [54],
      bE: [-74, 0, -22],
      aE: [-20]
    })], [1.55, 's', _extends({}, fr, {
      q: [33, 0, 0, 0, -.78, .5],
      t: [36, -5],
      c: [-30, -8],
      bD: [-58, 0, 18],
      aD: [-4],
      mD: [58],
      bE: [-58, 0, -22],
      aE: [-10]
    })], [1.85, 's', _extends({}, fr, {
      q: [25, 0, 0, 0, -.74, .15],
      t: [25, -6],
      c: [-20, 8],
      bD: [-76, 0, 18],
      aD: [-16],
      mD: [54],
      bE: [-76, 0, -22],
      aE: [-22]
    })], [2.3, 's', _extends({}, fr, {
      q: [33, 0, 0, 0, -.78, .5],
      t: [36],
      c: [-36],
      bD: [-58, 0, 18],
      aD: [-4],
      mD: [58],
      bE: [-58, 0, -22],
      aE: [-10]
    })], [2.7, 's']),
    estoca: c([0, 's'], [.3, 'o', _extends({}, fr, {
      q: [4, -36, 0, 0, -.34, -.3],
      t: [0, -30],
      c: [-4, 62],
      bD: [10, 0, -24],
      aD: [-104],
      mD: [84],
      bE: [-70, 0, 4],
      aE: [-30]
    })], [.4, 'l', _extends({}, fr, {
      q: [4, -40, 0, 0, -.36, -.36],
      t: [0, -34],
      c: [-4, 68],
      bD: [16, 0, -26],
      aD: [-110],
      mD: [84],
      bE: [-74, 0, 4],
      aE: [-30]
    })], [.46, 'i', {
      q: [22, 34, 0, 0, -.54, .7],
      t: [14, 30],
      c: [-22, -58],
      bD: [-94, 0, 8],
      aD: [-2],
      mD: [90],
      bE: [24, 0, 26],
      aE: [-60],
      pE: [.1, 0, -.3, 34],
      pD: [-.1, 0, 1.05]
    }], [.8, 'o', {
      q: [24, 36, 0, 0, -.56, .7],
      t: [14, 32],
      c: [-22, -60],
      bD: [-90, 0, 8],
      aD: [-6],
      mD: [86],
      bE: [24, 0, 26],
      aE: [-60],
      pE: [.1, 0, -.3, 34],
      pD: [-.1, 0, 1.05]
    }], [1.15, 's']),
    duplo: c([0, 's'], [.34, 'o', _extends({}, fr, {
      q: [6, -30, 0, 0, -.34, -.2],
      t: [2, -40],
      c: [-10, 58],
      bD: [-140, 0, -44],
      aD: [-40]
    })], [.44, 'i', _extends({}, fr, {
      q: [22, 26, 0, 0, -.5, .4],
      t: [18, 40],
      c: [-26, -54],
      bD: [-50, 0, 34],
      aD: [-8],
      bE: [-60, 0, 40],
      aE: [-60]
    })], [.60, 's', _extends({}, fr, {
      q: [10, 30, 0, 0, -.4, .3],
      t: [4, 42],
      c: [-14, -58],
      bE: [-140, 0, 44],
      aE: [-40],
      bD: [-20, 0, 20]
    })], [.70, 'i', {
      q: [26, -26, 0, 0, -.52, .7],
      t: [20, -42],
      c: [-28, 54],
      bE: [-50, 0, -34],
      aE: [-8],
      bD: [10, 0, -30],
      pE: [.1, 0, .6, 20],
      pD: [-.14, 0, 1.0]
    }], [1.0, 'o', {
      q: [28, -28, 0, 0, -.55, .7],
      t: [20, -46],
      c: [-28, 58],
      bE: [-40, 0, -40],
      aE: [-12],
      bD: [14, 0, -30],
      pE: [.1, 0, .6, 20],
      pD: [-.14, 0, 1.0]
    }], [1.4, 's']),
    joga: c([0, 's'], [.3, 'o', {
      q: [-4, -30, 0, 0, -.2, -.3],
      t: [-10, -34],
      c: [-4, 56],
      bD: [-150, 0, -40],
      aD: [-80],
      bE: [-80, 0, 6],
      aE: [-16],
      pE: [.1, 0, .6],
      pD: [-.14, 0, -.5]
    }], [.42, 'l', {
      q: [-6, -34, 0, 0, -.22, -.36],
      t: [-12, -38],
      c: [-4, 62],
      bD: [-158, 0, -46],
      aD: [-88],
      bE: [-84, 0, 6],
      aE: [-16],
      pE: [.1, 0, .6],
      pD: [-.14, 0, -.5]
    }], [.5, 'i', {
      q: [18, 24, 0, 0, -.36, .4],
      t: [18, 34],
      c: [-20, -48],
      bD: [-88, 0, 14],
      aD: [-4],
      bE: [20, 0, 20],
      aE: [-40],
      pE: [.1, 0, .6],
      pD: [-.14, 0, -.3, 40]
    }], [.75, 'o', {
      q: [22, 28, 0, 0, -.42, .4],
      t: [24, 40],
      c: [-22, -52],
      bD: [-46, 0, 26],
      aD: [-10],
      bE: [24, 0, 22],
      aE: [-44],
      pE: [.1, 0, .6],
      pD: [-.14, 0, -.3, 40]
    }], [1.15, 's']),
    aponta: c([0, 's'], [.4, 'o', _extends({}, fr, {
      q: [6, 36, 0, 0, -.3, .1],
      t: [4, 34],
      c: [-6, -58],
      bD: [-92, 0, 10],
      aD: [-2],
      mD: [4],
      bE: [-60, 0, -20],
      aE: [-70]
    })], [1.5, 'l', _extends({}, fr, {
      q: [4, 36, 0, 0, -.3, .06],
      t: [3, 34],
      c: [-4, -58],
      bD: [-91, 0, 10],
      aD: [-2],
      bE: [-60, 0, -20],
      aE: [-70]
    })], [1.85, 's']),
    selo: c([0, 's'], [.24, 'o', {
      q: [4, 0, 0, 0, -.2, 0],
      t: [6],
      c: [-4],
      bE: [-62, 0, -26],
      bD: [-62, 0, 26],
      aE: [-78],
      aD: [-78],
      pE: [.2, 0, .2],
      pD: [-.2, 0, -.2]
    }], [1.1, 'l', {
      q: [5, 0, 0, 0, -.24, 0],
      t: [8],
      c: [-4],
      bE: [-64, 0, -28],
      bD: [-64, 0, 28],
      aE: [-80],
      aD: [-80],
      pE: [.2, 0, .2],
      pD: [-.2, 0, -.2]
    }], [1.4, 's']),
    sopra: c([0, 's'], [.3, 's', {
      q: [6, 0, 0, 0, -.2, 0],
      bE: [-64, 0, -28],
      bD: [-64, 0, 28],
      aE: [-80],
      aD: [-80]
    }], [.56, 'o', {
      q: [-12, 0, 0, 0, -.1, -.3],
      t: [-18],
      c: [-10],
      m: [4],
      bE: [-20, 0, 36],
      bD: [-20, 0, -36],
      aE: [-60],
      aD: [-60]
    }], [.64, 'i', _extends({}, fr, {
      q: [18, 0, 0, 0, -.4, .4],
      t: [18],
      c: [-22],
      m: [30],
      bE: [20, 0, 26],
      bD: [-90, 0, 20],
      aE: [-40],
      aD: [-106]
    })], [1.5, 'l', _extends({}, fr, {
      q: [20, 0, 0, 0, -.42, .4],
      t: [20],
      c: [-24],
      m: [30],
      bE: [22, 0, 26],
      bD: [-90, 0, 20],
      aE: [-40],
      aD: [-106]
    })], [1.9, 's']),
    chao: c([0, 's'], [.42, 'o', {
      q: [-8, 0, 0, 0, 0, -.2],
      t: [-14],
      c: [-6],
      bE: [-170, 0, 16],
      bD: [-170, 0, -16],
      aE: [-30],
      aD: [-30],
      pE: [.2, 0, .3],
      pD: [-.2, 0, -.2]
    }], [.62, 'l', {
      q: [-10, 0, 0, 0, .04, -.24],
      t: [-16],
      c: [-8],
      bE: [-176, 0, 18],
      bD: [-176, 0, -18],
      aE: [-36],
      aD: [-36],
      pE: [.2, 0, .3],
      pD: [-.2, 0, -.2]
    }], [.72, 'i', {
      q: [44, 0, 0, 0, -1.05, .2],
      t: [40],
      c: [-50],
      bE: [-52, 0, 8],
      bD: [-52, 0, -8],
      aE: [-6],
      aD: [-6],
      pE: [.3, 0, .6],
      pD: [-.3, 0, -.5, 40]
    }], [1.3, 's', {
      q: [42, 0, 0, 0, -1.0, .2],
      t: [38],
      c: [-46],
      bE: [-50, 0, 8],
      bD: [-50, 0, -8],
      aE: [-10],
      aD: [-10],
      pE: [.3, 0, .6],
      pD: [-.3, 0, -.5, 40]
    }], [1.7, 's']),
    agarra: c([0, 's'], [.32, 'o', _extends({}, fr, {
      q: [6, 0, 0, 0, -.5, -.3],
      t: [4],
      c: [-14],
      bE: [-60, 0, 50],
      bD: [-60, 0, -50],
      aE: [-20],
      aD: [-20]
    })], [.44, 'i', _extends({}, fr, {
      q: [26, 0, 0, 0, -.5, .6],
      t: [20],
      c: [-34],
      bE: [-96, 0, -12],
      bD: [-96, 0, 12],
      aE: [-10],
      aD: [-10]
    })], [.8, 'o', _extends({}, fr, {
      q: [30, 0, 0, 0, -.56, .6],
      t: [24],
      c: [-38],
      bE: [-80, 0, -26],
      bD: [-80, 0, 26],
      aE: [-20],
      aD: [-20]
    })], [1.2, 's']),
    segura: c([0, 's', {
      q: [4, 0, 0, 0, -.2, 0],
      t: [4],
      c: [-6],
      bE: [-88, 0, -8],
      bD: [-88, 0, 8],
      aE: [-20],
      aD: [-20]
    }], [.16, 's', {
      q: [6, 0, 0, 0, -.24, 0],
      t: [6, 3],
      c: [-6, 4],
      bE: [-92, 0, -8],
      bD: [-90, 0, 8],
      aE: [-24],
      aD: [-22]
    }], [.32, 's', {
      q: [4, 0, 0, 0, -.2, 0],
      t: [4],
      c: [-6],
      bE: [-88, 0, -8],
      bD: [-88, 0, 8],
      aE: [-20],
      aD: [-20]
    }]),
    estica: c([0, 's'], [.32, 'o', _extends({}, fr, {
      q: [2, -36, 0, 0, -.34, -.2],
      t: [0, -30],
      c: [-2, 60],
      bD: [26, 0, -20],
      aD: [-90],
      bE: [-60, 0, 10],
      aE: [-40]
    })], [.42, 'i', _extends({}, fr, {
      q: [14, 34, 0, 0, -.44, .4],
      t: [8, 30],
      c: [-16, -56],
      bD: [-94, 0, 6],
      aD: [0],
      bE: [10, 0, 26],
      aE: [-50]
    })], [1.5, 'l', _extends({}, fr, {
      q: [14, 34, 0, 0, -.44, .36],
      t: [8, 30],
      c: [-16, -56],
      bD: [-92, 0, 6],
      aD: [0],
      bE: [10, 0, 26],
      aE: [-50]
    })], [1.9, 's']),
    gira: c([0, 's', P], [.42, 'o', {
      r: [0, 50],
      q: [14, 0, 0, 0, -.5, 0],
      t: [8, 20],
      c: [-14, -40],
      bE: [-60, 0, 60],
      bD: [-60, 0, -60],
      aE: [-10],
      aD: [-10]
    }], [.95, 'i', {
      r: [0, -380],
      q: [10, 0, 0, 0, -.4, 0],
      t: [6, -16],
      c: [-10],
      bE: [-82, 0, 84],
      bD: [-82, 0, -84],
      aE: [0],
      aD: [0],
      pD: [-.3, .2, .2]
    }], [1.2, 'o', {
      r: [0, -400],
      q: [14, 0, 0, 0, -.5, 0],
      t: [10, -10],
      c: [-10],
      bE: [-60, 0, 70],
      bD: [-60, 0, -70]
    }], [1.55, 's', {
      r: [0, -360]
    }]),
    bola: _callSpread(c, void 0, [0, 1, 2, 3, 4].map(function (i) {
      return [i * .125, 'l', {
        r: [i * 90, 0, 0, 0, .9 * (1 - Math.cos(i * Math.PI / 2)) * .5 + .0, 0],
        q: [20, 0, 0, 0, -.9, 0],
        t: [56],
        c: [44],
        bE: [-80, 0, -14],
        bD: [-80, 0, 14],
        aE: [-90],
        aD: [-90],
        pE: [.1, .5, .8, 0],
        pD: [-.1, .5, .8, 0]
      }];
    })),
    agacha: c([0, 's'], [.3, 'o', {
      q: [30, 0, 0, 0, -.9, -.2],
      t: [20],
      c: [-40],
      bE: [30, 0, 26],
      bD: [30, 0, -26],
      aE: [-30],
      aD: [-30],
      pE: [.2, 0, .4],
      pD: [-.2, 0, -.3, 30]
    }], [.6, 'l', {
      q: [33, 0, 0, 0, -1.0, -.26],
      t: [22],
      c: [-44],
      bE: [36, 0, 28],
      bD: [36, 0, -28],
      aE: [-30],
      aD: [-30],
      pE: [.2, 0, .4],
      pD: [-.2, 0, -.3, 34]
    }]),
    voa: c([0, 'o', {
      q: [20, 0, 0, 0, .1, 0],
      t: [4],
      c: [-26],
      bE: [-130, 0, 40],
      bD: [-130, 0, -40],
      aE: [-20],
      aD: [-20],
      pE: [.1, .1, -.6, 55],
      pD: [-.1, .1, -.8, 55]
    }], [.3, 's', {
      q: [-6, 0, 0, 0, .1, 0],
      t: [-6],
      c: [-10],
      bE: [-160, 0, 30],
      bD: [-160, 0, -30],
      aE: [-50],
      aD: [-50],
      pE: [.2, .8, .5, 0],
      pD: [-.2, .6, .2, 20]
    }], [.5, 's', {
      q: [16, 0, 0, 0, 0, 0],
      t: [14],
      c: [-16],
      bE: [-120, 0, 30],
      bD: [-120, 0, -30],
      aE: [-10],
      aD: [-10],
      pE: [.2, .5, .8, -10],
      pD: [-.2, .4, .7, -10]
    }]),
    pousa: c([0, 'o', {
      q: [38, 0, 0, 0, -1.0, .1],
      t: [34],
      c: [-46],
      bE: [-46, 0, 20],
      bD: [-46, 0, -20],
      aE: [0],
      aD: [0],
      pE: [.3, 0, .5],
      pD: [-.3, 0, -.3, 20]
    }], [.45, 's']),
    capota: c([0, 'o', {
      r: [30, 0, 0, 0, .1, 0],
      q: [30, 0, 0, 0, -.4, 0],
      t: [10],
      c: [-30],
      bE: [-150, 0, 20],
      bD: [-150, 0, -20],
      pE: [.1, .5, -.6, 60],
      pD: [-.1, .3, -.7, 60]
    }], [.18, 'i', _extends({}, DEITA(1), {
      bE: [-166, 0, 26],
      bD: [-166, 0, -26]
    })], [1.0, 's', _extends({}, DEITA(1), {
      bE: [-130, 0, 40],
      bD: [-130, 0, -40],
      aE: [-60],
      aD: [-60],
      c: [6, 0, 10]
    })], [1.35, 's', {
      r: [26, 0, 0, 0, .1, -.5],
      q: [28, 0, 0, 0, -.9, 0],
      t: [18],
      c: [-12],
      bE: [-50, 0, 14],
      bD: [-50, 0, -14],
      pE: [.2, 0, .2],
      pD: [-.2, 0, -.6, 40]
    }], [1.7, 's']),
    tomba: c([0, 'o', {
      q: [-16, 0, 0, 0, 0, -.2],
      t: [-16],
      c: [-10],
      bE: [-60, 0, 60],
      bD: [-60, 0, -60],
      pE: [.1, .4, .6],
      pD: [-.1, .1, .3]
    }], [.3, 'i', DEITA(-1)], [.7, 's', _extends({}, DEITA(-1), {
      c: [14, 0, 10],
      bE: [-60, 0, 60],
      pE: [.3, .7, .3]
    })], [1.2, 's', _extends({}, DEITA(-1), {
      c: [8, 0, -12],
      bD: [-60, 0, -60],
      pD: [-.3, .7, .3]
    })], [1.8, 's', _extends({}, DEITA(-1), {
      c: [14, 0, 6]
    })], [2.2, 's', {
      r: [-30, 0, 0, 0, 0, .5],
      q: [20, 0, 0, 0, -.9, 0],
      t: [26],
      c: [-10],
      bE: [30, 0, 20],
      bD: [30, 0, -20]
    }], [2.55, 's']),
    tonto: c([0, 'o', {
      q: [-12, 0, 6, 0, -.2, -.2],
      t: [-14],
      c: [-16],
      bE: [-20, 0, 40],
      bD: [-20, 0, -40]
    }], [.5, 's', {
      q: [18, 10, 6, 0, -.4, 0],
      t: [18, 8, 8],
      c: [18, 0, 14],
      bE: [-10, 0, 16],
      bD: [-10, 0, -16],
      aE: [-10],
      aD: [-10],
      pE: [.24, 0, .2],
      pD: [-.24, 0, -.2]
    }], [1.0, 's', {
      q: [18, -10, -6, 0, -.4, 0],
      t: [18, -8, -8],
      c: [18, 0, -14],
      bE: [-10, 0, 16],
      bD: [-10, 0, -16],
      aE: [-10],
      aD: [-10],
      pE: [.24, 0, .1],
      pD: [-.24, 0, -.1]
    }], [1.5, 's', {
      q: [18, 10, 6, 0, -.4, 0],
      t: [18, 8, 8],
      c: [18, 0, 14],
      bE: [-10, 0, 16],
      bD: [-10, 0, -16],
      aE: [-10],
      aD: [-10],
      pE: [.24, 0, .2],
      pD: [-.24, 0, -.2]
    }], [2.0, 's', {
      q: [16, -6, -4, 0, -.36, 0],
      t: [14, -6, -4],
      c: [14, 0, -8]
    }], [2.4, 's']),
    defende: c([0, 's'], [.14, 'o', {
      q: [14, 0, 0, 0, -.5, -.1],
      t: [10],
      c: [-20],
      bE: [-96, 0, -24],
      bD: [-96, 0, 24],
      aE: [-66],
      aD: [-66],
      pE: [.2, 0, .4],
      pD: [-.2, 0, -.4]
    }], [1.2, 'l', {
      q: [15, 0, 0, 0, -.54, -.1],
      t: [11],
      c: [-20],
      bE: [-98, 0, -24],
      bD: [-98, 0, 24],
      aE: [-66],
      aD: [-66],
      pE: [.2, 0, .4],
      pD: [-.2, 0, -.4]
    }], [1.45, 's']),
    brado: c([0, 's'], [.3, 's', {
      q: [18, 0, 0, 0, -.5, 0],
      t: [20],
      c: [10],
      bE: [-50, 0, -10],
      bD: [-50, 0, 10],
      aE: [-80],
      aD: [-80]
    }], [.5, 'o', {
      q: [-8, 0, 0, 0, -.1, 0],
      t: [-16],
      c: [-30],
      m: [34],
      bE: [-10, 0, 62],
      bD: [-10, 0, -62],
      aE: [-50],
      aD: [-50]
    }], [1.15, 'l', {
      q: [-6, 0, 0, 0, -.14, 0],
      t: [-14],
      c: [-26],
      m: [30],
      bE: [-6, 0, 66],
      bD: [-6, 0, -66],
      aE: [-54],
      aD: [-54]
    }], [1.5, 's']),
    provoca: c([0, 's'], [.2, 's', {
      bE: [-88, 0, 4],
      aE: [-10],
      c: [-6, 6, 8]
    }], [.4, 's', {
      bE: [-84, 0, 4],
      aE: [-80],
      c: [-10, 6, 10]
    }], [.6, 's', {
      bE: [-88, 0, 4],
      aE: [-10],
      c: [-6, 6, 8]
    }], [.8, 's', {
      bE: [-84, 0, 4],
      aE: [-80],
      c: [-10, 6, 10]
    }], [1.1, 's']),
    surge: c([0, 's', {
      r: [0, 0, 0, 0, -4.6, 0],
      bE: [-170],
      bD: [-170]
    }], [.4, 'o', {
      r: [0, 0, 0, 0, .5, 0],
      q: [-6],
      t: [-12],
      c: [-16],
      bE: [-150, 0, 40],
      bD: [-150, 0, -40]
    }], [.6, 'i', {
      r: [0],
      q: [26, 0, 0, 0, -.8, 0],
      t: [24],
      c: [-30]
    }], [.95, 's']),
    afunda: c([0, 's', P], [.2, 'o', {
      r: [0],
      q: [20, 0, 0, 0, -.6, 0],
      t: [18],
      c: [-10]
    }], [.5, 'i', {
      r: [0, 0, 0, 0, -4.6, 0],
      bE: [-170],
      bD: [-170]
    }]),
    susto: c([0, 's'], [.16, 'o', {
      q: [-12, 0, 0, 0, .05, -.2],
      t: [-12],
      c: [-10],
      bE: [-140, 0, 40],
      aE: [-20],
      bD: [-140, 0, -40],
      aD: [-20],
      pE: [.1, 0, -.2, 20],
      pD: [-.1, 0, -.4, 20]
    }], [.5, 's', {
      q: [-8, 0, 0, 0, -.2, -.2],
      t: [-10],
      c: [-8],
      bE: [-136, 0, 44],
      aE: [-20],
      bD: [-136, 0, -44],
      aD: [-20]
    }]),
    morte: c([0, 'o', {
      q: [-20, 0, 0, 0, .1, -.1],
      t: [-22],
      c: [-20],
      bE: [-60, 0, 70],
      bD: [-60, 0, -70],
      pE: [.1, .5, .8, -20],
      pD: [-.1, .2, .5, -20]
    }], [.40, 'i', DEITA(-1)], [.52, 'o', _extends({}, DEITA(-1), {
      r: [-80, 0, 0, 0, .74, 1.8],
      t: [8],
      c: [14],
      bE: [-50, 0, 70],
      bD: [-50, 0, -70],
      pE: [.3, .9, .5, -10],
      pD: [-.3, .6, .3, -10]
    })], [.66, 'i', DEITA(-1)], [1.3, 's', _extends({}, DEITA(-1), {
      c: [-4, 0, 18],
      pE: [.3, 0, .2, -10],
      pD: [-.3, 0, .1, -10]
    })])
  };
};
var B4 = {
  q: [0, 0, 0, 0, -.06, 0],
  p: [-4],
  c: [8],
  m: [2],
  c1: [-16],
  c2: [10],
  c3: [8],
  pE: [.05, 0, .1],
  pD: [-.05, 0, -.1],
  fE: [.05, 0, -.05],
  fD: [-.05, 0, .12]
};
var fQUAD = function fQUAD(b, lado) {
  if (lado === void 0) {
    lado = 1;
  }
  var c = function c() {
      for (var _len5 = arguments.length, K = new Array(_len5), _key5 = 0; _key5 < _len5; _key5++) {
        K[_key5] = arguments[_key5];
      }
      return clip(K.map(function (_ref3) {
        var t = _ref3[0],
          e = _ref3[1],
          _ref3$ = _ref3[2],
          o = _ref3$ === void 0 ? {} : _ref3$;
        return [t, e, jt(b, o)];
      }));
    },
    L1 = [0, 0, 86, .9 * lado, .62 * lado, 0],
    ar = {
      pE: [.1, .3, -.6, 40],
      pD: [-.1, .2, -.9, 40],
      fE: [.1, .4, .7, -10],
      fD: [-.1, .3, .9, -10]
    };
  return {
    agacha: c([0, 's'], [.3, 'o', {
      q: [-7, 0, 0, 0, -.5, -.3],
      t: [8, 0, 0, 0, -.2, 0],
      p: [10],
      c: [-10],
      m: [8],
      c1: [20, 12],
      c2: [14, 10]
    }], [.44, 's', {
      q: [-7, 0, 5, .1, -.54, -.34],
      t: [8, 0, 0, 0, -.24, 0],
      p: [10],
      c: [-10],
      m: [10],
      c1: [20, -12],
      c2: [14, -10]
    }], [.62, 's', {
      q: [-9, 0, 0, 0, -.6, -.4],
      t: [9, 0, 0, 0, -.26, 0],
      p: [8],
      c: [-12],
      m: [18],
      c1: [20, 8],
      c2: [14, 6]
    }]),
    voa: c([0, 'o', _extends({}, ar, {
      q: [-22, 0, 0, 0, .1, 0],
      p: [-6],
      c: [-8],
      m: [40],
      c1: [20]
    })], [.25, 's', _extends({}, ar, {
      q: [-4, 0, 0, 0, .2, 0],
      c: [-6],
      m: [46],
      c1: [30]
    })], [.5, 's', _extends({}, ar, {
      q: [16, 0, 0, 0, .1, 0],
      c: [-14],
      m: [40],
      c1: [24]
    })]),
    pousa: c([0, 'o', {
      q: [12, 0, 0, 0, -.5, .1],
      t: [4],
      p: [10],
      c: [-6],
      m: [6],
      c1: [-30]
    }], [.4, 's']),
    capota: c([0, 'o', {
      q: [24, 0, 0, 0, -.2, 0],
      p: [30],
      c: [20],
      m: [30]
    }], [.2, 'i', {
      r: L1,
      m: [30],
      c: [-20],
      fE: [.1, .5, .5, 20],
      fD: [-.1, .3, .2, 20],
      pE: [.1, .5, -.4, 20],
      pD: [-.1, .3, -.1, 20]
    }], [.6, 's', {
      r: L1,
      m: [20],
      c: [-6, 14],
      fE: [.1, .2, .1, 20],
      fD: [-.1, .5, .5, 20],
      pE: [.1, .2, 0, 20],
      pD: [-.1, .5, -.5, 20]
    }], [1.1, 's', {
      r: L1,
      m: [20],
      c: [-16, -10],
      fE: [.1, .5, .5, 20],
      fD: [-.1, .2, .1, 20],
      pE: [.1, .5, -.4, 20],
      pD: [-.1, .2, -.1, 20]
    }], [1.5, 's', {
      r: [0, 0, 20],
      q: [6, 0, 0, 0, -.5, 0],
      p: [16]
    }], [1.85, 's']),
    morde: c([0, 's'], [.28, 'o', {
      q: [-5, 0, 0, 0, -.25, -.3],
      p: [-16],
      c: [-8],
      m: [30]
    }], [.36, 'l', {
      q: [-6, 0, 0, 0, -.28, -.36],
      p: [-18],
      c: [-10],
      m: [40]
    }], [.43, 'i', {
      q: [7, 0, 0, 0, -.25, .5],
      p: [20],
      c: [-6],
      m: [2],
      fE: [.05, 0, .5],
      fD: [-.05, 0, .3]
    }], [.7, 'o', {
      q: [7, 0, 0, 0, -.25, .45],
      p: [22, 8],
      c: [-4, 12],
      m: [2],
      fE: [.05, 0, .5],
      fD: [-.05, 0, .3]
    }], [1.05, 's']),
    patada: c([0, 's'], [.34, 'o', {
      q: [-28, 0, 0, 0, -.1, -.2],
      p: [6],
      c: [4],
      m: [20],
      fE: [.2, 1.5, .7, 10],
      fD: [-.2, 1.0, .5, 10]
    }], [.43, 'l', {
      q: [-30, 0, 0, 0, -.1, -.24],
      p: [6],
      c: [4],
      m: [30],
      fE: [.2, 1.7, .7, 10],
      fD: [-.2, 1.1, .5, 10]
    }], [.52, 'i', {
      q: [8, 14, 0, 0, -.35, .3],
      p: [6, -10],
      c: [0, -10],
      m: [14],
      fE: [-.1, .1, 1.1],
      fD: [-.1, 0, .2]
    }], [.85, 'o', {
      q: [8, 16, 0, 0, -.35, .3],
      p: [6, -12],
      c: [0, -12],
      m: [10],
      fE: [-.2, 0, 1.0],
      fD: [-.1, 0, .2]
    }], [1.2, 's']),
    rugido: c([0, 's'], [.3, 's', {
      p: [14],
      c: [10],
      q: [4, 0, 0, 0, -.3, 0]
    }], [.5, 'o', {
      q: [-8, 0, 0, 0, -.05, -.1],
      p: [-20],
      c: [-14],
      m: [42],
      c1: [-30]
    }], [1.1, 'l', {
      q: [-7, 0, 0, 0, -.08, -.1],
      p: [-18, 5],
      c: [-12],
      m: [38],
      c1: [-26]
    }], [1.45, 's']),
    gira: _callSpread(c, void 0, [[0, 'l', {
      r: [0, 0, 0, 0, .5, 0],
      q: [0],
      p: [8],
      c: [-4],
      m: [20],
      fE: [0, .5, .9, -30],
      fD: [0, .5, .9, -30],
      pE: [0, .5, -.9, 40],
      pD: [0, .5, -.9, 40]
    }]].concat([1, 2, 3].map(function (i) {
      return [i * .1, 'l', {
        r: [0, 0, i * 120, .9 * Math.sin(i * 2.09), .5 + .9 * (1 - Math.cos(i * 2.09)), 0],
        q: [0],
        p: [8],
        c: [-4],
        m: [20],
        fE: [0, .5, .9, -30],
        fD: [0, .5, .9, -30],
        pE: [0, .5, -.9, 40],
        pD: [0, .5, -.9, 40]
      }];
    }))),
    some: c([0, 's'], [.25, 's', {
      q: [-4, 0, 0, 0, -.6, -.2],
      t: [4, 0, 0, 0, -.2, 0],
      p: [14],
      c: [-10]
    }]),
    susto: c([0, 's'], [.2, 'o', {
      q: [-14, 0, 0, 0, 0, -.3],
      p: [-10],
      c: [-16],
      m: [24],
      c1: [40]
    }], [.5, 's']),
    morte: c([0, 'o', {
      q: [-14, 0, 8, 0, 0, -.1],
      p: [-16],
      c: [-20],
      m: [40]
    }], [.38, 'i', {
      r: L1,
      c: [-10],
      m: [24],
      fE: [.1, .5, .5, 20],
      fD: [-.1, .3, .2, 20],
      pE: [.1, .5, -.4, 20],
      pD: [-.1, .3, -.1, 20]
    }], [.5, 'o', {
      r: [0, 0, 78, .9 * lado, .8 * lado, 0],
      c: [-16],
      m: [20],
      fE: [.1, .6, .5, 20],
      fD: [-.1, .3, .2, 20],
      pE: [.1, .6, -.4, 20],
      pD: [-.1, .3, -.1, 20]
    }], [.62, 'i', {
      r: L1,
      c: [-4],
      m: [14],
      fE: [.1, .2, .4, 20],
      fD: [-.1, .1, .2, 20],
      pE: [.1, .2, -.3, 20],
      pD: [-.1, .1, -.1, 20]
    }], [1.2, 's', {
      r: L1,
      c: [-2, 0, 6],
      m: [10],
      fE: [.1, .1, .3, 20],
      fD: [-.1, 0, .2, 20],
      pE: [.1, .1, -.3, 20],
      pD: [-.1, 0, -.1, 20]
    }])
  };
};
var fASA = function fASA() {
  var c = function c() {
      for (var _len6 = arguments.length, K = new Array(_len6), _key6 = 0; _key6 < _len6; _key6++) {
        K[_key6] = arguments[_key6];
      }
      return clip(K.map(function (_ref4) {
        var t = _ref4[0],
          e = _ref4[1],
          _ref4$ = _ref4[2],
          o = _ref4$ === void 0 ? {} : _ref4$;
        return [t, e, o];
      }));
    },
    FECHA = {
      g: [1],
      bE: [0, 52, -10],
      bD: [0, -52, 10],
      aE: [0, 30],
      aD: [0, -30]
    };
  return {
    mira: c([0, 's'], [.3, 'o', {
      q: [-24],
      c: [14],
      p: [-10],
      m: [30],
      bE: [0, 0, 34],
      bD: [0, 0, -34],
      g: [.6]
    }], [.7, 'l', {
      q: [-28],
      c: [18],
      p: [-10],
      m: [36],
      bE: [0, 0, 44],
      bD: [0, 0, -44],
      g: [.8]
    }]),
    mergulha: c([0, 'l', _extends({}, FECHA, {
      q: [34],
      c: [-14]
    })], [.5, 'l', _extends({}, FECHA, {
      q: [26],
      c: [-20],
      m: [10]
    })]),
    sobe: c([0, 's', {
      q: [-20],
      c: [10]
    }], [.5, 's', {
      q: [-14]
    }], [.8, 's']),
    bica: c([0, 's'], [.24, 'o', {
      q: [-20],
      p: [-24],
      c: [-6],
      m: [20]
    }], [.32, 'i', {
      q: [24, 0, 0, 0, 0, .3],
      p: [26],
      c: [10],
      m: [0]
    }], [.5, 's', {
      q: [10],
      p: [6]
    }], [.8, 's']),
    agarra: c([0, 'o', {
      q: [-30],
      c: [20]
    }], [.3, 's', {
      q: [-10],
      c: [24]
    }], [.6, 's', {
      q: [-14],
      c: [20]
    }]),
    sopra: c([0, 's'], [.4, 'o', {
      q: [-34],
      c: [20],
      bE: [0, 30, 60],
      bD: [0, -30, -60],
      g: [1]
    }], [.52, 'i', {
      q: [4],
      c: [-6],
      bE: [0, -50, -20],
      bD: [0, 50, 20],
      g: [1]
    }], [.9, 's', {
      bE: [0, -30, -20],
      bD: [0, 30, 20],
      g: [1]
    }], [1.2, 's']),
    tonto: c([0, 'o', {
      q: [-10, 0, 0, 0, -.1, 0],
      g: [1],
      bE: [0, 0, 20],
      bD: [0, 0, -20]
    }], [.3, 's', {
      q: [6, 0, 10],
      c: [20, 0, 20],
      g: [1],
      bE: [0, 20, -12],
      bD: [0, -20, 12],
      m: [20]
    }], [1.2, 's', {
      q: [6, 0, -10],
      c: [20, 0, -20],
      g: [1],
      bE: [0, 20, -12],
      bD: [0, -20, 12],
      m: [20]
    }], [2.2, 's', {
      q: [6, 0, 6],
      c: [10],
      g: [1],
      bE: [0, 20, -12],
      bD: [0, -20, 12]
    }], [2.5, 's']),
    gira: _callSpread(c, void 0, [0, 1, 2, 3, 4].map(function (i) {
      return [i * .07, 'l', _extends({}, FECHA, {
        q: [0, i * 90],
        bE: [0, 0, 0],
        bD: [0, 0, 0],
        aE: [0],
        aD: [0]
      })];
    })),
    susto: c([0, 's'], [.3, 's', {
      q: [-20],
      c: [10]
    }], [.6, 's']),
    morte: c([0, 'o', {
      q: [-20],
      g: [1],
      bE: [0, 0, 50],
      bD: [0, 0, -50],
      c: [-20],
      m: [30]
    }], [.35, 'i', {
      q: [160, 0, 20, 0, -.1, 0],
      g: [1],
      bE: [0, 10, 14],
      bD: [0, -20, -20],
      c: [-10],
      m: [20]
    }], [1, 's', {
      q: [176, 0, 8, 0, -.12, 0],
      g: [1],
      bE: [0, 10, 6],
      bD: [0, -20, -10],
      c: [-6],
      m: [14]
    }])
  };
};
var fCOISA = function fCOISA(b) {
  if (b === void 0) {
    b = {};
  }
  var c = function c() {
    for (var _len7 = arguments.length, K = new Array(_len7), _key7 = 0; _key7 < _len7; _key7++) {
      K[_key7] = arguments[_key7];
    }
    return clip(K.map(function (_ref5) {
      var t = _ref5[0],
        e = _ref5[1],
        _ref5$ = _ref5[2],
        o = _ref5$ === void 0 ? {} : _ref5$;
      return [t, e, jt(b, o)];
    }));
  };
  return {
    prepara: c([0, 's'], [.3, 'o', {
      q: [-10, 0, 0, 0, -.4, -.3],
      t: [-8],
      c: [-12],
      m: [20],
      bE: [-30, 0, 30],
      bD: [-30, 0, -30]
    }], [.6, 'l', {
      q: [-14, 0, 0, 0, -.5, -.4],
      t: [-10],
      c: [-14],
      m: [34],
      bE: [-36, 0, 36],
      bD: [-36, 0, -36]
    }]),
    pula: c([0, 'o', {
      q: [18, 0, 0, 0, .1, .1],
      c: [-8],
      m: [40]
    }], [.3, 's', {
      q: [-6],
      c: [4],
      m: [46],
      bE: [-120, 0, 20],
      bD: [-120, 0, -20]
    }], [.6, 's', {
      q: [14],
      c: [-4],
      m: [30]
    }]),
    cai: c([0, 'o', {
      q: [10, 0, 0, 0, -.5, 0],
      t: [8],
      c: [10]
    }], [.35, 's']),
    morde: c([0, 's'], [.3, 'o', {
      q: [-16, 0, 0, 0, 0, -.3],
      t: [-10],
      c: [-14],
      m: [44]
    }], [.38, 'i', {
      q: [22, 0, 0, 0, -.1, .7],
      t: [14],
      c: [10],
      m: [0]
    }], [.65, 'o', {
      q: [20, 0, 0, 0, -.1, .6],
      t: [12],
      c: [8],
      m: [4]
    }], [1, 's']),
    cospe: c([0, 's'], [.42, 'o', {
      q: [-14, 0, 0, 0, .1, -.3],
      t: [-10],
      c: [-16],
      m: [10]
    }], [.5, 'i', {
      q: [16, 0, 0, 0, -.1, .3],
      t: [10],
      c: [8],
      m: [46]
    }], [.9, 's', {
      q: [10],
      c: [4],
      m: [30]
    }], [1.2, 's']),
    incha: _callSpread(c, void 0, [[0, 's']].concat([1, 2, 3, 4, 5, 6].map(function (i) {
      return [i * .15, 's', {
        q: [0, 0, i % 2 ? 5 : -5, 0, .1, 0],
        c: [-6, 0, i % 2 ? -6 : 6],
        m: [20 + i * 3],
        bE: [-20 - i * 8, 0, 20],
        bD: [-20 - i * 8, 0, -20]
      }];
    }), [[1.2, 's']])),
    tapa: c([0, 's'], [.32, 'o', {
      q: [-6, -30, 0, 0, 0, -.2],
      t: [0, -30],
      c: [0, 40],
      bD: [-110, 0, -60],
      bE: [-40, 0, 30],
      m: [20]
    }], [.45, 'i', {
      q: [14, 30, 0, 0, -.1, .4],
      t: [8, 34],
      c: [0, -40],
      bD: [-70, 0, 40],
      bE: [10, 0, 40],
      m: [30]
    }], [.8, 'o', {
      q: [14, 34, 0, 0, -.1, .4],
      t: [8, 36],
      c: [0, -44],
      bD: [-50, 0, 44],
      bE: [10, 0, 40],
      m: [10]
    }], [1.2, 's']),
    martela: c([0, 's'], [.5, 'o', {
      q: [-18, 0, 0, 0, .2, -.2],
      t: [-10],
      c: [-6],
      bE: [-176, 0, 10],
      bD: [-176, 0, -10],
      m: [30]
    }], [.72, 'i', {
      q: [24, 0, 0, 0, -.5, .5],
      t: [20],
      c: [-14],
      bE: [-50, 0, 6],
      bD: [-50, 0, -6],
      m: [10]
    }], [1.3, 's', {
      q: [22, 0, 0, 0, -.5, .5],
      t: [18],
      c: [-10],
      bE: [-46, 0, 6],
      bD: [-46, 0, -6]
    }], [1.7, 's']),
    afunda: c([0, 's'], [.2, 'o', {
      q: [0, 0, 0, 0, .3, 0]
    }], [.5, 'i', {
      r: [0, 0, 0, 0, -5, 0]
    }]),
    surge: c([0, 's', {
      r: [0, 0, 0, 0, -5, 0]
    }], [.25, 'o', {
      r: [0, 0, 0, 0, .9, 0],
      q: [-16],
      m: [50],
      bE: [-150],
      bD: [-150]
    }], [.5, 'i', {
      r: [0],
      q: [10, 0, 0, 0, -.3, 0],
      m: [20]
    }], [.8, 's']),
    gira: _callSpread(c, void 0, [0, 1, 2, 3, 4].map(function (i) {
      return [i * .09, 'l', {
        q: [0, i * 90],
        bE: [-80, 0, 80],
        bD: [-80, 0, -80]
      }];
    })),
    rola: _callSpread(c, void 0, [0, 1, 2, 3, 4].map(function (i) {
      return [i * .1, 'l', {
        q: [i * 90],
        m: [0]
      }];
    })),
    tonto: c([0, 'o', {
      q: [-20],
      c: [-20],
      m: [40]
    }], [.4, 's', {
      q: [10, 0, 14],
      c: [16, 0, 16],
      m: [20]
    }], [1, 's', {
      q: [10, 0, -14],
      c: [16, 0, -16],
      m: [20]
    }], [1.6, 's', {
      q: [10, 0, 14],
      c: [16, 0, 16],
      m: [20]
    }], [2.1, 's']),
    vira: c([0, 'o', {
      q: [-40, 0, 0, 0, .8, 0]
    }], [.3, 'i', {
      q: [-176, 0, 0, 0, -.3, 0],
      bE: [-60, 0, 40],
      bD: [-60, 0, -40]
    }], [.8, 's', {
      q: [-176, 0, 9, 0, -.3, 0],
      bE: [-90, 0, 40],
      bD: [-30, 0, -40],
      m: [20]
    }], [1.3, 's', {
      q: [-176, 0, -9, 0, -.3, 0],
      bE: [-30, 0, 40],
      bD: [-90, 0, -40]
    }], [1.9, 's', {
      q: [-176, 0, 9, 0, -.3, 0],
      bE: [-90, 0, 40],
      bD: [-30, 0, -40],
      m: [20]
    }], [2.3, 'o', {
      q: [-320, 0, 0, 0, .9, 0]
    }], [2.5, 'i', {
      q: [-360]
    }]),
    defende: c([0, 's'], [.15, 'o', {
      q: [6, 0, 0, 0, -.3, 0],
      bE: [-84, 0, -30],
      bD: [-84, 0, 30],
      m: [0]
    }], [1.3, 'l', {
      q: [6, 0, 0, 0, -.34, 0],
      bE: [-84, 0, -30],
      bD: [-84, 0, 30]
    }], [1.5, 's']),
    brado: c([0, 's'], [.25, 's', {
      q: [10],
      c: [10]
    }], [.45, 'o', {
      q: [-14, 0, 0, 0, .2, 0],
      c: [-20],
      m: [50],
      bE: [-60, 0, 60],
      bD: [-60, 0, -60]
    }], [1, 'l', {
      q: [-12, 0, 0, 0, .2, 0],
      c: [-18],
      m: [46],
      bE: [-60, 0, 64],
      bD: [-60, 0, -64]
    }], [1.3, 's']),
    susto: c([0, 's'], [.2, 'o', {
      q: [-20, 0, 0, 0, .4, 0],
      m: [30]
    }], [.5, 's']),
    morte: c([0, 'o', {
      q: [-16, 0, 0, 0, .5, 0],
      c: [-20],
      m: [50]
    }], [.38, 'i', {
      q: [0, 0, 84, .3, -.5, 0],
      c: [-6],
      m: [30],
      bE: [-20, 0, 40],
      bD: [-30, 0, -10]
    }], [.5, 'o', {
      q: [0, 0, 76, .3, -.3, 0],
      c: [-10],
      m: [26]
    }], [.62, 'i', {
      q: [0, 0, 86, .3, -.5, 0],
      m: [16]
    }], [1.2, 's', {
      q: [0, 0, 86, .3, -.5, 0],
      m: [10]
    }])
  };
};
var PASSO2 = {
  hum: {
    L: 2.8,
    La: 6.2,
    alt: .75,
    rol: 4,
    lean: 16,
    bob: .14,
    am: 26
  },
  quad: {
    L: 2.7,
    La: 7.0,
    alt: .6,
    rol: 3,
    lean: 3,
    bob: .08,
    am: 0
  },
  asa: {
    L: 3,
    La: 6,
    alt: 0,
    rol: 2,
    lean: 14,
    bob: 0,
    am: 0
  },
  coisa: {
    L: 2.4,
    La: 4.5,
    alt: 0,
    rol: 5,
    lean: 10,
    bob: 0,
    am: 16
  }
};
var ESPEC = {};
function mob(n, E) {
  E.id = n;
  ESPEC[n] = E;
  var f = E.corpo,
    b = f == 'hum' ? jt(POSTURA[E.postura || 'luta'], E.base || {}) : f == 'quad' ? jt(B4, E.base || {}) : E.base || {};
  BASE[n] = b;
  CLIPS[n] = f == 'hum' ? fHUM(b) : f == 'quad' ? fQUAD(b, E.lado) : f == 'asa' ? fASA() : fCOISA(b);
  if (E.clips) Object.assign(CLIPS[n], E.clips(b, CLIPS[n]));
  PASSO[n] = _extends({}, PASSO2[f], E.passo || {});
  if (typeof LUTAS != 'undefined') {
    LUTAS[n] = {
      nome: E.nome,
      dica: E.dica
    };
    FICHA[n] = _extends({
      vida: 60,
      r: .45,
      vel: 5,
      roda: 4.8,
      alt: 2
    }, E.ficha);
  }
}
var truque = function truque(o) {
  if (typeof Luta != 'undefined') Object.assign(Luta.prototype, o);
};
var LUTAS = {
  raptor: {
    nome: 'Bando de raptores',
    dica: 'Um pula de cada vez. Saia da frente no bote: quem erra capota e fica caído. Derrube o chefe de crista grande e o resto foge.'
  },
  tiranossauro: {
    nome: 'Tiranossauro',
    dica: 'Quando ele raspar o pé no chão, fique na frente de uma pedra e saia na hora. Ele bate a cabeça e fica tonto.'
  },
  saibaman: {
    nome: 'Saibamen',
    dica: 'O que ficar brilhando vai se agarrar em você e explodir. Bata nele antes: ele voa e explode os outros.'
  },
  bandido: {
    nome: 'Bandidos do deserto',
    dica: 'Um chuta areia no seu olho e outro aproveita. Saia pro lado e a areia cega quem estiver atrás. No Punho do Lobo, esquive da última palmada: ele cai de cara no chão.'
  },
  chifrudo: {
    nome: 'Chifrudos',
    dica: 'De frente é couro duro, bata no lado. Fique entre os dois: um acerta o outro e os dois tombam. Sobrou um só? Bata no lado dele quando ele frear.'
  },
  soldado: {
    nome: 'Patrulha da Fita Vermelha',
    dica: 'Eles ajoelham, atiram e recarregam: chegue perto na recarga. Bata na granada do sargento pra devolver. Sem sargento, os recrutas se rendem.'
  }
};
var FICHA = {
  raptor: {
    vida: 62,
    r: .5,
    vel: 5.4,
    roda: 4.6,
    alt: 1.75
  },
  tiranossauro: {
    vida: 500,
    r: 1.5,
    vel: 3.4,
    roda: 6.5,
    alt: 6.6
  },
  saibaman: {
    vida: 52,
    r: .42,
    vel: 5.0,
    roda: 4.4,
    alt: 1.6
  },
  soldado: {
    vida: 58,
    r: .42,
    vel: 4.4,
    roda: 8.5,
    alt: 1.95
  },
  bandido: {
    vida: 70,
    r: .42,
    vel: 5.2,
    roda: 4.8,
    alt: 2.0
  },
  chifrudo: {
    vida: 190,
    r: .85,
    vel: 3.2,
    roda: 7.5,
    alt: 2.3,
    esp: [-1.3, 1.45],
    pesado: 1
  }
};
var ang = function ang(a, b) {
    return Math.atan2(b.x - a.x, b.z - a.z);
  },
  dst = function dst(a, b) {
    return Math.hypot(a.x - b.x, a.z - b.z);
  },
  difa = function difa(a, b) {
    return Math.atan2(Math.sin(b - a), Math.cos(b - a));
  };
var perto = function perto(m, p) {
  var e = m.F.esp;
  if (!e) return m;
  var s = Math.sin(m.yaw),
    c = Math.cos(m.yaw),
    k = clamp((p.x - m.x) * s + (p.z - m.z) * c, e[0] * m.esc, e[1] * m.esc);
  return {
    x: m.x + s * k,
    z: m.z + c * k
  };
};
var Luta = function () {
  function Luta(S, cam, mods, mundo, fx, hud) {
    Object.assign(this, {
      S: S,
      cam: cam,
      mods: mods,
      mundo: mundo,
      fx: fx,
      hud: hud
    });
    this.bon = new Boneco();
    S.add(this.bon.g, this.bon.som);
    this.poder = 0;
    this.nivel = 1;
    this.auto = false;
    this.tec = {};
    this.cy = .5;
    this.ce = .34;
    this.cd = 9;
    this.foco = V3();
    this.tremor = 0;
    this.pausa = 0;
    this.lento = 0;
    this.almas = [];
    this.extras = [];
    var g = new THREE.IcosahedronGeometry(1, 2);
    this.gBola = g;
    this.J = {};
  }
  var _proto8 = Luta.prototype;
  _proto8.limpa = function limpa() {
    var _this4 = this;
    if (this.fx.f) {
      this.fx.f.length = 0;
      this.fx.p.length = 0;
    }
    (this.mobs || []).forEach(function (m) {
      return _this4.S.remove(m.a.m.g);
    });
    this.extras.forEach(function (e) {
      return e.m && (_this4.S.remove(e.m), e.m.dispose && e.m.dispose());
    });
    this.extras = [];
    this.mobs = [];
    this.almas.forEach(function (a) {
      return _this4.S.remove(a.m);
    });
    this.almas = [];
  };
  _proto8.comeca = function comeca(tipo, alfa) {
    this.limpa();
    this.saco = null;
    this.tipo = tipo;
    this.alfa = !!alfa;
    this.J = {
      x: 0,
      z: 0,
      y: 0,
      vy: 0,
      vx: 0,
      vz: 0,
      yaw: Math.PI,
      vida: 100,
      inv: 0,
      areia: 0,
      esq: 0,
      dor: 0,
      vel: 0,
      gol: null,
      comb: 0,
      ct: 0,
      fila: null,
      ix: 0,
      iz: 0
    };
    this.mundo.poePedras(tipo == 'tiranossauro');
    this.fim = null;
    this.cy = 0;
    var E = this.E = typeof ESPEC != 'undefined' && ESPEC[tipo];
    this.vagas = E ? E.vagas || 1 : /soldado|saibaman|bandido/.test(tipo) ? 2 : 1;
    if (alfa) this.vagas++;
    this.resp = 1.2;
    this.tt = 0;
    this.bot = {
      t: 0
    };
    if (E) {
      var q = alfa ? E.nAlfa || E.n : E.n;
      this.J.lento = this.J.trava = 0;
      if (E.monta) return E.monta(this, q);
      for (var i = 0; i < q; i++) {
        var a = Math.PI + (i - (q - 1) / 2) * (E.leque || .45),
          R = E.longe || 9;
        this.nasce(tipo, Math.sin(a) * R, Math.cos(a) * R, E.chefe && i == q >> 1, i * .18);
      }
      return;
    }
    var n = {
      raptor: 5,
      tiranossauro: 1,
      saibaman: 6,
      soldado: 5,
      bandido: 4,
      chifrudo: alfa ? 3 : 2
    }[tipo];
    for (var _i3 = 0; _i3 < n; _i3++) {
      var _a = Math.PI + (_i3 - (n - 1) / 2) * (tipo == 'saibaman' ? .55 : tipo == 'chifrudo' ? .62 : .34),
        _R = {
          raptor: 9,
          tiranossauro: 12,
          saibaman: 6.5,
          soldado: 11,
          bandido: 8.5,
          chifrudo: 10.5
        }[tipo];
      this.nasce(tipo, Math.sin(_a) * _R, Math.cos(_a) * _R, _i3 == n >> 1 && /raptor|soldado|bandido/.test(tipo), _i3 * .16);
      if (tipo == 'chifrudo') {
        if (alfa && !this.mobs[1]) {
          var m = this.mobs[0];
          m.a.m.u.Var.value = 1;
          m.esc = 1.2;
          m.r = m.F.r * 1.2;
          m.a.m.g.scale.setScalar(1.2);
          m.vida = m.max *= 1.35;
        }
        this.mobs.forEach(function (m, i) {
          m.manso = 1;
          m.yaw = i * 2.3 + 1.1;
          m.a.yaw = m.yaw;
        });
      }
    }
  };
  _proto8.sorteia = function sorteia(tipo) {
    var T = ESPEC[tipo] && ESPEC[tipo].modelos;
    if (!T) return;
    var s = this.saco || (this.saco = {});
    if (!s[tipo] || !s[tipo].length) s[tipo] = T.map(function (t) {
      return [Math.random(), t];
    }).sort(function (a, b) {
      return a[0] - b[0];
    }).map(function (t) {
      return t[1];
    });
    return s[tipo].pop();
  };
  _proto8.nasce = function nasce(tipo, x, z, chefe, atraso) {
    var _this5 = this;
    if (atraso === void 0) {
      atraso = 0;
    }
    var F = FICHA[tipo],
      mod = this.sorteia(tipo),
      a = new Ator(tipo, function (n) {
        return _this5.P.ossos(n, _this5.vem ? _this5.vem.modelo : 0);
      }),
      m = {
        a: a,
        tipo: tipo,
        mod: mod,
        F: F,
        x: x,
        z: z,
        y: 0,
        vy: 0,
        kx: 0,
        kz: 0,
        yaw: 0,
        chefe: chefe,
        vida: F.vida * (chefe ? 2.1 : 1) * (this.alfa ? 1.5 : 1),
        esc: (chefe ? 1.18 : 1) * (this.alfa && !chefe ? 1.08 : 1),
        vaga: 0,
        brecha: 0,
        aviso: 0,
        lado: Math.random() < .5 ? 1 : -1,
        desc: 0,
        bater: null,
        id: this.mobs.length
      };
    m.max = m.vida;
    m.r = F.r * m.esc;
    m.yaw = ang(m, this.J);
    a.m.g.scale.setScalar(m.esc);
    a.m.u.Var.value = tipo == 'saibaman' ? 0 : chefe || this.alfa && (tipo == 'tiranossauro' || F.solo || ESPEC[tipo]) ? 1 : 0;
    m.alto = 0;
    m.alc = 2.6;
    if (F.tam) {
      m.esc *= F.tam * (mod ? mod[2] : 1);
      m.r = F.r * m.esc;
      a.m.g.scale.setScalar(m.esc);
    }
    this.S.add(a.m.g);
    a.yaw = m.yaw;
    if (ESPEC[tipo] && ESPEC[tipo].nasce) ESPEC[tipo].nasce(this, m);
    a.pisou = function (s, v) {
      if (m.oculto) return;
      if (tipo == 'tiranossauro') {
        _this5.fx.poeira(m.x, m.z, v > 5 ? 5 : 3, .9, .7);
        _this5.treme(v > 5 ? .22 : .10, m);
      } else if (tipo == 'chifrudo') {
        if (v > 4) {
          _this5.fx.poeira(m.x, m.z, 2, .55, .6);
          _this5.treme(.05, m);
        }
      } else if (v > 4) _this5.fx.poeira(m.x, m.z, 1, .28, .5);
    };
    m.ia = this.vive(m, atraso);
    this.mobs.push(m);
    return m;
  };
  _proto8.treme = function treme(k, p) {
    var d = p ? dst(p, this.J) : 0;
    this.tremor = Math.max(this.tremor, k * clamp(1.4 - d / 22));
  };
  _proto8.esp = _regenerator().m(function esp(t) {
    return _regenerator().w(function (_context) {
      while (1) switch (_context.n) {
        case 0:
          if (!(t > 0)) {
            _context.n = 2;
            break;
          }
          t -= this.dt;
          _context.n = 1;
          return;
        case 1:
          _context.n = 0;
          break;
        case 2:
          return _context.a(2);
      }
    }, esp, this);
  });
  _proto8.ate = _regenerator().m(function ate(m, t) {
    return _regenerator().w(function (_context2) {
      while (1) switch (_context2.n) {
        case 0:
          if (!(m.a.ct < t)) {
            _context2.n = 2;
            break;
          }
          _context2.n = 1;
          return;
        case 1:
          _context2.n = 0;
          break;
        case 2:
          return _context2.a(2);
      }
    }, ate);
  });
  _proto8.vira = function vira(m, k, alvo) {
    if (k === void 0) {
      k = 6;
    }
    if (alvo === void 0) {
      alvo = this.J;
    }
    var d = difa(m.yaw, ang(m, alvo));
    m.yaw += clamp(d, -k * this.dt, k * this.dt);
    return Math.abs(d);
  };
  _proto8.move = function move(m, dx, dz, v) {
    var l = Math.hypot(dx, dz) || 1;
    m.dx = dx / l * v;
    m.dz = dz / l * v;
  };
  _proto8.acerta = function acerta(m, R, arco, dano, emp, op) {
    if (op === void 0) {
      op = {};
    }
    var J = this.J,
      d = dst(m, J),
      a = Math.abs(difa(m.yaw + (op.giro || 0), ang(m, J)));
    if (d > R + .35 || a > arco || op.alto !== undefined && J.y > op.alto) return false;
    return this.fere(dano, m, emp, op);
  };
  _proto8.fere = function fere(dano, de, emp, op) {
    if (emp === void 0) {
      emp = 5;
    }
    if (op === void 0) {
      op = {};
    }
    var J = this.J;
    if (J.inv > 0 || J.morto || this.fim) return false;
    J.vida -= dano * (this.alfa ? 1.25 : 1);
    J.inv = .75;
    J.dor = .32;
    J.gol = null;
    var a = ang(de, J);
    J.vx = Math.sin(a) * emp;
    J.vz = Math.cos(a) * emp;
    J.vy = op.sobe || 2.5;
    J.y = Math.max(J.y, .02);
    this.treme(.32);
    this.pausa = .06;
    this.bon.fl = 1;
    this.hud.num(V3(J.x, J.y + 2, J.z), Math.round(dano), 'dor');
    if (J.vida <= 0) {
      J.morto = 1;
      J.caiu = 1;
      this.fim = {
        t: 0,
        perdeu: 1
      };
    }
    return true;
  };
  _proto8.vive = _regenerator().m(function vive(m, at) {
    var L, J, a, t, E, f;
    return _regenerator().w(function (_context3) {
      while (1) switch (_context3.n) {
        case 0:
          L = this;
          J = L.J;
          a = m.a, t = m.tipo, E = ESPEC[t];
          m.a.t = Math.random() * 5;
          if (!E) {
            _context3.n = 12;
            break;
          }
          if (m.pronto) {
            _context3.n = 5;
            break;
          }
          return _context3.d(_regeneratorValues(L.esp(at)), 1);
        case 1:
          if (!E.entra) {
            _context3.n = 3;
            break;
          }
          return _context3.d(_regeneratorValues(E.entra(L, m, J, a)), 2);
        case 2:
          _context3.n = 5;
          break;
        case 3:
          if (!(m.chefe && a.CL.brado)) {
            _context3.n = 5;
            break;
          }
          a.toca('brado', .1);
          return _context3.d(_regeneratorValues(L.esp(1.1)), 4);
        case 4:
          a.toca(null, .15);
        case 5:
          m.pronto = 1;
        case 6:
          J = L.J;
          m.vaga = m.aviso = m.brecha = 0;
          m.alc = 2.6;
          m.longe = 0;
          return _context3.d(_regeneratorValues((E.ronda || L.ronda).call(L, m, L, J, a)), 7);
        case 7:
          if (!m.foge) {
            _context3.n = 9;
            break;
          }
          return _context3.d(_regeneratorValues(L.foge(m)), 8);
        case 8:
          return _context3.a(2);
        case 9:
          return _context3.d(_regeneratorValues(E.ia(L, m, J, a)), 10);
        case 10:
          m.alto0 = undefined;
          L.solta(m);
        case 11:
          _context3.n = 6;
          break;
        case 12:
          if (!(t == 'saibaman' && !m.pronto)) {
            _context3.n = 16;
            break;
          }
          a.toca('surge', .001);
          a.ct = -at - .3;
          f = 0;
        case 13:
          if (!(a.ct < 1)) {
            _context3.n = 15;
            break;
          }
          if (a.ct > .1 && f == 0) {
            f = 1;
            L.fx.poeira(m.x, m.z, 4, .4, .8, 0xa0713f);
          }
          if (a.ct > .28 && f == 1) {
            f = 2;
            L.fx.cubos(m.x, .1, m.z, 12, 5, L.fx.terra, .22);
            L.fx.poeira(m.x, m.z, 6, .6, 1, 0xa0713f);
            L.treme(.08);
          }
          _context3.n = 14;
          return;
        case 14:
          _context3.n = 13;
          break;
        case 15:
          a.toca(null, .15);
          _context3.n = 25;
          break;
        case 16:
          if (!m.manso) {
            _context3.n = 18;
            break;
          }
          return _context3.d(_regeneratorValues(L.pasta(m)), 17);
        case 17:
          _context3.n = 25;
          break;
        case 18:
          if (m.pronto) {
            _context3.n = 25;
            break;
          }
          return _context3.d(_regeneratorValues(L.esp(at)), 19);
        case 19:
          if (!(t == 'tiranossauro')) {
            _context3.n = 23;
            break;
          }
          a.toca('rugido', .15);
        case 20:
          if (!(a.ct < 1.8)) {
            _context3.n = 22;
            break;
          }
          L.vira(m, 3);
          if (a.ct > .6 && a.ct < 1.4) L.treme(.12);
          _context3.n = 21;
          return;
        case 21:
          _context3.n = 20;
          break;
        case 22:
          a.toca(null, .2);
        case 23:
          if (!m.chefe) {
            _context3.n = 25;
            break;
          }
          a.toca({
            raptor: 'grito',
            bandido: 'uiva'
          }[t] || 'ordem', .1);
          return _context3.d(_regeneratorValues(L.esp(1.2)), 24);
        case 24:
          a.toca(null, .15);
        case 25:
          m.pronto = 1;
        case 26:
          m.vaga = 0;
          m.aviso = 0;
          m.brecha = 0;
          return _context3.d(_regeneratorValues(L.ronda(m)), 27);
        case 27:
          if (!m.foge) {
            _context3.n = 29;
            break;
          }
          return _context3.d(_regeneratorValues(L.foge(m)), 28);
        case 28:
          return _context3.a(2);
        case 29:
          if (!(t == 'raptor')) {
            _context3.n = 31;
            break;
          }
          return _context3.d(_regeneratorValues(L.iaRaptor(m)), 30);
        case 30:
          _context3.n = 40;
          break;
        case 31:
          if (!(t == 'tiranossauro')) {
            _context3.n = 33;
            break;
          }
          return _context3.d(_regeneratorValues(L.iaTrex(m)), 32);
        case 32:
          _context3.n = 40;
          break;
        case 33:
          if (!(t == 'saibaman')) {
            _context3.n = 35;
            break;
          }
          return _context3.d(_regeneratorValues(L.iaSaiba(m)), 34);
        case 34:
          _context3.n = 40;
          break;
        case 35:
          if (!(t == 'bandido')) {
            _context3.n = 37;
            break;
          }
          return _context3.d(_regeneratorValues(L.iaBandido(m)), 36);
        case 36:
          _context3.n = 40;
          break;
        case 37:
          if (!(t == 'chifrudo')) {
            _context3.n = 39;
            break;
          }
          return _context3.d(_regeneratorValues(L.iaChifrudo(m)), 38);
        case 38:
          _context3.n = 40;
          break;
        case 39:
          return _context3.d(_regeneratorValues(L.iaSoldado(m)), 40);
        case 40:
          L.solta(m);
        case 41:
          _context3.n = 26;
          break;
        case 42:
          return _context3.a(2);
      }
    }, vive, this);
  });
  _proto8.solta = function solta(m) {
    if (m.vaga) {
      m.vaga = 0;
      this.resp = this.alfa ? .35 : .6;
    }
    m.desc = 1.2 + Math.random() * 1.6;
    m.aviso = 0;
  };
  _proto8.ronda = _regenerator().m(function ronda(m) {
    var L, J, graca, viv, i, n, R, d, a, ax, az, tg, _iterator, _step, o, e, q, s, k, f, v, c;
    return _regenerator().w(function (_context4) {
      while (1) switch (_context4.n) {
        case 0:
          L = this, J = L.J;
          graca = 1.5 + Math.random() * 4;
        case 1:
          if (!(!m.vaga && !m.foge)) {
            _context4.n = 7;
            break;
          }
          viv = L.mobs.filter(function (o) {
            return !o.morto;
          }), i = viv.indexOf(m), n = viv.length, R = m.F.roda + (m.tipo == 'soldado' ? m.id % 3 * 1.2 : m.id % 2 * .7);
          L.vira(m, m.tipo == 'tiranossauro' ? 2.2 : m.F.pesado ? 1.9 : 7);
          d = dst(m, J), a = ang(J, m);
          ax = 0, az = 0;
          ax += Math.sin(a) * (R - d) * 1.1;
          az += Math.cos(a) * (R - d) * 1.1;
          tg = m.tipo == 'tiranossauro' ? .3 : m.F.pesado ? .5 : .9;
          ax += Math.cos(a) * m.lado * tg;
          az -= Math.sin(a) * m.lado * tg;
          for (_iterator = _createForOfIteratorHelperLoose(viv, true); !(_step = _iterator()).done;) {
            o = _step.value;
            if (o != m) {
              e = dst(o, m);
              if (e < 2.6) {
                ax += (m.x - o.x) / (e + .1) * (2.6 - e) * 1.6;
                az += (m.z - o.z) / (e + .1) * (2.6 - e) * 1.6;
              }
            }
          }
          q = difa(L.cy, a);
          if (Math.abs(q) < 1.25) {
            s = q < 0 ? -1 : 1, k = (1.25 - Math.abs(q)) * 5;
            ax += Math.cos(a) * s * k;
            az -= Math.sin(a) * s * k;
            m.lado = s;
          }
          f = Math.hypot(ax, az), v = Math.min(m.F.vel * (f > 2 ? 1 : .42), f * 1.6);
          L.move(m, ax, az, v);
          if (Math.random() < L.dt * .12) m.lado *= -1;
          graca -= L.dt;
          if (!(graca < 0 && f < 1.6)) {
            _context4.n = 5;
            break;
          }
          graca = 4 + Math.random() * 5;
          c = {
            saibaman: 'ri',
            raptor: 'grito',
            bandido: 'chama'
          }[m.tipo] || ESPEC[m.tipo] && (ESPEC[m.tipo].graca || (m.a.CL.provoca ? 'provoca' : m.a.CL.rugido ? 'rugido' : 0));
          if (!(c && !m.brilha)) {
            _context4.n = 5;
            break;
          }
          L.move(m, 0, 0, 0);
          m.a.toca(c, .12);
        case 2:
          if (!(m.a.ct < m.a.cl.fim && !m.vaga)) {
            _context4.n = 4;
            break;
          }
          L.vira(m);
          _context4.n = 3;
          return;
        case 3:
          _context4.n = 2;
          break;
        case 4:
          m.a.toca(null, .15);
        case 5:
          _context4.n = 6;
          return;
        case 6:
          _context4.n = 1;
          break;
        case 7:
          L.move(m, 0, 0, 0);
        case 8:
          return _context4.a(2);
      }
    }, ronda, this);
  });
  _proto8.chega = function chega(m, R, tmax, vel, larg) {
    var _this6 = this;
    if (larg === void 0) {
      larg = 0;
    }
    return _regenerator().m(function _callee() {
      var t;
      return _regenerator().w(function (_context5) {
        while (1) switch (_context5.n) {
          case 0:
            t = 0;
          case 1:
            if (!(dst(m, _this6.J) > R && t < tmax)) {
              _context5.n = 3;
              break;
            }
            t += _this6.dt;
            _this6.vira(m, 8);
            _this6.move(m, _this6.J.x - m.x, _this6.J.z - m.z, vel);
            _context5.n = 2;
            return;
          case 2:
            _context5.n = 1;
            break;
          case 3:
            _this6.move(m, 0, 0, 0);
            return _context5.a(2, dst(m, _this6.J) <= R + .3);
        }
      }, _callee);
    })();
  };
  _proto8.iaRaptor = _regenerator().m(function iaRaptor(m) {
    var L, J, a, T, al, d, an, b, f0, p;
    return _regenerator().w(function (_context6) {
      while (1) switch (_context6.n) {
        case 0:
          L = this, J = L.J, a = m.a;
          if (!(dst(m, J) < 2.6 && Math.random() < .5)) {
            _context6.n = 6;
            break;
          }
          a.toca('cabecada', .08);
          m.aviso = .42;
        case 1:
          if (!(a.ct < .40)) {
            _context6.n = 3;
            break;
          }
          L.vira(m, 6);
          _context6.n = 2;
          return;
        case 2:
          _context6.n = 1;
          break;
        case 3:
          L.empurra(m, 7);
          return _context6.d(_regeneratorValues(L.ate(m, .46)), 4);
        case 4:
          L.acerta(m, 1.5, 1, 9, 6);
          m.aviso = 0;
          m.brecha = .5;
          return _context6.d(_regeneratorValues(L.ate(m, 1.15)), 5);
        case 5:
          a.toca(null, .12);
          return _context6.a(2);
        case 6:
          if (!(dst(m, J) > 6.5)) {
            _context6.n = 7;
            break;
          }
          return _context6.d(_regeneratorValues(L.chega(m, 5.8, 1.5, 6.5)), 7);
        case 7:
          a.toca('agacha', .1);
          m.aviso = .72;
        case 8:
          if (!(a.ct < .66)) {
            _context6.n = 10;
            break;
          }
          L.vira(m, 7);
          _context6.n = 9;
          return;
        case 9:
          _context6.n = 8;
          break;
        case 10:
          T = .52, al = {
            x: J.x + J.vx * .25,
            z: J.z + J.vz * .25
          }, d = clamp(dst(m, al) + .5, 2, 7.5), an = ang(m, al);
          m.yaw = an;
          a.toca('voa', .05);
          L.fx.poeira(m.x, m.z, 5, .5);
          m.y = .02;
          m.vy = 9.5 * T;
          m.voo = 1;
          b = false;
          m.fixo = [Math.sin(an) * d / T, Math.cos(an) * d / T];
          f0 = m.vy;
          m.gr = f0 * 2 / T;
        case 11:
          if (!(m.y > 0)) {
            _context6.n = 13;
            break;
          }
          if (!b && a.ct > .15 && dst(m, J) < 1.15 && Math.abs(J.y - m.y) < 1.5) b = L.fere(13, m, 7, {
            sobe: 4
          });
          _context6.n = 12;
          return;
        case 12:
          _context6.n = 11;
          break;
        case 13:
          m.voo = 0;
          m.aviso = 0;
          m.fixo = null;
          L.fx.poeira(m.x, m.z, 6, .5);
          if (!b) {
            _context6.n = 15;
            break;
          }
          a.toca('pousa', .05);
          return _context6.d(_regeneratorValues(L.esp(.4)), 14);
        case 14:
          a.toca(null, .12);
          _context6.n = 20;
          break;
        case 15:
          a.toca('capota', .05);
          m.brecha = 1.5;
          L.empurra(m, 6, an);
          p = 0;
        case 16:
          if (!(a.ct < 1.5)) {
            _context6.n = 18;
            break;
          }
          if (a.ct < .5 && (p -= L.dt) < 0) {
            p = .06;
            L.fx.poeira(m.x + Math.sin(an) * .8, m.z + Math.cos(an) * .8, 1, .4, .6);
          }
          _context6.n = 17;
          return;
        case 17:
          _context6.n = 16;
          break;
        case 18:
          m.brecha = 0;
          return _context6.d(_regeneratorValues(L.ate(m, 1.95)), 19);
        case 19:
          a.toca(null, .1);
        case 20:
          return _context6.a(2);
      }
    }, iaRaptor, this);
  });
  _proto8.empurra = function empurra(m, f, an) {
    if (an === void 0) {
      an = m.yaw;
    }
    m.kx += Math.sin(an) * f;
    m.kz += Math.cos(an) * f;
  };
  _proto8.iaTrex = _regenerator().m(function iaTrex(m) {
    var L, J, a, d, costas, g, vz, t, p, _i4, _arr2, h, an, q, b, bateu, nx, nz, _b, f, w, px, pz, bx, bz;
    return _regenerator().w(function (_context7) {
      while (1) switch (_context7.n) {
        case 0:
          L = this, J = L.J, a = m.a, d = dst(m, J), costas = Math.abs(difa(m.yaw, ang(m, J))) > 1.9;
          m.n = (m.n || 0) + 1;
          g = costas && d < 6 ? 'rabada' : d > 7.5 || m.n % 4 == 0 ? 'investida' : m.n % 3 == 2 ? 'pisao' : 'mordida';
          vz = L.alfa ? 1.2 : 1;
          if (!(g == 'investida')) {
            _context7.n = 16;
            break;
          }
          t = 0;
        case 1:
          if (!(dst(m, J) < 6.5 && t < 1.2)) {
            _context7.n = 3;
            break;
          }
          t += L.dt;
          L.vira(m, 4);
          L.move(m, m.x - J.x, m.z - J.z, 3);
          _context7.n = 2;
          return;
        case 2:
          _context7.n = 1;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          a.toca('raspa', .15);
          m.aviso = 1.2;
          p = 0;
        case 4:
          if (!(a.ct < 1.02)) {
            _context7.n = 6;
            break;
          }
          L.vira(m, 3.2);
          for (_i4 = 0, _arr2 = [.4, .86]; _i4 < _arr2.length; _i4++) {
            h = _arr2[_i4];
            if (p < h && a.ct >= h) {
              p = h;
              L.fx.poeira(m.x - Math.sin(m.yaw), m.z - Math.cos(m.yaw), 7, .9, 1.1);
              L.treme(.1, m);
            }
          }
          _context7.n = 5;
          return;
        case 5:
          _context7.n = 4;
          break;
        case 6:
          an = m.yaw;
          a.toca(null, .12);
          m.fixo = [Math.sin(an) * 12 * vz, Math.cos(an) * 12 * vz];
          q = 0, b = false, bateu = null;
          m.corre = 1;
        case 7:
          if (!(q < 1.7)) {
            _context7.n = 10;
            break;
          }
          q += L.dt;
          m.yaw = an + clamp(difa(an, ang(m, J)), -.12, .12) * (q < .4 ? 1 : 0);
          nx = m.x + Math.sin(an) * 2.2, nz = m.z + Math.cos(an) * 2.2;
          if (!b && dst({
            x: nx,
            z: nz
          }, J) < 1.7 && J.y < 2.2) {
            b = L.fere(24, m, 13, {
              sobe: 6
            });
          }
          bateu = L.parede(m);
          if (!(bateu || L.longe_(m))) {
            _context7.n = 8;
            break;
          }
          return _context7.a(3, 10);
        case 8:
          _context7.n = 9;
          return;
        case 9:
          _context7.n = 7;
          break;
        case 10:
          m.fixo = null;
          m.corre = 0;
          m.aviso = 0;
          if (!bateu) {
            _context7.n = 13;
            break;
          }
          L.quebra(bateu);
          a.toca('tonto', .05);
          m.kx = -Math.sin(an) * 5;
          m.kz = -Math.cos(an) * 5;
          L.treme(.7);
          L.pausa = .10;
          m.brecha = 3;
          m.tonto = 1;
          return _context7.d(_regeneratorValues(L.ate(m, 2.6)), 11);
        case 11:
          m.tonto = 0;
          m.brecha = 0;
          return _context7.d(_regeneratorValues(L.ate(m, 3)), 12);
        case 12:
          a.toca(null, .2);
          _context7.n = 15;
          break;
        case 13:
          a.toca('freia', .12);
          L.empurra(m, 8, an);
          L.fx.poeira(m.x, m.z, 8, 1);
          m.brecha = .9;
          return _context7.d(_regeneratorValues(L.ate(m, 1.1)), 14);
        case 14:
          a.toca(null, .15);
        case 15:
          return _context7.a(2);
        case 16:
          if (!(g == 'rabada')) {
            _context7.n = 22;
            break;
          }
          a.toca('rabada', .1);
          m.aviso = .85;
          return _context7.d(_regeneratorValues(L.ate(m, .74)), 17);
        case 17:
          _b = 0;
        case 18:
          if (!(a.ct < 1.24)) {
            _context7.n = 20;
            break;
          }
          f = (a.ct - .72) / .5;
          if (!_b && f > .12 && f < .95) _b = L.acerta(m, 5.6, 7, 16, 11, {
            alto: .7,
            sobe: 5
          });
          if (Math.random() < .5) {
            w = m.yaw + Math.PI - f * 6 + 1;
            L.fx.poeira(m.x + Math.sin(w) * 4.4, m.z + Math.cos(w) * 4.4, 1, .7);
          }
          _context7.n = 19;
          return;
        case 19:
          _context7.n = 18;
          break;
        case 20:
          m.aviso = 0;
          m.brecha = .7;
          return _context7.d(_regeneratorValues(L.ate(m, 2.05)), 21);
        case 21:
          a.toca(null, .001);
          return _context7.a(2);
        case 22:
          return _context7.d(_regeneratorValues(L.chega(m, g == 'pisao' ? 4.2 : 4.4, 2.2, m.F.vel * 1.25)), 23);
        case 23:
          if (!(g == 'pisao')) {
            _context7.n = 29;
            break;
          }
          a.toca('pisao', .12);
          m.aviso = .9;
        case 24:
          if (!(a.ct < .72)) {
            _context7.n = 26;
            break;
          }
          L.vira(m, 1.5);
          _context7.n = 25;
          return;
        case 25:
          _context7.n = 24;
          break;
        case 26:
          return _context7.d(_regeneratorValues(L.ate(m, .88)), 27);
        case 27:
          px = m.x + Math.sin(m.yaw + .4) * 1.4, pz = m.z + Math.cos(m.yaw + .4) * 1.4;
          L.golpeFx(m, 'chao', 2.6, 1);
          L.treme(.55, m);
          L.fx.poeira(px, pz, 14, 1.4, 1.3);
          L.fx.cubos(px, .2, pz, 14, 6, L.fx.terra, .35);
          if (dst({
            x: px,
            z: pz
          }, J) < 1.6) L.fere(18, m, 9, {
            sobe: 6
          });
          L.extras.push({
            tipo: 'onda',
            x: px,
            z: pz,
            r: 1,
            v: 9.5,
            max: 9,
            p: 0,
            dono: m
          });
          m.aviso = 0;
          m.brecha = .8;
          return _context7.d(_regeneratorValues(L.ate(m, 2.1)), 28);
        case 28:
          a.toca(null, .15);
          return _context7.a(2);
        case 29:
          a.toca('mordida', .1);
          m.aviso = .9;
        case 30:
          if (!(a.ct < .74)) {
            _context7.n = 32;
            break;
          }
          L.vira(m, a.ct < .5 ? 3 : 1.2);
          _context7.n = 31;
          return;
        case 31:
          _context7.n = 30;
          break;
        case 32:
          L.empurra(m, 9);
          return _context7.d(_regeneratorValues(L.ate(m, .90)), 33);
        case 33:
          bx = m.x + Math.sin(m.yaw) * 3.6, bz = m.z + Math.cos(m.yaw) * 3.6;
          L.golpeFx(m, 'morde', 4.2, 1);
          L.fx.aro(bx, bz, 2, 'areia', VIS.tiranossauro.c);
          if (dst({
            x: bx,
            z: bz
          }, J) < 1.75) L.fere(20, m, 9);
          L.treme(.4, m);
          L.fx.poeira(bx, bz, 10, 1);
          L.fx.cubos(bx, .2, bz, 12, 5, L.fx.terra, .3);
          m.aviso = 0;
          m.brecha = 1.2;
          m.baixo = 1;
          return _context7.d(_regeneratorValues(L.ate(m, 2.05)), 34);
        case 34:
          m.brecha = 0;
          m.baixo = 0;
          return _context7.d(_regeneratorValues(L.ate(m, 2.5)), 35);
        case 35:
          a.toca(null, .15);
        case 36:
          return _context7.a(2);
      }
    }, iaTrex, this);
  });
  _proto8.iaSaiba = _regenerator().m(function iaSaiba(m) {
    var L, J, a, an, d, T, g, t, w, p, _d, _T;
    return _regenerator().w(function (_context8) {
      while (1) switch (_context8.n) {
        case 0:
          L = this, J = L.J, a = m.a;
          if (!(!m.brilha && (m.vida < m.max * .5 || Math.random() < .22) && L.mobs.filter(function (o) {
            return !o.morto;
          }).length > 1 && !L.mobs.some(function (o) {
            return o.brilha && !o.morto;
          }))) {
            _context8.n = 2;
            break;
          }
          m.brilha = 1;
          m.aviso = 9;
          a.toca('ri', .1);
          return _context8.d(_regeneratorValues(L.esp(.75)), 1);
        case 1:
          a.toca(null, .1);
        case 2:
          if (!m.brilha) {
            _context8.n = 18;
            break;
          }
          m.aviso = 9;
          return _context8.d(_regeneratorValues(L.chega(m, 3, 4, 6.4)), 3);
        case 3:
          a.toca('pula', .05);
          an = ang(m, J), d = clamp(dst(m, J), 1, 3.6), T = .42;
          m.yaw = an;
          m.y = .02;
          m.vy = 4.6;
          m.gr = 9.2 / T;
          m.fixo = [Math.sin(an) * d / T, Math.cos(an) * d / T];
          g = 0;
        case 4:
          if (!(m.y > 0)) {
            _context8.n = 7;
            break;
          }
          if (!(dst(m, J) < .85 && J.inv <= 0 && Math.abs(m.y - J.y) < 1.6)) {
            _context8.n = 5;
            break;
          }
          g = 1;
          return _context8.a(3, 7);
        case 5:
          _context8.n = 6;
          return;
        case 6:
          _context8.n = 4;
          break;
        case 7:
          m.fixo = null;
          if (!g) {
            _context8.n = 16;
            break;
          }
          m.gruda = 1;
          a.toca('gruda', .08);
          t = 0;
          J.preso = m;
        case 8:
          if (!(t < 1.15 && !J.morto)) {
            _context8.n = 15;
            break;
          }
          t += L.dt;
          if (a.ct > .24) a.ct -= .24;
          w = J.yaw + Math.PI;
          m.x = J.x + Math.sin(w) * .42;
          m.z = J.z + Math.cos(w) * .42;
          m.y = J.y + .35;
          m.yaw = J.yaw;
          m.aviso = 9;
          if (!(J.esq > 0)) {
            _context8.n = 13;
            break;
          }
          J.preso = null;
          m.gruda = 0;
          m.vy = 5;
          m.gr = 20;
          m.kx = -J.ix * 9;
          m.kz = -J.iz * 9;
          a.toca('morte', .05);
          L.fx.estrela(V3(m.x, m.y + .8, m.z), 6, .8);
        case 9:
          if (!(m.y > 0)) {
            _context8.n = 11;
            break;
          }
          _context8.n = 10;
          return;
        case 10:
          _context8.n = 9;
          break;
        case 11:
          return _context8.d(_regeneratorValues(L.esp(.25)), 12);
        case 12:
          L.boom(m);
          return _context8.a(2);
        case 13:
          _context8.n = 14;
          return;
        case 14:
          _context8.n = 8;
          break;
        case 15:
          J.preso = null;
          m.gruda = 0;
          _context8.n = 17;
          break;
        case 16:
          m.y = 0;
          a.toca('morte', .1);
          return _context8.d(_regeneratorValues(L.esp(.7)), 17);
        case 17:
          L.boom(m);
          return _context8.a(2);
        case 18:
          if (!(dst(m, J) > 3.4 && Math.random() < .45)) {
            _context8.n = 24;
            break;
          }
          a.toca('cuspe', .1);
          m.aviso = .6;
        case 19:
          if (!(a.ct < .56)) {
            _context8.n = 21;
            break;
          }
          L.vira(m, 8);
          _context8.n = 20;
          return;
        case 20:
          _context8.n = 19;
          break;
        case 21:
          return _context8.d(_regeneratorValues(L.ate(m, .6)), 22);
        case 22:
          p = a.m.ponto('cabeca', 0, 1.02, .3), _d = dst(m, J), _T = .55 + _d * .03;
          L.joga('acido', p, V3(J.x + J.vx * .2, .1, J.z + J.vz * .2), _T, .17, 0xb8ff4a);
          m.aviso = 0;
          m.brecha = .5;
          return _context8.d(_regeneratorValues(L.ate(m, 1.35)), 23);
        case 23:
          a.toca(null, .12);
          return _context8.a(2);
        case 24:
          return _context8.d(_regeneratorValues(L.chega(m, 1.9, 2, 6.2)), 25);
        case 25:
          if (_context8.v) {
            _context8.n = 26;
            break;
          }
          return _context8.a(2);
        case 26:
          a.toca('garras', .08);
          m.aviso = .45;
        case 27:
          if (!(a.ct < .38)) {
            _context8.n = 29;
            break;
          }
          L.vira(m, 7);
          _context8.n = 28;
          return;
        case 28:
          _context8.n = 27;
          break;
        case 29:
          L.empurra(m, 6);
          return _context8.d(_regeneratorValues(L.ate(m, .46)), 30);
        case 30:
          L.acerta(m, 1.35, 1.1, 7, 3);
          m.aviso = .3;
        case 31:
          if (!(a.ct < .64)) {
            _context8.n = 33;
            break;
          }
          L.vira(m, 5);
          _context8.n = 32;
          return;
        case 32:
          _context8.n = 31;
          break;
        case 33:
          L.empurra(m, 8);
          return _context8.d(_regeneratorValues(L.ate(m, .73)), 34);
        case 34:
          L.acerta(m, 1.4, 1.1, 9, 6);
          m.aviso = 0;
          m.brecha = .9;
          return _context8.d(_regeneratorValues(L.ate(m, 1.7)), 35);
        case 35:
          a.toca(null, .12);
        case 36:
          return _context8.a(2);
      }
    }, iaSaiba, this);
  });
  _proto8.boom = function boom(m) {
    if (m.morto) return;
    var p = {
      x: m.x,
      z: m.z
    };
    m.morto = 1;
    m.sumiu = 1;
    m.a.m.g.visible = false;
    this.explosao(m.x, Math.max(m.y, 0) + .7, m.z, 2.0, 26, 34, m);
    this.contaMorte(m);
  };
  _proto8.explosao = function explosao(x, y, z, R, dj, dm, de) {
    this.fx.explode(x, y, z, R, this.boomV);
    this.treme(.6, {
      x: x,
      z: z
    });
    this.pausa = Math.max(this.pausa, .05);
    if (dj && dst({
      x: x,
      z: z
    }, this.J) < R + .5) this.fere(dj, {
      x: x,
      z: z
    }, 9, {
      sobe: 5
    });
    for (var _iterator2 = _createForOfIteratorHelperLoose(this.mobs, true), _step2; !(_step2 = _iterator2()).done;) {
      var o = _step2.value;
      if (o != de && !o.morto && dst(o, {
        x: x,
        z: z
      }) < R + 1.1) this.bate(o, dm, ang({
        x: x,
        z: z
      }, o), 9, {
        exp: 1
      });
    }
  };
  _proto8.joga = function joga(tipo, p, alvo, T, r, cor, de) {
    var m = new THREE.Mesh(this.gBola, matBloco(cor, 30));
    m.scale.setScalar(r);
    this.S.add(m);
    var G_ = 14;
    var e = {
      tipo: tipo,
      m: m,
      x: p.x,
      y: p.y,
      z: p.z,
      vx: (alvo.x - p.x) / T,
      vz: (alvo.z - p.z) / T,
      vy: (alvo.y - p.y + G_ * T * T / 2) / T,
      g: G_,
      t: 0,
      r: r,
      de: de
    };
    this.extras.push(e);
    return e;
  };
  _proto8.iaSoldado = _regenerator().m(function iaSoldado(m) {
    var L, J, a, d, p, e, _loop, i;
    return _regenerator().w(function (_context0) {
      while (1) switch (_context0.n) {
        case 0:
          L = this, J = L.J, a = m.a, d = dst(m, J);
          if (!(d < 2.6)) {
            _context0.n = 6;
            break;
          }
          a.toca('coronhada', .1);
          m.aviso = .48;
        case 1:
          if (!(a.ct < .42)) {
            _context0.n = 3;
            break;
          }
          L.vira(m, 7);
          _context0.n = 2;
          return;
        case 2:
          _context0.n = 1;
          break;
        case 3:
          L.empurra(m, 7);
          return _context0.d(_regeneratorValues(L.ate(m, .52)), 4);
        case 4:
          L.acerta(m, 1.6, 1.1, 10, 7);
          m.aviso = 0;
          m.brecha = .6;
          return _context0.d(_regeneratorValues(L.ate(m, 1.25)), 5);
        case 5:
          a.toca(null, .12);
          return _context0.a(2);
        case 6:
          if (!(m.chefe && !L.extras.some(function (e) {
            return e.tipo == 'granada';
          }) && Math.random() < .75)) {
            _context0.n = 12;
            break;
          }
          a.toca('granada', .12);
          m.aviso = .8;
        case 7:
          if (!(a.ct < .74)) {
            _context0.n = 9;
            break;
          }
          L.vira(m, 6);
          _context0.n = 8;
          return;
        case 8:
          _context0.n = 7;
          break;
        case 9:
          return _context0.d(_regeneratorValues(L.ate(m, .84)), 10);
        case 10:
          p = a.m.ponto('maoE', .41, .76, .08), e = L.joga('granada', p, V3(J.x, .15, J.z), clamp(d * .09, .6, 1.0), .15, 0x3d5a2e, m);
          e.pav = 1.7;
          m.aviso = 0;
          return _context0.d(_regeneratorValues(L.ate(m, 1.55)), 11);
        case 11:
          a.toca(null, .15);
          return _context0.a(2);
        case 12:
          a.toca('mira', .12);
          m.aviso = .95;
        case 13:
          if (!(a.ct < .78)) {
            _context0.n = 15;
            break;
          }
          L.vira(m, 4.5);
          _context0.n = 14;
          return;
        case 14:
          _context0.n = 13;
          break;
        case 15:
          a.toca('atira', .05);
          _loop = _regenerator().m(function _loop() {
            var bo, an, b;
            return _regenerator().w(function (_context9) {
              while (1) switch (_context9.n) {
                case 0:
                  L.vira(m, 1.4);
                  bo = a.m.ponto('arma', -.415, .78, .80), an = m.yaw + (Math.random() - .5) * .05;
                  a.coice = 1;
                  b = new THREE.Mesh(CUBO, new THREE.MeshBasicMaterial({
                    color: 0xffd76a
                  }));
                  b.scale.set(.09, .09, .34);
                  b.position.copy(bo);
                  b.rotation.y = an;
                  L.S.add(b);
                  L.fx.folha({
                    forma: 'cone',
                    est: 'fogo',
                    c: [0xffe08a, 0xe8681e],
                    x: bo.x,
                    y: bo.y,
                    z: bo.z,
                    ry: an,
                    s: [1, 1, .55],
                    p: [.05, .2, 1],
                    v: .09
                  });
                  L.fx.folha({
                    forma: 'faixa',
                    est: 'ki',
                    c: [0xfff0b0, 0xe8902a],
                    x: bo.x,
                    y: bo.y,
                    z: bo.z,
                    ry: an,
                    s: [1, 1, 1.3],
                    p: [.06, .4, 1],
                    v: .7,
                    fase: .2,
                    segue: function segue(q, dt) {
                      q.x += Math.sin(an) * 17 * dt;
                      q.z += Math.cos(an) * 17 * dt;
                      if (!b.parent) q.acaba = 1;
                    }
                  });
                  L.extras.push({
                    tipo: 'bala',
                    m: b,
                    x: bo.x,
                    y: bo.y,
                    z: bo.z,
                    vx: Math.sin(an) * 17,
                    vz: Math.cos(an) * 17,
                    t: 0
                  });
                  L.fx.estrela(bo, 5, .42, 0xffc548, .07);
                  return _context9.d(_regeneratorValues(L.esp(.11)), 1);
                case 1:
                  return _context9.a(2);
              }
            }, _loop);
          });
          i = 0;
        case 16:
          if (!(i < 6)) {
            _context0.n = 18;
            break;
          }
          return _context0.d(_regeneratorValues(_loop()), 17);
        case 17:
          i++;
          _context0.n = 16;
          break;
        case 18:
          m.aviso = 0;
          a.toca('recarrega', .1);
          m.brecha = 1.3;
          return _context0.d(_regeneratorValues(L.ate(m, 1.5)), 19);
        case 19:
          a.toca(null, .12);
        case 20:
          return _context0.a(2);
      }
    }, iaSoldado, this);
  });
  _proto8.iaBandido = _regenerator().m(function iaBandido(m) {
    var L, J, a, fx, so, s, c, i, w, v, pega, _p, _iterator3, _step3, _o, o, n, _i5, _arr3, _arr3$_i, t, tf, d, _s, an, b, p;
    return _regenerator().w(function (_context1) {
      while (1) switch (_context1.n) {
        case 0:
          L = this, J = L.J, a = m.a, fx = L.fx;
          m.n = (m.n || 0) + 1;
          so = L.mobs.filter(function (o) {
            return !o.morto;
          }).length < 2;
          if (!(!so && J.areia <= 0 && m.n % 2 == m.id % 2)) {
            _context1.n = 8;
            break;
          }
          return _context1.d(_regeneratorValues(L.chega(m, 3.1, 1.8, 5.8)), 1);
        case 1:
          if (_context1.v) {
            _context1.n = 2;
            break;
          }
          return _context1.a(2);
        case 2:
          a.toca('areia', .1);
          m.aviso = .6;
        case 3:
          if (!(a.ct < .52)) {
            _context1.n = 5;
            break;
          }
          L.vira(m, 5);
          _context1.n = 4;
          return;
        case 4:
          _context1.n = 3;
          break;
        case 5:
          return _context1.d(_regeneratorValues(L.ate(m, .6)), 6);
        case 6:
          s = Math.sin(m.yaw), c = Math.cos(m.yaw);
          L.sopro({
            x: m.x + s * .5,
            y: .7,
            z: m.z + c * .5
          }, m.yaw, 4.4, 1.5, {
            V: _extends({}, VIS.bandido, {
              x: 'areia',
              cx: [fx.po, fx.terra[0]]
            }),
            t: .55
          });
          for (i = 0; i < 14; i++) {
            w = m.yaw + (Math.random() - .5) * .95, v = 5 + Math.random() * 13;
            fx.solta({
              x: m.x + s * .7,
              y: .2 + Math.random() * .4,
              z: m.z + c * .7,
              vx: Math.sin(w) * v,
              vy: 1.5 + Math.random() * 6,
              vz: Math.cos(w) * v,
              r: .16 + Math.random() * .3,
              cor: i % 3 ? fx.po : fx.po2,
              v: .45 + Math.random() * .4,
              cresce: 1.7
            });
          }
          fx.cubos(m.x + s, .3, m.z + c, 10, 6, fx.terra, .12);
          pega = function pega(p) {
            return dst(m, p) < 4.6 && Math.abs(difa(m.yaw, ang(m, p))) < .5;
          };
          _p = 0;
          if (pega(J) && J.y < 1.1 && J.inv <= 0 && !J.morto) {
            _p = 1;
            J.areia = 1.3;
            J.gol = null;
            J.fila = null;
            J.dor = .18;
            L.fere(4, m, 2.5, {
              sobe: .5
            });
            L.hud.fala('Areia no olho!');
          }
          for (_iterator3 = _createForOfIteratorHelperLoose(L.mobs, true); !(_step3 = _iterator3()).done;) {
            _o = _step3.value;
            if (_o != m && !_o.morto && !_o.rende && _o.y <= 0 && pega(_o)) {
              L.solta(_o);
              _o.fixo = null;
              _o.ia = L.cego(_o);
              if (!_p) L.hud.fala('Cegou o parceiro!');
            }
          }
          if (_p) {
            o = L.mobs.filter(function (o) {
              return o != m && !o.morto && o.pronto && !o.vaga && !o.foge && o.a.cn != 'cego';
            }).sort(function (x, y) {
              return dst(x, J) - dst(y, J);
            })[0];
            if (o) {
              o.vaga = 1;
              o.lobo = 1;
            }
          }
          m.aviso = 0;
          m.brecha = .7;
          return _context1.d(_regeneratorValues(L.ate(m, 1.5)), 7);
        case 7:
          a.toca(null, .12);
          return _context1.a(2);
        case 8:
          if (!(dst(m, J) > 4.6)) {
            _context1.n = 9;
            break;
          }
          return _context1.d(_regeneratorValues(L.chega(m, 4.2, 1.6, 6.2)), 9);
        case 9:
          a.toca('espreita', .1);
          m.lobo = 0;
          m.aviso = .85;
        case 10:
          if (!(a.ct < .7)) {
            _context1.n = 12;
            break;
          }
          L.vira(m, 7);
          if (a.ct > .4 && Math.random() < L.dt * 14) fx.poeira(m.x, m.z, 1, .3, .6);
          _context1.n = 11;
          return;
        case 11:
          _context1.n = 10;
          break;
        case 12:
          a.toca('lobo', .04);
          n = 0;
          _i5 = 0, _arr3 = [[.10, .16], [.24, .30], [.38, .44]];
        case 13:
          if (!(_i5 < _arr3.length)) {
            _context1.n = 18;
            break;
          }
          _arr3$_i = _arr3[_i5], t = _arr3$_i[0], tf = _arr3$_i[1];
          m.aviso = .14;
        case 14:
          if (!(a.ct < t)) {
            _context1.n = 16;
            break;
          }
          L.vira(m, 6);
          d = dst(m, J);
          L.move(m, J.x - m.x, J.z - m.z, clamp((d - .85) * 9, 0, 15));
          _context1.n = 15;
          return;
        case 15:
          _context1.n = 14;
          break;
        case 16:
          L.move(m, 0, 0, 0);
          _s = n % 2 ? 1 : -1;
          if (L.acerta(m, 1.35, 1.1, 6, 2.2, {
            sobe: .6
          })) J.inv = .12;
          fx.folha({
            mas: 'garra',
            est: 'aco',
            c: VIS.bandido.cx,
            x: m.x + Math.sin(m.yaw) * 1.2,
            y: 1.15,
            z: m.z + Math.cos(m.yaw) * 1.2,
            s: [.8 * _s, .85, 1],
            p: [.6 * _s],
            v: .26
          });
          n++;
          _context1.n = 17;
          return;
        case 17:
          _i5++;
          _context1.n = 13;
          break;
        case 18:
          m.aviso = .42;
        case 19:
          if (!(a.ct < .72)) {
            _context1.n = 21;
            break;
          }
          L.vira(m, a.ct < .6 ? 8 : 2);
          _context1.n = 20;
          return;
        case 20:
          _context1.n = 19;
          break;
        case 21:
          an = m.yaw;
          L.empurra(m, 13, an);
          b = false;
          fx.poeira(m.x, m.z, 5, .5);
        case 22:
          if (!(a.ct < 1.0)) {
            _context1.n = 24;
            break;
          }
          if (!b && a.ct > .80) b = L.acerta(m, 1.45, .9, 13, 12, {
            sobe: 4.5
          });
          _context1.n = 23;
          return;
        case 23:
          _context1.n = 22;
          break;
        case 24:
          m.aviso = 0;
          if (!b) {
            _context1.n = 26;
            break;
          }
          a.toca('volta', .06);
          m.brecha = .3;
          return _context1.d(_regeneratorValues(L.ate(m, .4)), 25);
        case 25:
          a.toca(null, .1);
          return _context1.a(2);
        case 26:
          a.toca('capota', .06);
          m.brecha = 1.4;
          L.empurra(m, 5, an);
          p = 0;
        case 27:
          if (!(a.ct < 1.35)) {
            _context1.n = 29;
            break;
          }
          if (a.ct < .45 && (p -= L.dt) < 0) {
            p = .05;
            fx.poeira(m.x + Math.sin(an) * .9, m.z + Math.cos(an) * .9, 1, .45, .7);
          }
          _context1.n = 28;
          return;
        case 28:
          _context1.n = 27;
          break;
        case 29:
          m.brecha = 0;
          return _context1.d(_regeneratorValues(L.ate(m, 1.75)), 30);
        case 30:
          a.toca(null, .1);
        case 31:
          return _context1.a(2);
      }
    }, iaBandido, this);
  });
  _proto8.cego = _regenerator().m(function cego(m) {
    var L, w;
    return _regenerator().w(function (_context10) {
      while (1) switch (_context10.n) {
        case 0:
          L = this;
          m.a.toca('cego', .06);
          m.brecha = 1.5;
          m.aviso = 0;
          w = m.yaw;
        case 1:
          if (!(m.a.ct < 1.55)) {
            _context10.n = 3;
            break;
          }
          w += (Math.random() - .5) * .5;
          L.move(m, Math.sin(w), Math.cos(w), .7);
          _context10.n = 2;
          return;
        case 2:
          _context10.n = 1;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          m.a.toca(null, .12);
          if (!m.foge) {
            _context10.n = 5;
            break;
          }
          return _context10.d(_regeneratorValues(L.foge(m)), 4);
        case 4:
          return _context10.a(2);
        case 5:
          return _context10.d(_regeneratorValues(L.vive(m, 0)), 6);
        case 6:
          return _context10.a(2);
      }
    }, cego, this);
  });
  _proto8.pasta = _regenerator().m(function pasta(m) {
    var L, a, w, t, q;
    return _regenerator().w(function (_context11) {
      while (1) switch (_context11.n) {
        case 0:
          L = this, a = m.a;
          w = 1 + Math.random() * 2;
        case 1:
          if (!m.manso) {
            _context11.n = 3;
            break;
          }
          if (dst(perto(m, L.J), L.J) < 4.2) L.acorda();
          if (a.cn == 'pasta' && a.ct >= 2.6) {
            a.toca(null, .2);
            w = 1 + Math.random() * 2;
            m.al = m.yaw + (Math.random() - .5) * 2;
          }
          if (!a.cl && (w -= L.dt) < 0) a.toca('pasta', .2);else if (!a.cl && m.al !== undefined && w > .5) {
            m.yaw += clamp(difa(m.yaw, m.al), -.8 * L.dt, .8 * L.dt);
            L.move(m, Math.sin(m.yaw), Math.cos(m.yaw), 1);
          }
          _context11.n = 2;
          return;
        case 2:
          _context11.n = 1;
          break;
        case 3:
          a.toca(null, .1);
          t = 0;
        case 4:
          if (!(L.vira(m, 4) > .25 && t < 1.2)) {
            _context11.n = 6;
            break;
          }
          t += L.dt;
          _context11.n = 5;
          return;
        case 5:
          _context11.n = 4;
          break;
        case 6:
          a.toca('empina', .1);
          q = 0;
        case 7:
          if (!(a.ct < 1.5)) {
            _context11.n = 9;
            break;
          }
          L.vira(m, 1.5);
          if (!q && a.ct > 1.08) {
            q = 1;
            L.treme(.3, m);
            L.fx.poeira(m.x + Math.sin(m.yaw), m.z + Math.cos(m.yaw), 9, .9, 1.1);
          }
          _context11.n = 8;
          return;
        case 8:
          _context11.n = 7;
          break;
        case 9:
          a.toca(null, .15);
          m.desc = m.id * .8;
        case 10:
          return _context11.a(2);
      }
    }, pasta, this);
  });
  _proto8.acorda = function acorda() {
    for (var _iterator4 = _createForOfIteratorHelperLoose(this.mobs, true), _step4; !(_step4 = _iterator4()).done;) {
      var m = _step4.value;
      m.manso = 0;
    }
  };
  _proto8.tomba = _regenerator().m(function tomba(m) {
    var L, q;
    return _regenerator().w(function (_context12) {
      while (1) switch (_context12.n) {
        case 0:
          L = this;
          m.fixo = null;
          m.freando = m.corre = 0;
          m.a.chifre = 0;
          m.tomb = 1;
          m.aviso = 0;
          m.dx = m.dz = 0;
          m.a.toca('tomba', .06);
          m.brecha = 2.5;
          L.treme(.35, m);
          q = 0;
        case 1:
          if (!(m.a.ct < 2.5)) {
            _context12.n = 3;
            break;
          }
          if (!q && m.a.ct > .28) {
            q = 1;
            L.treme(.35, m);
            L.fx.poeira(m.x, m.z, 14, 1.2, 1.1);
          }
          _context12.n = 2;
          return;
        case 2:
          _context12.n = 1;
          break;
        case 3:
          m.tomb = 0;
          m.brecha = 0;
          return _context12.d(_regeneratorValues(L.ate(m, 3)), 4);
        case 4:
          m.a.toca(null, .15);
          return _context12.d(_regeneratorValues(L.vive(m, 0)), 5);
        case 5:
          return _context12.a(2);
      }
    }, tomba, this);
  });
  _proto8.iaChifrudo = _regenerator().m(function iaChifrudo(m) {
    var L, J, a, lado, d, vz, _b2, y0, f, w, _p2, t, p, _i6, _arr4, h, an, s, c, q, b, par, _loop2, _ret, pt, _i7, _arr5, o;
    return _regenerator().w(function (_context14) {
      while (1) switch (_context14.n) {
        case 0:
          L = this, J = L.J, a = m.a, lado = Math.abs(difa(m.yaw, ang(m, J))), d = dst(m, J), vz = L.alfa ? 1.15 : 1;
          if (!(lado > 1.75 && d < 4.6)) {
            _context14.n = 6;
            break;
          }
          a.toca('clava', .1);
          m.aviso = .62;
          return _context14.d(_regeneratorValues(L.ate(m, .58)), 1);
        case 1:
          _b2 = 0;
          y0 = m.yaw;
        case 2:
          if (!(a.ct < .96)) {
            _context14.n = 4;
            break;
          }
          f = (a.ct - .58) / .36;
          if (!_b2 && f > .15) _b2 = L.acerta(m, 3.9 * m.esc, 1.45, 15, 10, {
            giro: Math.PI,
            alto: .8,
            sobe: 5
          });
          if (Math.random() < .6) {
            w = y0 + Math.PI - .9 + f * 1.8;
            L.fx.poeira(m.x + Math.sin(w) * 3.2, m.z + Math.cos(w) * 3.2, 1, .6);
          }
          _context14.n = 3;
          return;
        case 3:
          _context14.n = 2;
          break;
        case 4:
          m.aviso = 0;
          m.brecha = .7;
          return _context14.d(_regeneratorValues(L.ate(m, 1.43)), 5);
        case 5:
          m.yaw = y0 - 54 * G;
          a.toca(null, .001);
          a.yaw = m.yaw;
          return _context14.a(2);
        case 6:
          if (!(d < 3.6 && lado < .9 && Math.random() < .55)) {
            _context14.n = 12;
            break;
          }
          a.toca('gancho', .1);
          m.aviso = .52;
        case 7:
          if (!(a.ct < .46)) {
            _context14.n = 9;
            break;
          }
          L.vira(m, 2.2);
          _context14.n = 8;
          return;
        case 8:
          _context14.n = 7;
          break;
        case 9:
          L.empurra(m, 5);
          return _context14.d(_regeneratorValues(L.ate(m, .56)), 10);
        case 10:
          L.golpeFx(m, 'estoca', 2.6, .6);
          _p2 = {
            x: m.x + Math.sin(m.yaw) * 2.1 * m.esc,
            z: m.z + Math.cos(m.yaw) * 2.1 * m.esc
          };
          if (dst(_p2, J) < 1.35 * m.esc) L.fere(14, m, 7, {
            sobe: 7
          });
          m.aviso = 0;
          m.brecha = .6;
          return _context14.d(_regeneratorValues(L.ate(m, 1.2)), 11);
        case 11:
          a.toca(null, .12);
          return _context14.a(2);
        case 12:
          t = 0;
        case 13:
          if (!(dst(m, J) < 5.5 && t < 1.1)) {
            _context14.n = 15;
            break;
          }
          t += L.dt;
          L.vira(m, 3);
          L.move(m, m.x - J.x, m.z - J.z, 3);
          _context14.n = 14;
          return;
        case 14:
          _context14.n = 13;
          break;
        case 15:
          L.move(m, 0, 0, 0);
          a.toca('cisca', .15);
          m.aviso = 1.25;
          p = 0;
        case 16:
          if (!(a.ct < 1.08)) {
            _context14.n = 18;
            break;
          }
          L.vira(m, a.ct < .95 ? 3 : .6);
          for (_i6 = 0, _arr4 = [.34, .78]; _i6 < _arr4.length; _i6++) {
            h = _arr4[_i6];
            if (p < h && a.ct >= h) {
              p = h;
              L.fx.poeira(m.x - Math.sin(m.yaw) * .4, m.z - Math.cos(m.yaw) * .4, 6, .7, 1);
              L.fx.cubos(m.x, .2, m.z, 4, 3, L.fx.terra, .16);
            }
          }
          _context14.n = 17;
          return;
        case 17:
          _context14.n = 16;
          break;
        case 18:
          an = m.yaw, s = Math.sin(an), c = Math.cos(an);
          a.toca(null, .1);
          a.chifre = 1;
          m.corre = 1;
          m.freando = 1;
          m.aviso = 1.4;
          m.fixo = [s * 13.5 * vz, c * 13.5 * vz];
          q = 0, b = false, par = null;
          _loop2 = _regenerator().m(function _loop2() {
            var n;
            return _regenerator().w(function (_context13) {
              while (1) switch (_context13.n) {
                case 0:
                  q += L.dt;
                  m.yaw = an;
                  n = {
                    x: m.x + s * 1.9 * m.esc,
                    z: m.z + c * 1.9 * m.esc
                  };
                  if (!b && dst(n, J) < 1.25 * m.esc && J.y < 1.6 && L.fere(22, m, 4, {
                    sobe: 10
                  })) {
                    b = true;
                    a.toca('arremessa', .04);
                  }
                  par = L.mobs.find(function (o) {
                    return o != m && !o.morto && !o.tomb && dst(perto(o, n), n) < o.r + .45;
                  });
                  if (!(par || L.parede(m) || L.longe_(m))) {
                    _context13.n = 1;
                    break;
                  }
                  return _context13.a(2, 0);
                case 1:
                  if (!(b && a.ct > .3 || q > .45 && (J.x - m.x) * s + (J.z - m.z) * c < -2.4)) {
                    _context13.n = 2;
                    break;
                  }
                  return _context13.a(2, 0);
                case 2:
                  _context13.n = 3;
                  return;
                case 3:
                  return _context13.a(2);
              }
            }, _loop2);
          });
        case 19:
          if (!(q < 1.35)) {
            _context14.n = 22;
            break;
          }
          return _context14.d(_regeneratorValues(_loop2()), 20);
        case 20:
          _ret = _context14.v;
          if (!(_ret === 0)) {
            _context14.n = 21;
            break;
          }
          return _context14.a(3, 22);
        case 21:
          _context14.n = 19;
          break;
        case 22:
          m.corre = 0;
          a.chifre = 0;
          m.fixo = null;
          if (!par) {
            _context14.n = 25;
            break;
          }
          L.pausa = .1;
          L.treme(.6);
          L.hud.fala('Um derrubou o outro!');
          pt = V3(m.x + s * 2, 1.2, m.z + c * 2);
          L.fx.estrela(pt, 14, 2.4, 0xffc93a);
          L.fx.poeira(pt.x, pt.z, 14, 1.4, 1.2);
          par.vida -= 30;
          m.vida -= 30;
          for (_i7 = 0, _arr5 = [par, m]; _i7 < _arr5.length; _i7++) {
            o = _arr5[_i7];
            if (o.vida <= 0) L.mata(o, an, 3);
          }
          if (!par.morto) {
            L.solta(par);
            L.empurra(par, 7, an);
            par.ia = L.tomba(par);
          }
          if (!m.morto) {
            _context14.n = 23;
            break;
          }
          m.ia = null;
          return _context14.a(2);
        case 23:
          L.empurra(m, -3, an);
          m.ia = L.tomba(m);
          L.solta(m);
          _context14.n = 24;
          return;
        case 24:
          return _context14.a(2);
        case 25:
          if (!b) {
            _context14.n = 27;
            break;
          }
          m.freando = 0;
          m.aviso = 0;
          return _context14.d(_regeneratorValues(L.ate(m, .78)), 26);
        case 26:
          a.toca(null, .12);
          return _context14.a(2);
        case 27:
          a.toca('freia', .1);
          m.aviso = 0;
          L.empurra(m, 7, an);
          L.fx.poeira(m.x, m.z, 9, .9);
          m.brecha = 1.1;
          return _context14.d(_regeneratorValues(L.ate(m, 1.1)), 28);
        case 28:
          m.freando = 0;
          a.toca(null, .15);
        case 29:
          return _context14.a(2);
      }
    }, iaChifrudo, this);
  });
  _proto8.foge = _regenerator().m(function foge(m) {
    var L, a, J, t, an;
    return _regenerator().w(function (_context15) {
      while (1) switch (_context15.n) {
        case 0:
          L = this, a = m.a, J = L.J;
          m.vaga = 0;
          m.rende = 1;
          if (!(m.tipo == 'bandido')) {
            _context15.n = 2;
            break;
          }
          a.toca('susto', .06);
          return _context15.d(_regeneratorValues(L.esp(.3 + Math.random() * .3)), 1);
        case 1:
          L.fx.cubos(m.x, .9, m.z, 4, 2.5, [0xffd24a, 0xe0a52a, 0x8a5a34], .14);
          _context15.n = 6;
          break;
        case 2:
          if (!(m.tipo == 'soldado')) {
            _context15.n = 5;
            break;
          }
          a.toca('susto', .06);
          return _context15.d(_regeneratorValues(L.esp(.25)), 3);
        case 3:
          a.semArma = 1;
          L.fx.cubos(m.x + Math.sin(m.yaw) * .5, .9, m.z + Math.cos(m.yaw) * .5, 2, 1.5, [0x3a3f49, 0x80502a], .22);
          return _context15.d(_regeneratorValues(L.esp(.35 + Math.random() * .3)), 4);
        case 4:
          _context15.n = 6;
          break;
        case 5:
          return _context15.d(_regeneratorValues(L.esp(.2 + Math.random() * .4)), 6);
        case 6:
          a.toca(null, .1);
          t = 0;
          an = ang(J, m) + (Math.random() - .5);
        case 7:
          if (!(t < 2.6)) {
            _context15.n = 9;
            break;
          }
          t += L.dt;
          m.yaw += clamp(difa(m.yaw, an), -9 * L.dt, 9 * L.dt);
          L.move(m, Math.sin(an), Math.cos(an), 7);
          m.a.m.u.Some.value = sst(1.6, 2.5, t);
          _context15.n = 8;
          return;
        case 8:
          _context15.n = 7;
          break;
        case 9:
          m.morto = 1;
          m.sumiu = 1;
          a.m.g.visible = false;
        case 10:
          return _context15.a(2);
      }
    }, foge, this);
  });
  _proto8.quebra = function quebra(s) {
    this.S.remove(s.m);
    this.mundo.pedras.splice(this.mundo.pedras.indexOf(s), 1);
    for (var _iterator5 = _createForOfIteratorHelperLoose(s.L, true), _step5; !(_step5 = _iterator5()).done;) {
      var _step5$value = _step5.value,
        x = _step5$value[0],
        y = _step5$value[1],
        z = _step5$value[2],
        c = _step5$value[3];
      for (var i = 0; i < 3; i++) {
        var a = Math.random() * 6.28;
        this.fx.solta({
          cubo: 1,
          x: x,
          y: y,
          z: z,
          vx: Math.cos(a) * 5 * Math.random() + (x - s.x) * 2,
          vy: 2 + Math.random() * 6,
          vz: Math.sin(a) * 5 * Math.random() + (z - s.z) * 2,
          r: .25 + Math.random() * .4,
          cor: c,
          v: 1.2 + Math.random(),
          g: 20
        });
      }
    }
    this.fx.poeira(s.x, s.z, 18, 1.8, 1.3);
    this.fx.estrela(V3(s.x, 2.5, s.z), 10, 2.6);
  };
  _proto8.bate = function bate(m, dano, an, emp, op) {
    var _m$a;
    if (op === void 0) {
      op = {};
    }
    if (m.morto || m.gruda || m.oculto) return;
    var E = ESPEC[m.tipo];
    if (E && E.apanha) {
      var r = E.apanha(this, m, an, op, dano);
      if (r === true) return;
      if (typeof r == 'number') dano *= r;
      if (r === 0) {
        var q = perto(m, this.J),
          _p3 = V3(q.x - Math.sin(an) * m.r * .7, m.y + m.alto + 1.1 * m.esc, q.z - Math.cos(an) * m.r * .7);
        this.fx.estrela(_p3, 6, .7, 0xb9c4cc);
        this.hud.num(_p3, 'Duro!', 'duro');
        m.a.tranco(0, 2);
        return;
      }
    }
    var F = m.F,
      cr = m.brecha > 0 || m.voo,
      fr = m.tipo == 'chifrudo' && !m.tomb && Math.abs(difa(an + Math.PI, m.yaw)) < .85,
      duro = fr && !op.exp,
      d = dano * (duro ? .25 : cr ? 2 : 1),
      alt = m.baixo ? 1.5 : Math.min(m.F.alt * .55, 1.7),
      q0 = perto(m, this.J),
      p = V3(q0.x - Math.sin(an) * m.r * .7, m.y + m.alto + alt, q0.z - Math.cos(an) * m.r * .7);
    m.vida -= d;
    m.fl = 1;
    _callSpread((_m$a = m.a).tranco, _m$a, function () {
      var r = an - m.yaw,
        k = (m.tipo == 'tiranossauro' ? 2.4 : F.pesado ? 3 : 5) * (cr ? 1.5 : 1);
      return [Math.sin(r) * k, Math.cos(r) * k];
    }());
    if (duro) {
      this.fx.estrela(p, 6, .7, 0xb9c4cc);
      this.fx.cubos(p.x, p.y, p.z, 3, 3, [0xb9c4cc, 0x8f9aa2], .1);
    } else this.fx.estrela(p, cr ? 11 : 7, cr ? 1.5 : .95, cr ? 0xffc93a : 0xfff3b0);
    this.hud.num(p.clone().add(V3(0, .5, 0)), duro ? 'Duro!' : Math.round(d), duro ? 'duro' : cr ? 'brecha' : '');
    if (this.J.preso == m) return;
    if (m.brilha && !op.exp) {
      m.ia = null;
      this.solta(m);
      m.a.toca('morte', .05);
      m.kx = Math.sin(an) * 15;
      m.kz = Math.cos(an) * 15;
      m.y = .05;
      m.vy = 4.5;
      m.gr = 18;
      m.fixo = null;
      m.bomba = 1;
      this.lento = .25;
      return;
    }
    if (m.vida <= 0) return this.mata(m, an, emp);
    if (m.tipo == 'chifrudo') {
      if (m.manso) this.acorda();
      m.kx += Math.sin(an) * .8;
      m.kz += Math.cos(an) * .8;
      if (m.freando && !fr && !m.tomb) {
        this.hud.fala('Tombou!');
        this.solta(m);
        m.ia = this.tomba(m);
      }
      return;
    }
    if (m.tipo == 'tiranossauro') {
      m.kx += Math.sin(an) * .6;
      m.kz += Math.cos(an) * .6;
      return;
    }
    if (F.firme) {
      m.kx += Math.sin(an) * .9;
      m.kz += Math.cos(an) * .9;
      if (E.sentiu) E.sentiu(this, m, an, op);
      return;
    }
    m.kx = Math.sin(an) * emp;
    m.kz = Math.cos(an) * emp;
    if (m.rende) return;
    m.alto0 = undefined;
    if (this.J.preso == m) this.J.preso = null;
    this.solta(m);
    m.fixo = null;
    m.voo = 0;
    if (m.y > 0) m.gr = 20;
    m.ia = this.cambaleia(m, op.forte);
    if (op.forte) {
      m.lanca = .5;
      m.y = .05;
      m.vy = 4;
      m.gr = 18;
    }
    if (E) {
      m.corre = 0;
      if (E.sentiu) E.sentiu(this, m, an, op);
      this.larga(m);
    }
  };
  _proto8.larga = function larga(m) {
    m.tk = null;
    m.muda = m.fogueira = m.carga = m.roleta = m.parede = m.enx = m.come = 0;
  };
  _proto8.cambaleia = _regenerator().m(function cambaleia(m, forte) {
    var L, a;
    return _regenerator().w(function (_context16) {
      while (1) switch (_context16.n) {
        case 0:
          L = this, a = m.a;
          a.toca(null, .06);
          L.move(m, 0, 0, 0);
          if (!(forte && a.CL.capota)) {
            _context16.n = 2;
            break;
          }
          a.toca('capota', .05);
          m.brecha = 1.1;
          return _context16.d(_regeneratorValues(L.ate(m, 1.95)), 1);
        case 1:
          a.toca(null, .1);
          _context16.n = 3;
          break;
        case 2:
          return _context16.d(_regeneratorValues(L.esp(forte ? .8 : .38)), 3);
        case 3:
          if (!m.foge) {
            _context16.n = 5;
            break;
          }
          return _context16.d(_regeneratorValues(L.foge(m)), 4);
        case 4:
          return _context16.a(2);
        case 5:
          m.pronto = 1;
          return _context16.d(_regeneratorValues(L.vive(m, 0)), 6);
        case 6:
          return _context16.a(2);
      }
    }, cambaleia, this);
  });
  _proto8.mata = function mata(m, an, emp) {
    this.larga(m);
    if (ESPEC[m.tipo] && ESPEC[m.tipo].mata && ESPEC[m.tipo].mata(this, m, an)) return;
    if (this.J.preso == m) this.J.preso = null;
    m.morto = 1;
    m.ia = null;
    m.fixo = null;
    m.aviso = 0;
    m.brecha = 0;
    m.tonto = 0;
    m.dx = m.dz = 0;
    var T = m.tipo == 'tiranossauro' || m.F.pesado || m.F.firme;
    m.freando = m.corre = 0;
    m.a.chifre = 0;
    if (!T) {
      m.yaw = an + Math.PI;
      m.kx = Math.sin(an) * emp * 1.3;
      m.kz = Math.cos(an) * emp * 1.3;
    }
    m.a.toca('morte', .06);
    m.a.morto = 1;
    m.tm = 0;
    this.pausa = .07;
    this.contaMorte(m);
  };
  _proto8.contaMorte = function contaMorte(m) {
    var _this7 = this;
    var viv = this.mobs.filter(function (o) {
      return !o.morto;
    });
    var cor = 0x7fe3ff;
    for (var i = 0; i < (m.tipo == 'tiranossauro' ? 16 : m.chefe || m.F.pesado || m.F.firme ? 8 : 4); i++) {
      var s = new THREE.Mesh(this.gBola, new THREE.MeshBasicMaterial({
        color: i % 3 ? cor : 0xffffff
      }));
      var a = Math.random() * 6.28;
      this.S.add(s);
      this.almas.push({
        m: s,
        p: V3(m.x, .8 + Math.random() * m.F.alt * .5, m.z),
        v: V3(Math.cos(a) * 3, 3 + Math.random() * 3, Math.sin(a) * 3),
        t: -Math.random() * .3,
        val: m.tipo == 'tiranossauro' ? 5 : 3.2,
        r: .09 + Math.random() * .07
      });
    }
    if (m.nobre) {
      if (!viv.length) {
        this.fim = {
          t: -.6
        };
        this.lento = .55;
      }
      return;
    }
    if (m.chefe && viv.length) {
      viv.forEach(function (o) {
        o.foge = 1;
        if (o.a.cl == null || o.vaga == 0) {
          o.ia = _this7.foge(o);
        }
      });
      if (m.tipo == 'bandido') this.fx.cubos(m.x, .9, m.z, 16, 5, [0xffd24a, 0xe0a52a, 0x8a5a34], .16);
      this.hud.fala({
        raptor: 'O chefe caiu! O bando fugiu.',
        bandido: 'O chefe caiu! Largaram o saque e correram.'
      }[m.tipo] || ESPEC[m.tipo] && ESPEC[m.tipo].fim || 'Sargento derrotado! Os recrutas se renderam.');
      this.fim = {
        t: -1.6
      };
      this.lento = .5;
    } else if (!viv.length) {
      this.fim = {
        t: -.6
      };
      this.lento = .55;
    }
  };
  _proto8.golpe = function golpe(k) {
    var J = this.J;
    if (J.morto || J.esq > 0 || J.dor > 0 || this.fim && this.fim.perdeu) return;
    if (J.gol && J.gol.t < J.gol.dur * .62) {
      J.fila = k;
      return;
    }
    J.fila = null;
    var viv = this.mobs.filter(function (m) {
      return !m.morto && !m.oculto && m.alto < 2.1;
    });
    var al = null,
      b = 1e9;
    for (var _iterator6 = _createForOfIteratorHelperLoose(viv, true), _step6; !(_step6 = _iterator6()).done;) {
      var m = _step6.value;
      var q = perto(m, J),
        d = dst(q, J) - m.r,
        a = Math.abs(difa(J.vel > 1 ? Math.atan2(J.ix, J.iz) : J.yaw, ang(J, q)));
      if (d < 4.2 && d + a * 1.1 < b) {
        b = d + a * 1.1;
        al = m;
      }
    }
    var gr = this.extras.find(function (e) {
      return e.tipo == 'granada' && Math.hypot(e.x - J.x, e.z - J.z) < 2.9;
    });
    if (gr) al = null;
    if (J.ct <= 0) J.comb = 0;
    var c = k == 'f' ? 4 : J.comb % 4;
    if (k != 'f') J.comb++;
    var dur = [.30, .30, .34, .50, .58][c];
    J.gol = {
      k: c,
      t: 0,
      dur: dur,
      hit: [.36, .36, .38, .46, .50][c],
      al: al,
      gr: gr,
      feito: 0
    };
    J.ct = dur + .45;
    var qa = al && perto(al, J);
    if (al) J.yaw = ang(J, qa);
    if (gr) J.yaw = Math.atan2(gr.x - J.x, gr.z - J.z);
    var dd = al ? clamp(dst(qa, J) - al.r - .95, -.2, 3.2) : .5;
    J.vx = Math.sin(J.yaw) * dd * 9;
    J.vz = Math.cos(J.yaw) * dd * 9;
  };
  _proto8.aplica = function aplica(g) {
    var J = this.J,
      c = g.k,
      dano = [8, 8, 9, 17, 22][c];
    if (g.gr || this.extras.some(function (e) {
      return e.tipo == 'granada';
    })) {
      for (var _iterator7 = _createForOfIteratorHelperLoose(this.extras, true), _step7; !(_step7 = _iterator7()).done;) {
        var e = _step7.value;
        if (e.tipo == 'granada' && !e.volta && Math.hypot(e.x - J.x, e.z - J.z) < 3) {
          var o = e.de && !e.de.morto ? e.de : this.mobs.find(function (m) {
            return !m.morto;
          });
          if (o) {
            var T = .5;
            e.vx = (o.x - e.x) / T;
            e.vz = (o.z - e.z) / T;
            e.vy = (.8 - e.y + e.g * T * T / 2) / T;
            e.volta = 1;
            e.pav = 9;
            e.t = 0;
            this.fx.estrela(V3(e.x, e.y + .3, e.z), 10, 1.4, 0xffc93a);
            this.pausa = .07;
            this.hud.fala('Devolvida!');
          }
        }
      }
    }
    for (var _iterator8 = _createForOfIteratorHelperLoose(this.extras, true), _step8; !(_step8 = _iterator8()).done;) {
      var _e = _step8.value;
      if (_e.rebate && !_e.volta && Math.hypot(_e.x - J.x, _e.z - J.z) < 2.6 && Math.abs(difa(J.yaw, ang(J, _e))) < 1.3) {
        var _o2 = _e.dono && !_e.dono.morto ? _e.dono : this.vivos()[0],
          v = Math.hypot(_e.vx, _e.vz) * 1.35;
        if (_o2) {
          var w = ang(_e, _o2);
          _e.vx = Math.sin(w) * v;
          _e.vz = Math.cos(w) * v;
          _e.vy = _e.g0 || 0;
          _e.volta = 1;
          _e.t = 0;
          this.fx.estrela(V3(_e.x, _e.y, _e.z), 10, 1.4, 0xffc93a);
          this.pausa = .07;
          this.hud.fala('Devolvida!');
        }
      }
      if (_e.apanha && dst(_e, J) - (_e.r || .5) < 1.6 && Math.abs(difa(J.yaw, ang(J, _e))) < 1.3) _e.apanha(c, _e);
    }
    var n = 0;
    for (var _iterator9 = _createForOfIteratorHelperLoose(this.mobs, true), _step9; !(_step9 = _iterator9()).done;) {
      var m = _step9.value;
      if (m.morto || m.oculto || m.alto > 2.1) continue;
      var q = perto(m, J),
        d = dst(q, J) - m.r,
        a = Math.abs(difa(J.yaw, ang(J, q)));
      if (d < (c > 2 ? 1.9 : 1.6) && a < (c > 2 ? 1.3 : 1.0) + (m.r > 1 || m.F.pesado ? .5 : 0)) {
        this.bate(m, dano, J.yaw, [2.5, 2.5, 3.5, 9, 13][c], {
          forte: c > 2
        });
        n++;
      }
    }
    if (n) {
      this.pausa = Math.max(this.pausa, [.035, .035, .045, .08, .10][c]);
      this.treme([.05, .05, .07, .2, .28][c]);
    }
  };
  _proto8.esquiva = function esquiva() {
    var J = this.J;
    if (J.trava > 0 || J.morto || J.esq > 0 || J.dor > .12) return;
    var x = J.ix,
      z = J.iz;
    if (Math.hypot(x, z) < .1) {
      x = -Math.sin(J.yaw);
      z = -Math.cos(J.yaw);
    }
    var l = Math.hypot(x, z);
    J.ix = x / l;
    J.iz = z / l;
    J.esq = .34;
    J.inv = Math.max(J.inv, .36);
    J.gol = null;
    J.fila = null;
    J.yaw = Math.atan2(J.ix, J.iz);
    this.fx.poeira(J.x, J.z, 4, .4);
  };
  _proto8.pula = function pula() {
    var J = this.J;
    if (J.y <= 0 && !J.morto && !J.preso) {
      J.vy = 7.4;
      J.y = .02;
      this.fx.poeira(J.x, J.z, 3, .3);
    }
  };
  _proto8.piloto = function piloto() {
    var J = this.J,
      B = this.bot;
    var ix = 0,
      iz = 0;
    B.t -= this.dt;
    var viv = this.mobs.filter(function (m) {
      return !m.morto && !m.rende && !m.oculto;
    });
    if (J.morto) return [0, 0];
    for (var _iterator0 = _createForOfIteratorHelperLoose(this.extras, true), _step0; !(_step0 = _iterator0()).done;) {
      var e = _step0.value;
      if (e.zona && e.t < e.zona + .1 && dst(e, J) < e.r + .6) {
        var _w3 = ang(e, J);
        if (e.zona - e.t < .22 && B.t < 0) {
          J.ix = Math.sin(_w3);
          J.iz = Math.cos(_w3);
          this.esquiva();
          B.t = .5;
        }
        return [Math.sin(_w3), Math.cos(_w3)];
      }
      if (e.perigo && !e.volta && Math.hypot(e.x - J.x, e.z - J.z) < 3.2 && e.y < 2.6) {
        if (e.rebate && Math.random() < .6) {
          this.golpe('n');
          return [0, 0];
        }
        if (B.t < 0) {
          var l = Math.hypot(e.vx, e.vz) || 1,
            _s3 = lado1();
          J.ix = e.vz / l * _s3;
          J.iz = -e.vx / l * _s3;
          this.esquiva();
          B.t = .7;
          return [J.ix, J.iz];
        }
      }
    }
    if (this.E && this.E.piloto) {
      var r = this.E.piloto(this, J, viv, B);
      if (r) return r;
    }
    if (!viv.length) return [0, 0];
    if (J.preso) {
      if ((B.pr = (B.pr || 0) + this.dt) > .5) {
        this.esquiva();
        B.pr = 0;
      }
      return [0, 0];
    }
    B.pr = 0;
    for (var _iterator1 = _createForOfIteratorHelperLoose(this.extras, true), _step1; !(_step1 = _iterator1()).done;) {
      var _e2 = _step1.value;
      if (_e2.tipo == 'onda' && Math.abs(dst(_e2, J) - _e2.r - 1.5) < .8 && dst(_e2, J) > _e2.r) this.pula();
      if (_e2.tipo == 'granada' && !_e2.volta && _e2.t > .45 && Math.hypot(_e2.x - J.x, _e2.z - J.z) < 2.7) {
        this.golpe('n');
        return [0, 0];
      }
      if (_e2.tipo == 'bala' && Math.hypot(_e2.x - J.x, _e2.z - J.z) < 3 && B.t < 0) {
        ix = _e2.vz;
        iz = -_e2.vx;
        var _l = Math.hypot(ix, iz);
        J.ix = ix / _l;
        J.iz = iz / _l;
        this.esquiva();
        B.t = .7;
        return [ix / _l, iz / _l];
      }
    }
    var per = viv.find(function (m) {
      return m.aviso > 0 && m.aviso < 5 && !m.brilha && (m.corre && dst(m, J) < 5.5 || m.voo && m.a.ct > .10 || !m.corre && !m.voo && !m.longe && m.aviso < .24 && dst(m, J) < (m.tipo == 'tiranossauro' ? 7 : m.F.pesado || m.a.cn == 'areia' ? 4.2 : m.alc) && m.a.cn != 'mira' && m.a.cn != 'agacha' && m.a.cn != 'raspa' && m.a.cn != 'espreita' && m.a.cn != 'cisca' && m.a.cn != 'granada');
    });
    if (per && B.t < 0) {
      var a = ang(per, J) + (Math.random() < .5 ? 1.45 : -1.45);
      J.ix = Math.sin(a);
      J.iz = Math.cos(a);
      this.esquiva();
      B.t = .5;
      return [J.ix, J.iz];
    }
    var pri = function pri(m) {
      return dst(m, J) - (m.brecha > 0 ? 7 : 0) - (m.brilha ? 6 : 0) - (m.chefe ? 1.5 : 0) + (m.alto > 2.1 ? 20 : 0) + (m.aviso > 0 && m.brecha <= 0 && !m.brilha ? 3 : 0);
    };
    var al = viv.slice().sort(function (a, b) {
        return pri(a) - pri(b);
      })[0],
      qa = perto(al, J),
      d = dst(qa, J) - al.r;
    if (al.tipo == 'chifrudo') {
      var c = viv.find(function (m) {
          return m.a.cn == 'cisca' && m.vaga;
        }),
        o = c && viv.find(function (m) {
          return m != c && !m.tomb;
        });
      if (o) {
        var w = ang(c, o),
          t = {
            x: o.x - Math.sin(w) * 2.6,
            z: o.z - Math.cos(w) * 2.6
          };
        return dst(t, J) > .4 ? [t.x - J.x, t.z - J.z] : [0, 0];
      }
      if (c && !o) return dst(c, J) < 5 ? [J.x - c.x, J.z - c.z] : [0, 0];
      if (!al.tomb && Math.abs(difa(al.yaw, ang(al, J))) < 1.0) {
        var s = difa(al.yaw, ang(al, J)) < 0 ? -1.5 : 1.5,
          _w = al.yaw + s,
          _t = {
            x: al.x + Math.sin(_w) * 2.4,
            z: al.z + Math.cos(_w) * 2.4
          };
        return [_t.x - J.x, _t.z - J.z];
      }
    }
    if (al.tipo == 'tiranossauro' && al.a.cn == 'raspa' && this.mundo.pedras.length) {
      var _s2 = this.mundo.pedras.slice().sort(function (a, b) {
          return dst(a, J) - dst(b, J);
        })[0],
        _w2 = Math.atan2(al.x - _s2.x, al.z - _s2.z),
        _t2 = {
          x: _s2.x + Math.sin(_w2) * (_s2.r + 1.6),
          z: _s2.z + Math.cos(_w2) * (_s2.r + 1.6)
        };
      return dst(_t2, J) > .4 ? [_t2.x - J.x, _t2.z - J.z] : [0, 0];
    }
    if (al.tipo == 'tiranossauro' && al.aviso > 0 && al.brecha <= 0) {
      return d < 3.4 ? [J.x - al.x, J.z - al.z] : [0, 0];
    }
    if (al.alto > 2.1) return d < 4 ? [0, 0] : [qa.x - J.x, qa.z - J.z];
    if (d > 1.7) return [qa.x - J.x, qa.z - J.z];
    if (!J.gol || J.gol.t > J.gol.dur * .7) this.golpe(J.comb % 4 == 3 && Math.random() < .5 || al.brilha ? 'f' : 'n');
    return [0, 0];
  };
  _proto8.passa = function passa(dt0) {
    var _this8 = this;
    this.tt += dt0;
    if (this.pausa > 0) {
      this.pausa -= dt0;
      dt0 *= .06;
    }
    if (this.lento > 0) {
      this.lento -= dt0;
      dt0 *= .35;
    }
    var dt = this.dt = dt0,
      J = this.J,
      T = this.tec,
      fx = this.fx;
    var ix = 0,
      iz = 0;
    if (this.auto) {
      var _this$piloto = this.piloto();
      ix = _this$piloto[0];
      iz = _this$piloto[1];
    } else {
      var f = (T.w ? 1 : 0) - (T.s ? 1 : 0) + (T.jy || 0),
        _l2 = (T.a ? 1 : 0) - (T.d ? 1 : 0) - (T.jx || 0);
      ix = -Math.sin(this.cy) * f - Math.cos(this.cy) * _l2;
      iz = -Math.cos(this.cy) * f + Math.sin(this.cy) * _l2;
    }
    var l = Math.hypot(ix, iz);
    if (l > .1) {
      ix /= Math.max(l, 1);
      iz /= Math.max(l, 1);
      if (l > 1) l = 1;
      if (this.auto) {
        l = Math.hypot(ix, iz);
        ix /= l;
        iz /= l;
      }
    }
    if (J.areia > 0 && Math.random() < dt * 26) {
      var a = Math.random() * 6.28;
      fx.solta({
        x: J.x + Math.cos(a) * .3,
        y: J.y + 1.5 + Math.random() * .4,
        z: J.z + Math.sin(a) * .3,
        vx: Math.cos(a) * .8,
        vy: .3,
        vz: Math.sin(a) * .8,
        r: .13,
        cor: fx.po,
        v: .4,
        cresce: 1.3
      });
    }
    for (var _i8 = 0, _arr6 = ['inv', 'esq', 'dor', 'ct', 'areia', 'lento', 'trava']; _i8 < _arr6.length; _i8++) {
      var k = _arr6[_i8];
      J[k] = Math.max(0, J[k] - dt);
    }
    var livre = !J.gol && J.esq <= 0 && J.dor <= 0 && !J.morto;
    if (J.esq > 0) {
      J.x += J.ix * 12.5 * dt;
      J.z += J.iz * 12.5 * dt;
      J.vel = 0;
    } else {
      if (Math.hypot(ix, iz) > .1) {
        J.ix = ix;
        J.iz = iz;
      }
      var v = livre ? J.preso ? 2.2 : J.trava > 0 ? 0 : J.areia > 0 ? 2.6 : J.lento > 0 ? 3 : 6.2 : 0;
      J.vel = lerp(J.vel, Math.hypot(ix, iz) * v, 1 - Math.exp(-dt * 16));
      if (livre) {
        J.x += ix * v * dt;
        J.z += iz * v * dt;
        if (Math.hypot(ix, iz) > .1) J.yaw += difa(J.yaw, Math.atan2(ix, iz)) * (1 - Math.exp(-dt * 16));
      }
    }
    J.x += J.vx * dt;
    J.z += J.vz * dt;
    var at = Math.exp(-dt * (J.gol ? 9 : 6));
    J.vx *= at;
    J.vz *= at;
    if (J.y > 0 || J.vy > 0) {
      J.y += J.vy * dt;
      J.vy -= 20 * dt;
      if (J.y <= 0) {
        J.y = 0;
        J.vy = 0;
      }
    }
    if (J.gol) {
      var g = J.gol;
      g.t += dt;
      if (!g.feito && g.t >= g.dur * g.hit) {
        g.feito = 1;
        this.aplica(g);
      }
      if (J.fila && g.t > g.dur * .62) {
        var _k2 = J.fila;
        this.golpe(_k2);
      } else if (g.t >= g.dur) J.gol = null;
    }
    var RJ = Math.hypot(J.x, J.z);
    if (RJ > 29) {
      J.x *= 29 / RJ;
      J.z *= 29 / RJ;
    }
    for (var _iterator10 = _createForOfIteratorHelperLoose(this.mundo.pedras, true), _step10; !(_step10 = _iterator10()).done;) {
      var s = _step10.value;
      var d = Math.hypot(J.x - s.x, J.z - s.z),
        R = s.r + .4;
      if (d < R) {
        J.x = s.x + (J.x - s.x) / d * R;
        J.z = s.z + (J.z - s.z) / d * R;
      }
    }
    this.resp -= dt;
    var viv = this.mobs.filter(function (m) {
      return !m.morto;
    });
    for (var _iterator11 = _createForOfIteratorHelperLoose(viv, true), _step11; !(_step11 = _iterator11()).done;) {
      var m = _step11.value;
      m.desc -= dt;
    }
    if (this.resp < 0 && !this.fim && !J.morto) {
      var _at = viv.filter(function (m) {
        return m.vaga;
      }).length;
      if (_at < this.vagas) {
        var c = viv.filter(function (m) {
          return Math.abs(difa(_this8.cy, ang(J, m))) > .7 && m.pronto && !m.vaga && !m.foge && m.desc < 0 && m.ia;
        }).sort(function (a, b) {
          return dst(a, J) - dst(b, J);
        });
        if (c.length) {
          c[Math.floor(Math.random() * Math.min(2, c.length))].vaga = 1;
          this.resp = this.alfa ? .3 : .65;
        }
      }
    }
    for (var _iterator12 = _createForOfIteratorHelperLoose(this.mobs, true), _step12; !(_step12 = _iterator12()).done;) {
      var _m = _step12.value;
      if (_m.sumiu) continue;
      _m.dx = _m.dz = 0;
      this.agora = _m;
      if (_m.ia) _m.ia.next();
      this.agora = null;
      for (var _i9 = 0, _arr7 = ['brecha', 'aviso']; _i9 < _arr7.length; _i9++) {
        var _k3 = _arr7[_i9];
        if (_m[_k3] > 0) _m[_k3] = Math.max(_m[_k3] - dt, _k3 == 'aviso' && _m.brilha ? 9 : 0);
      }
      if (_m.fixo) {
        _m.dx = _m.fixo[0];
        _m.dz = _m.fixo[1];
      }
      _m.x += (_m.dx + _m.kx) * dt;
      _m.z += (_m.dz + _m.kz) * dt;
      var kk = Math.exp(-dt * (_m.y > 0 ? 1.5 : 6));
      _m.kx *= kk;
      _m.kz *= kk;
      if (_m.y > 0 && !_m.gruda) {
        _m.y += _m.vy * dt;
        _m.vy -= _m.gr * dt;
        if (_m.y <= 0) {
          _m.y = 0;
          if (_m.bomba) {
            this.boom(_m);
            continue;
          }
          if (_m.lanca) this.fx.poeira(_m.x, _m.z, 5, .5);
        }
      }
      if (_m.lanca > 0) {
        _m.lanca -= dt;
        for (var _iterator13 = _createForOfIteratorHelperLoose(this.mobs, true), _step13; !(_step13 = _iterator13()).done;) {
          var o = _step13.value;
          if (o != _m && !o.morto && o.tipo != 'tiranossauro' && dst(o, _m) < 1.1) {
            _m.lanca = 0;
            this.bate(o, 12, Math.atan2(_m.kx, _m.kz), 7);
            break;
          }
        }
      }
      if (_m.bomba) {
        for (var _iterator14 = _createForOfIteratorHelperLoose(this.mobs, true), _step14; !(_step14 = _iterator14()).done;) {
          var _o3 = _step14.value;
          if (_o3 != _m && !_o3.morto && dst(_o3, _m) < 1.15) {
            this.boom(_m);
            break;
          }
        }
      }
      if (_m.sumiu) continue;
      var _R2 = Math.hypot(_m.x, _m.z);
      if (_R2 > 29.5 && !_m.rende) {
        _m.x *= 29.5 / _R2;
        _m.z *= 29.5 / _R2;
      }
      if (!_m.corre) {
        for (var _iterator15 = _createForOfIteratorHelperLoose(this.mundo.pedras, true), _step15; !(_step15 = _iterator15()).done;) {
          var _s4 = _step15.value;
          var _d2 = Math.hypot(_m.x - _s4.x, _m.z - _s4.z),
            Q = _s4.r + _m.r * .8;
          if (_d2 < Q) {
            _m.x = _s4.x + (_m.x - _s4.x) / _d2 * Q;
            _m.z = _s4.z + (_m.z - _s4.z) / _d2 * Q;
          }
        }
      }
      if (!_m.morto && !_m.gruda && !_m.voo && !_m.oculto && _m.alto < 1.6 && J.preso != _m) {
        var q = perto(_m, J),
          _d3 = dst(q, J),
          _Q = _m.r + .32;
        if (_d3 < _Q && J.esq <= 0 && J.y < 1) {
          var _a2 = ang(q, J),
            e = _Q - _d3;
          if (_m.r > 1 || _m.F.pesado) {
            J.x += Math.sin(_a2) * e;
            J.z += Math.cos(_a2) * e;
          } else {
            _m.x -= Math.sin(_a2) * e;
            _m.z -= Math.cos(_a2) * e;
          }
        }
        for (var _iterator16 = _createForOfIteratorHelperLoose(this.mobs, true), _step16; !(_step16 = _iterator16()).done;) {
          var _o4 = _step16.value;
          if (_o4 != _m && !_o4.morto && !_o4.oculto && !_m.corre && !_o4.corre) {
            var _e3 = _m.r + _o4.r - dst(_o4, _m);
            if (_e3 > 0) {
              var _a3 = ang(_o4, _m);
              _m.x += Math.sin(_a3) * _e3 * .5;
              _m.z += Math.cos(_a3) * _e3 * .5;
            }
          }
        }
      }
      var _a4 = _m.a,
        _c = Math.cos(_m.yaw),
        _s5 = Math.sin(_m.yaw),
        esc = _m.esc;
      _a4.vel = Math.hypot(_m.dx, _m.dz) / esc;
      _a4.mov = [(_m.dx * _c - _m.dz * _s5) / esc, (_m.dx * _s5 + _m.dz * _c) / esc];
      _a4.olha = difa(_m.yaw, ang(_m, J));
      _m.alto += ((_m.alto0 === undefined ? _m.morto ? 0 : _m.F.voa || 0 : _m.alto0) - _m.alto) * (1 - Math.exp(-dt * (_m.morto ? 9 : _m.altoV || 5)));
      if (ESPEC[_m.tipo] && ESPEC[_m.tipo].quadro && !_m.morto) {
        this.agora = _m;
        ESPEC[_m.tipo].quadro(this, _m, dt);
        this.agora = null;
      }
      var _g = _a4.m.g;
      _g.position.set(_m.x, _m.y + _m.alto, _m.z);
      _g.rotation.y = _m.yaw;
      _a4.passa(dt);
      var u = _a4.m.u;
      _m.fl = Math.max(0, (_m.fl || 0) - dt0 * 9);
      u.Branco.value = _m.fl > .45 ? .5 : 0;
      var av = _m.brilha ? .55 + .45 * Math.sin(this.tt * (_m.gruda ? 40 : 18)) : _m.aviso > 0 ? .45 * sst(0, .12, _m.aviso) : 0;
      u.AvisoF.value = lerp(u.AvisoF.value, av, _m.brilha ? 1 : .3);
      u.Aviso.value.set(_m.brilha ? 0xffb52e : 0xff4a22);
      if (_m.tonto || _m.brecha > .3 && _m.tipo != 'tiranossauro') {
        _m.ts = (_m.ts || 0) - dt;
        if (_m.ts < 0) {
          var _a4$m;
          _m.ts = .16;
          var p = _callSpread((_a4$m = _a4.m).ponto, _a4$m, ['cabeca'].concat(_a4.m.o.cabeca.p.toArray())),
            _w4 = this.tt * 7;
          p.x += Math.cos(_w4) * _m.r * .7;
          p.z += Math.sin(_w4) * _m.r * .7;
          p.y += _m.F.alt * .18;
          this.fx.solta({
            x: p.x,
            y: p.y,
            z: p.z,
            vx: 0,
            vy: .3,
            vz: 0,
            r: .07 * (_m.tipo == 'tiranossauro' ? 3 : 1.2),
            cor: 0xffe14a,
            v: .4
          });
        }
      }
      if (_m.morto) {
        var _b3 = _m.tm;
        _m.tm += dt;
        var _q = _m.tipo == 'tiranossauro' ? 1.05 : .38;
        if (_b3 < _q && _m.tm >= _q) {
          this.fx.poeira(_m.x, _m.z, _m.r > 1 ? 24 : 7, _m.r > 1 ? 2.4 : .7);
          this.treme(_m.r > 1 ? .8 : .1, _m);
        }
        var _f3 = _m.tipo == 'tiranossauro' ? 2.4 : 1.2;
        u.Some.value = sst(_f3, _f3 + .9, _m.tm);
        if (_m.tm > _f3 + 1) {
          _m.sumiu = 1;
          _g.visible = false;
        }
      }
    }
    this.extras = this.extras.filter(function (e) {
      return _this8.extra(e, dt);
    });
    this.almas = this.almas.filter(function (o) {
      o.t += dt;
      if (o.t < .55) {
        o.v.y -= 9 * dt;
        o.p.addScaledVector(o.v, dt);
        if (o.p.y < .15) {
          o.p.y = .15;
          o.v.y *= -.4;
          o.v.x *= .7;
          o.v.z *= .7;
        }
      } else {
        var d = V3(J.x, J.y + 1, J.z).sub(o.p),
          _l3 = d.length(),
          _v = 4 + (o.t - .55) * 26;
        if (_l3 < .4 || o.t > 4) {
          _this8.S.remove(o.m);
          _this8.poder += o.val;
          J.vida = Math.min(100, J.vida + 1.5);
          _this8.bon.fl2 = 1;
          if (_this8.poder >= 100) {
            _this8.poder -= 100;
            _this8.nivel++;
            _this8.hud.fala('Subiu de nível!');
            _this8.fx.estrela(V3(J.x, 1.1, J.z), 14, 2.4, 0x7fe3ff, .4);
          }
          return false;
        }
        o.p.addScaledVector(d, Math.min(1, _v * dt / _l3));
      }
      o.m.position.copy(o.p);
      o.m.scale.setScalar(o.r * (1 + .25 * Math.sin(_this8.tt * 20 + o.r * 90)));
      return true;
    });
    var b = this.bon;
    b.g.position.set(J.x, J.y, J.z);
    b.g.rotation.set(0, J.yaw, 0);
    if (J.esq > 0) {
      var _f2 = 1 - J.esq / .34;
      b.g.rotation.order = 'YXZ';
      b.g.rotation.x = _f2 * 6.283;
      b.g.position.y += .9 * Math.sin(_f2 * 3.14) * .5;
      var w = _f2 * 6.283;
      b.g.position.x += Math.sin(J.yaw) * -.8 * Math.sin(w);
      b.g.position.z += Math.cos(J.yaw) * -.8 * Math.sin(w);
      b.g.position.y += .8 * (1 - Math.cos(w)) * .5;
    }
    if (J.caiu) {
      J.q = Math.min(1, (J.q || 0) + dt * 2.6);
      b.g.rotation.order = 'YXZ';
      b.g.rotation.x = -1.5 * J.q * J.q;
      b.g.position.y = J.y + .14 * J.q;
    }
    b.passa(dt, J);
    b.fl = Math.max(0, (b.fl || 0) - dt0 * 7);
    b.flash(b.fl > .4 ? .8 : J.inv > 0 && J.dor <= 0 && J.esq <= 0 && Math.sin(this.tt * 40) > .3 ? .3 : 0);
    b.som.position.set(J.x, .015, J.z);
    b.som.scale.setScalar(1 - Math.min(J.y * .2, .6));
    fx.passa(dt, this.cam);
    this.camera(dt0);
    if (this.fim) {
      this.fim.t += dt0;
      if (!this.fim.dito && this.fim.t > .5) {
        this.fim.dito = 1;
        this.hud.acabou(this.fim.perdeu);
      }
      if (this.auto && this.fim.t > 4.5) {
        this.hud.proxima();
      }
    }
  };
  _proto8.extra = function extra(e, dt) {
    var _this9 = this;
    var J = this.J,
      S = this.S,
      fora = function fora() {
        if (e.m) {
          {
            S.remove(e.m);
            e.m.dispose && e.m.dispose();
          }
          e.m.material && e.m.material.dispose();
        }
        return false;
      };
    e.t += dt;
    if (e.f) return e.f(dt, e) || fora();
    if (e.tipo == 'onda') {
      if (!e.fo) {
        e.fo = 1;
        var V = this.vis(e.dono);
        var _loop3 = function _loop3() {
          var _arr8$_i = _arr8[_i0],
            k = _arr8$_i[0],
            h = _arr8$_i[1];
          for (var i = 0; i < 4; i++) _this9.fx.folha({
            forma: 'arco',
            est: k == 1 ? V.e : 'areia',
            c: k == 1 ? V.c : [_this9.fx.po, _this9.fx.terra[0]],
            x: e.x,
            z: e.z,
            v: 9,
            fase: .3,
            p: [i * 1.571, i * 1.571 + 2.7, .7],
            segue: function segue(q) {
              q.y = .12 + .22 * h;
              q.fase = .33;
              q.s[0] = q.s[1] = q.s[2] = e.r * k + .3;
              q.p[2] = Math.max(.35, 1 - 1.1 / (e.r + .3));
              q.op = 1.1 - e.r / e.max * .7;
              if (e.r >= e.max) q.acaba = 1;
            }
          });
        };
        for (var _i0 = 0, _arr8 = [[1, .9], [.86, .6]]; _i0 < _arr8.length; _i0++) {
          _loop3();
        }
      }
      e.r += e.v * dt;
      e.p += e.v * dt;
      if (e.p > .8) {
        e.p = 0;
        var n = Math.ceil(e.r * 3.6);
        for (var i = 0; i < n; i++) {
          var a = i / n * 6.283 + e.r;
          if (i % 2) this.fx.poeira(e.x + Math.sin(a) * e.r, e.z + Math.cos(a) * e.r, 1, .7);
        }
        this.fx.cubos(e.x + Math.sin(e.r * 9) * e.r, .1, e.z + Math.cos(e.r * 9) * e.r, 3, 3, this.fx.terra, .22);
      }
      if (!e.b && Math.abs(dst(e, J) - e.r) < .7 && J.y < .45) e.b = this.fere(12, e, 7, {
        sobe: 5
      });
      return e.r < e.max;
    }
    e.x += e.vx * dt;
    e.z += e.vz * dt;
    if (e.tipo == 'bala') {
      e.m.position.set(e.x, e.y, e.z);
      if (Math.hypot(e.x - J.x, e.z - J.z) < .5 && Math.abs(e.y - J.y - .9) < 1) {
        this.fere(6, {
          x: e.x - e.vx * .1,
          z: e.z - e.vz * .1
        }, 3);
        return fora();
      }
      for (var _iterator17 = _createForOfIteratorHelperLoose(this.mundo.pedras, true), _step17; !(_step17 = _iterator17()).done;) {
        var s = _step17.value;
        if (Math.hypot(e.x - s.x, e.z - s.z) < s.r) return fora();
      }
      return e.t < 1.6 || fora();
    }
    e.vy -= e.g * dt;
    e.y += e.vy * dt;
    e.m.position.set(e.x, e.y, e.z);
    e.m.rotation.x += dt * 9;
    if (e.tipo == 'acido') {
      if (Math.random() < .5) this.fx.folha({
        est: 'sangue',
        c: VIS.saibaman.c,
        x: e.x,
        y: e.y,
        z: e.z,
        s: .22,
        v: .25
      });
      if (Math.hypot(e.x - J.x, e.z - J.z) < .6 && Math.abs(e.y - J.y - .9) < 1) {
        this.fere(9, {
          x: e.x - e.vx,
          z: e.z - e.vz
        }, 4);
        e.y = 0;
      }
      if (e.y <= .1) {
        this.espirra(e.x, e.z, .8, {
          V: VIS.saibaman,
          n: 4,
          h: .7
        });
        this.marca(e.x, e.z, .8, 1.6, VIS.saibaman);
        return fora();
      }
      return true;
    }
    if (e.y < .15 && !e.volta) {
      e.y = .15;
      e.vy = Math.abs(e.vy) > 1.2 ? -e.vy * .35 : 0;
      e.vx *= .55;
      e.vz *= .55;
      if (!e.vy) {
        e.vx *= .8;
        e.vz *= .8;
      }
    }
    e.pav -= dt;
    e.m.material.uniforms.Flash.value = Math.sin(e.t * e.t * 22 + e.t * 10) > .3 ? .85 : 0;
    var em = e.volta && (this.mobs.some(function (m) {
      return !m.morto && Math.hypot(e.x - m.x, e.z - m.z) < 1.0;
    }) && e.t > .1 || e.y < .1);
    if (e.pav <= 0 || em) {
      fora();
      if (e.volta) {
        this.fx.explode(e.x, .7, e.z, 1.9);
        this.treme(.5, e);
        for (var _iterator18 = _createForOfIteratorHelperLoose(this.mobs, true), _step18; !(_step18 = _iterator18()).done;) {
          var o = _step18.value;
          if (!o.morto && dst(o, e) < 3) this.bate(o, 46, ang(e, o), 11, {
            exp: 1,
            forte: 1
          });
        }
      } else this.explosao(e.x, .6, e.z, 2.0, 22, 26, null);
      return false;
    }
    return true;
  };
  _proto8.camera = function camera(dt) {
    var J = this.J,
      T = this.tec,
      viv = this.mobs.filter(function (m) {
        return !m.morto;
      });
    var cx = J.x,
      cz = J.z,
      n = 0;
    if (viv.length) {
      var sx = 0,
        sz = 0,
        w = 0;
      for (var _iterator19 = _createForOfIteratorHelperLoose(viv, true), _step19; !(_step19 = _iterator19()).done;) {
        var m = _step19.value;
        var _k4 = 1 / (3 + dst(m, J));
        sx += m.x * _k4;
        sz += m.z * _k4;
        w += _k4;
      }
      sx /= w;
      sz /= w;
      var a = Math.atan2(J.x - sx, J.z - sz),
        d = Math.hypot(J.x - sx, J.z - sz);
      if (!(T.solto > 0) && d > 1.2) this.cy += difa(this.cy, a) * (1 - Math.exp(-dt * (this.auto ? .9 : 1.5) * clamp(d / 5)));
      cx = lerp(J.x, sx, .32);
      cz = lerp(J.z, sz, .32);
      n = d;
    }
    T.solto = Math.max(0, (T.solto || 0) - dt);
    this.cy += ((T.q ? 1 : 0) - (T.e ? 1 : 0)) * dt * 2.4;
    var gr = this.tipo == 'tiranossauro',
      D = (gr ? 14 : this.tipo == 'chifrudo' ? 10.5 : this.E && this.E.cam || 8.4) + clamp(n * .28, 0, 3) + (innerWidth < innerHeight ? 5 : 0);
    this.cd = lerp(this.cd, D, 1 - Math.exp(-dt * 2));
    var k = 1 - Math.exp(-dt * 7);
    this.foco.x += (cx - this.foco.x) * k;
    this.foco.z += (cz - this.foco.z) * k;
    this.foco.y = lerp(this.foco.y, gr ? 3.0 : this.tipo == 'chifrudo' ? 1.4 : this.E && this.E.camY || 1.0, k);
    this.tremor *= Math.exp(-dt * 7);
    var t = this.tt * 34,
      s = this.tremor;
    var c = Math.cos(this.ce);
    this.cam.position.set(this.foco.x + Math.sin(this.cy) * c * this.cd + Math.sin(t) * s, Math.max(.6, this.foco.y + Math.sin(this.ce) * this.cd + Math.sin(t * 1.3) * s), this.foco.z + Math.cos(this.cy) * c * this.cd + Math.cos(t * .9) * s);
    this.cam.lookAt(this.foco.x, this.foco.y, this.foco.z);
    for (var _iterator20 = _createForOfIteratorHelperLoose(this.mundo.pedras, true), _step20; !(_step20 = _iterator20()).done;) {
      var p = _step20.value;
      var ex = J.x - this.cam.position.x,
        ez = J.z - this.cam.position.z,
        l = ex * ex + ez * ez,
        u = clamp(((p.x - this.cam.position.x) * ex + (p.z - this.cam.position.z) * ez) / l);
      p.m.material.uniforms.Furo.value = u < .97 && Math.hypot(this.cam.position.x + ex * u - p.x, this.cam.position.z + ez * u - p.z) < p.r + .3 ? 1 : 0;
    }
  };
  return Luta;
}();
var rnd = function rnd(a, b) {
    if (a === void 0) {
      a = 1;
    }
    return b === undefined ? Math.random() * a : a + Math.random() * (b - a);
  },
  lado1 = function lado1() {
    return Math.random() < .5 ? 1 : -1;
  };
Object.assign(Luta.prototype, {
  vivos: function vivos(m) {
    return this.mobs.filter(function (o) {
      return o != m && !o.morto && !o.rende;
    });
  },
  frente: function frente(m, d, l) {
    if (l === void 0) {
      l = 0;
    }
    var s = Math.sin(m.yaw),
      c = Math.cos(m.yaw);
    return {
      x: m.x + s * d + c * l,
      z: m.z + c * d - s * l
    };
  },
  bat: _regenerator().m(function bat(m, G) {
    var L, a, ok, _iterator21, _step21, _step21$value, t, R, arco, dano, _step21$value$, emp, _step21$value$2, passo, _step21$value$3, op, _t3;
    return _regenerator().w(function (_context17) {
      while (1) switch (_context17.n) {
        case 0:
          L = this, a = m.a;
          _t3 = G.chega;
          if (!_t3) {
            _context17.n = 2;
            break;
          }
          return _context17.d(_regeneratorValues(L.chega(m, G.chega + m.r + .2, G.tmax || 1.8, G.vel || m.F.vel * 1.2)), 1);
        case 1:
          _t3 = !_context17.v;
        case 2:
          if (!_t3) {
            _context17.n = 3;
            break;
          }
          return _context17.a(2, 0);
        case 3:
          a.toca(G.c, .1);
          ok = 0;
          _iterator21 = _createForOfIteratorHelperLoose(G.h, true);
        case 4:
          if ((_step21 = _iterator21()).done) {
            _context17.n = 10;
            break;
          }
          _step21$value = _step21.value, t = _step21$value[0], R = _step21$value[1], arco = _step21$value[2], dano = _step21$value[3], _step21$value$ = _step21$value[4], emp = _step21$value$ === void 0 ? 6 : _step21$value$, _step21$value$2 = _step21$value[5], passo = _step21$value$2 === void 0 ? 0 : _step21$value$2, _step21$value$3 = _step21$value[6], op = _step21$value$3 === void 0 ? {} : _step21$value$3;
          m.alc = R + 1;
          m.aviso = Math.max(t - a.ct, .1);
        case 5:
          if (!(a.ct < t - .07)) {
            _context17.n = 7;
            break;
          }
          L.vira(m, G.gira || 6);
          _context17.n = 6;
          return;
        case 6:
          _context17.n = 5;
          break;
        case 7:
          if (passo) L.empurra(m, passo);
          return _context17.d(_regeneratorValues(L.ate(m, t)), 8);
        case 8:
          if (L.acerta(m, R, arco, dano, emp, op)) ok++;
          if (G.toca) G.toca(t);
        case 9:
          _context17.n = 4;
          break;
        case 10:
          m.aviso = 0;
          m.brecha = G.br === undefined ? .6 : G.br;
          return _context17.d(_regeneratorValues(L.ate(m, G.fim || a.cl.fim)), 11);
        case 11:
          a.toca(null, .12);
          return _context17.a(2, ok);
      }
    }, bat, this);
  }),
  reta: function reta(m, _ref6) {
    var _this0 = this;
    var _ref6$v = _ref6.v,
      v = _ref6$v === void 0 ? 13 : _ref6$v,
      _ref6$t = _ref6.t,
      t = _ref6$t === void 0 ? 1 : _ref6$t,
      _ref6$R = _ref6.R,
      R = _ref6$R === void 0 ? 1 : _ref6$R,
      _ref6$dano = _ref6.dano,
      dano = _ref6$dano === void 0 ? 14 : _ref6$dano,
      _ref6$emp = _ref6.emp,
      emp = _ref6$emp === void 0 ? 9 : _ref6$emp,
      _ref6$sobe = _ref6.sobe,
      sobe = _ref6$sobe === void 0 ? 4 : _ref6$sobe,
      cada = _ref6.cada,
      _ref6$para = _ref6.para,
      para = _ref6$para === void 0 ? 1 : _ref6$para,
      _ref6$curva = _ref6.curva,
      curva = _ref6$curva === void 0 ? 0 : _ref6$curva,
      _ref6$op = _ref6.op,
      op = _ref6$op === void 0 ? {} : _ref6$op;
    return _regenerator().m(function _callee2() {
      var L, J, an, q, r, d0;
      return _regenerator().w(function (_context18) {
        while (1) switch (_context18.n) {
          case 0:
            L = _this0, J = L.J, an = m.yaw;
            m.corre = 1;
            m.aviso = t;
            m.alc = 4;
            q = 0, r = 'errou', d0 = Math.hypot(J.x - m.x, J.z - m.z);
            m.fixo = [Math.sin(an) * v, Math.cos(an) * v];
          case 1:
            if (!(q < t)) {
              _context18.n = 8;
              break;
            }
            q += L.dt;
            if (curva) {
              m.yaw += clamp(difa(m.yaw, ang(m, J)), -curva * L.dt, curva * L.dt);
              m.fixo = [Math.sin(m.yaw) * v, Math.cos(m.yaw) * v];
            }
            if (!(r != 'pegou' && dst(m, J) < R + m.r && Math.abs(J.y - m.y) < 1.5 && L.fere(dano, m, emp, _extends({
              sobe: sobe
            }, op)))) {
              _context18.n = 2;
              break;
            }
            r = 'pegou';
            if (!para) {
              _context18.n = 2;
              break;
            }
            return _context18.a(3, 8);
          case 2:
            if (!L.parede(m)) {
              _context18.n = 3;
              break;
            }
            r = 'pedra';
            return _context18.a(3, 8);
          case 3:
            if (!L.longe_(m)) {
              _context18.n = 4;
              break;
            }
            return _context18.a(3, 8);
          case 4:
            if (!(!curva && q * v > d0 + 4.5)) {
              _context18.n = 5;
              break;
            }
            return _context18.a(3, 8);
          case 5:
            if (!(cada && cada(q) === false)) {
              _context18.n = 6;
              break;
            }
            return _context18.a(3, 8);
          case 6:
            _context18.n = 7;
            return;
          case 7:
            _context18.n = 1;
            break;
          case 8:
            m.fixo = null;
            m.corre = 0;
            m.aviso = 0;
            return _context18.a(2, r);
        }
      }, _callee2);
    })();
  },
  bote: function bote(m, _ref7) {
    var _this1 = this;
    var _ref7$T = _ref7.T,
      T = _ref7$T === void 0 ? .5 : _ref7$T,
      _ref7$max = _ref7.max,
      max = _ref7$max === void 0 ? 7 : _ref7$max,
      _ref7$R = _ref7.R,
      R = _ref7$R === void 0 ? 1.1 : _ref7$R,
      _ref7$dano = _ref7.dano,
      dano = _ref7$dano === void 0 ? 12 : _ref7$dano,
      _ref7$emp = _ref7.emp,
      emp = _ref7$emp === void 0 ? 7 : _ref7$emp,
      _ref7$c = _ref7.c,
      c = _ref7$c === void 0 ? 'voa' : _ref7$c,
      alvo = _ref7.alvo,
      _ref7$antes = _ref7.antes,
      antes = _ref7$antes === void 0 ? .22 : _ref7$antes,
      _ref7$sobe = _ref7.sobe,
      sobe = _ref7$sobe === void 0 ? 4 : _ref7$sobe;
    return _regenerator().m(function _callee3() {
      var L, J, al, d, an, b;
      return _regenerator().w(function (_context19) {
        while (1) switch (_context19.n) {
          case 0:
            L = _this1, J = L.J, al = alvo || {
              x: J.x + J.vx * antes,
              z: J.z + J.vz * antes
            }, d = clamp(dst(m, al) + .2, .3, max), an = ang(m, al);
            m.yaw = an;
            m.a.toca(c, .05);
            m.y = .02;
            m.vy = 9.5 * T;
            m.gr = 19;
            m.voo = 1;
            m.aviso = T;
            m.alc = 2.4;
            m.fixo = [Math.sin(an) * d / T, Math.cos(an) * d / T];
            b = false;
          case 1:
            if (!(m.y > 0)) {
              _context19.n = 3;
              break;
            }
            if (!b && dano && m.a.ct > T * .3 && dst(m, J) < R + m.r * .5 && Math.abs(J.y - m.y) < 1.5) b = L.fere(dano, m, emp, {
              sobe: sobe
            });
            _context19.n = 2;
            return;
          case 2:
            _context19.n = 1;
            break;
          case 3:
            m.voo = 0;
            m.aviso = 0;
            m.fixo = null;
            L.fx.poeira(m.x, m.z, 5, .5 + m.r * .4);
            return _context19.a(2, b);
        }
      }, _callee3);
    })();
  },
  coisa: function coisa(f, m, o) {
    if (o === void 0) {
      o = {};
    }
    if (m) this.S.add(m);
    var L = this,
      q = this.agora,
      e = _extends({
        tipo: 'coisa',
        de: q,
        f: q ? function (dt, e) {
          var a = L.agora;
          L.agora = q;
          var r = f(dt, e);
          L.agora = a;
          return r;
        } : f,
        m: m,
        t: 0,
        x: 0,
        y: 0,
        z: 0
      }, o);
    this.extras.push(e);
    return e;
  },
  peca: function peca(L_) {
    var g = new THREE.Group();
    for (var _iterator22 = _createForOfIteratorHelperLoose(L_, true), _step22; !(_step22 = _iterator22()).done;) {
      var _step22$value = _step22.value,
        x = _step22$value[0],
        y = _step22$value[1],
        z = _step22$value[2],
        w = _step22$value[3],
        h = _step22$value[4],
        d = _step22$value[5],
        cor = _step22$value[6],
        _step22$value$ = _step22$value[7],
        rx = _step22$value$ === void 0 ? 0 : _step22$value$,
        _step22$value$2 = _step22$value[8],
        rz = _step22$value$2 === void 0 ? 0 : _step22$value$2;
      var b = new THREE.Mesh(CUBO, matBloco(cor, 16));
      b.position.set(x, y, z);
      b.scale.set(w, h, d);
      b.rotation.set(rx, 0, rz);
      g.add(b);
    }
    return g;
  },
  tiro: function tiro(de, an, o) {
    var L = this,
      V = o.V || L.vis(L.agora),
      m = o.m || function (_b$scale2) {
        var b = new THREE.Mesh(o.bola ? L.gBola : CUBO, matBloco(o.cor || 0xffffff, 18));
        _callSpread((_b$scale2 = b.scale).set, _b$scale2, o.t || [o.r || .2, o.r || .2, (o.r || .2) * (o.bola ? 1 : 2.2)]);
        return b;
      }();
    var e = L.coisa(function (dt, e) {
      e.vy -= (o.g || 0) * dt;
      e.x += e.vx * dt;
      e.y += e.vy * dt;
      e.z += e.vz * dt;
      if (o.passa && o.passa(e, dt) === false) return false;
      m.position.set(e.x, e.y, e.z);
      m.rotation.y = Math.atan2(e.vx, e.vz);
      if (o.gira) m.rotation.z += o.gira * dt;
      if (o.rastro && (e.ra = (e.ra || 0) - dt) < 0) {
        e.ra = .05;
        if (!V) L.fx.solta({
          x: e.x,
          y: e.y,
          z: e.z,
          vx: 0,
          vy: .2,
          vz: 0,
          r: (o.r || .2) * .7,
          cor: o.rastro,
          v: .26,
          cresce: .6
        });else if (V.rs !== 0) L.fx.folha({
          est: V.rs || V.e,
          c: V.cr || V.c,
          x: e.x,
          y: e.y,
          z: e.z,
          s: (o.r || .2) * 1.5 + .08,
          cresce: 1.5,
          v: .3,
          p: [e.t * 9],
          op: .75
        });
      }
      var J = L.J;
      if (e.volta) {
        for (var _iterator23 = _createForOfIteratorHelperLoose(L.mobs, true), _step23; !(_step23 = _iterator23()).done;) {
          var q = _step23.value;
          if (!q.morto && Math.hypot(q.x - e.x, q.z - e.z) < q.r + .5) {
            L.fx.estrela(V3(e.x, e.y, e.z), 9, 1.3, 0xffc93a);
            L.bate(q, o.danoV || 26, Math.atan2(e.vx, e.vz), 9, {
              exp: 1,
              forte: 1
            });
            if (o.fim) o.fim(e, q);
            return false;
          }
        }
      } else if (Math.hypot(e.x - J.x, e.z - J.z) < (o.raio || .5) && Math.abs(e.y - J.y - .95) < 1.05 && J.inv <= 0 && !J.morto) {
        L.fere(o.dano || 7, {
          x: e.x - e.vx * .1,
          z: e.z - e.vz * .1
        }, o.emp || 3, o.op || {});
        if (o.pega) o.pega(e);
        if (o.fim) o.fim(e);
        if (!o.fura) return false;
      }
      for (var _iterator24 = _createForOfIteratorHelperLoose(L.mundo.pedras, true), _step24; !(_step24 = _iterator24()).done;) {
        var s = _step24.value;
        if (Math.hypot(e.x - s.x, e.z - s.z) < s.r) {
          if (o.fim) o.fim(e);
          return false;
        }
      }
      if (e.y < .05 && (o.g || o.cai)) {
        if (o.fim) o.fim(e);
        return false;
      }
      return e.t < (o.vida || 1.6);
    }, m, {
      x: de.x,
      y: de.y,
      z: de.z,
      vx: Math.sin(an) * (o.v || 15),
      vy: o.vy || 0,
      vz: Math.cos(an) * (o.v || 15),
      perigo: 1,
      rebate: o.rebate,
      dono: o.dono
    });
    m.position.set(e.x, e.y, e.z);
    if (V && o.bola) {
      m.visible = false;
      L.orbe(e, o.r || .2, V.e == 'aco' ? _extends({}, V, {
        e: V.x,
        c: V.cx
      }) : V);
    }
    if (V) {
      var rr = o.r || .2,
        l = Math.min(2.4, .5 + (o.v || 15) * .07);
      e.fita = L.fx.folha({
        forma: 'faixa',
        est: V.rs || V.e,
        c: V.cr || V.c,
        v: 9,
        fase: .25,
        p: [rr * .25 + .03, 5, 2.4],
        s: [1, 1, l],
        segue: function segue(q) {
          q.fase = .2 + .15 * Math.sin(e.t * 30);
          var v = Math.hypot(e.vx, e.vz) || 1,
            k = Math.min(1, e.t * 6);
          q.s[2] = l * k;
          q.x = e.x - e.vx / v * l * k;
          q.y = e.y - e.vy / v * l * k * .6;
          q.z = e.z - e.vz / v * l * k;
          q.ry = Math.atan2(e.vx, e.vz);
          q.rx = -Math.atan2(e.vy * .6, v);
          if (L.extras.indexOf(e) < 0) q.acaba = 1;
        }
      });
    }
    return e;
  },
  brota: function brota(x, z, _ref8) {
    var _ref8$r = _ref8.r,
      r = _ref8$r === void 0 ? 1.2 : _ref8$r,
      _ref8$t = _ref8.t,
      t = _ref8$t === void 0 ? .7 : _ref8$t,
      _ref8$dano = _ref8.dano,
      dano = _ref8$dano === void 0 ? 12 : _ref8$dano,
      _ref8$cor = _ref8.cor,
      cor = _ref8$cor === void 0 ? 0x8a5a34 : _ref8$cor,
      _ref8$alt = _ref8.alt,
      alt = _ref8$alt === void 0 ? 2 : _ref8$alt,
      _ref8$n = _ref8.n,
      n = _ref8$n === void 0 ? 7 : _ref8$n,
      _ref8$fica = _ref8.fica,
      fica = _ref8$fica === void 0 ? .5 : _ref8$fica,
      _ref8$sobe = _ref8.sobe,
      sobe = _ref8$sobe === void 0 ? 7 : _ref8$sobe,
      _ref8$emp = _ref8.emp,
      emp = _ref8$emp === void 0 ? 3 : _ref8$emp,
      pega = _ref8.pega,
      luz = _ref8.luz,
      po = _ref8.po,
      fino = _ref8.fino;
    var L = this,
      L_ = [],
      c_ = new THREE.Color(),
      M_ = new THREE.Matrix4();
    for (var i = 0; i < n; i++) {
      var a = i * 2.4,
        d = Math.sqrt(i / n) * r * .8,
        h = alt * rnd(.55, 1) * (1 - d / r * .35),
        w = (fino || .3) * rnd(.8, 1.2);
      for (var k = 0; k < 3; k++) {
        L_.push([Math.sin(a) * d * (1 + k * .08), h * (k + .5) / 3, Math.cos(a) * d * (1 + k * .08), w * (1 - k * .27), h / 3 + .02, Array.isArray(cor) ? cor[(i + k) % cor.length] : cor]);
      }
    }
    var g = new THREE.InstancedMesh(CUBO, matBloco(0xffffff, 16), L_.length);
    L_.forEach(function (_ref9, i) {
      var px = _ref9[0],
        py = _ref9[1],
        pz = _ref9[2],
        w = _ref9[3],
        h = _ref9[4],
        k = _ref9[5];
      M_.makeScale(w, h, w);
      M_.setPosition(px, py, pz);
      g.setMatrixAt(i, M_);
      g.setColorAt(i, c_.set(k));
    });
    g.frustumCulled = false;
    g.visible = false;
    var V = L.vis(L.agora) || {
      e: 'areia',
      c: [0xe0c08a, 0x7a5a3a],
      x: 'areia',
      cx: [0xe0c08a, 0x7a5a3a]
    };
    L.fx.folha({
      forma: 'plana',
      mas: 'racha',
      est: V.e == 'lava' ? 'lava' : 'tinta',
      c: V.e == 'lava' ? V.c : [V.c[0], V.c[1]],
      x: x,
      y: .045,
      z: z,
      rx: -Math.PI / 2,
      s: r * 1.15,
      v: t + .5,
      op: .8
    });
    L.fx.folha({
      forma: 'plana',
      mas: 'anel',
      est: V.e,
      c: V.c,
      x: x,
      y: .05,
      z: z,
      rx: -Math.PI / 2,
      s: r * 1.2,
      v: t,
      p: [0, .3],
      op: .7
    });
    g.position.set(x, -alt - .2, z);
    var bateu = 0,
      p = 0;
    return L.coisa(function (dt, e) {
      if (e.t < t) {
        if ((p -= dt) < 0) {
          p = .07;
          var _a5 = rnd(6.28),
            _d4 = r * rnd(.5, 1);
          L.fx.cubos(x + Math.cos(_a5) * _d4, .05, z + Math.sin(_a5) * _d4, 1, 2.2, luz || L.fx.terra, .14);
          L.fx.solta({
            x: x + Math.cos(_a5) * r,
            y: .1,
            z: z + Math.sin(_a5) * r,
            vx: 0,
            vy: .8,
            vz: 0,
            r: .2,
            cor: po || L.fx.po,
            v: .35,
            cresce: 1.3
          });
        }
        return true;
      }
      g.visible = true;
      var k = clamp((e.t - t) / .09);
      g.position.y = lerp(-alt - .2, 0, 1 - Math.pow(1 - k, 3)) - Math.max(0, (e.t - t - fica) * alt * 4);
      if (!bateu) {
        bateu = 1;
        L.treme(.14, {
          x: x,
          z: z
        });
        L.fx.poeira(x, z, 3, r * .5, 1, po);
        for (var _i1 = 0; _i1 < 3; _i1++) L.fx.folha({
          mas: 'coroa',
          est: _i1 ? V.e : V.x,
          c: _i1 ? V.c : V.cx,
          x: x + rnd(-.4, .4) * r,
          y: alt * .42,
          z: z + rnd(-.4, .4) * r,
          s: [r * .95, alt * .5 + .2, 1],
          v: .42 + _i1 * .06
        });
        if (dst(e, L.J) < r + .25 && L.J.y < alt * .7 && L.fere(dano, e, emp, {
          sobe: sobe
        }) && pega) pega();
      }
      return e.t < t + fica + .3;
    }, g, {
      x: x,
      z: z,
      r: r,
      zona: t
    });
  },
  linha: function linha(m, n, passo, o, an, ini) {
    if (an === void 0) {
      an = m.yaw;
    }
    if (ini === void 0) {
      ini = 1.4;
    }
    for (var i = 0; i < n; i++) this.brota(m.x + Math.sin(an) * (ini + i * passo), m.z + Math.cos(an) * (ini + i * passo), _extends({}, o, {
      t: (o.t || .35) + i * (o.cada || .07)
    }));
  },
  some: function some(m, v) {
    m.oculto = v;
    m.a.m.u.Some.value = v ? 1 : 0;
    m.a.m.g.visible = !v;
  },
  vapor: function vapor(x, y, z, n, R, cor, v) {
    if (v === void 0) {
      v = .5;
    }
    for (var i = 0; i < n; i++) {
      var a = rnd(6.28),
        k = rnd(.3, 1);
      this.fx.solta({
        x: x + Math.cos(a) * R * .3,
        y: y + rnd(-.5, .5) * R,
        z: z + Math.sin(a) * R * .3,
        vx: Math.cos(a) * 3 * R * k,
        vy: rnd(1.4),
        vz: Math.sin(a) * 3 * R * k,
        r: R * rnd(.25, .5),
        cor: Array.isArray(cor) ? cor[i % cor.length] : cor,
        v: v * rnd(.7, 1.3),
        cresce: 1.4
      });
    }
  },
  prende: function prende(m, c, T, d, cada, y) {
    var _this10 = this;
    if (y === void 0) {
      y = 0;
    }
    return _regenerator().m(function _callee4() {
      var L, J, t, sol, p;
      return _regenerator().w(function (_context20) {
        while (1) switch (_context20.n) {
          case 0:
            L = _this10, J = L.J;
            J.preso = m;
            J.gol = null;
            m.aviso = 9;
            m.a.toca(c, .08);
            t = 0, sol = false;
          case 1:
            if (!(t < T && !J.morto && J.preso == m)) {
              _context20.n = 5;
              break;
            }
            t += L.dt;
            if (m.a.cl && m.a.ct > m.a.cl.fim) m.a.ct -= m.a.cl.fim;
            p = L.frente(m, d);
            J.x = p.x;
            J.z = p.z;
            J.y = Math.max(y, .001);
            J.vy = 0;
            J.yaw = m.yaw + Math.PI;
            if (!(cada && cada(t) === false)) {
              _context20.n = 2;
              break;
            }
            return _context20.a(3, 5);
          case 2:
            if (!(J.esq > 0)) {
              _context20.n = 3;
              break;
            }
            sol = true;
            return _context20.a(3, 5);
          case 3:
            _context20.n = 4;
            return;
          case 4:
            _context20.n = 1;
            break;
          case 5:
            if (J.preso == m) J.preso = null;
            m.aviso = 0;
            if (sol) L.fx.estrela(V3(J.x, J.y + 1, J.z), 8, 1);
            return _context20.a(2, sol);
        }
      }, _callee4);
    })();
  },
  aberto: _regenerator().m(function aberto(m, c, t, fim) {
    return _regenerator().w(function (_context21) {
      while (1) switch (_context21.n) {
        case 0:
          m.aviso = 0;
          m.brecha = t;
          m.a.toca(c, .07);
          return _context21.d(_regeneratorValues(this.ate(m, t)), 1);
        case 1:
          m.brecha = 0;
          if (!fim) {
            _context21.n = 2;
            break;
          }
          return _context21.d(_regeneratorValues(this.ate(m, fim)), 2);
        case 2:
          m.a.toca(null, .15);
        case 3:
          return _context21.a(2);
      }
    }, aberto, this);
  }),
  derruba: function derruba(m, c, t, fim, fala) {
    if (m.morto) return;
    this.solta(m);
    this.larga(m);
    m.fixo = null;
    m.voo = m.corre = 0;
    if (m.y > 0) m.gr = 20;
    m.alto = 0;
    var L = this;
    m.ia = _regenerator().m(function _callee5() {
      return _regenerator().w(function (_context22) {
        while (1) switch (_context22.n) {
          case 0:
            return _context22.d(_regeneratorValues(L.aberto(m, c, t, fim)), 1);
          case 1:
            return _context22.d(_regeneratorValues(L.vive(m, 0)), 2);
          case 2:
            return _context22.a(2);
        }
      }, _callee5);
    })();
    if (fala) this.hud.fala(fala);
  },
  troca: function troca(m, ia) {
    this.solta(m);
    this.larga(m);
    m.fixo = null;
    m.corre = 0;
    m.ia = _regenerator().m(function _callee6(L) {
      return _regenerator().w(function (_context23) {
        while (1) switch (_context23.n) {
          case 0:
            return _context23.d(_regeneratorValues(ia), 1);
          case 1:
            return _context23.d(_regeneratorValues(L.vive(m, 0)), 2);
          case 2:
            return _context23.a(2);
        }
      }, _callee6);
    })(this);
  }
});
var EST = {
    aco: 0,
    fogo: 1,
    agua: 2,
    gelo: 3,
    vento: 4,
    areia: 5,
    ki: 6,
    mald: 7,
    sangue: 8,
    raio: 9,
    som: 10,
    tinta: 11,
    lava: 12,
    folha: 13,
    papel: 14,
    pena: 15,
    fumo: 16,
    espuma: 17
  },
  FOR = {
    vira: 0,
    plana: 1,
    arco: 2,
    faixa: 3,
    cone: 4,
    casca: 5
  },
  MAS = {
    mancha: 0,
    anel: 1,
    estouro: 2,
    garra: 3,
    boca: 4,
    selo: 5,
    lasca: 6,
    racha: 7,
    coroa: 8
  };
var corDe = function () {
  var C = new Map();
  return function (k) {
    var c = C.get(k);
    if (!c) C.set(k, c = new THREE.Color(k));
    return c;
  };
}();
var Visual = function (_Efeitos) {
  function Visual(L) {
    var _this11;
    _this11 = _Efeitos.call(this) || this;
    _this11.luta = L;
    _this11.f = [];
    _this11.fora = [];
    return _this11;
  }
  _inheritsLoose(Visual, _Efeitos);
  var _proto9 = Visual.prototype;
  _proto9.folha = function folha(o) {
    if (this.f.length >= this.NF) return o;
    o = _extends({
      t: -(o.espera || 0),
      v: .3,
      op: 1,
      rx: 0,
      ry: 0,
      rz: 0,
      x: 0,
      y: 0,
      z: 0,
      s: 1,
      sem: Math.random(),
      forma: 'vira',
      mas: 'mancha',
      est: 'fumo',
      c: [0xffffff, 0x888888],
      p: [0, .2, 1]
    }, o);
    if (!Array.isArray(o.s)) o.s = [o.s, o.s, o.s];
    this.f.push(o);
    return o;
  };
  _proto9.aro = function aro(x, z, R, est, c, o) {
    if (o === void 0) {
      o = {};
    }
    return this.folha(_extends({
      forma: 'plana',
      mas: 'anel',
      est: est,
      c: c,
      x: x,
      y: .05,
      z: z,
      s: R,
      rx: -Math.PI / 2,
      rz: Math.random() * 6,
      v: .5,
      p: [0, .26]
    }, o));
  };
  _proto9.estrela = function estrela(p, n, R, cor, v) {
    if (cor === void 0) {
      cor = 0xfff3b0;
    }
    if (v === void 0) {
      v = .16;
    }
    this.folha({
      mas: 'estouro',
      est: 'ki',
      c: [0xfffbe8, cor],
      x: p.x,
      y: p.y,
      z: p.z,
      s: R * .9,
      v: v + .06,
      op: .85,
      p: [Math.random() * 6, Math.max(7, n + 2)]
    });
    this.folha({
      mas: 'mancha',
      est: 'ki',
      c: [0xffffff, cor],
      x: p.x,
      y: p.y,
      z: p.z,
      s: R * .4,
      v: v * .8,
      cresce: 1.4,
      op: .7
    });
  };
  _proto9.explode = function explode(x, y, z, R, V) {
    var E = V && V.boom || {
        e: 'fogo',
        c: [0xffc24a, 0xe0501c]
      },
      c = E.c,
      est = E.e;
    this.folha({
      forma: 'casca',
      est: est,
      c: c,
      x: x,
      y: y,
      z: z,
      s: R * .45,
      cresce: 2,
      v: .36
    });
    for (var i = 0; i < 4; i++) {
      var a = Math.random() * 6.28,
        k = R * .42;
      this.folha({
        est: est,
        c: c,
        x: x + Math.cos(a) * k,
        y: y + (Math.random() - .3) * k,
        z: z + Math.sin(a) * k,
        s: R * (.55 + Math.random() * .3),
        cresce: 1.5,
        v: .38 + i * .07,
        p: [Math.random() * 6]
      });
    }
    this.folha({
      mas: 'estouro',
      est: est,
      c: c,
      x: x,
      y: y,
      z: z,
      s: R * 1.5,
      v: .26,
      p: [Math.random() * 6, 13]
    });
    this.aro(x, z, R * 1.7, est, c, {
      v: .5
    });
    this.folha({
      forma: 'plana',
      mas: 'racha',
      est: 'tinta',
      c: [0x3a2a22, 0x1c1410],
      x: x,
      y: .04,
      z: z,
      s: R * 1.1,
      rx: -Math.PI / 2,
      v: 2.2,
      op: .55
    });
    for (var _i10 = 0; _i10 < 9; _i10++) {
      var _a6 = Math.random() * 6.28,
        _k5 = .4 + Math.random() * .6;
      this.solta({
        x: x,
        y: y + .2,
        z: z,
        vx: Math.cos(_a6) * R * 3 * _k5,
        vy: 1 + Math.random() * 2,
        vz: Math.sin(_a6) * R * 3 * _k5,
        r: R * (.3 + Math.random() * .2),
        cor: E.fum || (est == 'fogo' ? 0x5b4f4a : c[1]),
        v: .7 + Math.random() * .5,
        cresce: 1.5
      });
    }
    this.cubos(x, .3, z, 9, 6, this.terra, .22);
  };
  return Visual;
}(Efeitos);
var VIS = {
  raptor: {
    e: 'aco',
    c: [0xfff4d8, 0xb08a54],
    x: 'areia',
    cx: [0xd8b070, 0x8a6236]
  },
  tiranossauro: {
    e: 'areia',
    c: [0xe0c08a, 0x7a5a3a],
    x: 'sangue',
    cx: [0xf4ead0, 0xb8a888]
  },
  saibaman: {
    boom: {
      e: 'fogo',
      c: [0xe0ff80, 0x5aa828],
      fum: 0x6a7a4a
    },
    e: 'sangue',
    c: [0xe8ffb0, 0x6fae2a],
    x: 'folha',
    cx: [0x9ad04a, 0x4a7a2a]
  },
  soldado: {
    e: 'aco',
    c: [0xf0e4c0, 0x7a7454],
    x: 'fogo',
    cx: [0xffd86a, 0xd8641e]
  },
  bandido: {
    e: 'areia',
    c: [0xf0cc90, 0xb0703a],
    x: 'aco',
    cx: [0xfff0d0, 0xc89058]
  },
  chifrudo: {
    e: 'areia',
    c: [0xd88a50, 0x8a4220],
    x: 'aco',
    cx: [0xfff0dc, 0xc8a078]
  },
  tigre: {
    e: 'aco',
    c: [0xffe8b8, 0xd8822a],
    x: 'folha',
    cx: [0x8fd050, 0x3f7a2c],
    a: [[0xffffff, 0x8a94a4]]
  },
  urso: {
    e: 'aco',
    c: [0xffffff, 0x8a98a8],
    x: 'areia',
    cx: [0xb89a70, 0x6e5234],
    a: [[0xffe0d0, 0xb03828]]
  },
  yeti: {
    e: 'gelo',
    c: [0xeafaff, 0x6ab4e0],
    x: 'gelo',
    cx: [0xffffff, 0x9ad4f0]
  },
  pirata: {
    e: 'aco',
    c: [0xfff6d0, 0x6a9ab8],
    x: 'agua',
    cx: [0xe8fbff, 0x3f9ac0],
    boom: {
      e: 'fogo',
      c: [0xffd060, 0xd8541c]
    }
  },
  ptero: {
    e: 'vento',
    c: [0xfff6e0, 0xc8a878],
    x: 'areia',
    cx: [0xe8cc98, 0xa07848]
  },
  androide: {
    e: 'ki',
    c: [0xffc0a0, 0xf03a20],
    x: 'raio',
    cx: [0xffe8c0, 0xff6a3a],
    a: [[0xc8f4ff, 0x2a9af0], [0xe8fbff, 0x4ab8ff]]
  },
  freeza: {
    e: 'ki',
    c: [0xfff0b0, 0xe8a020],
    x: 'ki',
    cx: [0xffe0f0, 0xe050a8]
  },
  namek: {
    e: 'vento',
    c: [0xe8ffd8, 0x6ab84a],
    x: 'sangue',
    cx: [0xe0b0f0, 0x7a3a98]
  },
  renegado: {
    e: 'aco',
    c: [0xf4faff, 0x5a6a88],
    x: 'fumo',
    cx: [0xffffff, 0xb0b0aa],
    a: [[0xffe4dc, 0xa03a34]]
  },
  ninken: {
    e: 'vento',
    c: [0xffffff, 0x8ab0d0],
    x: 'aco',
    cx: [0xffffff, 0xb0c4d8]
  },
  centopeia: {
    e: 'areia',
    c: [0xa08058, 0x4a3422],
    x: 'sangue',
    cx: [0xe0ff90, 0x7a9a20]
  },
  som: {
    e: 'som',
    c: [0xf0e6ff, 0x8a6ac8],
    x: 'som',
    cx: [0xffffff, 0xa890e0],
    a: [[0xffe6ee, 0xc84a78]]
  },
  sanguessuga: {
    e: 'sangue',
    c: [0xffb0a0, 0x7a1c20],
    x: 'agua',
    cx: [0xd8e8b0, 0x6a7a3a]
  },
  marionete: {
    e: 'aco',
    c: [0xf0e0ff, 0x7a5a9a],
    x: 'fumo',
    cx: [0xb088d0, 0x5a3478]
  },
  marionetista: {
    e: 'ki',
    c: [0xd0f4ff, 0x3a9ae8],
    x: 'ki',
    cx: [0xe8fbff, 0x5ac0ff]
  },
  escorpiao: {
    e: 'areia',
    c: [0xf0d8a0, 0xb08a4a],
    x: 'sangue',
    cx: [0xe8b0ff, 0x7a2aa0]
  },
  leque: {
    e: 'vento',
    c: [0xf4fff4, 0x84c8a0],
    x: 'areia',
    cx: [0xe8d8a8, 0xb89a60]
  },
  espadachim: {
    e: 'agua',
    c: [0xf0fbff, 0x4a90c0],
    x: 'agua',
    cx: [0xffffff, 0x8ac4e0]
  },
  tubarao: {
    e: 'agua',
    c: [0xe0fbff, 0x1c6aa8],
    x: 'agua',
    cx: [0xffffff, 0x3a94c8],
    a: [[0xf0e4ff, 0x5a3aa0], [0xffffff, 0x8a6ad0]]
  },
  caranguejo: {
    e: 'espuma',
    c: [0xffffff, 0x8ad0e8],
    x: 'agua',
    cx: [0xf4ffff, 0x5ab4d0]
  },
  chuva: {
    e: 'aco',
    c: [0xe8f4ff, 0x4a6a8a],
    x: 'agua',
    cx: [0xe0f0f8, 0x6a8aa4]
  },
  garca: {
    e: 'papel',
    c: [0xffffff, 0xb8c0d8],
    x: 'papel',
    cx: [0xffffff, 0xd0c8b0],
    boom: {
      e: 'fogo',
      c: [0xffe08a, 0xe8682a]
    }
  },
  zetsu: {
    e: 'folha',
    c: [0xe8f4c8, 0x7a9a5a],
    x: 'sangue',
    cx: [0xffffff, 0xc8d0b0]
  },
  madeira: {
    e: 'folha',
    c: [0x9ac850, 0x7a5030],
    x: 'folha',
    cx: [0xc89a5a, 0x6a4428],
    a: [[0xe08a3a, 0x5a3420]]
  },
  corvo: {
    e: 'pena',
    c: [0x5a5468, 0x14121c],
    x: 'tinta',
    cx: [0xe02a30, 0x16101a],
    a: [[0xc03038, 0x2a0c14]]
  },
  sapo: {
    e: 'sangue',
    c: [0xfff0b0, 0xc88a2a],
    x: 'agua',
    cx: [0xfff4c0, 0xd8a040]
  },
  besouro: {
    e: 'vento',
    c: [0xfff0c0, 0xa88ad8],
    x: 'aco',
    cx: [0xffe8a0, 0x8a6ac0]
  },
  mosca: {
    e: 'mald',
    c: [0xb08af0, 0x24183c],
    x: 'mald',
    cx: [0xd8b8ff, 0x34205a],
    a: [[0xff7a7a, 0x3c1018]]
  },
  transfigurado: {
    e: 'sangue',
    c: [0xffe0ea, 0xb87a98],
    x: 'mald',
    cx: [0x8ab4e8, 0x24304a],
    a: [[0xe0ecff, 0x6a84b0]]
  },
  gafanhoto: {
    e: 'aco',
    c: [0xf4ffc0, 0x8aa83a],
    x: 'folha',
    cx: [0xd0e070, 0x6a8a30]
  },
  verme: {
    e: 'sangue',
    c: [0xe0e8a8, 0x6a7448],
    x: 'mald',
    cx: [0xa8d070, 0x28341c]
  },
  olhos: {
    e: 'tinta',
    c: [0xffe05a, 0x281a38],
    x: 'mald',
    cx: [0xffe27a, 0x2a1a40],
    a: [[0xff6a5a, 0x3a0e18]]
  },
  utero: {
    e: 'sangue',
    c: [0xffc0c0, 0x8a2438],
    x: 'sangue',
    cx: [0xffd0d0, 0xb04858]
  },
  portador: {
    boom: {
      e: 'ki',
      c: [0xc8f4ff, 0x2a6ae0]
    },
    e: 'mald',
    c: [0x7ad8ff, 0x12205a],
    x: 'ki',
    cx: [0xd0f4ff, 0x3a7ae0]
  },
  boneco: {
    e: 'mald',
    c: [0xfff0d8, 0x5a4634],
    x: 'fumo',
    cx: [0xffffff, 0xd8ccb8],
    a: [[0xff8a8a, 0x2a2a34]]
  },
  kitsune: {
    e: 'fogo',
    c: [0xffd24a, 0xf06a20],
    x: 'papel',
    cx: [0xffffff, 0xd84030],
    a: [[0xb8ecff, 0x2a6ae0]]
  },
  variola: {
    e: 'fumo',
    c: [0xd0d8a0, 0x5a5a48],
    x: 'mald',
    cx: [0xc8e080, 0x3a3048]
  },
  kuchisake: {
    e: 'tinta',
    c: [0xff4a5a, 0x3a0c18],
    x: 'sangue',
    cx: [0xffc0c8, 0xb01c30]
  },
  espantalho: {
    e: 'pena',
    c: [0xf4dc90, 0xa87c34],
    x: 'aco',
    cx: [0xfff0c0, 0x8a8a98]
  },
  peixe: {
    e: 'agua',
    c: [0xe8f8ff, 0x3a7a90],
    x: 'mald',
    cx: [0x8af0e0, 0x143a44],
    a: [[0xffe0e8, 0x8a2a48]]
  },
  embriao: {
    e: 'agua',
    c: [0xc0f0f0, 0x1e5060],
    x: 'tinta',
    cx: [0x5ac8c0, 0x0c2830]
  },
  broto: {
    e: 'folha',
    c: [0xffd0e0, 0xe87aa4],
    x: 'folha',
    cx: [0xfff0f4, 0xf09ab8],
    a: [[0xe8b0ff, 0x8a3ac0]]
  },
  guardiao: {
    e: 'ki',
    c: [0xfff0a0, 0xe89a30],
    x: 'folha',
    cx: [0xf8b0cc, 0x8ac050],
    a: [[0xf0b8ff, 0x9a3ae0]]
  },
  inseto: {
    e: 'fogo',
    c: [0xffe060, 0xff6a1a],
    x: 'fogo',
    cx: [0xfff0a0, 0xff8a2a]
  },
  vulcao: {
    ab: {
      e: 'fogo',
      c: [0xa8f0ff, 0x2a78e0]
    },
    boom: {
      e: 'fogo',
      c: [0xffb83a, 0xd8401a]
    },
    e: 'lava',
    c: [0xff8a2a, 0x3a2420],
    x: 'lava',
    cx: [0xffb84a, 0x2a1a18],
    a: [[0x6ae0ff, 0x1c2434], [0xa0f0ff, 0x1a2230]]
  },
  golem: {
    boom: {
      e: 'fogo',
      c: [0xffc24a, 0xd8481c]
    },
    e: 'lava',
    c: [0xff6a1c, 0x2e2a30],
    x: 'fogo',
    cx: [0xffc24a, 0xd8481c]
  },
  mechamaru: {
    ab: {
      e: 'fogo',
      c: [0xe8d8ff, 0x8a4af0]
    },
    boom: {
      e: 'fogo',
      c: [0xffe0a0, 0xf07a2a]
    },
    e: 'raio',
    c: [0xffc868, 0xf0661a],
    x: 'aco',
    cx: [0xffffff, 0xa0a8b4],
    a: [[0xe0c8ff, 0x8a4af0]]
  },
  oni: {
    e: 'mald',
    c: [0xff8a50, 0x4a1010],
    x: 'areia',
    cx: [0xb89a80, 0x5a4034],
    a: [[0x8ac8ff, 0x101c4a]]
  },
  lanterna: {
    e: 'fogo',
    c: [0xffe89a, 0xf08a1c],
    x: 'papel',
    cx: [0xfff4d8, 0xe0a050]
  },
  barata: {
    e: 'tinta',
    c: [0xc88a50, 0x2c1810],
    x: 'sangue',
    cx: [0xf0e0a0, 0x9a7a40]
  },
  jogador: {
    e: 'raio',
    c: [0xfff4a0, 0xf0b020],
    x: 'raio',
    cx: [0xffffff, 0xffd84a]
  }
};
var GESTO = {
  cabecada: 'soco',
  mordida: 'morde',
  pisao: 'chao',
  rabada: 'gira',
  garras: 'patada',
  coronhada: 'soco',
  clava: 'martela',
  chifrada: 'estoca',
  chifrada2: 'estoca',
  martela: 'talho',
  agarra: 'pega',
  pinca: 'pega'
};
Object.assign(Luta.prototype, {
  vis: function vis(m) {
    var V = VIS[m && m.tipo];
    if (!V) return null;
    if (m.vis_) return m.vis_;
    if (!V.a || !this.alfa && !m.chefe) return V;
    return V.al || (V.al = _extends({}, V, {
      c: V.a[0] || V.c,
      cx: V.a[1] || V.cx,
      boom: V.ab || V.boom
    }));
  },
  golpeFx: function golpeFx(m, cn, R, arco, W) {
    var fx = this.fx,
      V = W || this.vis(m);
    if (!V) return;
    var g = GESTO[cn] || cn,
      y = m.y + Math.max(m.alto, 0) + (m.baixo ? .6 : Math.min(1.15, m.F.alt * .55)) * m.esc,
      B = {
        est: V.e,
        c: V.c,
        x: m.x,
        y: y,
        z: m.z,
        ry: m.yaw
      },
      s = Math.sin(m.yaw),
      c = Math.cos(m.yaw),
      L = R + .15,
      n = m.ng_ = (m.ng_ || 0) + 1,
      l = n % 2 ? 1 : -1,
      px = m.x + s * R * .75,
      pz = m.z + c * R * .75;
    if (g == 'gira') {
      fx.folha(_extends({}, B, {
        forma: 'arco',
        s: L,
        p: [-3.3, 3.3, .58],
        v: .42
      }));
      fx.folha(_extends({}, B, {
        forma: 'arco',
        y: y * .75,
        s: L * .86,
        p: [-1.2, 5.2, .7],
        v: .38,
        op: .6
      }));
      fx.aro(m.x, m.z, L, 'areia', [fx.po, fx.terra[0]], {
        v: .45,
        op: .5
      });
    } else if (g == 'talho') {
      fx.folha(_extends({}, B, {
        forma: 'arco',
        rz: 1.5708,
        y: y * .9,
        s: L,
        p: [2.3, -.25, .55],
        v: .34
      }));
      fx.folha({
        forma: 'plana',
        mas: 'racha',
        est: V.e == 'aco' ? 'tinta' : V.e,
        c: V.e == 'aco' ? [0x6a5a48, 0x241c16] : V.c,
        x: px,
        y: .05,
        z: pz,
        rx: -Math.PI / 2,
        s: 1.15 * m.esc,
        v: .9,
        op: .8
      });
      fx.folha({
        mas: 'coroa',
        est: V.x,
        c: V.cx,
        x: px,
        y: .55,
        z: pz,
        s: [1.1, .75, 1],
        v: .4
      });
    } else if (g == 'chao') {
      var ac = V.e == 'aco',
        ce = ac ? V.x : V.e,
        cc = ac ? V.cx : V.c,
        q = {
          x: m.x + s,
          z: m.z + c
        };
      fx.aro(q.x, q.z, L * 1.05, ac ? 'areia' : V.e, ac ? [fx.po, fx.terra[0]] : V.c, {
        v: .5,
        p: [0, .34]
      });
      fx.aro(q.x, q.z, L * .7, V.x, V.cx, {
        v: .6,
        espera: .07
      });
      fx.folha({
        forma: 'plana',
        mas: 'racha',
        est: V.e == 'lava' ? 'lava' : V.e == 'gelo' ? 'gelo' : 'tinta',
        c: V.e == 'lava' || V.e == 'gelo' ? V.c : [V.c[0], 0x1c1612],
        x: q.x,
        y: .045,
        z: q.z,
        rx: -Math.PI / 2,
        s: L * .8,
        v: 1.2,
        op: .85
      });
      for (var i = 0; i < 5; i++) {
        var w = i * 1.257 + n;
        fx.folha({
          mas: 'coroa',
          est: ce,
          c: cc,
          x: q.x + Math.sin(w) * L * .5,
          y: .5,
          z: q.z + Math.cos(w) * L * .5,
          s: [.7, .6, 1],
          v: .42
        });
      }
    } else if (g == 'estoca') {
      fx.folha(_extends({}, B, {
        forma: 'faixa',
        x: m.x + s * .5,
        z: m.z + c * .5,
        s: [1, 1, L * .95],
        p: [.30 * m.esc, .25, 2.2],
        v: .22
      }));
      fx.folha(_extends({}, B, {
        forma: 'cone',
        x: m.x + s * L * .35,
        z: m.z + c * L * .35,
        s: [1, 1, L * .55],
        p: [.42, .10, 2.4],
        v: .24,
        op: .7
      }));
      fx.folha(_extends({}, B, {
        forma: 'plana',
        mas: 'anel',
        x: m.x + s * L * .7,
        z: m.z + c * L * .7,
        s: .6,
        v: .26,
        p: [0, .22]
      }));
    } else if (g == 'patada') {
      fx.folha(_extends({}, B, {
        mas: 'garra',
        x: px,
        z: pz,
        s: [.95 * m.esc * l, 1.05 * m.esc, 1],
        v: .34,
        p: [.5 * l]
      }));
      fx.folha(_extends({}, B, {
        forma: 'arco',
        rx: .25 * l,
        s: L,
        p: l > 0 ? [-.9, .9, .72] : [.9, -.9, .72],
        v: .26,
        op: .55
      }));
    } else if (g == 'morde') {
      fx.folha(_extends({}, B, {
        mas: 'boca',
        x: px,
        z: pz,
        s: [.72 * m.esc + .2, .72 * m.esc + .15, 1],
        v: .30
      }));
      fx.folha({
        mas: 'mancha',
        est: V.x,
        c: V.cx,
        x: px,
        y: y,
        z: pz,
        s: .55,
        cresce: 1.7,
        v: .3,
        espera: .08
      });
    } else if (g == 'pega') {
      for (var _i11 = 0, _arr9 = [-1, 1]; _i11 < _arr9.length; _i11++) {
        var _q2 = _arr9[_i11];
        fx.folha(_extends({}, B, {
          forma: 'arco',
          rx: -.15,
          s: L,
          p: [_q2 * 1.5, 0, .62],
          v: .28
        }));
      }
      fx.folha({
        mas: 'estouro',
        est: V.x,
        c: V.cx,
        x: px,
        y: y,
        z: pz,
        s: .6,
        v: .2,
        espera: .05
      });
    } else if (g == 'soco' || g == 'duplo') {
      fx.folha(_extends({}, B, {
        forma: 'arco',
        rx: .1,
        rz: .5 * l,
        s: L * .95,
        p: l > 0 ? [-1.1, .25, .66] : [1.1, -.25, .66],
        v: .24
      }));
      fx.folha(_extends({}, B, {
        forma: 'plana',
        mas: 'anel',
        x: px,
        z: pz,
        s: .62 * m.esc,
        v: .26,
        p: [0, .2],
        op: .6
      }));
      fx.folha(_extends({}, B, {
        est: V.x,
        c: V.cx,
        mas: 'estouro',
        x: px,
        z: pz,
        s: .62 * m.esc,
        v: .2,
        p: [n, 9]
      }));
    } else {
      var a = Math.min(arco, 1.5) * 1.1;
      fx.folha(_extends({}, B, {
        forma: 'arco',
        rx: g == 'tapa' ? .05 : .12,
        rz: (g == 'tapa' ? .12 : .42) * l,
        s: L,
        p: l > 0 ? [-a, a, .5] : [a, -a, .5],
        v: .32
      }));
      fx.folha(_extends({}, B, {
        forma: 'arco',
        rx: .12,
        rz: .42 * l,
        y: y + .06,
        s: L * .84,
        p: l > 0 ? [-a * .9, a * .9, .7] : [a * .9, -a * .9, .7],
        v: .28,
        espera: .03,
        op: .6,
        est: V.x,
        c: V.cx
      }));
    }
  },
  tocou: function tocou(m) {
    var V = this.vis(m),
      J = this.J,
      fx = this.fx;
    if (!V) {
      fx.estrela(V3(J.x, J.y + 1.1, J.z), 9, 1.1, 0xff8a5a);
      return;
    }
    var P = {
      x: J.x,
      y: J.y + 1.1,
      z: J.z
    };
    fx.folha(_extends({}, P, {
      mas: 'estouro',
      est: V.e,
      c: V.c,
      s: 1.05,
      v: .26,
      p: [Math.random() * 6, 9]
    }));
    fx.folha(_extends({}, P, {
      est: V.x,
      c: V.cx,
      s: .6,
      cresce: 1.9,
      v: .34
    }));
    fx.folha(_extends({}, P, {
      est: 'ki',
      c: [0xffffff, V.c[0]],
      s: .42,
      v: .11,
      op: .8
    }));
  },
  rastro: function rastro(m, dt, W) {
    if ((m.ras = (m.ras || 0) - dt) > 0) return;
    m.ras = .055;
    var V = W || this.vis(m);
    if (!V) return;
    var an = m.fixo ? Math.atan2(m.fixo[0], m.fixo[1]) : m.yaw,
      r = m.r * 1.25;
    this.fx.folha({
      forma: 'cone',
      est: V.e == 'aco' ? 'vento' : V.e,
      c: V.c,
      x: m.x - Math.sin(an) * .9,
      y: Math.max(.12 + r * .7, m.y + m.alto + m.F.alt * .42 * m.esc),
      z: m.z - Math.cos(an) * .9,
      ry: an,
      s: [1, .85, 1.5],
      p: [r * .7, r * 1.05, 2],
      v: .26,
      op: .62
    });
    if (m.alto < .8) this.fx.folha({
      est: 'areia',
      c: [this.fx.po, this.fx.terra[0]],
      x: m.x - Math.sin(an) * .4,
      y: .22,
      z: m.z - Math.cos(an) * .4,
      s: .5,
      cresce: 1.7,
      v: .4,
      op: .7,
      p: [Math.random() * 6]
    });
  }
});
{
  var _P = Luta.prototype,
    ac = _P.acerta,
    fe = _P.fere,
    pe = _P.passa,
    be = _P.explosao,
    es = _P.esquiva;
  _P.acerta = function (m, R, arco) {
    this.golpeFx(m, m.a.cn, R, arco);
    for (var _len8 = arguments.length, r = new Array(_len8 > 3 ? _len8 - 3 : 0), _key8 = 3; _key8 < _len8; _key8++) {
      r[_key8 - 3] = arguments[_key8];
    }
    return ac.call.apply(ac, [this, m, R, arco].concat(r));
  };
  _P.fere = function (dano, de, emp, op) {
    var q = de && de.tipo && VIS[de.tipo] ? de : this.quem || this.agora;
    var b = fe.call(this, dano, de, emp, op);
    if (b) this.tocou(q);
    return b;
  };
  _P.passa = function (dt) {
    var _this12 = this;
    this.fx.luta = this;
    pe.call(this, dt);
    for (var _iterator25 = _createForOfIteratorHelperLoose(this.mobs, true), _step25; !(_step25 = _iterator25()).done;) {
      var m = _step25.value;
      if (!m.morto && !m.oculto && (m.corre || m.voo)) this.rastro(m, this.dt);
    }
    var _loop4 = function _loop4() {
      var o = _step26.value;
      if (!o.fo) {
        o.fo = 1;
        o.m.visible = false;
        var L = _this12;
        _this12.fx.folha({
          est: 'ki',
          c: [0xeafcff, 0x3ac0f0],
          v: 9,
          fase: .2,
          segue: function segue(q) {
            if (!L.almas.includes(o)) {
              q.acaba = 1;
              return;
            }
            q.x = o.p.x;
            q.y = o.p.y;
            q.z = o.p.z;
            q.p[0] = q.t * 5;
            q.s[0] = q.s[1] = o.m.scale.x * 2.1;
          }
        });
      }
    };
    for (var _iterator26 = _createForOfIteratorHelperLoose(this.almas, true), _step26; !(_step26 = _iterator26()).done;) {
      _loop4();
    }
  };
  _P.explosao = function (x, y, z, R, dj, dm, de) {
    var q = this.agora || de,
      a = this.quem;
    this.boomV = q && this.vis(q);
    this.quem = q;
    be.call(this, x, y, z, R, dj, dm, de);
    this.boomV = null;
    this.quem = a;
  };
}
var claro = function claro(k) {
    return '#' + corDe(k).clone().lerp(corDe(0xffffff), .45).getHexString();
  },
  escuro = function escuro(k) {
    return '#' + corDe(k).clone().multiplyScalar(.62).getHexString();
  };
Object.assign(Visual.prototype, {
  poeira: function poeira() {
    this.puf = (this.puf || 0) + 1;
    for (var _len9 = arguments.length, a = new Array(_len9), _key9 = 0; _key9 < _len9; _key9++) {
      a[_key9] = arguments[_key9];
    }
    Efeitos.prototype.poeira.apply(this, a);
    this.puf--;
  },
  solta: function solta(o) {
    var m = !this.puf && !o.cubo && !o.fogo && this.luta && this.luta.agora,
      V = m && this.luta.vis(m);
    var k = corDe(o.cor),
      mx = Math.max(k.r, k.g, k.b),
      cinza = mx - Math.min(k.r, k.g, k.b) < .3 * mx;
    if (!V || o.cor === this.po || cinza && mx > .8 && V.e == 'agua' || cinza && ['lava', 'fogo', 'sangue', 'mald', 'tinta', 'folha', 'ki', 'raio'].includes(V.e)) return Efeitos.prototype.solta.call(this, o);
    if (Math.random() < .5) return;
    var v = Math.hypot(o.vx, o.vy, o.vz),
      anda = function anda(q, dt) {
        q.x += o.vx * dt;
        q.y += o.vy * dt;
        q.z += o.vz * dt;
      },
      B = {
        est: o.est || V.e,
        c: [claro(o.cor), escuro(o.cor)],
        x: o.x,
        y: o.y,
        z: o.z,
        v: o.v * 1.15,
        segue: anda
      };
    if (v > 4.5) {
      var l = Math.min(2.2, v * .09);
      this.folha(_extends({}, B, {
        forma: 'faixa',
        s: [1, 1, l],
        ry: Math.atan2(o.vx, o.vz),
        rx: -Math.asin(o.vy / v),
        p: [o.r * .55, .3, l * 1.6]
      }));
    } else this.folha(_extends({}, B, {
      s: o.r * 1.9,
      cresce: o.cresce || 1,
      p: [Math.random() * 6]
    }));
  }
});
truque({
  sopro: function sopro(o, an, l, ab, _temp) {
    var _ref0 = _temp === void 0 ? {} : _temp,
      _ref0$V = _ref0.V,
      V = _ref0$V === void 0 ? this.vis(this.agora) : _ref0$V,
      _ref0$t = _ref0.t,
      t = _ref0$t === void 0 ? .5 : _ref0$t,
      puxa = _ref0.puxa,
      _ref0$rx = _ref0.rx,
      rx = _ref0$rx === void 0 ? 0 : _ref0$rx,
      _ref0$op = _ref0.op,
      op = _ref0$op === void 0 ? .75 : _ref0$op;
    var fx = this.fx,
      B = {
        est: V.e,
        c: V.c,
        ry: an,
        rx: rx
      };
    for (var i = 0; i < 2; i++) fx.folha(_extends({}, B, i ? {
      est: V.x,
      c: V.cx
    } : {}, {
      forma: 'cone',
      x: o.x,
      y: o.y,
      z: o.z,
      s: [1, .8, l * (1 - i * .2)],
      p: [.12, ab * (1 - i * .4), l * .55 * (puxa ? -1 : 1)],
      v: t,
      op: op * (i ? .7 : 1)
    }));
    for (var _i12 = 0; _i12 < 3; _i12++) fx.folha(_extends({}, B, {
      forma: 'plana',
      mas: 'anel',
      s: ab,
      x: o.x,
      y: o.y,
      z: o.z,
      v: t * .8,
      espera: _i12 * t * .22,
      op: op,
      p: [0, .22],
      fase: .9,
      segue: function segue(q) {
        var k = clamp(q.t / q.v),
          d = (puxa ? 1 - k : k) * l;
        q.fase = .35;
        q.op = op * (1 - k * k);
        q.s[0] = q.s[1] = .2 + ab * d / l;
        q.x = o.x + Math.sin(an) * d;
        q.z = o.z + Math.cos(an) * d;
      }
    }));
  },
  muro: function muro(o, an, ab, raio, _temp2) {
    var _this13 = this;
    var _ref1 = _temp2 === void 0 ? {} : _temp2,
      _ref1$V = _ref1.V,
      V = _ref1$V === void 0 ? this.vis(this.agora) : _ref1$V,
      _ref1$alt = _ref1.alt,
      alt = _ref1$alt === void 0 ? [.45, 1.1, 1.75] : _ref1$alt,
      _ref1$op = _ref1.op,
      op = _ref1$op === void 0 ? .9 : _ref1$op;
    var _loop5 = function _loop5() {
      var _step27$value = _step27.value,
        i = _step27$value[0],
        y = _step27$value[1];
      for (var _i13 = 0, _arr0 = [-1, 1]; _i13 < _arr0.length; _i13++) {
        var l = _arr0[_i13];
        _this13.fx.folha({
          forma: 'arco',
          est: i % 2 ? V.x : V.e,
          c: i % 2 ? V.cx : V.c,
          x: o.x,
          y: y,
          z: o.z,
          ry: an,
          v: 9,
          fase: .33,
          op: op,
          p: [l * ab, 0, .7],
          segue: function segue(q) {
            var r = raio();
            if (!r || q.t > 3) {
              q.acaba = 1;
              return;
            }
            q.fase = .33 + .03 * Math.sin(q.t * 40 + i);
            q.s[0] = q.s[1] = q.s[2] = r + .3;
            q.p[2] = Math.max(.3, 1 - 1.3 / (r + .3));
            q.op = op * Math.min(1, 12 / (r + 8));
          }
        });
      }
    };
    for (var _iterator27 = _createForOfIteratorHelperLoose(alt.entries(), true), _step27; !(_step27 = _iterator27()).done;) {
      _loop5();
    }
  },
  fluxo: function fluxo(A, B, _temp3) {
    var _ref10 = _temp3 === void 0 ? {} : _temp3,
      _ref10$V = _ref10.V,
      V = _ref10$V === void 0 ? this.vis(this.agora) : _ref10$V,
      _ref10$w = _ref10.w,
      w = _ref10$w === void 0 ? .2 : _ref10$w,
      pode = _ref10.pode,
      _ref10$t = _ref10.t,
      t = _ref10$t === void 0 ? 9 : _ref10$t,
      _ref10$op = _ref10.op,
      op = _ref10$op === void 0 ? .9 : _ref10$op;
    return this.fx.folha({
      forma: 'faixa',
      est: V.e,
      c: V.c,
      v: 9,
      fase: .3,
      p: [w, .8, 3],
      op: op,
      segue: function segue(q) {
        if (q.t > t || pode && !pode()) {
          q.acaba = 1;
          return;
        }
        var a = A(),
          b = B(),
          dx = b.x - a.x,
          dy = b.y - a.y,
          dz = b.z - a.z,
          l = Math.hypot(dx, dy, dz) || 1;
        q.fase = q.t * .9 % .55;
        q.x = a.x;
        q.y = a.y;
        q.z = a.z;
        q.ry = Math.atan2(dx, dz);
        q.rx = -Math.asin(dy / l);
        q.s[2] = l;
        q.p[2] = l * .7;
      }
    });
  },
  junta: function junta(P, r, T, _temp4) {
    var _ref11 = _temp4 === void 0 ? {} : _temp4,
      _ref11$V = _ref11.V,
      V = _ref11$V === void 0 ? this.vis(this.agora) : _ref11$V,
      pode = _ref11.pode;
    var fx = this.fx,
      ok = function ok(q) {
        return !(pode && !pode()) || (q.acaba = 1, 0);
      },
      B = {
        est: V.e,
        c: V.c
      };
    var _loop6 = function _loop6() {
      var _arr1$_i = _arr1[_i14],
        mas = _arr1$_i[0],
        k = _arr1$_i[1],
        op = _arr1$_i[2];
      fx.folha(_extends({}, B, {
        mas: mas,
        v: T,
        op: op,
        p: [0, 9],
        segue: function segue(q) {
          if (!ok(q)) return;
          var p = P(),
            f = q.t / T;
          q.fase = .25 + .1 * Math.sin(q.t * 26);
          q.x = p.x;
          q.y = p.y;
          q.z = p.z;
          q.p[0] = q.t * 3;
          q.s[0] = q.s[1] = r * k * (.25 + .75 * f) * (1 + .08 * Math.sin(q.t * 38));
        }
      }));
    };
    for (var _i14 = 0, _arr1 = [['mancha', 1.5, .9], ['estouro', 2.3, .7]]; _i14 < _arr1.length; _i14++) {
      _loop6();
    }
    var _loop7 = function _loop7() {
      var w = rnd(6.28),
        h = rnd(-1, 1);
      fx.folha(_extends({}, B, {
        est: i % 2 ? V.x : V.e,
        c: i % 2 ? V.cx : V.c,
        forma: 'faixa',
        espera: i / 9,
        v: .3,
        p: [r * .16, .2, 1.5],
        ry: w,
        rx: h,
        segue: function segue(q) {
          if (!ok(q)) return;
          var p = P(),
            k = 1 - q.t / q.v,
            d = r * (1 + 3 * k),
            c = Math.cos(h);
          q.fase = .2;
          q.s[2] = r * 1.6 * k + .05;
          q.x = p.x - Math.sin(w) * c * d;
          q.y = p.y + Math.sin(h) * d;
          q.z = p.z - Math.cos(w) * c * d;
        }
      }));
    };
    for (var i = 0; i < T * 9; i++) {
      _loop7();
    }
  },
  orbe: function orbe(e, r, V) {
    if (V === void 0) {
      V = this.vis(this.agora);
    }
    var L = this,
      B = {
        est: V.e,
        c: V.c,
        v: 9
      };
    L.fx.folha(_extends({}, B, {
      forma: 'casca',
      fase: .2,
      segue: function segue(q) {
        if (!L.extras.includes(e)) {
          q.acaba = 1;
          return;
        }
        var P = e.pos || e;
        q.x = P.x;
        q.y = P.y;
        q.z = P.z;
        q.ry = e.t * 7;
        q.rx = e.t * 4;
        q.s[0] = q.s[1] = q.s[2] = r;
        q.fase = .15 + .1 * Math.sin(e.t * 20);
      }
    }));
    L.fx.folha(_extends({}, B, {
      mas: 'mancha',
      fase: .2,
      op: .95,
      segue: function segue(q) {
        if (!L.extras.includes(e)) {
          q.acaba = 1;
          return;
        }
        var P = e.pos || e;
        q.x = P.x;
        q.y = P.y;
        q.z = P.z;
        q.s[0] = q.s[1] = r * 1.45;
        q.p[0] = e.t * 6;
      }
    }));
  },
  selo: function selo(P, r, T, _temp5) {
    var _this14 = this;
    var _ref12 = _temp5 === void 0 ? {} : _temp5,
      _ref12$V = _ref12.V,
      V = _ref12$V === void 0 ? this.vis(this.agora) : _ref12$V,
      pode = _ref12.pode,
      _ref12$op = _ref12.op,
      op = _ref12$op === void 0 ? .9 : _ref12$op;
    return this.fx.folha({
      forma: 'plana',
      mas: 'selo',
      est: V.e == 'ki' || V.e == 'raio' ? V.e : 'mald',
      c: V.c,
      rx: -Math.PI / 2,
      y: .06,
      s: r,
      v: T,
      op: op,
      segue: function segue(q) {
        if (pode && !pode()) {
          q.acaba = 1;
          return;
        }
        var p = P();
        q.x = p.x;
        q.z = p.z;
        q.rz += _this14.dt * .8;
        q.fase = Math.min(.5, q.t / T);
      }
    });
  },
  espirra: function espirra(x, z, R, _temp6) {
    var _ref13 = _temp6 === void 0 ? {} : _temp6,
      _ref13$V = _ref13.V,
      V = _ref13$V === void 0 ? this.vis(this.agora) : _ref13$V,
      _ref13$n = _ref13.n,
      n = _ref13$n === void 0 ? 5 : _ref13$n,
      _ref13$h = _ref13.h,
      h = _ref13$h === void 0 ? 1 : _ref13$h;
    var fx = this.fx;
    fx.aro(x, z, R * 1.3, V.e, V.c, {
      v: .5
    });
    fx.aro(x, z, R * .8, V.x, V.cx, {
      v: .6,
      espera: .06
    });
    for (var i = 0; i < n; i++) {
      var w = i / n * 6.28 + .4;
      fx.folha({
        mas: 'coroa',
        est: i % 2 ? V.x : V.e,
        c: i % 2 ? V.cx : V.c,
        x: x + Math.sin(w) * R * .5,
        y: h * .55,
        z: z + Math.cos(w) * R * .5,
        s: [R * .75, h * .7, 1],
        v: .5
      });
    }
  },
  giro: function giro(m, R, pode, _temp7) {
    var _this15 = this;
    var _ref14 = _temp7 === void 0 ? {} : _temp7,
      _ref14$V = _ref14.V,
      V = _ref14$V === void 0 ? this.vis(m) : _ref14$V,
      broca = _ref14.broca,
      _ref14$h = _ref14.h,
      h = _ref14$h === void 0 ? .9 : _ref14$h,
      _ref14$k = _ref14.k,
      k = _ref14$k === void 0 ? 3 : _ref14$k;
    var _loop8 = function _loop8(i) {
      _this15.fx.folha({
        forma: 'arco',
        est: i % 2 ? V.x : V.e,
        c: i % 2 ? V.cx : V.c,
        v: 9,
        p: [0, 4.4, .55],
        segue: function segue(q, dt) {
          if (!pode() || m.sumiu) {
            q.acaba = 1;
            return;
          }
          q.fase = .36;
          var d = broca ? (i - 1) * .55 : 0,
            s = R * (broca ? .75 + i * .18 : 1 - i * .18);
          q.w = (q.w === undefined ? i * 2.1 : q.w) + dt * 17;
          q.p[0] = q.w;
          q.p[1] = q.w + 4.4;
          q.x = m.x - Math.sin(m.yaw) * d;
          q.z = m.z - Math.cos(m.yaw) * d;
          q.y = broca ? m.y + .75 : Math.max(0, m.alto) + h * (.4 + i * .45);
          q.s[0] = q.s[1] = q.s[2] = s;
          q.ry = m.yaw;
          q.rx = broca ? Math.PI / 2 : 0;
        }
      });
    };
    for (var i = 0; i < k; i++) {
      _loop8(i);
    }
    if (broca) this.fx.folha({
      forma: 'cone',
      est: V.e,
      c: V.c,
      v: 9,
      op: .7,
      p: [R * .9, .08, 2.4],
      segue: function segue(q) {
        if (!pode() || m.sumiu) {
          q.acaba = 1;
          return;
        }
        q.fase = .2 + .1 * Math.sin(q.t * 30);
        q.x = m.x;
        q.y = m.y + .75;
        q.z = m.z;
        q.ry = m.yaw;
        q.s[2] = R * 2;
      }
    });
  },
  marca: function marca(x, z, R, t, V) {
    if (t === void 0) {
      t = 1.4;
    }
    if (V === void 0) {
      V = this.vis(this.agora);
    }
    this.fx.folha({
      forma: 'plana',
      est: V.e,
      c: V.c,
      x: x,
      y: .05,
      z: z,
      rx: -Math.PI / 2,
      rz: rnd(6),
      s: R,
      v: t,
      op: .85
    });
  }
});
mob('tigre', {
  corpo: 'quad',
  nome: 'Tigres-dentes-de-sabre',
  dica: 'Um deles some no mato e dá a volta. Olhe o capim mexendo: saia do bote e ele capota, ou bata no capim pra tirar ele de lá.',
  ficha: {
    vida: 78,
    r: .6,
    vel: 5.6,
    roda: 5.4,
    alt: 1.5
  },
  n: 3,
  chefe: 1,
  fim: 'A mãe da ninhada caiu! Os outros fugiram.',
  sobre: 'Listras, presas grandes e orelha baixa. A líder é branca.',
  entra: _regenerator().m(function entra(L, m, J, a) {
    return _regenerator().w(function (_context24) {
      while (1) switch (_context24.n) {
        case 0:
          if (!m.chefe) {
            _context24.n = 2;
            break;
          }
          a.toca('rugido', .1);
          return _context24.d(_regeneratorValues(L.esp(1.3)), 1);
        case 1:
          a.toca(null, .15);
        case 2:
          return _context24.a(2);
      }
    }, entra);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, s, ca, a0, e, w, R, x, z, i, b;
    return _regenerator().w(function (_context25) {
      while (1) switch (_context25.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context25.n = 8;
            break;
          }
          a.toca('some', .1);
          return _context25.d(_regeneratorValues(L.ate(m, .25)), 1);
        case 1:
          L.fx.poeira(m.x, m.z, 6, .6);
          L.some(m, 1);
          t = 0;
          s = lado1(), ca = [0x4f9a34, 0x86c850, 0x6fb842];
          m.capim = 1;
          a0 = ang(J, m), e = L.coisa(function (dt, e) {
            e.x = m.x;
            e.z = m.z;
            return m.oculto && !m.morto;
          }, null, {
            apanha: function apanha() {
              if (!m.oculto) return;
              L.some(m, 0);
              L.hud.fala('Achou o tigre!');
              L.derruba(m, 'capota', 1.5, 1.85);
              L.bate(m, 8, J.yaw, 3, {
                exp: 1
              });
            }
          });
        case 2:
          if (!(t < 1.5)) {
            _context25.n = 4;
            break;
          }
          t += L.dt;
          w = a0 + s * t * 1.9, R = 4.6 - t * .5, x = J.x + Math.sin(w) * R, z = J.z + Math.cos(w) * R;
          L.move(m, x - m.x, z - m.z, Math.min(9, Math.hypot(x - m.x, z - m.z) * 6));
          if (Math.random() < L.dt * 40) for (i = 0; i < 2; i++) L.fx.solta({
            cubo: 1,
            x: m.x + rnd(-.4, .4),
            y: .3,
            z: m.z + rnd(-.4, .4),
            vx: rnd(-1, 1),
            vy: rnd(1.5, 3),
            vz: rnd(-1, 1),
            r: .14,
            cor: ca[i],
            v: .5,
            g: 12
          });
          _context25.n = 3;
          return;
        case 3:
          _context25.n = 2;
          break;
        case 4:
          L.move(m, 0, 0, 0);
          L.some(m, 0);
          m.yaw = ang(m, J);
          m.aviso = .42;
          m.alc = 6;
          a.toca('agacha', .02);
          a.ct = .3;
        case 5:
          if (!(a.ct < .62)) {
            _context25.n = 7;
            break;
          }
          L.vira(m, 8);
          _context25.n = 6;
          return;
        case 6:
          _context25.n = 5;
          break;
        case 7:
          _context25.n = 15;
          break;
        case 8:
          if (!(dst(m, J) < 3 && Math.random() < .6)) {
            _context25.n = 10;
            break;
          }
          return _context25.d(_regeneratorValues(L.bat(m, {
            c: 'patada',
            h: [[.5, 2, 1, 10, 6, 5]],
            chega: 1.5,
            br: .6,
            cor: 0xfff0cf
          })), 9);
        case 9:
          return _context25.a(2);
        case 10:
          if (!(dst(m, J) > 6.5)) {
            _context25.n = 11;
            break;
          }
          return _context25.d(_regeneratorValues(L.chega(m, 5.6, 1.4, 7)), 11);
        case 11:
          a.toca('agacha', .1);
          m.aviso = .62;
          m.longe = 1;
        case 12:
          if (!(a.ct < .62)) {
            _context25.n = 14;
            break;
          }
          L.vira(m, 7);
          _context25.n = 13;
          return;
        case 13:
          _context25.n = 12;
          break;
        case 14:
          m.longe = 0;
        case 15:
          return _context25.d(_regeneratorValues(L.bote(m, {
            dano: 14,
            R: 1.2
          })), 16);
        case 16:
          b = _context25.v;
          if (!b) {
            _context25.n = 18;
            break;
          }
          a.toca('pousa', .05);
          return _context25.d(_regeneratorValues(L.esp(.4)), 17);
        case 17:
          a.toca(null, .1);
          _context25.n = 19;
          break;
        case 18:
          L.empurra(m, 6);
          return _context25.d(_regeneratorValues(L.aberto(m, 'capota', 1.5, 1.85)), 19);
        case 19:
          return _context25.a(2);
      }
    }, ia);
  })
});
mob('urso', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Ladrões urso',
  dica: 'O golpe de cima pra baixo prende a espada no chão: saia da frente e bata enquanto ele puxa. Derrube assim e a espada fica pra trás.',
  ficha: {
    vida: 105,
    r: .6,
    vel: 4.2,
    roda: 5,
    alt: 2.0,
    tam: 1.18
  },
  n: 3,
  chefe: 1,
  fim: 'O chefe dos ladrões caiu! Largaram tudo e correram.',
  sobre: 'O urso de colete e sabre que aparece no começo do anime. O chefe tem pelo marrom e faixa vermelha.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var d, p;
    return _regenerator().w(function (_context26) {
      while (1) switch (_context26.n) {
        case 0:
          d = dst(m, J);
          m.n = (m.n || m.id) + 1;
          if (!m.semEsp) {
            _context26.n = 2;
            break;
          }
          return _context26.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.9, 1.1, 8, 4, 5], [.70, 2, 1.1, 10, 8, 6]],
            chega: 1.6,
            br: .8
          })), 1);
        case 1:
          return _context26.a(2);
        case 2:
          if (!(m.n % 3 == 0)) {
            _context26.n = 4;
            break;
          }
          return _context26.d(_regeneratorValues(L.bat(m, {
            c: 'gira',
            h: [[.6, 2.7, 3.2, 13, 9, 4]],
            chega: 2,
            br: .7,
            cor: 0xe6eef4,
            gira: 3
          })), 3);
        case 3:
          return _context26.a(2);
        case 4:
          if (!(m.n % 3 == 1)) {
            _context26.n = 6;
            break;
          }
          return _context26.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2.4, 1.2, 12, 7, 5]],
            chega: 2,
            br: .5,
            cor: 0xe6eef4
          })), 5);
        case 5:
          return _context26.a(2);
        case 6:
          return _context26.d(_regeneratorValues(L.chega(m, 2.6, 2, 5)), 7);
        case 7:
          a.toca('talho', .1);
          m.aviso = .84;
          m.alc = 3.4;
        case 8:
          if (!(a.ct < .76)) {
            _context26.n = 10;
            break;
          }
          L.vira(m, 4);
          _context26.n = 9;
          return;
        case 9:
          _context26.n = 8;
          break;
        case 10:
          L.empurra(m, 6);
          return _context26.d(_regeneratorValues(L.ate(m, .84)), 11);
        case 11:
          p = L.frente(m, 1.9);
          L.acerta(m, 2.8, .5, 20, 10, {
            sobe: 5
          });
          L.treme(.3, m);
          L.fx.poeira(p.x, p.z, 9, .9);
          L.fx.cubos(p.x, .1, p.z, 9, 5, L.fx.terra, .22);
          m.aviso = 0;
          m.brecha = 1.45;
          m.presa = 1;
          L.hud.fala('A espada prendeu!');
          return _context26.d(_regeneratorValues(L.ate(m, 2.3)), 12);
        case 12:
          m.presa = 0;
          m.brecha = 0;
          return _context26.d(_regeneratorValues(L.ate(m, 2.7)), 13);
        case 13:
          a.toca(null, .1);
        case 14:
          return _context26.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.presa && (op.forte || op.exp) && !m.semEsp) {
      m.semEsp = 1;
      m.presa = 0;
      var p = L.frente(m, 1.6),
        g = L.peca([[0, .55, 0, .06, 1.0, .16, 0xdfe6ee, .25], [0, 1.1, .14, .1, .08, .34, 0xe0b53e, .25], [0, 1.3, .2, .07, .36, .07, 0x6a4428, .25]]);
      g.position.set(p.x, 0, p.z);
      g.rotation.y = m.yaw;
      L.coisa(function (dt, e) {
        return e.t < 30;
      }, g);
      L.hud.fala('Perdeu a espada!');
    }
  },
  nasce: function nasce(L, m) {
    m.a.extra = function (B_) {
      if (m.semEsp && B_.ferro) B_.ferro.s = .001;
    };
  }
});
mob('yeti', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Yetis',
  dica: 'Cada um luta de um jeito: um rola em bola, um joga gelo (rebata batendo) e um congela o chão (pule). Faça o que rola bater no outro.',
  ficha: {
    vida: 150,
    r: .75,
    vel: 3.6,
    roda: 6,
    alt: 2.35,
    tam: 1.28,
    firme: 1
  },
  n: 3,
  longe: 10,
  cam: 9.6,
  camY: 1.3,
  sobre: 'O Buyon do gelo virou yeti de chifre e presa. Na versão alfa tem gelo nas costas.',
  graca: 'brado',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var k, o, par, r, g, p, an, pb, _loop9, i, q, _p4;
    return _regenerator().w(function (_context28) {
      while (1) switch (_context28.n) {
        case 0:
          k = m.id % 3;
          m.n = (m.n || 0) + 1;
          if (!(dst(m, J) < 2.4 && m.n % 2)) {
            _context28.n = 2;
            break;
          }
          return _context28.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 2, 1.1, 11, 5, 4], [.7, 2.1, 1.1, 13, 9, 5]],
            chega: 1.5,
            br: .8
          })), 1);
        case 1:
          return _context28.a(2);
        case 2:
          if (!(k == 0)) {
            _context28.n = 8;
            break;
          }
          a.toca('agacha', .1);
          m.aviso = .6;
          m.longe = 1;
        case 3:
          if (!(a.ct < .6)) {
            _context28.n = 5;
            break;
          }
          L.vira(m, 4);
          _context28.n = 4;
          return;
        case 4:
          _context28.n = 3;
          break;
        case 5:
          m.longe = 0;
          a.toca('bola', .1);
          o = m.yaw;
          par = null;
          return _context28.d(_regeneratorValues(L.reta(m, {
            v: 12,
            t: 1.5,
            R: 1,
            dano: 18,
            emp: 12,
            sobe: 6,
            cada: function cada() {
              if (a.ct > .5) a.ct -= .5;
              L.fx.poeira(m.x, m.z, 1, .8, .7);
              par = L.vivos(m).find(function (q) {
                return dst(q, m) < q.r + m.r + .2 && !q.rolou;
              });
              return !par;
            }
          })), 6);
        case 6:
          r = _context28.v;
          if (par) {
            par.rolou = 1;
            L.pausa = .09;
            L.treme(.5);
            L.hud.fala('Strike!');
            L.fx.estrela(V3(par.x, 1.3, par.z), 12, 2, 0xffc93a);
            L.bate(par, 30, o, 8, {
              exp: 1
            });
            if (!par.morto) {
              L.derruba(par, 'tomba', 2.2, 2.55);
            }
            par.rolou = 0;
          }
          L.treme(.25, m);
          return _context28.d(_regeneratorValues(L.aberto(m, par || r == 'errou' ? 'tomba' : 'tonto', par || r == 'errou' ? 2.2 : 1, par || r == 'errou' ? 2.55 : 1.2)), 7);
        case 7:
          return _context28.a(2);
        case 8:
          if (!(k == 1)) {
            _context28.n = 15;
            break;
          }
          a.toca('chao', .1);
          m.aviso = .5;
          m.longe = 1;
          return _context28.d(_regeneratorValues(L.ate(m, .72)), 9);
        case 9:
          L.fx.cubos(m.x + Math.sin(m.yaw), .2, m.z + Math.cos(m.yaw), 8, 4, [0xbfe4f8, 0xffffff], .25);
          a.toca('joga', .12);
        case 10:
          if (!(a.ct < .44)) {
            _context28.n = 12;
            break;
          }
          L.vira(m, 6);
          _context28.n = 11;
          return;
        case 11:
          _context28.n = 10;
          break;
        case 12:
          return _context28.d(_regeneratorValues(L.ate(m, .5)), 13);
        case 13:
          g = L.peca([[0, 0, 0, .8, .7, .7, 0xa8d8f2], [.2, .25, .1, .5, .5, .5, 0xd6f0fc], [-.25, -.15, -.1, .5, .5, .6, 0x8fc8ea]]), p = a.m.ponto('maoD', -.41, .7, .1);
          L.tiro(p, ang(p, J), {
            m: g,
            v: 12,
            vy: .6,
            g: 1.2,
            r: .5,
            dano: 15,
            emp: 8,
            raio: .8,
            rebate: 1,
            danoV: 40,
            dono: m,
            rastro: 0xe8f6ff,
            vida: 2,
            op: {
              sobe: 4
            },
            fim: function fim(e) {
              return L.fx.cubos(e.x, e.y, e.z, 12, 5, [0xbfe4f8, 0xffffff, 0x8fc8ea], .28);
            }
          });
          m.aviso = 0;
          m.brecha = .9;
          return _context28.d(_regeneratorValues(L.ate(m, 1.15)), 14);
        case 14:
          a.toca(null, .1);
          return _context28.a(2);
        case 15:
          a.toca('sopra', .1);
          m.aviso = .62;
          m.longe = 1;
        case 16:
          if (!(a.ct < .6)) {
            _context28.n = 18;
            break;
          }
          L.vira(m, 4);
          _context28.n = 17;
          return;
        case 17:
          _context28.n = 16;
          break;
        case 18:
          an = m.yaw, pb = a.m.ponto('cabeca', 0, 1.5, .3);
          _loop9 = _regenerator().m(function _loop9(i) {
            return _regenerator().w(function (_context27) {
              while (1) switch (_context27.n) {
                case 0:
                  L.coisa(function (dt, e) {
                    if (e.t < i * .22) return true;
                    L.sopro(pb, an, 5, 1.1, {
                      t: .5,
                      rx: .25,
                      op: .6
                    });
                    return false;
                  });
                case 1:
                  return _context27.a(2);
              }
            }, _loop9);
          });
          i = 0;
        case 19:
          if (!(i < 3)) {
            _context28.n = 21;
            break;
          }
          return _context28.d(_regeneratorValues(_loop9(i)), 20);
        case 20:
          i++;
          _context28.n = 19;
          break;
        case 21:
          L.linha(m, 7, 1.35, {
            r: .85,
            t: .18,
            cada: .07,
            dano: 9,
            cor: [0xa8d8f2, 0xc4e8fa, 0x8fc8ea],
            alt: 1.5,
            n: 6,
            sobe: 2,
            emp: 1,
            luz: [0xffffff, 0xbfe4f8],
            po: 0xf2f8ff,
            fica: 1,
            pega: function pega() {
              J.trava = .9;
              L.hud.fala('Congelou o pé!');
            }
          }, an);
          q = 0;
        case 22:
          if (!(a.ct < 1.5)) {
            _context28.n = 24;
            break;
          }
          if ((q -= L.dt) < 0) {
            q = .05;
            _p4 = a.m.ponto('cabeca', 0, 1.5, .3);
            L.fx.solta({
              x: _p4.x,
              y: _p4.y,
              z: _p4.z,
              vx: Math.sin(an + rnd(-.3, .3)) * 11,
              vy: -1,
              vz: Math.cos(an + rnd(-.3, .3)) * 11,
              r: .22,
              cor: 0xe8f6ff,
              v: .5,
              cresce: 2
            });
          }
          _context28.n = 23;
          return;
        case 23:
          _context28.n = 22;
          break;
        case 24:
          m.aviso = 0;
          m.brecha = .9;
          return _context28.d(_regeneratorValues(L.ate(m, 1.9)), 25);
        case 25:
          a.toca(null, .12);
        case 26:
          return _context28.a(2);
      }
    }, ia);
  })
});
mob('pirata', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Piratas',
  dica: 'Bata bem na hora em que o sabre vem: a lâmina voa da mão dele. O capitão rola barris acesos, chute de volta.',
  ficha: {
    vida: 66,
    r: .42,
    vel: 5,
    roda: 5,
    alt: 2
  },
  n: 5,
  chefe: 1,
  vagas: 2,
  fim: 'O capitão caiu! Os piratas pularam no mar.',
  sobre: 'Camisa listrada, tapa-olho e bomba no cinto. O capitão usa chapéu com a caveira.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var g, p, h, gr;
    return _regenerator().w(function (_context29) {
      while (1) switch (_context29.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.chefe && m.n % 2)) {
            _context29.n = 6;
            break;
          }
          a.toca('chao', .1);
          m.aviso = .7;
          m.longe = 1;
        case 1:
          if (!(a.ct < .66)) {
            _context29.n = 3;
            break;
          }
          L.vira(m, 5);
          _context29.n = 2;
          return;
        case 2:
          _context29.n = 1;
          break;
        case 3:
          return _context29.d(_regeneratorValues(L.ate(m, .72)), 4);
        case 4:
          g = L.peca([[0, 0, 0, .62, .62, .8, 0x8a5a34], [0, 0, .25, .68, .68, .1, 0x3a3a42], [0, 0, -.25, .68, .68, .1, 0x3a3a42]]), p = L.frente(m, .9), h = new THREE.Group();
          h.add(g);
          gr = 0;
          L.tiro({
            x: p.x,
            y: .36,
            z: p.z
          }, m.yaw, {
            m: h,
            v: 8.5,
            dano: 20,
            raio: .75,
            emp: 10,
            rebate: 1,
            danoV: 50,
            dono: m,
            vida: 2.4,
            rastro: 0xffb04a,
            r: .3,
            op: {
              sobe: 6
            },
            passa: function passa(e, dt) {
              gr += dt * 11;
              g.rotation.z = gr;
              g.children.forEach(function (b) {
                return b.material.uniforms.Flash.value = Math.sin(e.t * 26) > .4 ? .6 : 0;
              });
            },
            fim: function fim(e) {
              L.fx.explode(e.x, .6, e.z, 1.8);
              L.treme(.5, e);
            }
          });
          m.aviso = 0;
          m.brecha = .7;
          return _context29.d(_regeneratorValues(L.ate(m, 1.6)), 5);
        case 5:
          a.toca(null, .1);
          return _context29.a(2);
        case 6:
          if (!m.semArma) {
            _context29.n = 8;
            break;
          }
          return _context29.d(_regeneratorValues(L.bat(m, {
            c: 'estoca',
            h: [[.46, 1.6, .9, 7, 6, 6]],
            chega: 1.4,
            br: .9
          })), 7);
        case 7:
          return _context29.a(2);
        case 8:
          m.janela = 1;
          return _context29.d(_regeneratorValues(L.bat(m, m.n % 3 ? {
            c: 'corte',
            h: [[.52, 2.1, 1.2, 10, 6, 6]],
            chega: 1.9,
            br: .55,
            cor: 0xe6eef4
          } : {
            c: 'estoca',
            h: [[.46, 2.4, .6, 11, 6, 9]],
            chega: 2.3,
            br: .7,
            cor: 0xe6eef4
          })), 9);
        case 9:
          m.janela = 0;
        case 10:
          return _context29.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (!m.semArma && !op.exp && m.janela && m.aviso > 0 && m.aviso < .34) {
      m.semArma = 1;
      m.janela = 0;
      var p = V3(m.x, 1.3, m.z),
        g = L.peca([[0, 0, 0, .05, .1, .8, 0xdfe6ee], [0, 0, -.45, .1, .2, .1, 0xe0b53e]]);
      var v = 7,
        y = 1.3;
      L.fx.estrela(p, 12, 1.5, 0xffe9a0);
      L.hud.fala('Desarmado!');
      L.pausa = .08;
      L.coisa(function (dt, e) {
        if (y > .06 || v > 0) {
          v -= 16 * dt;
          y = Math.max(.06, y + v * dt);
          g.rotation.x += dt * 14;
          g.position.set(m.x0 + Math.sin(an + .6) * e.t * 2.4, y, m.z0 + Math.cos(an + .6) * e.t * 2.4);
          if (y <= .06) {
            v = 0;
            g.rotation.set(0, 1, 1.57);
          }
        }
        return e.t < 20;
      }, g);
      m.x0 = m.x;
      m.z0 = m.z;
      return 2;
    }
  },
  nasce: function nasce(L, m) {
    m.a.extra = function (B_) {
      if (m.semArma && B_.ferro) B_.ferro.s = .001;
    };
  }
});
mob('ptero', {
  corpo: 'asa',
  bate: 7,
  abre: 30,
  nome: 'Pterodáctilos',
  dica: 'Eles mergulham e te levam pro alto: bata ou esquive pra fazer ele despencar. Saia do mergulho e o bico crava no chão.',
  ficha: {
    vida: 48,
    r: .6,
    vel: 6.5,
    roda: 6.5,
    alt: 1.6,
    voa: 3.4,
    tam: 1.25
  },
  n: 3,
  nAlfa: 3,
  cam: 10.5,
  camY: 1.8,
  longeVer: 7.5,
  longe: 11,
  vagas: 1,
  sobre: 'Os pterodáctilos dos desertos do anime, com 4 blocos de asa. A versão alfa é vermelha.',
  passo: {
    am: 0
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var an, p, i, w, v, _w5, t, pegou, r, _t4, h;
    return _regenerator().w(function (_context30) {
      while (1) switch (_context30.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context30.n = 5;
            break;
          }
          m.longe = 1;
          a.toca('sopra', .1);
          m.aviso = .5;
        case 1:
          if (!(a.ct < .5)) {
            _context30.n = 3;
            break;
          }
          L.vira(m, 6);
          _context30.n = 2;
          return;
        case 2:
          _context30.n = 1;
          break;
        case 3:
          an = ang(m, J), p = {
            x: m.x,
            z: m.z
          };
          L.sopro({
            x: p.x,
            y: 1.3,
            z: p.z
          }, an, 7.5, 2.3, {
            t: .6
          });
          L.muro(p, an, .5, function () {
            var r = .6;
            return function () {
              return (r += L.dt * 14 / 6) < 8.5 && r;
            };
          }());
          for (i = 0; i < 9; i++) {
            w = an + rnd(-.5, .5), v = rnd(6, 16);
            L.fx.solta({
              x: p.x,
              y: rnd(.3, 2.5),
              z: p.z,
              vx: Math.sin(w) * v,
              vy: rnd(1),
              vz: Math.cos(w) * v,
              r: rnd(.25, .5),
              cor: L.fx.po,
              v: .7,
              cresce: 1.8
            });
          }
          if (dst(m, J) < 8 && Math.abs(difa(an, ang(m, J))) < .5) L.fere(5, m, 13, {
            sobe: 3
          });
          m.aviso = 0;
          return _context30.d(_regeneratorValues(L.ate(m, 1.2)), 4);
        case 4:
          a.toca(null, .1);
          return _context30.a(2);
        case 5:
          if (!(dst(m, J) < 5)) {
            _context30.n = 9;
            break;
          }
          _w5 = ang(J, m);
          t = 0;
        case 6:
          if (!(dst(m, J) < 6.5 && t < .8)) {
            _context30.n = 8;
            break;
          }
          t += L.dt;
          L.move(m, Math.sin(_w5), Math.cos(_w5), 7);
          _context30.n = 7;
          return;
        case 7:
          _context30.n = 6;
          break;
        case 8:
          L.move(m, 0, 0, 0);
        case 9:
          a.toca('mira', .1);
          m.aviso = .7;
          m.longe = 1;
        case 10:
          if (!(a.ct < .7)) {
            _context30.n = 12;
            break;
          }
          L.vira(m, 7);
          _context30.n = 11;
          return;
        case 11:
          _context30.n = 10;
          break;
        case 12:
          m.longe = 0;
          a.toca('mergulha', .06);
          m.alto0 = .25;
          m.altoV = 7;
          pegou = 0;
          return _context30.d(_regeneratorValues(L.reta(m, {
            v: 14,
            t: 1,
            R: .8,
            dano: 8,
            emp: 0,
            sobe: .1,
            cada: function cada(q) {
              return m.alto < 1.6 || q < .7;
            }
          })), 13);
        case 13:
          r = _context30.v;
          if (!(r == 'pegou' && !J.morto)) {
            _context30.n = 21;
            break;
          }
          pegou = 1;
          L.giro(m, 1.5, function () {
            return J.preso == m;
          }, {
            h: -.4,
            k: 2
          });
          J.inv = 0;
          a.toca('agarra', .05);
          _t4 = 0, h = .3;
          J.preso = m;
          J.gol = null;
          m.altoV = 30;
          J.sac = 0;
        case 14:
          if (!(_t4 < 1.7 && !J.morto && J.preso == m)) {
            _context30.n = 19;
            break;
          }
          _t4 += L.dt;
          h = Math.min(4.4, h + L.dt * 3.4);
          m.alto0 = h;
          if (a.ct > .6) a.ct -= .3;
          L.move(m, Math.sin(m.yaw), Math.cos(m.yaw), 4);
          J.x = m.x;
          J.z = m.z;
          J.y = Math.max(.01, m.alto - 1.5);
          J.vy = 0;
          if (J.gol && !J.golV) {
            J.golV = 1;
            J.sac++;
            L.bate(m, 9, m.yaw, 0, {
              exp: 1
            });
          }
          if (!J.gol) J.golV = 0;
          if (!(J.esq > 0 || J.sac > 1)) {
            _context30.n = 17;
            break;
          }
          J.preso = null;
          L.hud.fala('Soltou!');
          m.altoV = 9;
          m.alto0 = 0;
          L.move(m, 0, 0, 0);
          return _context30.d(_regeneratorValues(L.esp(.3)), 15);
        case 15:
          L.treme(.3, m);
          L.fx.poeira(m.x, m.z, 10, 1);
          return _context30.d(_regeneratorValues(L.aberto(m, 'tonto', 2, 2.4)), 16);
        case 16:
          m.altoV = 5;
          return _context30.a(2);
        case 17:
          _context30.n = 18;
          return;
        case 18:
          _context30.n = 14;
          break;
        case 19:
          L.move(m, 0, 0, 0);
          if (J.preso == m) {
            J.preso = null;
            J.vy = -6;
            J.caindo = 1;
            L.fere(12, m, 2, {
              sobe: -4
            });
          }
          a.toca('sobe', .1);
          m.altoV = 5;
          m.alto0 = undefined;
          return _context30.d(_regeneratorValues(L.ate(m, .8)), 20);
        case 20:
          a.toca(null, .1);
          return _context30.a(2);
        case 21:
          m.alto0 = 0;
          L.treme(.2, m);
          L.fx.poeira(m.x, m.z, 8, .8);
          L.fx.cubos(m.x, .1, m.z, 6, 4, L.fx.terra, .2);
          L.hud.fala('O bico cravou no chão!');
          return _context30.d(_regeneratorValues(L.aberto(m, 'tonto', 1.8, 2.2)), 22);
        case 22:
          m.altoV = 5;
        case 23:
          return _context30.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (L.J.preso == m && !op.exp) return true;
  }
});
mob('androide', {
  corpo: 'hum',
  postura: 'reto',
  nome: 'Androides do Gero',
  dica: 'A mão dele suga sua energia e devolve em raio. Esquive pra se soltar, e bata na mochila das costas: dano dobrado.',
  ficha: {
    vida: 120,
    r: .48,
    vel: 4.2,
    roda: 6,
    alt: 2.05,
    tam: 1.08,
    firme: 1
  },
  n: 2,
  nAlfa: 3,
  longe: 8,
  vagas: 1,
  sobre: 'Modelo de teste do laboratório do Gero, com a cara branca e o gerador nas costas. A versão alfa é preta com olho azul.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var k, i, p, J0, q, n, _loop0, _i15, _arr10, sol, an;
    return _regenerator().w(function (_context32) {
      while (1) switch (_context32.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0 || m.carga)) {
            _context32.n = 8;
            break;
          }
          a.toca('aponta', .1);
          m.aviso = .6;
          m.longe = 1;
        case 1:
          if (!(a.ct < .55)) {
            _context32.n = 3;
            break;
          }
          L.vira(m, 3.5);
          _context32.n = 2;
          return;
        case 2:
          _context32.n = 1;
          break;
        case 3:
          k = m.carga ? 3 : 1;
          m.carga = 0;
          i = 0;
        case 4:
          if (!(i < 2 + k)) {
            _context32.n = 6;
            break;
          }
          L.vira(m, 9);
          p = a.m.ponto('cabeca', .07 * (i % 2 ? 1 : -1), 1.63, .2);
          L.tiro(p, m.yaw, {
            t: [.1, .1, .9],
            cor: L.alfa ? 0x7fe0ff : 0xff6a4a,
            v: 22,
            dano: 6,
            rastro: L.alfa ? 0xbff0ff : 0xffb09a,
            r: .12,
            vy: -1.2
          });
          return _context32.d(_regeneratorValues(L.esp(.15)), 5);
        case 5:
          i++;
          _context32.n = 4;
          break;
        case 6:
          m.aviso = 0;
          m.brecha = .8;
          return _context32.d(_regeneratorValues(L.ate(m, 1.85)), 7);
        case 7:
          a.toca(null, .12);
          return _context32.a(2);
        case 8:
          return _context32.d(_regeneratorValues(L.chega(m, 1.9, 2.4, 5)), 9);
        case 9:
          if (_context32.v) {
            _context32.n = 10;
            break;
          }
          return _context32.a(2);
        case 10:
          a.toca('agarra', .1);
          m.aviso = .44;
        case 11:
          if (!(a.ct < .38)) {
            _context32.n = 13;
            break;
          }
          L.vira(m, 6);
          _context32.n = 12;
          return;
        case 12:
          _context32.n = 11;
          break;
        case 13:
          L.empurra(m, 7);
          return _context32.d(_regeneratorValues(L.ate(m, .46)), 14);
        case 14:
          J0 = J.vida;
          if (L.acerta(m, 1.6, .8, 4, 0, {
            sobe: .1
          })) {
            _context32.n = 17;
            break;
          }
          m.aviso = 0;
          m.brecha = 1.2;
          return _context32.d(_regeneratorValues(L.ate(m, 1.2)), 15);
        case 15:
          a.toca('tonto', .1);
          return _context32.d(_regeneratorValues(L.esp(.5)), 16);
        case 16:
          a.toca(null, .12);
          return _context32.a(2);
        case 17:
          L.hud.fala('Ele tá sugando sua energia!');
          q = 0, n = 0;
          _loop0 = _regenerator().m(function _loop0() {
            var k;
            return _regenerator().w(function (_context31) {
              while (1) switch (_context31.n) {
                case 0:
                  k = _arr10[_i15];
                  L.fluxo(function () {
                    return {
                      x: J.x,
                      y: J.y + 1.2 + k,
                      z: J.z
                    };
                  }, function () {
                    return a.m.ponto(k > 0 ? 'maoD' : 'tronco', k > 0 ? -.41 : 0, k > 0 ? .72 : 1.2, .1);
                  }, {
                    V: {
                      e: 'ki',
                      c: [0xd8f6ff, 0x3aa8f0]
                    },
                    w: .3,
                    pode: function pode() {
                      return J.preso == m;
                    }
                  });
                case 1:
                  return _context31.a(2);
              }
            }, _loop0);
          });
          _i15 = 0, _arr10 = [-.15, .15];
        case 18:
          if (!(_i15 < _arr10.length)) {
            _context32.n = 20;
            break;
          }
          return _context32.d(_regeneratorValues(_loop0()), 19);
        case 19:
          _i15++;
          _context32.n = 18;
          break;
        case 20:
          return _context32.d(_regeneratorValues(L.prende(m, 'segura', 1.9, .85, function (t) {
            if ((q += L.dt) > .3) {
              q = 0;
              n++;
              J.vida -= 3;
              J.dor = .1;
              L.poder = Math.max(0, L.poder - 4);
              m.vida = Math.min(m.max, m.vida + 5);
            }
            if (Math.random() < L.dt * 30) {
              var _p5 = V3(J.x, J.y + 1.2, J.z);
              L.fx.solta({
                x: _p5.x + rnd(-.3, .3),
                y: _p5.y + rnd(-.5, .4),
                z: _p5.z + rnd(-.3, .3),
                vx: (m.x - J.x) * 3,
                vy: .3,
                vz: (m.z - J.z) * 3,
                r: .12,
                cor: 0x7fe3ff,
                v: .3
              });
            }
          }, .25)), 21);
        case 21:
          sol = _context32.v;
          if (!sol) {
            _context32.n = 23;
            break;
          }
          m.brecha = 1.3;
          return _context32.d(_regeneratorValues(L.aberto(m, 'tonto', 1.3, 1.5)), 22);
        case 22:
          _context32.n = 24;
          break;
        case 23:
          m.carga = 1;
          an = m.yaw;
          J.vx = Math.sin(an) * 9;
          J.vz = Math.cos(an) * 9;
          a.toca(null, .15);
          return _context32.d(_regeneratorValues(L.esp(.4)), 24);
        case 24:
          if (J.vida <= 0 && !J.morto) {
            J.inv = 0;
            L.fere(1, m, 4);
          }
        case 25:
          return _context32.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an) {
    if (Math.abs(difa(an, m.yaw)) < .9 && !(m.brecha > 0)) {
      var p = m.a.m.ponto('tronco', 0, 1.2, -.25);
      L.fx.cubos(p.x, p.y, p.z, 4, 4, [0xffd24a, 0x9aa4b0], .1);
      if (L.J.preso != m && (m.gera = (m.gera || 0) + 1) % 4 == 0) L.derruba(m, 'tonto', 1.6, 2, 'O gerador pifou!');
      return 2;
    }
  }
});
mob('freeza', {
  corpo: 'hum',
  postura: 'luta',
  nome: 'Soldados do Freeza',
  dica: 'Um mede você com o visor e os outros atiram juntos. Quebre o visor de quem tá medindo: ele explode na cara dele.',
  ficha: {
    vida: 74,
    r: .44,
    vel: 5.4,
    roda: 7,
    alt: 2
  },
  n: 5,
  chefe: 1,
  vagas: 2,
  longe: 10,
  fim: 'O capitão caiu! O pelotão fugiu.',
  sobre: 'Armadura de ombreira, roupa de treino e visor. Duas raças: a rosa de chifre e a azul.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var vivos, t, V, pode, p, _iterator28, _step28, o;
    return _regenerator().w(function (_context33) {
      while (1) switch (_context33.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          vivos = L.vivos(m).filter(function (o) {
            return !o.vaga && o.pronto;
          });
          if (!(!m.semVisor && m.n % 2 && vivos.length && !L.medindo)) {
            _context33.n = 5;
            break;
          }
          L.medindo = m;
          a.toca('defende', .1);
          m.aviso = 1.7;
          m.longe = 1;
          m.mede = 1;
          t = 0;
          L.hud.fala('Mediram você!');
          V = {
            e: 'ki',
            c: [0xe0ffe8, 0x3ad06a]
          }, pode = function pode() {
            return m.mede && !m.morto;
          };
          L.fx.folha({
            mas: 'estouro',
            est: 'ki',
            c: V.c,
            v: 1.6,
            p: [0, 8],
            segue: function segue(q) {
              if (!pode()) {
                q.acaba = 1;
                return;
              }
              var p = a.m.ponto('cabeca', .1, 1.62, .25);
              q.x = p.x;
              q.y = p.y;
              q.z = p.z;
              q.fase = .3;
              q.s[0] = q.s[1] = .35 + .08 * Math.sin(q.t * 20);
            }
          });
          L.selo(function () {
            return J;
          }, .95, 1.6, {
            V: V,
            pode: pode
          });
          L.fx.folha({
            mas: 'anel',
            est: 'ki',
            c: V.c,
            v: 1.6,
            p: [0, .1],
            segue: function segue(q) {
              if (!pode()) {
                q.acaba = 1;
                return;
              }
              q.fase = .6 - .3 * q.t / 1.6;
              q.x = J.x;
              q.y = J.y + 1.1;
              q.z = J.z;
              q.s[0] = q.s[1] = .9;
            }
          });
        case 1:
          if (!(t < 1.5)) {
            _context33.n = 3;
            break;
          }
          t += L.dt;
          L.vira(m, 8);
          if (a.ct > .9) a.ct = .5;
          if (Math.random() < L.dt * 16) {
            p = a.m.ponto('cabeca', .1, 1.62, .25);
            L.fx.solta({
              x: p.x,
              y: p.y,
              z: p.z,
              vx: 0,
              vy: .5,
              vz: 0,
              r: .1,
              cor: 0x7cf0a0,
              v: .2
            });
          }
          _context33.n = 2;
          return;
        case 2:
          _context33.n = 1;
          break;
        case 3:
          m.mede = 0;
          L.medindo = null;
          m.aviso = 0;
          for (_iterator28 = _createForOfIteratorHelperLoose(L.vivos(m).filter(function (o) {
            return o.pronto && !o.vaga;
          }).slice(0, 2), true); !(_step28 = _iterator28()).done;) {
            o = _step28.value;
            L.troca(o, L.rajada(o, 3));
          }
          return _context33.d(_regeneratorValues(L.rajada(m, 3)), 4);
        case 4:
          return _context33.a(2);
        case 5:
          if (!(dst(m, J) < 3.2)) {
            _context33.n = 7;
            break;
          }
          return _context33.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.6, 1, 6, 3, 5], [.7, 1.7, 1, 9, 8, 6]],
            chega: 1.4,
            br: .6
          })), 6);
        case 6:
          return _context33.a(2);
        case 7:
          return _context33.d(_regeneratorValues(L.rajada(m, 1)), 8);
        case 8:
          return _context33.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.mede) {
      m.mede = 0;
      m.semVisor = 1;
      L.medindo = null;
      var p = m.a.m.ponto('cabeca', .1, 1.62, .2);
      L.fx.explode(p.x, p.y, p.z, .6);
      L.fx.cubos(p.x, p.y, p.z, 8, 4, [0x7cf0a0, 0xe4e4e8], .1);
      m.vida -= 20;
      L.derruba(m, 'tonto', 2, 2.4, 'O visor explodiu!');
      L.pausa = .08;
      return m.vida <= 0 ? undefined : true;
    }
  },
  mata: function mata(L, m) {
    if (L.medindo == m) L.medindo = null;
  }
});
truque({
  rajada: _regenerator().m(function rajada(m, n) {
    var L, a, i, p;
    return _regenerator().w(function (_context34) {
      while (1) switch (_context34.n) {
        case 0:
          L = this, a = m.a;
          a.toca('aponta', .1);
          m.aviso = .5;
          m.longe = 1;
        case 1:
          if (!(a.ct < .46)) {
            _context34.n = 3;
            break;
          }
          L.vira(m, 7);
          _context34.n = 2;
          return;
        case 2:
          _context34.n = 1;
          break;
        case 3:
          i = 0;
        case 4:
          if (!(i < n)) {
            _context34.n = 6;
            break;
          }
          L.vira(m, 5);
          p = a.m.ponto('maoD', -.41, .7, .1);
          L.tiro(p, m.yaw + rnd(-.04, .04), {
            bola: 1,
            r: .2,
            cor: m.chefe ? 0xff8ad0 : 0xffe27a,
            v: 16,
            dano: 8,
            rastro: m.chefe ? 0xffc0e6 : 0xfff3b0,
            emp: 4
          });
          L.fx.estrela(p, 5, .6, 0xffe27a, .08);
          return _context34.d(_regeneratorValues(L.esp(.2)), 5);
        case 5:
          i++;
          _context34.n = 4;
          break;
        case 6:
          m.aviso = 0;
          m.brecha = .9;
          return _context34.d(_regeneratorValues(L.esp(.8)), 7);
        case 7:
          a.toca(null, .12);
        case 8:
          return _context34.a(2);
      }
    }, rajada, this);
  })
});
mob('namek', {
  corpo: 'hum',
  postura: 'luta',
  nome: 'Guerreiros namekianos',
  dica: 'O braço dele estica até você e fica esticado um instante. Desvie pro lado e bata no braço: ele perde o braço e precisa parar pra crescer outro.',
  ficha: {
    vida: 92,
    r: .48,
    vel: 5,
    roda: 6.5,
    alt: 2.05,
    tam: 1.08
  },
  n: 3,
  longe: 9,
  sobre: 'Seis namekianos diferentes: o guerreiro da vila, o campeão, o brutamonte de antena quebrada, o ancião, o novato e o vigia. O grupo é sorteado e nunca vem dois iguais. Na versão alfa cada um ganha roupa de guerra.',
  modelos: [['namek', 'Guerreiro', 1, [0x68b04a, 0x5ca040, 0x86ca60], [0x468c54, 0x3c7e4a, 0x60aa6a]], ['namek2', 'Campeão', 1.09, [0x4a9e5c, 0x3f8c52, 0x68ba74], [0x347a60, 0x2c6c54, 0x549c7a]], ['namek3', 'Brutamonte', 1.12, [0x3e7c3a, 0x356e34, 0x58964a], [0x3e6248, 0x345640, 0x587e5c]], ['namek4', 'Ancião', .97, [0x9ebc70, 0x8cac62, 0xb8d08a], [0x849e74, 0x748e66, 0xa0b88c]], ['namek5', 'Novato', .84, [0x92d45c, 0x80c250, 0xb2e87a], [0x62b068, 0x549e5a, 0x82cc84]], ['namek6', 'Vigia', 1, [0x469c84, 0x3c8a74, 0x64ba9c], [0x587c46, 0x4c6e3c, 0x789c5c]]],
  nasce: function nasce(L, m) {
    m.a.extra = function (B_) {
      if (m.semBraco) B_.anteD.s = .001;
      if (m.cresce) B_.anteD.s = m.cresce;
    };
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var _t5, w, _t6, an, o, g, C_, i, _b4, mao, l, b, cort, MX, e, p, t, s, c, k, dl, _i16, _t7, _t8, _t9;
    return _regenerator().w(function (_context35) {
      while (1) switch (_context35.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!m.semBraco) {
            _context35.n = 4;
            break;
          }
          a.toca('selo', .1);
          m.brecha = 1.3;
          L.hud.fala('Crescendo o braço!');
          _t5 = 0;
        case 1:
          if (!(_t5 < 1.3)) {
            _context35.n = 3;
            break;
          }
          _t5 += L.dt;
          if (_t5 > .9) {
            m.semBraco = 0;
            m.cresce = .1 + (_t5 - .9) / .4 * .9;
          }
          _context35.n = 2;
          return;
        case 2:
          _context35.n = 1;
          break;
        case 3:
          m.cresce = 0;
          L.fx.folha(_extends({
            mas: 'estouro',
            est: 'vento',
            c: VIS.namek.c
          }, function (_ref15) {
            var x = _ref15.x,
              y = _ref15.y,
              z = _ref15.z;
            return {
              x: x,
              y: y,
              z: z
            };
          }(a.m.ponto('maoD', -.41, .9, .1)), {
            s: 1,
            v: .35,
            p: [1, 9]
          }));
          L.vapor(m.x, 1.2, m.z, 5, .6, [0x9be070, 0xe8f8d0]);
          a.toca(null, .1);
          return _context35.a(2);
        case 4:
          if (!(dst(m, J) < 2.6 && m.n % 2)) {
            _context35.n = 6;
            break;
          }
          return _context35.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.6, 1, 8, 4, 5], [.7, 1.7, 1, 11, 9, 7]],
            chega: 1.4,
            br: .6
          })), 5);
        case 5:
          return _context35.a(2);
        case 6:
          if (!(dst(m, J) < 4)) {
            _context35.n = 10;
            break;
          }
          w = ang(J, m);
          _t6 = 0;
        case 7:
          if (!(dst(m, J) < 5 && _t6 < .7)) {
            _context35.n = 9;
            break;
          }
          _t6 += L.dt;
          L.vira(m, 9);
          L.move(m, Math.sin(w), Math.cos(w), 6);
          _context35.n = 8;
          return;
        case 8:
          _context35.n = 7;
          break;
        case 9:
          L.move(m, 0, 0, 0);
        case 10:
          a.toca('estica', .1);
          m.aviso = .42;
          m.longe = 1;
        case 11:
          if (!(a.ct < .36)) {
            _context35.n = 13;
            break;
          }
          L.vira(m, 6);
          _context35.n = 12;
          return;
        case 12:
          _context35.n = 11;
          break;
        case 13:
          return _context35.d(_regeneratorValues(L.ate(m, .4)), 14);
        case 14:
          L.golpeFx(m, 'estoca', 3.4, .5);
          an = m.yaw, o = a.m.ponto('maoD', -.41, .8, .07), g = new THREE.Group(), C_ = m.mod[L.alfa ? 4 : 3];
          for (i = 0; i < 13; i++) {
            _b4 = new THREE.Mesh(CUBO, matBloco(i % 3 == 2 ? 0xe08a96 : C_[i % 3], 16));
            _b4.scale.set(.19, .19, .72);
            _b4.position.z = i * .7 + .3;
            g.add(_b4);
          }
          mao = new THREE.Mesh(CUBO, matBloco(C_[2], 16));
          mao.scale.set(.3, .32, .34);
          g.add(mao);
          g.position.set(o.x, 1.2, o.z);
          g.rotation.y = an;
          l = .3, b = 0, cort = 0;
          MX = 9;
          _t7 = m;
          _t8 = an;
          _t9 = o;
          _t7.br = {
            an: _t8,
            o: _t9,
            get l() {
              return l;
            }
          };
          e = L.coisa(function () {
            g.children.forEach(function (c, i) {
              if (i < 13) c.visible = i * .7 < l;
            });
            mao.position.z = l + .2;
            return !e.acaba;
          }, g);
        case 15:
          if (!(l < MX)) {
            _context35.n = 18;
            break;
          }
          l += L.dt * 26;
          p = {
            x: o.x + Math.sin(an) * l,
            z: o.z + Math.cos(an) * l
          };
          if (!(!b && dst(p, J) < .85 && J.y < 1.5 && L.fere(13, m, 9))) {
            _context35.n = 16;
            break;
          }
          b = 1;
          return _context35.a(3, 18);
        case 16:
          _context35.n = 17;
          return;
        case 17:
          _context35.n = 15;
          break;
        case 18:
          m.aviso = 0;
          t = 0;
          m.esticado = 1;
          e.apanhaLinha = 1;
        case 19:
          if (!(t < (b ? .25 : 1.1))) {
            _context35.n = 22;
            break;
          }
          t += L.dt;
          s = Math.sin(an), c = Math.cos(an), k = clamp((J.x - o.x) * s + (J.z - o.z) * c, .8, l), dl = Math.hypot(o.x + s * k - J.x, o.z + c * k - J.z);
          m.bracoP = {
            x: o.x + s * k,
            z: o.z + c * k
          };
          if (!(J.gol && J.gol.t > J.gol.dur * J.gol.hit && dl < 1.7)) {
            _context35.n = 20;
            break;
          }
          cort = 1;
          return _context35.a(3, 22);
        case 20:
          _context35.n = 21;
          return;
        case 21:
          _context35.n = 19;
          break;
        case 22:
          m.esticado = 0;
          m.bracoP = null;
          if (!cort) {
            _context35.n = 25;
            break;
          }
          e.acaba = 1;
          m.semBraco = 1;
          L.pausa = .08;
          L.fx.estrela(V3(J.x + Math.sin(J.yaw), 1.2, J.z + Math.cos(J.yaw)), 12, 1.5, 0xd8ff9a);
          for (_i16 = 1; _i16 < l; _i16 += 1.2) L.fx.cubos(o.x + Math.sin(an) * _i16, 1.1, o.z + Math.cos(an) * _i16, 2, 2, C_, .22);
          m.vida -= 18;
          L.hud.fala('Cortou o braço!');
          m.brecha = 1.6;
          if (!(m.vida <= 0)) {
            _context35.n = 23;
            break;
          }
          L.mata(m, an, 2);
          return _context35.a(2);
        case 23:
          return _context35.d(_regeneratorValues(L.aberto(m, 'tonto', 1.6, 2)), 24);
        case 24:
          return _context35.a(2);
        case 25:
          if (!(l > .3)) {
            _context35.n = 27;
            break;
          }
          l -= L.dt * 30;
          _context35.n = 26;
          return;
        case 26:
          _context35.n = 25;
          break;
        case 27:
          e.acaba = 1;
          m.brecha = .4;
          return _context35.d(_regeneratorValues(L.esp(.35)), 28);
        case 28:
          a.toca(null, .12);
        case 29:
          return _context35.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.bracoP;
    });
    if (!m) return;
    var d = dst(m.bracoP, J);
    if (d > 1.5) return [m.bracoP.x - J.x, m.bracoP.z - J.z];
    J.yaw = ang(J, m.bracoP);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
var AREAS_DB = {
  paozu: {
    nome: 'Monte Paozu',
    tipos: ['tigre', 'urso']
  },
  norte: {
    nome: 'Norte Gelado',
    tipos: ['yeti']
  },
  kame: {
    nome: 'Mar do Sul',
    tipos: ['pirata']
  },
  karin: {
    nome: 'Terra Sagrada',
    tipos: ['soldado']
  },
  picos: {
    nome: 'Picos do Dragão',
    tipos: ['ptero', 'androide']
  },
  namek: {
    nome: 'Namek',
    tipos: ['freeza', 'namek']
  }
};
var FUM = [0xf4f4f0, 0xdcdcd6, 0xffffff],
  AGUA = [0x8fd0ea, 0x5fb0d8, 0xd8f2fc];
mob('renegado', {
  corpo: 'hum',
  postura: 'ninja',
  nome: 'Ninjas renegados',
  dica: 'Bateu e virou tronco? Ele já tá atrás de você. Saia de perto do tronco: tem papel-bomba nele, e a explosão pega os ninjas também.',
  ficha: {
    vida: 70,
    r: .42,
    vel: 6,
    roda: 5.4,
    alt: 2
  },
  n: 4,
  chefe: 1,
  vagas: 2,
  fim: 'O líder caiu! Os renegados sumiram na fumaça.',
  sobre: 'Colete de ninja, máscara e a bandana riscada de quem largou a vila. O líder é grisalho e usa vermelho.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var _i17, _arr11, k, g;
    return _regenerator().w(function (_context36) {
      while (1) switch (_context36.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0 || dst(m, J) > 6.5)) {
            _context36.n = 6;
            break;
          }
          a.toca('joga', .1);
          m.aviso = .46;
          m.longe = 1;
        case 1:
          if (!(a.ct < .44)) {
            _context36.n = 3;
            break;
          }
          L.vira(m, 7);
          _context36.n = 2;
          return;
        case 2:
          _context36.n = 1;
          break;
        case 3:
          return _context36.d(_regeneratorValues(L.ate(m, .5)), 4);
        case 4:
          for (_i17 = 0, _arr11 = [-.14, 0, .14]; _i17 < _arr11.length; _i17++) {
            k = _arr11[_i17];
            g = L.peca([[0, 0, .1, .05, .1, .32, 0x8a92a4], [0, 0, -.12, .05, .05, .16, 0x2a2830]]);
            L.tiro(a.m.ponto('maoD', -.41, .74, .1), m.yaw + k, {
              m: g,
              v: 17,
              dano: 6,
              rastro: 0xffffff,
              r: .08
            });
          }
          m.aviso = 0;
          m.brecha = .6;
          return _context36.d(_regeneratorValues(L.ate(m, 1.1)), 5);
        case 5:
          a.toca(null, .1);
          return _context36.a(2);
        case 6:
          m.sub = m.sub || 0;
          return _context36.d(_regeneratorValues(L.bat(m, m.n % 3 == 1 ? {
            c: 'duplo',
            h: [[.44, 1.7, 1, 7, 3, 5], [.7, 1.8, 1, 9, 7, 6]],
            chega: 1.5,
            br: .7,
            cor: 0xe6eef4
          } : {
            c: 'corte',
            h: [[.52, 1.9, 1.1, 10, 6, 7]],
            chega: 1.7,
            br: .6,
            cor: 0xe6eef4
          })), 7);
        case 7:
          return _context36.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    var J = L.J;
    if (op.exp || m.subT > L.tt || m.brecha > 0) return;
    m.conta = (m.conta || 0) + 1;
    if (m.conta % 3) return;
    m.subT = L.tt + 5;
    var x = m.x,
      z = m.z;
    L.vapor(x, 1, z, 14, .9, FUM);
    var g = L.peca([[0, .5, 0, .42, 1.0, .42, 0x8a5a34], [0, 1.01, 0, .36, .04, .36, 0xe0b878], [.22, .6, 0, .02, .34, .16, 0xf4ecd0], [.235, .6, 0, .02, .2, .05, 0xc03028]]);
    g.position.set(x, 0, z);
    g.rotation.y = an;
    L.coisa(function (dt, e) {
      var q = Math.sin(e.t * e.t * 24) > 0 ? .7 : 0;
      g.children.forEach(function (b) {
        return b.material.uniforms.Flash.value = e.t > .35 ? q : 0;
      });
      if (e.t > 1.05) {
        L.explosao(x, .7, z, 1.9, 18, 30, null);
        return false;
      }
      return true;
    }, g, {
      x: x,
      z: z,
      r: 1.9,
      zona: 1.05
    });
    var w = J.yaw + Math.PI;
    m.x = J.x + Math.sin(w) * 2.4;
    m.z = J.z + Math.cos(w) * 2.4;
    m.yaw = ang(m, J);
    m.a.yaw = m.yaw;
    L.vapor(m.x, 1, m.z, 9, .7, FUM);
    L.hud.fala('Era um tronco!');
    L.troca(m, L.bat(m, {
      c: 'estoca',
      h: [[.46, 2.2, .8, 11, 7, 7]],
      br: 1
    }));
    return true;
  }
});
mob('ninken', {
  corpo: 'quad',
  nome: 'Ninken',
  dica: 'Um morde sua perna e segura, e o outro vem girando. Role na hora certa: o que gira acerta o que tava mordendo.',
  ficha: {
    vida: 62,
    r: .42,
    vel: 7,
    roda: 5,
    alt: 1.1,
    tam: 1.15
  },
  n: 4,
  chefe: 1,
  vagas: 1,
  fim: 'O cão líder caiu! A matilha foi embora.',
  sobre: 'Cães ninja de colete e bandana. O líder é escuro, de colete vermelho.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var b, o, t, w0;
    return _regenerator().w(function (_context37) {
      while (1) switch (_context37.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(J.preso && J.preso != m || m.gat)) {
            _context37.n = 2;
            break;
          }
          m.gat = 0;
          return _context37.d(_regeneratorValues(L.gatsuga(m)), 1);
        case 1:
          return _context37.a(2);
        case 2:
          if (!(dst(m, J) > 5)) {
            _context37.n = 3;
            break;
          }
          return _context37.d(_regeneratorValues(L.chega(m, 4.4, 1.4, 8)), 3);
        case 3:
          if (!(m.n % 3 == 0)) {
            _context37.n = 5;
            break;
          }
          return _context37.d(_regeneratorValues(L.gatsuga(m)), 4);
        case 4:
          return _context37.a(2);
        case 5:
          a.toca('agacha', .1);
          m.aviso = .5;
          m.longe = 1;
        case 6:
          if (!(a.ct < .5)) {
            _context37.n = 8;
            break;
          }
          L.vira(m, 8);
          _context37.n = 7;
          return;
        case 7:
          _context37.n = 6;
          break;
        case 8:
          m.longe = 0;
          return _context37.d(_regeneratorValues(L.bote(m, {
            T: .36,
            max: 4.6,
            R: 1,
            dano: 5,
            emp: 0,
            sobe: .1
          })), 9);
        case 9:
          b = _context37.v;
          if (b) {
            _context37.n = 11;
            break;
          }
          L.fx.poeira(m.x, m.z, 4, .5);
          return _context37.d(_regeneratorValues(L.aberto(m, 'pousa', .7, .8)), 10);
        case 10:
          return _context37.a(2);
        case 11:
          o = L.vivos(m).filter(function (o) {
            return !o.vaga && o.pronto;
          })[0];
          if (o) {
            o.gat = 1;
            o.vaga = 1;
          }
          L.hud.fala('Mordeu sua perna!');
          J.preso = m;
          m.a.toca('morde', .05);
          t = 0;
          w0 = ang(J, m);
        case 12:
          if (!(t < 2 && J.preso == m && !J.morto)) {
            _context37.n = 16;
            break;
          }
          t += L.dt;
          m.x = J.x + Math.sin(w0) * .75;
          m.z = J.z + Math.cos(w0) * .75;
          m.yaw = w0 + Math.PI;
          if (a.ct > .7) a.ct = .5;
          if (!(J.esq > 0)) {
            _context37.n = 14;
            break;
          }
          J.preso = null;
          J.inv = Math.max(J.inv, .5);
          m.brecha = 1;
          return _context37.d(_regeneratorValues(L.esp(1)), 13);
        case 13:
          return _context37.a(3, 16);
        case 14:
          _context37.n = 15;
          return;
        case 15:
          _context37.n = 12;
          break;
        case 16:
          if (J.preso == m) J.preso = null;
          a.toca(null, .1);
        case 17:
          return _context37.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv, B) {
    var g = viv.find(function (m) {
      return m.corre && dst(m, J) < 3.4;
    });
    if (J.preso && !g) {
      B.pr = 0;
      return [0, 0];
    }
    if (J.preso && g) {
      L.esquiva();
      return [0, 0];
    }
  }
});
truque({
  gatsuga: _regenerator().m(function gatsuga(m) {
    var L, a, an, b, r;
    return _regenerator().w(function (_context38) {
      while (1) switch (_context38.n) {
        case 0:
          L = this, a = m.a;
          a.toca('agacha', .1);
          m.aviso = .62;
          m.longe = 1;
        case 1:
          if (!(a.ct < .6)) {
            _context38.n = 3;
            break;
          }
          L.vira(m, 7);
          _context38.n = 2;
          return;
        case 2:
          _context38.n = 1;
          break;
        case 3:
          m.longe = 0;
          a.toca('gira', .05);
          an = m.yaw;
          b = null;
          m.corre = 1;
          L.giro(m, .95, function () {
            return m.corre && !m.morto;
          }, {
            broca: 1
          });
          return _context38.d(_regeneratorValues(L.reta(m, {
            v: 15,
            t: 1,
            R: .7,
            dano: 15,
            emp: 11,
            sobe: 5,
            cada: function cada() {
              if (a.ct > .3) a.ct -= .3;
              b = L.vivos(m).find(function (o) {
                return dst(o, m) < 1 && o.y <= 0;
              });
              return !b;
            }
          })), 4);
        case 4:
          r = _context38.v;
          L.empurra(m, 5, an);
          if (b) {
            L.hud.fala('Acertou o parceiro!');
            if (L.J.preso == b) L.J.preso = null;
            L.pausa = .08;
            L.bate(b, 40, an, 11, {
              exp: 1,
              forte: 1
            });
          }
          if (!(r != 'pegou')) {
            _context38.n = 6;
            break;
          }
          return _context38.d(_regeneratorValues(L.aberto(m, 'capota', 1.4, 1.85)), 5);
        case 5:
          _context38.n = 8;
          break;
        case 6:
          a.toca('pousa', .05);
          return _context38.d(_regeneratorValues(L.esp(.5)), 7);
        case 7:
          a.toca(null, .1);
        case 8:
          return _context38.a(2);
      }
    }, gatsuga, this);
  })
});
mob('centopeia', {
  corpo: 'coisa',
  U: .5,
  nome: 'Centopeia gigante',
  dica: 'Ela entra na terra e sai embaixo de você: siga o rastro de terra e saia de cima. Quando ela empina, a barriga fica aberta. A casca das costas é dura.',
  ficha: {
    vida: 330,
    r: .8,
    vel: 4.6,
    roda: 6,
    alt: 1.9,
    tam: 1.45,
    firme: 1,
    pesado: 1,
    esp: [-3.4, .5],
    solo: 1
  },
  n: 1,
  nAlfa: 2,
  longe: 10,
  cam: 11,
  camY: 1.2,
  longeVer: 8,
  ladoVer: 2.2,
  sobre: 'A centopeia da Floresta da Morte, com antena, presa e dez patas. Tem quase 5 blocos.',
  clips: function clips(b) {
    var c = function c() {
      for (var _len0 = arguments.length, K = new Array(_len0), _key0 = 0; _key0 < _len0; _key0++) {
        K[_key0] = arguments[_key0];
      }
      return clip(K.map(function (_ref16) {
        var t = _ref16[0],
          e = _ref16[1],
          o = _ref16[2];
        return [t, e, o || {}];
      }));
    };
    return {
      empina: c([0, 's'], [.4, 'o', {
        q: [-58, 0, 0, 0, 1.3, -.4],
        c: [30],
        c1: [34],
        c2: [22],
        c3: [6],
        m: [20]
      }], [.62, 'l', {
        q: [-64, 0, 0, 0, 1.5, -.5],
        c: [34],
        c1: [38],
        c2: [24],
        c3: [6]
      }], [.74, 'i', {
        q: [6, 0, 0, 0, -.2, .8],
        c: [6],
        c1: [-4]
      }], [1.3, 's', {
        q: [4, 0, 0, 0, -.2, .6]
      }], [1.6, 's']),
      enrola: c([0, 's'], [.3, 'o', {
        q: [0, 30],
        c1: [0, 50],
        c2: [0, 50],
        c3: [0, 50],
        c4: [0, 40],
        c: [0, 30]
      }], [1, 'l', {
        q: [0, 34],
        c1: [0, 56],
        c2: [0, 56],
        c3: [0, 56],
        c4: [0, 46],
        c: [0, 34]
      }], [1.4, 's']),
      tonto: c([0, 's'], [.4, 'o', {
        q: [-52, 0, 10, 0, 1.2, -.4],
        c: [26, 0, 16],
        c1: [30],
        c2: [20]
      }], [1, 's', {
        q: [-54, 0, -10, 0, 1.25, -.4],
        c: [26, 0, -16],
        c1: [30],
        c2: [20]
      }], [1.6, 's', {
        q: [-52, 0, 10, 0, 1.2, -.4],
        c: [26, 0, 16],
        c1: [30],
        c2: [20]
      }], [2.1, 's', {
        q: [-50, 0, -6, 0, 1.2, -.4],
        c1: [30],
        c2: [20]
      }], [2.5, 's'])
    };
  },
  ng: {
    empina: 'Bote',
    enrola: 'Enrola'
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, d, i, w, p;
    return _regenerator().w(function (_context39) {
      while (1) switch (_context39.n) {
        case 0:
          m.n = (m.n || 0) + 1;
          if (!(m.n % 2)) {
            _context39.n = 11;
            break;
          }
          a.toca('afunda', .1);
          return _context39.d(_regeneratorValues(L.ate(m, .2)), 1);
        case 1:
          L.fx.cubos(m.x, .1, m.z, 14, 6, L.fx.terra, .3);
          L.fx.poeira(m.x, m.z, 10, 1.2);
          return _context39.d(_regeneratorValues(L.ate(m, .5)), 2);
        case 2:
          L.some(m, 1);
          t = 0;
        case 3:
          if (!(t < 1.9)) {
            _context39.n = 6;
            break;
          }
          t += L.dt;
          d = dst(m, J);
          L.move(m, J.x - m.x, J.z - m.z, Math.min(7.4, d * 6));
          if (Math.random() < L.dt * 45) {
            L.fx.cubos(m.x + rnd(-.5, .5), .05, m.z + rnd(-.5, .5), 1, 3, L.fx.terra, .3);
            L.fx.poeira(m.x, m.z, 1, .5);
          }
          if (!(t > 1.1 && d < .5)) {
            _context39.n = 4;
            break;
          }
          return _context39.a(3, 6);
        case 4:
          _context39.n = 5;
          return;
        case 5:
          _context39.n = 3;
          break;
        case 6:
          L.move(m, 0, 0, 0);
          L.brota(m.x, m.z, {
            r: 1.5,
            t: .5,
            dano: 20,
            emp: 6,
            sobe: 9,
            alt: .9,
            cor: L.fx.terra,
            fica: .2
          });
          return _context39.d(_regeneratorValues(L.esp(.48)), 7);
        case 7:
          L.some(m, 0);
          m.yaw = ang(m, J);
          m.a.yaw = m.yaw;
          a.toca('surge', .01);
          L.treme(.5, m);
          L.fx.cubos(m.x, .3, m.z, 16, 8, L.fx.terra, .32);
          return _context39.d(_regeneratorValues(L.ate(m, .5)), 8);
        case 8:
          a.toca('tonto', .1);
          m.brecha = 2;
          L.hud.fala('Barriga aberta!');
          return _context39.d(_regeneratorValues(L.ate(m, 2)), 9);
        case 9:
          m.brecha = 0;
          return _context39.d(_regeneratorValues(L.ate(m, 2.5)), 10);
        case 10:
          a.toca(null, .1);
          return _context39.a(2);
        case 11:
          if (!(dst(m, J) < 4 && m.n % 4 == 0)) {
            _context39.n = 15;
            break;
          }
          a.toca('enrola', .1);
          m.aviso = .6;
          m.alc = 4;
          return _context39.d(_regeneratorValues(L.ate(m, .3)), 12);
        case 12:
          for (i = 0; i < 12; i++) {
            w = i / 12 * 6.28;
            L.brota(m.x + Math.sin(w) * 2.9, m.z + Math.cos(w) * 2.9, {
              r: .7,
              t: .35 + i * .03,
              dano: 10,
              alt: 1,
              cor: L.fx.terra,
              n: 3,
              fica: .1
            });
          }
          return _context39.d(_regeneratorValues(L.ate(m, 1)), 13);
        case 13:
          m.aviso = 0;
          m.brecha = .8;
          return _context39.d(_regeneratorValues(L.ate(m, 1.4)), 14);
        case 14:
          a.toca(null, .1);
          return _context39.a(2);
        case 15:
          return _context39.d(_regeneratorValues(L.chega(m, 3, 2, 6)), 16);
        case 16:
          a.toca('empina', .1);
          m.aviso = .74;
          m.alc = 3.6;
        case 17:
          if (!(a.ct < .62)) {
            _context39.n = 19;
            break;
          }
          L.vira(m, 4);
          _context39.n = 18;
          return;
        case 18:
          _context39.n = 17;
          break;
        case 19:
          L.empurra(m, 8);
          return _context39.d(_regeneratorValues(L.ate(m, .74)), 20);
        case 20:
          L.golpeFx(m, 'morde', 2.6, 1);
          p = L.frente(m, 1.9);
          L.espirra(p.x, p.z, 1.3);
          if (dst(p, J) < 1.7) L.fere(18, m, 9, {
            sobe: 5
          });
          L.treme(.35, m);
          L.fx.poeira(p.x, p.z, 10, 1);
          m.aviso = 0;
          m.brecha = .7;
          return _context39.d(_regeneratorValues(L.ate(m, 1.6)), 21);
        case 21:
          a.toca(null, .1);
        case 22:
          return _context39.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (!(m.brecha > 0) && !op.exp) {
      var q = Math.abs(difa(an + Math.PI, m.yaw));
      if (q > .9) return .35;
    }
  }
});
mob('som', {
  corpo: 'hum',
  postura: 'luta',
  nome: 'Ninjas do Som',
  dica: 'A onda de som empurra tudo que tá na frente. Passe pra trás dele: o bracelete só protege a frente, e a onda derruba os parceiros também.',
  ficha: {
    vida: 78,
    r: .42,
    vel: 5.2,
    roda: 6,
    alt: 2
  },
  n: 3,
  chefe: 1,
  vagas: 1,
  longe: 9,
  fim: 'O líder do trio caiu! O som parou.',
  sobre: 'Rosto enfaixado, cachecol e o bracelete de metal com furos no braço direito, do trio do Exame Chunin.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var p, _loop1, _i18, _arr12, i, w, _w6, an, o, r, b, de, _loop10, _i19, _arr13, _i20, _w7, pega, _iterator29, _step29, q;
    return _regenerator().w(function (_context42) {
      while (1) switch (_context42.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2 && dst(m, J) < 4)) {
            _context42.n = 7;
            break;
          }
          a.toca('defende', .1);
          m.parede = 1;
          p = 0;
          _loop1 = _regenerator().m(function _loop1() {
            var k;
            return _regenerator().w(function (_context40) {
              while (1) switch (_context40.n) {
                case 0:
                  k = _arr12[_i18];
                  L.muro(m, m.yaw, 1.3, function () {
                    var q = 0;
                    return function () {
                      q += L.dt / 6;
                      return m.parede && !m.morto && 1 + (q * 2.2 + k) % .9;
                    };
                  }(), {
                    op: .8
                  });
                case 1:
                  return _context40.a(2);
              }
            }, _loop1);
          });
          _i18 = 0, _arr12 = [0, .45];
        case 1:
          if (!(_i18 < _arr12.length)) {
            _context42.n = 3;
            break;
          }
          return _context42.d(_regeneratorValues(_loop1()), 2);
        case 2:
          _i18++;
          _context42.n = 1;
          break;
        case 3:
          L.hud.fala('Parede de som!');
          m.aviso = .9;
          m.longe = 1;
        case 4:
          if (!(a.ct < 1.2)) {
            _context42.n = 6;
            break;
          }
          L.vira(m, 1.5);
          if ((p -= L.dt) < 0) {
            p = .1;
            for (i = -1; i <= 1; i++) {
              w = m.yaw + i * .7;
              L.fx.solta({
                x: m.x + Math.sin(w) * 1.3,
                y: 1 + rnd(-.5, .7),
                z: m.z + Math.cos(w) * 1.3,
                vx: Math.sin(w) * 5,
                vy: 0,
                vz: Math.cos(w) * 5,
                r: .16,
                cor: i % 2 ? 0xd8c8f4 : 0xffffff,
                v: .25,
                cresce: 1.8
              });
            }
            if (dst(m, J) < 2.6 && Math.abs(difa(m.yaw, ang(m, J))) < 1.3) {
              _w6 = ang(m, J);
              J.vx = Math.sin(_w6) * 8;
              J.vz = Math.cos(_w6) * 8;
            }
          }
          _context42.n = 5;
          return;
        case 5:
          _context42.n = 4;
          break;
        case 6:
          m.parede = 0;
        case 7:
          a.toca('aponta', .12);
          m.aviso = .62;
          m.longe = 1;
        case 8:
          if (!(a.ct < .6)) {
            _context42.n = 10;
            break;
          }
          L.vira(m, 3.4);
          _context42.n = 9;
          return;
        case 9:
          _context42.n = 8;
          break;
        case 10:
          an = m.yaw, o = {
            x: m.x,
            z: m.z
          };
          r = .8, b = 0, de = new Set();
          m.aviso = 0;
          _loop10 = _regenerator().m(function _loop10() {
            var k;
            return _regenerator().w(function (_context41) {
              while (1) switch (_context41.n) {
                case 0:
                  k = _arr13[_i19];
                  L.muro(o, an, .46, function () {
                    return r < 9.5 && Math.max(.3, r - k);
                  }, {
                    op: .95 - k * .25
                  });
                case 1:
                  return _context41.a(2);
              }
            }, _loop10);
          });
          _i19 = 0, _arr13 = [0, .9, 1.8];
        case 11:
          if (!(_i19 < _arr13.length)) {
            _context42.n = 13;
            break;
          }
          return _context42.d(_regeneratorValues(_loop10()), 12);
        case 12:
          _i19++;
          _context42.n = 11;
          break;
        case 13:
          if (!(r < 9.5)) {
            _context42.n = 15;
            break;
          }
          r += L.dt * 15;
          if (Math.random() < .3) {
            _i20 = 0, _w7 = an + rnd(-.42, .42);
            L.fx.solta({
              x: o.x + Math.sin(_w7) * r,
              y: rnd(.3, 2),
              z: o.z + Math.cos(_w7) * r,
              vx: Math.sin(_w7) * 3,
              vy: 0,
              vz: Math.cos(_w7) * 3,
              r: .14 + r * .02,
              cor: _i20 % 2 ? 0xd8c8f4 : 0xffffff,
              v: .18,
              cresce: 1.6
            });
          }
          pega = function pega(p) {
            return Math.abs(dst(o, p) - r) < .7 && Math.abs(difa(an, ang(o, p))) < .46;
          };
          if (!b && pega(J)) b = L.fere(12, m, 14, {
            sobe: 4
          });
          for (_iterator29 = _createForOfIteratorHelperLoose(L.vivos(m), true); !(_step29 = _iterator29()).done;) {
            q = _step29.value;
            if (!de.has(q) && pega(q)) {
              de.add(q);
              L.hud.fala('O som pegou o parceiro!');
              L.bate(q, 26, an, 9, {
                exp: 1,
                forte: 1
              });
            }
          }
          _context42.n = 14;
          return;
        case 14:
          _context42.n = 13;
          break;
        case 15:
          m.brecha = 1.1;
          return _context42.d(_regeneratorValues(L.esp(1.1)), 16);
        case 16:
          a.toca(null, .12);
        case 17:
          return _context42.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.parede && !op.exp && Math.abs(difa(an + Math.PI, m.yaw)) < 1.3) {
      var J = L.J,
        w = ang(m, J);
      J.vx = Math.sin(w) * 10;
      J.vz = Math.cos(w) * 10;
      return 0;
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.parede;
    });
    if (!m) return;
    var s = difa(m.yaw, ang(m, J)),
      w = m.yaw + (Math.abs(s) > 2 ? Math.PI : s < 0 ? -2.2 : 2.2);
    if (Math.abs(s) > 2 && dst(m, J) < 2) return;
    return [m.x + Math.sin(w) * 1.6 - J.x, m.z + Math.cos(w) * 1.6 - J.z];
  }
});
mob('sanguessuga', {
  corpo: 'coisa',
  U: .3,
  nome: 'Sanguessugas gigantes',
  dica: 'Elas caem da copa das árvores: olhe a sombra crescendo no chão. Se grudar, role. De barriga pra cima elas ficam indefesas.',
  ficha: {
    vida: 44,
    r: .42,
    vel: 3.2,
    roda: 4.4,
    alt: .8,
    tam: 1.5
  },
  n: 6,
  vagas: 2,
  longe: 7,
  longeVer: 4,
  sobre: 'As sanguessugas que caem em cima do time na Floresta da Morte. Entraram no lugar do tigre daqui, que já existe no Monte Paozu.',
  graca: 'prepara',
  entra: _regenerator().m(function entra(L, m, J, a) {
    return _regenerator().w(function (_context43) {
      while (1) switch (_context43.n) {
        case 0:
          return _context43.d(_regeneratorValues(L.cai(m, {
            x: m.x,
            z: m.z
          })), 1);
        case 1:
          return _context43.a(2);
      }
    }, entra);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, b;
    return _regenerator().w(function (_context44) {
      while (1) switch (_context44.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context44.n = 8;
            break;
          }
          a.toca('prepara', .1);
          return _context44.d(_regeneratorValues(L.ate(m, .4)), 1);
        case 1:
          a.toca('pula', .05);
          m.altoV = 4;
          m.alto0 = 12;
          L.fx.poeira(m.x, m.z, 4, .5);
          t = 0;
        case 2:
          if (!(t < .6)) {
            _context44.n = 4;
            break;
          }
          t += L.dt;
          _context44.n = 3;
          return;
        case 3:
          _context44.n = 2;
          break;
        case 4:
          L.some(m, 1);
          return _context44.d(_regeneratorValues(L.esp(.3)), 5);
        case 5:
          return _context44.d(_regeneratorValues(L.cai(m, {
            x: J.x + J.vx * .2,
            z: J.z + J.vz * .2
          })), 6);
        case 6:
          b = _context44.v;
          if (!b) {
            _context44.n = 7;
            break;
          }
          return _context44.d(_regeneratorValues(L.suga(m)), 7);
        case 7:
          return _context44.a(2);
        case 8:
          a.toca('prepara', .1);
          m.aviso = .6;
          m.longe = 1;
        case 9:
          if (!(a.ct < .58)) {
            _context44.n = 11;
            break;
          }
          L.vira(m, 5);
          _context44.n = 10;
          return;
        case 10:
          _context44.n = 9;
          break;
        case 11:
          m.longe = 0;
          return _context44.d(_regeneratorValues(L.bote(m, {
            c: 'pula',
            T: .42,
            max: 4.5,
            R: .8,
            dano: 5,
            emp: 0,
            sobe: .1
          })), 12);
        case 12:
          if (!_context44.v) {
            _context44.n = 14;
            break;
          }
          return _context44.d(_regeneratorValues(L.suga(m)), 13);
        case 13:
          _context44.n = 15;
          break;
        case 14:
          return _context44.d(_regeneratorValues(L.aberto(m, 'vira', 1.7, 2.5)), 15);
        case 15:
          return _context44.a(2);
      }
    }, ia);
  })
});
truque({
  cai: _regenerator().m(function cai(m, p) {
    var L, s, fim, v, b;
    return _regenerator().w(function (_context45) {
      while (1) switch (_context45.n) {
        case 0:
          L = this;
          L.some(m, 1);
          m.x = p.x;
          m.z = p.z;
          s = new THREE.Mesh(new THREE.CircleGeometry(.9, 20).rotateX(-Math.PI / 2), new THREE.MeshBasicMaterial({
            color: 0x0d1a1a,
            transparent: true,
            opacity: 0,
            depthWrite: false
          }));
          s.position.set(p.x, .02, p.z);
          fim = 0;
          L.coisa(function (dt, e) {
            s.material.opacity = Math.min(.5, e.t * .8);
            s.scale.setScalar(Math.min(1, .3 + e.t));
            return !fim;
          }, s, {
            x: p.x,
            z: p.z,
            r: .9,
            zona: .8
          });
          return _context45.d(_regeneratorValues(L.esp(.55)), 1);
        case 1:
          L.some(m, 0);
          m.a.toca('pula', .01);
          m.alto = 9;
          m.alto0 = 9;
          v = 0;
        case 2:
          if (!(m.alto > 0)) {
            _context45.n = 4;
            break;
          }
          v += 60 * L.dt;
          m.alto0 = m.alto = Math.max(0, m.alto - v * L.dt);
          _context45.n = 3;
          return;
        case 3:
          _context45.n = 2;
          break;
        case 4:
          m.alto0 = undefined;
          m.altoV = 5;
          fim = 1;
          L.fx.poeira(m.x, m.z, 7, .8);
          L.treme(.15, m);
          b = dst(m, L.J) < 1.1 && L.J.inv <= 0 && L.fere(7, m, 0, {
            sobe: .1
          });
          if (!(!b && m.pronto)) {
            _context45.n = 6;
            break;
          }
          return _context45.d(_regeneratorValues(L.aberto(m, 'vira', 1.7, 2.5)), 5);
        case 5:
          _context45.n = 8;
          break;
        case 6:
          m.a.toca('cai', .05);
          return _context45.d(_regeneratorValues(L.ate(m, .3)), 7);
        case 7:
          m.a.toca(null, .1);
        case 8:
          return _context45.a(2, b);
      }
    }, cai, this);
  }),
  suga: _regenerator().m(function suga(m) {
    var L, J, t, q, w;
    return _regenerator().w(function (_context46) {
      while (1) switch (_context46.n) {
        case 0:
          L = this, J = L.J;
          L.hud.fala('Grudou em você!');
          m.gruda = 1;
          J.preso = m;
          t = 0, q = 0;
          L.fluxo(function () {
            return {
              x: J.x,
              y: J.y + 1.2,
              z: J.z
            };
          }, function () {
            return {
              x: m.x,
              y: m.y + .5,
              z: m.z
            };
          }, {
            w: .26,
            pode: function pode() {
              return J.preso == m;
            }
          });
          m.a.toca('prepara', .05);
        case 1:
          if (!(t < 2.4 && J.preso == m && !J.morto)) {
            _context46.n = 5;
            break;
          }
          t += L.dt;
          if (m.a.ct > .55) m.a.ct = .3;
          w = J.yaw + Math.PI;
          m.x = J.x + Math.sin(w) * .5;
          m.z = J.z + Math.cos(w) * .5;
          m.y = J.y + .7;
          m.yaw = J.yaw;
          if ((q += L.dt) > .5) {
            q = 0;
            L.fx.folha({
              mas: 'coroa',
              est: 'sangue',
              c: L.vis(m).c,
              x: m.x,
              y: m.y + .6,
              z: m.z,
              s: .6,
              v: .35
            });
            J.vida -= 2.5;
            J.dor = .08;
            L.bon.fl = .8;
            m.vida = Math.min(m.max, m.vida + 4);
          }
          if (!(J.esq > 0)) {
            _context46.n = 3;
            break;
          }
          J.preso = null;
          m.gruda = 0;
          m.y = .5;
          m.vy = 4;
          m.gr = 20;
          m.kx = -J.ix * 7;
          m.kz = -J.iz * 7;
          return _context46.d(_regeneratorValues(L.aberto(m, 'vira', 1.7, 2.5)), 2);
        case 2:
          return _context46.a(2);
        case 3:
          _context46.n = 4;
          return;
        case 4:
          _context46.n = 1;
          break;
        case 5:
          if (J.preso == m) J.preso = null;
          m.gruda = 0;
          m.vy = 2;
          m.gr = 20;
          m.kx = -Math.sin(J.yaw) * 5;
          m.kz = -Math.cos(J.yaw) * 5;
          if (J.vida <= 0 && !J.morto) {
            J.inv = 0;
            L.fere(1, m);
          }
          m.a.toca(null, .1);
          return _context46.d(_regeneratorValues(L.esp(.5)), 6);
        case 6:
          return _context46.a(2);
      }
    }, suga, this);
  })
});
mob('marionete', {
  corpo: 'hum',
  postura: 'curvo',
  nome: 'Marionete',
  sobre: 'Boneco de madeira com lâmina escondida no braço e boca de bichinho de caixa.',
  dica: '',
  ficha: {
    vida: 70,
    r: .42,
    vel: 7,
    roda: 3.6,
    alt: 2,
    voa: .35
  },
  n: 1,
  nasce: function nasce(L, m) {
    m.nobre = 1;
  },
  clips: function clips() {
    var c = function c() {
      for (var _len1 = arguments.length, K = new Array(_len1), _key1 = 0; _key1 < _len1; _key1++) {
        K[_key1] = arguments[_key1];
      }
      return clip(K);
    };
    return {
      solta: c([0, 'o', {
        q: [30, 0, 0, 0, -.7, 0],
        t: [30],
        c: [30],
        bE: [-30, 0, 20],
        bD: [-20, 0, -40]
      }], [.3, 'i', {
        r: [70, 0, 10, 0, .3, -1],
        q: [30],
        t: [20],
        c: [20, 30],
        bE: [-60, 0, 60],
        bD: [10, 0, -60],
        aE: [-60],
        pE: [.3, .2, .3],
        pD: [-.2, .1, -.2, 40]
      }], [3, 'l', {
        r: [74, 0, 10, 0, .28, -1],
        q: [30],
        t: [20],
        c: [22, 30],
        bE: [-60, 0, 62],
        bD: [10, 0, -62],
        aE: [-60],
        pE: [.3, .2, .3],
        pD: [-.2, .1, -.2, 40]
      }])
    };
  },
  ng: {
    solta: 'Sem os fios'
  },
  ronda: _regenerator().m(function ronda(m, L, J, a) {
    var d, w, x, z;
    return _regenerator().w(function (_context47) {
      while (1) switch (_context47.n) {
        case 0:
          if (!m.dono || m.dono.morto) {
            m.solto = 1;
          }
        case 1:
          if (!(!m.vez && !m.solto)) {
            _context47.n = 3;
            break;
          }
          d = m.dono, w = ang(d, J) + .5, x = d.x + Math.sin(w) * 2.4, z = d.z + Math.cos(w) * 2.4;
          L.vira(m, 8);
          L.move(m, x - m.x, z - m.z, Math.min(6, Math.hypot(x - m.x, z - m.z) * 4));
          _context47.n = 2;
          return;
        case 2:
          _context47.n = 1;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          m.vez = 0;
        case 4:
          return _context47.a(2);
      }
    }, ronda);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var i, g;
    return _regenerator().w(function (_context48) {
      while (1) switch (_context48.n) {
        case 0:
          if (!m.solto) {
            _context48.n = 4;
            break;
          }
          m.alto0 = 0;
          a.toca('solta', .06);
          m.brecha = 3;
          L.fx.poeira(m.x, m.z, 5, .5);
          return _context48.d(_regeneratorValues(L.esp(3)), 1);
        case 1:
          m.brecha = 0;
          if (!(!m.dono || m.dono.morto)) {
            _context48.n = 3;
            break;
          }
          m.vida = 0;
          L.mata(m, m.yaw + Math.PI, 2);
          _context48.n = 2;
          return;
        case 2:
          return _context48.a(2);
        case 3:
          m.solto = 0;
          a.toca(null, .2);
          m.alto0 = undefined;
          return _context48.a(2);
        case 4:
          m.n = (m.n || 0) + 1;
          if (!(m.n % 3 == 0)) {
            _context48.n = 9;
            break;
          }
          a.toca('aponta', .1);
          m.aviso = .5;
          m.longe = 1;
        case 5:
          if (!(a.ct < .45)) {
            _context48.n = 7;
            break;
          }
          L.vira(m, 6);
          _context48.n = 6;
          return;
        case 6:
          _context48.n = 5;
          break;
        case 7:
          for (i = 0; i < 5; i++) {
            g = L.peca([[0, 0, 0, .05, .05, .4, i % 2 ? 0xc08ae0 : 0xe8ecf4]]);
            L.tiro(a.m.ponto('cabeca', 0, 1.5, .2), m.yaw + (i - 2) * .12, {
              m: g,
              v: 18,
              dano: 5,
              rastro: 0xc08ae0,
              r: .08,
              vy: -1.5
            });
          }
          m.aviso = 0;
          return _context48.d(_regeneratorValues(L.esp(.5)), 8);
        case 8:
          a.toca(null, .1);
          return _context48.a(2);
        case 9:
          if (!(m.n % 3 == 1)) {
            _context48.n = 11;
            break;
          }
          return _context48.d(_regeneratorValues(L.bat(m, {
            c: 'gira',
            h: [[.55, 2.2, 3.2, 12, 8, 7]],
            chega: 1.6,
            vel: 9,
            br: .5,
            cor: 0xe6eef4
          })), 10);
        case 10:
          _context48.n = 12;
          break;
        case 11:
          return _context48.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.9, 1, 8, 3, 6], [.7, 2, 1, 10, 7, 6]],
            chega: 1.6,
            vel: 9,
            br: .5,
            cor: 0xe6eef4
          })), 12);
        case 12:
          return _context48.a(2);
      }
    }, ia);
  })
});
mob('marionetista', {
  corpo: 'hum',
  postura: 'reto',
  nome: 'Marionetistas',
  usa: ['marionete'],
  dica: 'Não gaste soco na marionete: passe no meio dos fios azuis e bata pra cortar. Ela cai desmontada. Sem dono, não levanta mais.',
  ficha: {
    vida: 80,
    r: .42,
    vel: 4.6,
    roda: 8.5,
    alt: 2
  },
  n: 2,
  longe: 10,
  vagas: 1,
  cam: 9.4,
  sobre: 'Roupa preta de capuz com orelha, rosto pintado de roxo e a marionete enfaixada nas costas.',
  monta: function monta(L, n) {
    for (var i = 0; i < n; i++) {
      var a = Math.PI + (i - (n - 1) / 2) * .8,
        m = L.nasce('marionetista', Math.sin(a) * 10, Math.cos(a) * 10, 0, i * .3),
        b = L.nasce('marionete', Math.sin(a) * 8, Math.cos(a) * 8, 0, i * .3);
      b.dono = m;
      m.bon = b;
      L.fios(m, b);
    }
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var b, t;
    return _regenerator().w(function (_context49) {
      while (1) switch (_context49.n) {
        case 0:
          b = m.bon;
          if (!(!b || b.morto)) {
            _context49.n = 2;
            break;
          }
          return _context49.d(_regeneratorValues(L.bat(m, {
            c: 'estoca',
            h: [[.46, 1.6, .9, 7, 6, 6]],
            chega: 1.4,
            br: 1
          })), 1);
        case 1:
          return _context49.a(2);
        case 2:
          if (!b.solto) {
            _context49.n = 4;
            break;
          }
          a.toca('tonto', .1);
          m.brecha = 1.6;
          return _context49.d(_regeneratorValues(L.esp(1.6)), 3);
        case 3:
          a.toca(null, .1);
          return _context49.a(2);
        case 4:
          a.toca('segura', .15);
          b.vez = 1;
          t = 0;
        case 5:
          if (!(t < 2.2 && !b.solto)) {
            _context49.n = 7;
            break;
          }
          t += L.dt;
          L.vira(m, 5);
          if (a.ct > .32) a.ct -= .32;
          _context49.n = 6;
          return;
        case 6:
          _context49.n = 5;
          break;
        case 7:
          a.toca(null, .15);
          m.brecha = .5;
          return _context49.d(_regeneratorValues(L.esp(.4)), 8);
        case 8:
          return _context49.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.tipo == 'marionetista' && m.bon && !m.bon.morto && !m.bon.solto;
    });
    if (!m) return;
    var b = m.bon,
      p = {
        x: (m.x + b.x) / 2,
        z: (m.z + b.z) / 2
      };
    if (dst(p, J) > 1) return [p.x - J.x, p.z - J.z];
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
truque({
  fios: function fios(m, b) {
    var L = this,
      g = new THREE.Group();
    var FV = {
        e: 'ki',
        c: [0xe8fbff, 0x3aa8f0]
      },
      pode = function pode() {
        return !m.morto && !b.morto && !b.solto;
      },
      liga = function liga() {
        return pts.forEach(function (p, i) {
          return L.fluxo(function () {
            return m.a.m.ponto(i % 2 ? 'maoE' : 'maoD', i % 2 ? .41 : -.41, .72, .08);
          }, function () {
            var _b$a$m;
            return (_b$a$m = b.a.m).ponto.apply(_b$a$m, p);
          }, {
            V: FV,
            w: .09,
            pode: pode,
            t: 999,
            op: .9
          });
        });
      };
    var pts = [['maoE', .41, .75, .07], ['maoD', -.41, .75, .07], ['cabeca', 0, 1.8, 0], ['quadril', 0, .9, 0]];
    var lig = 0;
    L.coisa(function () {
      if (m.morto || b.morto) return false;
      if (b.solto) {
        lig = 0;
        return true;
      }
      if (!lig) {
        lig = 1;
        liga();
      }
      var J = L.J,
        G_ = J.gol;
      if (G_ && G_.t > G_.dur * G_.hit && G_.t < G_.dur * G_.hit + .09) {
        var dx = b.x - m.x,
          dz = b.z - m.z,
          l2 = dx * dx + dz * dz,
          k = ((J.x - m.x) * dx + (J.z - m.z) * dz) / l2,
          fx = J.x + Math.sin(J.yaw) * .6,
          fz = J.z + Math.cos(J.yaw) * .6;
        if (k > .12 && k < .88 && Math.hypot(m.x + dx * k - fx, m.z + dz * k - fz) < 1.1 && l2 > 2) {
          L.hud.fala('Cortou os fios!');
          L.pausa = .06;
          for (var i = 1; i < 6; i++) L.fx.cubos(m.x + dx * i / 6, 1.1, m.z + dz * i / 6, 2, 3, [0x8fdcff, 0xffffff], .1);
          L.solta(b);
          b.solto = 1;
          b.fixo = null;
          b.ia = L.vive(b, 0);
        }
      }
      return true;
    }, g);
  }
});
mob('escorpiao', {
  corpo: 'coisa',
  U: .5,
  nome: 'Escorpiões da areia',
  dica: 'Ele se enterra e espera. Saia de lado na ferroada: o ferrão prende na areia e um chute arranca ele fora.',
  ficha: {
    vida: 130,
    r: .7,
    vel: 4.2,
    roda: 5.6,
    alt: 1.9,
    tam: 1.3,
    firme: 1
  },
  n: 3,
  vagas: 1,
  longe: 9,
  cam: 9.6,
  longeVer: 7,
  ladoVer: 2,
  sobre: 'Escorpião do tamanho de um cavalo, do deserto da vila da Areia. A versão alfa é preta.',
  graca: 'brado',
  clips: function clips() {
    var c = function c() {
      for (var _len10 = arguments.length, K = new Array(_len10), _key10 = 0; _key10 < _len10; _key10++) {
        K[_key10] = arguments[_key10];
      }
      return clip(K.map(function (_ref17) {
        var t = _ref17[0],
          e = _ref17[1],
          o = _ref17[2];
        return [t, e, o || {}];
      }));
    };
    return {
      ferroa: c([0, 's'], [.5, 'o', {
        q: [8, 0, 0, 0, -.2, -.3],
        c1: [-26],
        c2: [-20],
        c3: [-10],
        bE: [0, 30],
        bD: [0, -30]
      }], [.66, 'l', {
        q: [9, 0, 0, 0, -.24, -.36],
        c1: [-30],
        c2: [-24],
        c3: [-12],
        bE: [0, 36],
        bD: [0, -36]
      }], [.76, 'i', {
        q: [-8, 0, 0, 0, .1, .5],
        c1: [40],
        c2: [44],
        c3: [50],
        c4: [20]
      }], [1.1, 's', {
        q: [-7, 0, 4, 0, .1, .3],
        c1: [38],
        c2: [44],
        c3: [48],
        c4: [20]
      }], [1.4, 's', {
        q: [-8, 0, -4, 0, .1, .2],
        c1: [40],
        c2: [44],
        c3: [50],
        c4: [20]
      }], [2.1, 's', {
        q: [-8, 0, 4, 0, .1, .2],
        c1: [40],
        c2: [44],
        c3: [50],
        c4: [20]
      }], [2.5, 's']),
      pinca: c([0, 's'], [.34, 'o', {
        bE: [0, 50],
        bD: [0, -50],
        q: [-6, 0, 0, 0, 0, -.3]
      }], [.44, 'i', {
        bE: [0, -26],
        bD: [0, 26],
        q: [6, 0, 0, 0, -.1, .7]
      }], [.8, 's', {
        bE: [0, -20],
        bD: [0, 20],
        q: [4, 0, 0, 0, 0, .6]
      }], [1.1, 's'])
    };
  },
  ng: {
    ferroa: 'Ferroada',
    pinca: 'Pinça'
  },
  nasce: function nasce(L, m) {
    m.a.extra = function (B_) {
      if (m.semF) B_.cauda4.s = .001;
    };
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, p;
    return _regenerator().w(function (_context50) {
      while (1) switch (_context50.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context50.n = 7;
            break;
          }
          a.toca('afunda', .1);
          L.fx.poeira(m.x, m.z, 9, 1);
          return _context50.d(_regeneratorValues(L.ate(m, .5)), 1);
        case 1:
          L.some(m, 1);
          t = 0;
        case 2:
          if (!(t < 1.4)) {
            _context50.n = 4;
            break;
          }
          t += L.dt;
          L.move(m, J.x - m.x, J.z - m.z, Math.min(6.4, dst(m, J) * 4));
          if (Math.random() < L.dt * 34) L.fx.poeira(m.x, m.z, 1, .7);
          _context50.n = 3;
          return;
        case 3:
          _context50.n = 2;
          break;
        case 4:
          L.move(m, 0, 0, 0);
          L.brota(m.x, m.z, {
            r: 1.3,
            t: .45,
            dano: 13,
            alt: .7,
            cor: L.fx.terra,
            fica: .1
          });
          return _context50.d(_regeneratorValues(L.esp(.42)), 5);
        case 5:
          L.some(m, 0);
          a.toca('surge', .01);
          m.yaw = ang(m, J);
          return _context50.d(_regeneratorValues(L.ate(m, .8)), 6);
        case 6:
          a.toca(null, .1);
        case 7:
          if (!(m.semF || m.n % 2)) {
            _context50.n = 9;
            break;
          }
          return _context50.d(_regeneratorValues(L.bat(m, {
            c: 'pinca',
            h: [[.44, 2, .9, 11, 7, 6]],
            chega: 1.5,
            br: .7,
            gira: 4
          })), 8);
        case 8:
          return _context50.a(2);
        case 9:
          return _context50.d(_regeneratorValues(L.chega(m, 2.9, 2, 5)), 10);
        case 10:
          a.toca('ferroa', .1);
          m.aviso = .76;
          m.alc = 3.6;
        case 11:
          if (!(a.ct < .68)) {
            _context50.n = 13;
            break;
          }
          L.vira(m, 3.4);
          _context50.n = 12;
          return;
        case 12:
          _context50.n = 11;
          break;
        case 13:
          return _context50.d(_regeneratorValues(L.ate(m, .76)), 14);
        case 14:
          L.golpeFx(m, 'estoca', 3, .5);
          p = L.frente(m, 1.9 * m.esc);
          L.espirra(p.x, p.z, 1, {
            V: {
              e: 'sangue',
              c: [0xe8b0ff, 0x7a2aa0],
              x: 'areia',
              cx: [L.fx.po, L.fx.terra[0]]
            }
          });
          L.marca(p.x, p.z, .9, 1.8, {
            e: 'sangue',
            c: [0xd890ff, 0x6a2290]
          });
          if (dst(p, J) < 1.1 && L.fere(16, m, 5)) {
            J.lento = 2.5;
            L.hud.fala('Veneno! Você ficou lento.');
          }
          L.treme(.25, m);
          L.fx.poeira(p.x, p.z, 8, .8);
          m.aviso = 0;
          m.brecha = 1.4;
          m.pf = 1;
          return _context50.d(_regeneratorValues(L.ate(m, 2.1)), 15);
        case 15:
          m.pf = 0;
          m.brecha = 0;
          return _context50.d(_regeneratorValues(L.ate(m, 2.5)), 16);
        case 16:
          a.toca(null, .1);
        case 17:
          return _context50.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (m.pf && op.forte && !m.semF) {
      m.semF = 1;
      m.pf = 0;
      var p = L.frente(m, 1.5);
      L.fx.cubos(p.x, .8, p.z, 10, 5, [0x5a2c24, 0xc48a48], .2);
      L.hud.fala('Arrancou o ferrão!');
      L.pausa = .08;
      L.derruba(m, 'tonto', 1.6, 2.1);
    }
  }
});
mob('leque', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Ninjas do leque',
  dica: 'Quando o vento vier, pule: você sobe na rajada e cai nas costas dele. No chão, o vento te joga longe.',
  ficha: {
    vida: 84,
    r: .42,
    vel: 5,
    roda: 7,
    alt: 2
  },
  n: 3,
  longe: 9,
  vagas: 1,
  sobre: 'Coque loiro, faixa vermelha e o leque aberto com as luas.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var an, o, jt, r, b, _loop11, _i21, _arr14, i, w, s, T, _w8, d;
    return _regenerator().w(function (_context52) {
      while (1) switch (_context52.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(dst(m, J) < 2.6 && m.n % 2)) {
            _context52.n = 2;
            break;
          }
          return _context52.d(_regeneratorValues(L.bat(m, {
            c: 'gira',
            h: [[.58, 2.5, 3.2, 11, 10, 3]],
            br: .8,
            cor: 0xe8f6e8
          })), 1);
        case 1:
          return _context52.a(2);
        case 2:
          a.toca('corte', .12);
          m.aviso = .52;
          m.longe = 1;
        case 3:
          if (!(a.ct < .46)) {
            _context52.n = 5;
            break;
          }
          L.vira(m, 4);
          _context52.n = 4;
          return;
        case 4:
          _context52.n = 3;
          break;
        case 5:
          return _context52.d(_regeneratorValues(L.ate(m, .54)), 6);
        case 6:
          m.aviso = 0;
          an = m.yaw, o = {
            x: m.x,
            z: m.z
          }, jt = new Set();
          r = .5, b = 0;
          L.sopro({
            x: o.x,
            y: 1.1,
            z: o.z
          }, an, 9, 3.0, {
            t: .7,
            op: .42
          });
          _loop11 = _regenerator().m(function _loop11() {
            var k;
            return _regenerator().w(function (_context51) {
              while (1) switch (_context51.n) {
                case 0:
                  k = _arr14[_i21];
                  L.muro(o, an, .55, function () {
                    return r < 12 && Math.max(.3, r - k);
                  }, {
                    op: .95 - k * .3
                  });
                case 1:
                  return _context51.a(2);
              }
            }, _loop11);
          });
          _i21 = 0, _arr14 = [0, 1.1];
        case 7:
          if (!(_i21 < _arr14.length)) {
            _context52.n = 9;
            break;
          }
          return _context52.d(_regeneratorValues(_loop11()), 8);
        case 8:
          _i21++;
          _context52.n = 7;
          break;
        case 9:
          if (!(r < 12)) {
            _context52.n = 11;
            break;
          }
          r += L.dt * 14;
          for (i = 0; i < 2; i++) {
            w = an + rnd(-.5, .5), s = i % 2 ? 1 : -1;
            L.fx.solta({
              x: o.x + Math.sin(w) * r,
              y: rnd(.2, 2.4),
              z: o.z + Math.cos(w) * r,
              vx: Math.sin(w + s * .5) * 9,
              vy: 1,
              vz: Math.cos(w + s * .5) * 9,
              r: .18 + r * .02,
              cor: i % 3 ? 0xf2fbf2 : L.fx.po,
              v: .26,
              cresce: 1.7
            });
          }
          if (!b && Math.abs(dst(o, J) - r) < .8 && Math.abs(difa(an, ang(o, J))) < .55) {
            b = 1;
            if (J.y > .25) {
              J.inv = 1.3;
              J.gol = null;
              J.vy = 10;
              T = .95, _w8 = ang(J, m), d = dst(J, m) + 1.5;
              J.vento = [Math.sin(_w8) * d / T, Math.cos(_w8) * d / T, T];
              m.pegaCostas = 1;
              L.hud.fala('Subiu no vento!');
              L.espirra(J.x, J.z, 1.2, {
                h: 1.8
              });
              L.vapor(J.x, J.y, J.z, 8, .6, FUM);
            } else L.fere(11, m, 17, {
              sobe: 5
            });
          }
          _context52.n = 10;
          return;
        case 10:
          _context52.n = 9;
          break;
        case 11:
          if (!m.pegaCostas) {
            _context52.n = 13;
            break;
          }
          m.pegaCostas = 0;
          return _context52.d(_regeneratorValues(L.aberto(m, 'susto', 1.5)), 12);
        case 12:
          return _context52.a(2);
        case 13:
          m.brecha = .9;
          return _context52.d(_regeneratorValues(L.esp(.7)), 14);
        case 14:
          a.toca(null, .12);
        case 15:
          return _context52.a(2);
      }
    }, ia);
  }),
  quadro: function quadro(L, m, dt) {
    var J = L.J;
    if (J.vento && m == L.mobs.find(function (o) {
      return !o.morto;
    })) {
      J.vento[2] -= dt;
      J.x += J.vento[0] * dt;
      J.z += J.vento[1] * dt;
      if (J.vento[2] <= 0 || J.y <= 0) J.vento = null;
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.a.cn == 'corte' && (m.aviso > 0 && m.aviso < .3 || m.a.ct > .5 && m.a.ct < .9);
    });
    if (m && J.y <= 0 && dst(m, J) < 7) {
      L.pula();
      return [0, 0];
    }
  }
});
mob('espadachim', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Espadachins da Névoa',
  dica: 'Só um é de verdade, os outros são clones de água: o clone pinga. Acerte o verdadeiro e todos viram poça.',
  ficha: {
    vida: 128,
    r: .44,
    vel: 5.2,
    roda: 5.4,
    alt: 2.05,
    tam: 1.05
  },
  n: 4,
  vagas: 2,
  longe: 8,
  sobre: 'Rosto enfaixado e a espada enorme de cortar cavalo. A versão alfa é grisalha.',
  monta: function monta(L, n) {
    var v = Math.floor(rnd(n));
    for (var i = 0; i < n; i++) {
      var a = Math.PI + (i - (n - 1) / 2) * .6,
        m = L.nasce('espadachim', Math.sin(a) * 8, Math.cos(a) * 8, 0, i * .1);
      if (i != v) {
        m.agua = 1;
        m.nobre = 1;
        m.vida = m.max = 26;
      }
    }
  },
  quadro: function quadro(L, m, dt) {
    if (Math.random() < dt * 5) L.fx.solta({
      x: m.x + rnd(-3, 3),
      y: rnd(.2, 1.2),
      z: m.z + rnd(-3, 3),
      vx: rnd(-.5, .5),
      vy: .1,
      vz: rnd(-.5, .5),
      r: rnd(.3, .6),
      cor: 0xdfe8ee,
      v: 1,
      cresce: 1.3
    });
    if (m.agua && Math.random() < dt * 7) L.fx.solta({
      cubo: 1,
      x: m.x + rnd(-.3, .3),
      y: rnd(.6, 1.5),
      z: m.z + rnd(-.3, .3),
      vx: 0,
      vy: 0,
      vz: 0,
      r: .1,
      cor: AGUA[Math.floor(rnd(3))],
      v: .6,
      g: 14
    });
  },
  mata: function mata(L, m, an) {
    if (m.agua) {
      L.espirra(m.x, m.z, 1.1, {
        V: VIS.espadachim,
        h: 1.5
      });
      L.marca(m.x, m.z, 1, 2, VIS.espadachim);
      m.morto = 1;
      m.sumiu = 1;
      m.a.m.g.visible = false;
      L.fx.cubos(m.x, 1, m.z, 16, 4, AGUA, .22);
      L.vapor(m.x, .6, m.z, 8, .8, AGUA);
      L.contaMorte(m);
      return true;
    }
    var n = 0;
    for (var _iterator30 = _createForOfIteratorHelperLoose(L.mobs, true), _step30; !(_step30 = _iterator30()).done;) {
      var _o5 = _step30.value;
      if (_o5.agua && !_o5.morto) {
        L.espirra(_o5.x, _o5.z, 1.1, {
          V: VIS.espadachim,
          h: 1.5
        });
        n++;
        _o5.morto = 1;
        _o5.sumiu = 1;
        _o5.a.m.g.visible = false;
        L.fx.cubos(_o5.x, 1, _o5.z, 14, 4, AGUA, .22);
      }
    }
    if (n) L.hud.fala('Achou o verdadeiro!');
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var _o6, x, z;
    return _regenerator().w(function (_context53) {
      while (1) switch (_context53.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0 && !m.agua)) {
            _context53.n = 3;
            break;
          }
          a.toca('selo', .1);
          return _context53.d(_regeneratorValues(L.ate(m, .5)), 1);
        case 1:
          L.vapor(m.x, 1, m.z, 20, 1.6, [0xe4ecf2, 0xcfdae4], .9);
          L.some(m, 1);
          _o6 = L.vivos(m).filter(function (o) {
            return o.agua && !o.vaga;
          })[0];
          return _context53.d(_regeneratorValues(L.esp(.6)), 2);
        case 2:
          if (_o6 && !_o6.morto) {
            x = _o6.x, z = _o6.z;
            _o6.x = m.x;
            _o6.z = m.z;
            m.x = x;
            m.z = z;
          }
          L.some(m, 0);
          L.vapor(m.x, 1, m.z, 10, 1, [0xe4ecf2]);
          a.toca(null, .1);
          return _context53.a(2);
        case 3:
          if (!(m.n % 2)) {
            _context53.n = 5;
            break;
          }
          return _context53.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2.7, 1.3, m.agua ? 7 : 14, 8, 6]],
            chega: 2.3,
            br: .7,
            cor: 0xcfe4f4
          })), 4);
        case 4:
          _context53.n = 6;
          break;
        case 5:
          return _context53.d(_regeneratorValues(L.bat(m, {
            c: 'talho',
            h: [[.84, 2.9, .5, m.agua ? 9 : 18, 9, 7]],
            chega: 2.5,
            br: 1,
            fim: 1.9,
            cor: 0xcfe4f4
          })), 6);
        case 6:
          return _context53.a(2);
      }
    }, ia);
  })
});
ESPEC.espadachim.piloto = function (L, J, viv, B) {
  var m = viv.find(function (m) {
    return !m.agua && !m.oculto;
  });
  if (!m || viv.some(function (o) {
    return o.aviso > 0 && dst(o, J) < 3.4;
  })) return;
  if (dst(m, J) > 1.6) return [m.x - J.x, m.z - J.z];
  J.yaw = ang(J, m);
  if (!J.gol) L.golpe('n');
  return [0, 0];
};
mob('tubarao', {
  corpo: 'coisa',
  U: .6,
  nome: 'Tubarões de água',
  dica: 'Só a barbatana aparece. Quando ele saltar, acerte no ar ou saia da frente: fora da água ele só se debate.',
  ficha: {
    vida: 92,
    r: .6,
    vel: 6.6,
    roda: 6,
    alt: 1.4,
    tam: 1.3,
    voa: -.85
  },
  n: 3,
  longe: 9,
  cam: 9.6,
  longeVer: 6,
  ladoVer: 1.8,
  sobre: 'O tubarão dos jutsus de água, com guelra e três fileiras de dente. A versão alfa é roxa.',
  graca: 'morde',
  clips: function clips() {
    var c = function c() {
        for (var _len11 = arguments.length, K = new Array(_len11), _key11 = 0; _key11 < _len11; _key11++) {
          K[_key11] = arguments[_key11];
        }
        return clip(K.map(function (_ref18) {
          var t = _ref18[0],
            e = _ref18[1],
            o = _ref18[2];
          return [t, e, o || {}];
        }));
      },
      f = function f(t, s) {
        return [t, 's', {
          q: [0, 0, 78 + s * 8, 0, -.1, 0],
          c1: [0, s * 26],
          c2: [0, s * 26],
          c: [s * 14, 0],
          m: [24]
        }];
      };
    return {
      debate: _callSpread(c, void 0, [0, 1, 2, 3, 4, 5, 6, 7, 8].map(function (i) {
        return f(.05 + i * .22, i % 2 ? 1 : -1);
      }).concat([[2.1, 's']])),
      salta: c([0, 'o', {
        q: [-46, 0, 0, 0, 0, 0],
        m: [50],
        c: [-16],
        c1: [20]
      }], [.35, 's', {
        q: [0],
        m: [54],
        c: [-18]
      }], [.7, 's', {
        q: [44],
        m: [10],
        c1: [-16]
      }])
    };
  },
  ng: {
    debate: 'Encalhado',
    salta: 'Salto'
  },
  quadro: function quadro(L, m, dt) {
    if (m.alto < -.3 && !m.oculto && Math.random() < dt * (4 + m.a.vel * 5)) {
      L.fx.solta({
        x: m.x + rnd(-.4, .4),
        y: .06,
        z: m.z + rnd(-.4, .4),
        vx: rnd(-1, 1),
        vy: .6,
        vz: rnd(-1, 1),
        r: .2,
        cor: AGUA[Math.floor(rnd(3))],
        v: .35,
        cresce: 1.5
      });
    }
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, b;
    return _regenerator().w(function (_context54) {
      while (1) switch (_context54.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(dst(m, J) > 6.5)) {
            _context54.n = 1;
            break;
          }
          return _context54.d(_regeneratorValues(L.chega(m, 5.5, 1.5, 9)), 1);
        case 1:
          m.aviso = .6;
          m.longe = 1;
          t = 0;
        case 2:
          if (!(t < .6)) {
            _context54.n = 4;
            break;
          }
          t += L.dt;
          L.vira(m, 7);
          if (Math.random() < L.dt * 30) L.fx.cubos(m.x + rnd(-.6, .6), .05, m.z + rnd(-.6, .6), 1, 3, AGUA, .18);
          _context54.n = 3;
          return;
        case 3:
          _context54.n = 2;
          break;
        case 4:
          m.longe = 0;
          L.fx.cubos(m.x, .1, m.z, 10, 7, AGUA, .2);
          L.espirra(m.x, m.z, 1.5, {
            n: 7,
            h: 1.7
          });
          m.alto0 = 0;
          m.altoV = 14;
          return _context54.d(_regeneratorValues(L.bote(m, {
            c: 'salta',
            T: .62,
            max: 7,
            R: 1,
            dano: 16,
            emp: 8
          })), 5);
        case 5:
          b = _context54.v;
          L.fx.cubos(m.x, .1, m.z, 7, 5, AGUA, .2);
          L.espirra(m.x, m.z, 1.4, {
            n: 6,
            h: 1.2
          });
          L.marca(m.x, m.z, 1.5, 1.8);
          if (b) {
            _context54.n = 6;
            break;
          }
          L.hud.fala('Encalhou!');
          return _context54.d(_regeneratorValues(L.aberto(m, 'debate', 1.9, 2.1)), 6);
        case 6:
          m.altoV = 5;
          m.alto0 = undefined;
          a.toca(null, .15);
          return _context54.d(_regeneratorValues(L.esp(.5)), 7);
        case 7:
          return _context54.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.voo && !op.exp) {
      L.derruba(m, 'debate', 1.9, 2.1, 'Pegou no ar!');
      m.alto0 = 0;
    } else if (m.alto < -.4 && !op.exp) return .5;
  }
});
mob('caranguejo', {
  corpo: 'coisa',
  U: .5,
  nome: 'Caranguejos gigantes',
  dica: 'As garras na frente do corpo seguram soco. Chute pra abrir a guarda: ele vira de barriga pra cima.',
  ficha: {
    vida: 150,
    r: .9,
    vel: 4.4,
    roda: 5.6,
    alt: 1.8,
    tam: 1.3,
    firme: 1
  },
  n: 2,
  nAlfa: 3,
  longe: 9,
  cam: 10,
  longeVer: 7.5,
  ladoVer: 2.3,
  sobre: 'Garra grande, olho de palito e casca com craca. A versão alfa é azul.',
  graca: 'brado',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var i, t, w, _an;
    return _regenerator().w(function (_context55) {
      while (1) switch (_context55.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context55.n = 5;
            break;
          }
          a.toca('cospe', .1);
          m.aviso = .5;
          m.longe = 1;
        case 1:
          if (!(a.ct < .46)) {
            _context55.n = 3;
            break;
          }
          L.vira(m, 4);
          _context55.n = 2;
          return;
        case 2:
          _context55.n = 1;
          break;
        case 3:
          for (i = 0; i < 4; i++) L.tiro(a.m.ponto('cabeca', 0, .66, .6), m.yaw + (i - 1.5) * .22, {
            bola: 1,
            r: .55,
            cor: 0xe8f8ff,
            v: 6.5,
            dano: 5,
            raio: .7,
            vida: 1.6,
            rastro: 0xffffff,
            emp: 1,
            op: {
              sobe: 1
            },
            pega: function pega() {
              J.lento = 2;
              L.hud.fala('Espuma! Você ficou lento.');
            },
            fim: function fim(e) {
              var V = VIS.caranguejo;
              L.fx.folha({
                mas: 'estouro',
                est: 'espuma',
                c: V.c,
                x: e.x,
                y: e.y,
                z: e.z,
                s: 1.2,
                v: .35,
                p: [0, 9]
              });
              L.marca(e.x, e.z, .9, 1.4, V);
            }
          });
          m.aviso = 0;
          m.brecha = .7;
          return _context55.d(_regeneratorValues(L.ate(m, 1.2)), 4);
        case 4:
          a.toca(null, .1);
          return _context55.a(2);
        case 5:
          a.toca('defende', .12);
          m.guarda = 1;
          t = 0;
          w = lado1();
        case 6:
          if (!(t < 1.3)) {
            _context55.n = 8;
            break;
          }
          t += L.dt;
          L.vira(m, 5);
          _an = ang(m, J);
          L.move(m, Math.sin(_an) * .7 + Math.cos(_an) * w, Math.cos(_an) * .7 - Math.sin(_an) * w, 4);
          if (a.ct > 1) a.ct = .5;
          _context55.n = 7;
          return;
        case 7:
          _context55.n = 6;
          break;
        case 8:
          L.move(m, 0, 0, 0);
          m.guarda = 0;
          return _context55.d(_regeneratorValues(L.bat(m, m.n % 2 ? {
            c: 'martela',
            h: [[.72, 2.3, .8, 17, 9, 6, {
              sobe: 5
            }]],
            chega: 1.6,
            br: .9
          } : {
            c: 'tapa',
            h: [[.45, 2.4, 1.2, 13, 10, 5]],
            chega: 1.7,
            br: .8
          })), 9);
        case 9:
          return _context55.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.guarda && !op.exp && Math.abs(difa(an + Math.PI, m.yaw)) < 1.2) {
      if (op.forte) {
        m.guarda = 0;
        L.treme(.3);
        L.derruba(m, 'vira', 1.9, 2.5, 'Virou de costas!');
        return 1;
      }
      return 0;
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.guarda && dst(m, J) - m.r < 1.9;
    });
    if (m && !J.gol) {
      J.yaw = ang(J, m);
      L.golpe('f');
      return [0, 0];
    }
  }
});
mob('chuva', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Ninjas da Chuva',
  dica: 'Ele joga o guarda-chuva pro alto e chove agulha em volta. Embaixo do guarda-chuva não cai nenhuma: corra pra lá e bata nele.',
  ficha: {
    vida: 82,
    r: .42,
    vel: 5,
    roda: 6.5,
    alt: 2
  },
  n: 4,
  chefe: 1,
  longe: 9,
  vagas: 1,
  fim: 'O líder caiu! Os outros sumiram na chuva.',
  sobre: 'Máscara de respirar com tanque nas costas e guarda-chuva de agulha.',
  nasce: function nasce(L, m) {
    m.a.extra = function (B_) {
      if (m.semG && !m.tk) m.semG = 0;
      if (m.semG) B_.ferro.s = .001;
    };
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var tk, g, px, pz, fim, t, q, so, _loop12, i;
    return _regenerator().w(function (_context57) {
      while (1) switch (_context57.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context57.n = 2;
            break;
          }
          return _context57.d(_regeneratorValues(L.bat(m, {
            c: 'estoca',
            h: [[.46, 2.6, .6, 10, 7, 8]],
            chega: 2.1,
            br: .8
          })), 1);
        case 1:
          return _context57.a(2);
        case 2:
          a.toca('joga', .1);
          m.aviso = .5;
          m.longe = 1;
        case 3:
          if (!(a.ct < .5)) {
            _context57.n = 5;
            break;
          }
          L.vira(m, 6);
          _context57.n = 4;
          return;
        case 4:
          _context57.n = 3;
          break;
        case 5:
          m.semG = 1;
          tk = m.tk = {};
          g = L.peca([[0, 0, 0, 1.6, .06, 1.6, 0xb05c38], [0, .07, 0, 1.1, .07, 1.1, 0xc8703e], [0, .14, 0, .5, .06, .5, 0xb05c38], [0, -.4, 0, .06, .8, .06, 0x6a4428]]), px = m.x + Math.sin(m.yaw) * 2, pz = m.z + Math.cos(m.yaw) * 2;
          fim = 0;
          L.coisa(function (dt, e) {
            g.position.set(px, 1.5 + Math.min(1, e.t * 2.4) * 2.1, pz);
            g.rotation.y += dt * 9;
            return !fim && m.tk == tk;
          }, g);
          return _context57.d(_regeneratorValues(L.ate(m, .9)), 6);
        case 6:
          m.aviso = 0;
          a.toca('selo', .1);
          t = 0, q = 0;
          L.hud.fala('Chuva de agulhas!');
          L.selo(function () {
            return {
              x: px,
              z: pz
            };
          }, 1.5, 2.1, {
            V: {
              e: 'ki',
              c: [0xd0ecff, 0x4a8ac0]
            },
            pode: function pode() {
              return !fim && m.tk == tk;
            },
            op: .7
          });
          so = L.coisa(function () {
            return !fim && m.tk == tk;
          }, function () {
            var s = new THREE.Mesh(new THREE.CircleGeometry(1.25, 20).rotateX(-Math.PI / 2), new THREE.MeshBasicMaterial({
              color: 0x10202a,
              transparent: true,
              opacity: .35,
              depthWrite: false
            }));
            s.position.set(px, .02, pz);
            return s;
          }(), {
            x: px,
            z: pz,
            abrigo: 1
          });
        case 7:
          if (!(t < 2.1)) {
            _context57.n = 13;
            break;
          }
          t += L.dt;
          if (a.ct > .9) a.ct = .5;
          if (!((q -= L.dt) < 0)) {
            _context57.n = 11;
            break;
          }
          q = .05;
          _loop12 = _regenerator().m(function _loop12() {
            var w, R, x, z, b;
            return _regenerator().w(function (_context56) {
              while (1) switch (_context56.n) {
                case 0:
                  w = rnd(6.28), R = i ? rnd(1.5, 6) : 0, x = i ? px + Math.cos(w) * R : J.x + rnd(-.9, .9), z = i ? pz + Math.sin(w) * R : J.z + rnd(-.9, .9);
                  if (!(Math.hypot(x - px, z - pz) < 1.35 || Math.hypot(x - px, z - pz) > 7)) {
                    _context56.n = 1;
                    break;
                  }
                  return _context56.a(2, 1);
                case 1:
                  b = L.peca([[0, 0, 0, .05, .6, .05, 0xdfe8f4]]);
                  L.coisa(function (dt, e) {
                    e.y -= 17 * dt;
                    b.position.set(x, Math.max(.25, e.y), z);
                    if (!e.h && e.y < 1.6) {
                      e.h = 1;
                      L.fx.folha({
                        mas: 'coroa',
                        est: 'agua',
                        c: VIS.chuva.cx,
                        x: x,
                        y: .22,
                        z: z,
                        s: [.35, .3, 1],
                        v: .25
                      });
                      if (t > .35 && Math.hypot(J.x - x, J.z - z) < .5 && J.y < 1) L.fere(6, {
                        x: x,
                        z: z
                      }, 2, {
                        sobe: 1
                      });
                    }
                    return e.t < .9;
                  }, b, {
                    y: 6
                  });
                case 2:
                  return _context56.a(2);
              }
            }, _loop12);
          });
          i = 0;
        case 8:
          if (!(i < 2)) {
            _context57.n = 11;
            break;
          }
          return _context57.d(_regeneratorValues(_loop12()), 9);
        case 9:
          if (!_context57.v) {
            _context57.n = 10;
            break;
          }
          return _context57.a(3, 10);
        case 10:
          i++;
          _context57.n = 8;
          break;
        case 11:
          _context57.n = 12;
          return;
        case 12:
          _context57.n = 7;
          break;
        case 13:
          fim = 1;
          m.semG = 0;
          m.brecha = 1.1;
          return _context57.d(_regeneratorValues(L.esp(1.1)), 14);
        case 14:
          a.toca(null, .1);
        case 15:
          return _context57.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J) {
    var e = L.extras.find(function (e) {
      return e.abrigo;
    });
    if (e) {
      var d = dst(e, J);
      return d > .5 ? [e.x - J.x, e.z - J.z] : [0, 0];
    }
  }
});
mob('garca', {
  corpo: 'asa',
  bate: 8,
  abre: 40,
  nome: 'Garças de papel',
  dica: 'Ela se dobra em shuriken, vai e volta. Depois da volta desdobra baixinho: é a sua vez. Cada uma que cai explode o papel-bomba.',
  ficha: {
    vida: 20,
    r: .45,
    vel: 6,
    roda: 6.5,
    alt: 1,
    tam: 1.5,
    voa: 2.6
  },
  n: 5,
  vagas: 2,
  longe: 9,
  longeVer: 5,
  sobre: 'Origami com papel-bomba na asa, do estilo de papel da Vila da Chuva. A versão alfa é de papel velho e bico preto.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, an, x0, z0, s, D, q, b, f, l, x, z;
    return _regenerator().w(function (_context58) {
      while (1) switch (_context58.n) {
        case 0:
          m.alto0 = 1;
          m.longe = 1;
          m.aviso = .55;
          a.toca('gira', .2);
          t = 0;
        case 1:
          if (!(t < .6)) {
            _context58.n = 3;
            break;
          }
          t += L.dt;
          L.vira(m, 9);
          if (a.ct > .28) a.ct -= .28;
          _context58.n = 2;
          return;
        case 2:
          _context58.n = 1;
          break;
        case 3:
          m.longe = 0;
          an = ang(m, J), x0 = m.x, z0 = m.z, s = lado1(), D = clamp(dst(m, J) + 2.2, 4, 9);
          q = 0, b = 0;
          m.corre = 1;
          m.aviso = 1.4;
          L.giro(m, 1, function () {
            return m.corre && !m.morto;
          }, {
            k: 2,
            h: .9
          });
        case 4:
          if (!(q < 1)) {
            _context58.n = 6;
            break;
          }
          q += L.dt / 1.25;
          if (a.ct > .28) a.ct -= .28;
          f = Math.sin(q * Math.PI), l = Math.sin(q * 2 * Math.PI) * 2.2 * s;
          x = x0 + Math.sin(an) * D * f + Math.cos(an) * l, z = z0 + Math.cos(an) * D * f - Math.sin(an) * l;
          m.x = x;
          m.z = z;
          if (Math.random() < .5) L.fx.solta({
            x: x,
            y: 1.2,
            z: z,
            vx: 0,
            vy: 0,
            vz: 0,
            r: .14,
            cor: 0xffffff,
            v: .2,
            cresce: .6
          });
          if (!b && dst(m, J) < 1 && J.y < 1.4) b = L.fere(11, m, 6);
          _context58.n = 5;
          return;
        case 5:
          _context58.n = 4;
          break;
        case 6:
          m.corre = 0;
          m.aviso = 0;
          m.alto0 = .15;
          m.altoV = 9;
          return _context58.d(_regeneratorValues(L.aberto(m, 'tonto', 1.5, 1.7)), 7);
        case 7:
          m.altoV = 5;
        case 8:
          return _context58.a(2);
      }
    }, ia);
  }),
  mata: function mata(L, m, an) {
    var x = m.x,
      z = m.z;
    L.coisa(function (dt, e) {
      if (e.t > .45) {
        for (var i = 0; i < 10; i++) L.fx.solta({
          cubo: 1,
          x: x,
          y: .6,
          z: z,
          vx: rnd(-4, 4),
          vy: rnd(2, 6),
          vz: rnd(-4, 4),
          r: .2,
          cor: 0xffffff,
          v: 1,
          g: 6
        });
        L.explosao(x, .6, z, 1.5, 12, 22, m);
        return false;
      }
      return true;
    }, null, {
      x: x,
      z: z,
      r: 1.5,
      zona: .45
    });
  }
});
mob('zetsu', {
  corpo: 'hum',
  postura: 'curvo',
  nome: 'Zetsus brancos',
  dica: 'Dois se grudam e viram um grandão. Bata enquanto eles se juntam pra separar. O grandão bate forte, mas é lento.',
  ficha: {
    vida: 60,
    r: .42,
    vel: 4.4,
    roda: 4.6,
    alt: 2
  },
  n: 6,
  vagas: 2,
  longe: 7,
  sobre: 'Pele branca, olho amarelo e cabelo de planta. Na versão alfa é esverdeado.',
  entra: _regenerator().m(function entra(L, m, J, a) {
    return _regenerator().w(function (_context59) {
      while (1) switch (_context59.n) {
        case 0:
          a.toca('surge', .01);
          L.fx.cubos(m.x, .1, m.z, 8, 5, L.fx.terra, .22);
          return _context59.d(_regeneratorValues(L.ate(m, .95)), 1);
        case 1:
          a.toca(null, .1);
        case 2:
          return _context59.a(2);
      }
    }, entra);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var o, _loop13, _i22, _arr15, t;
    return _regenerator().w(function (_context62) {
      while (1) switch (_context62.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          o = !m.gig && m.n % 2 && L.vivos(m).filter(function (o) {
            return !o.vaga && !o.gig && o.pronto && dst(o, m) < 9;
          })[0];
          if (!o) {
            _context62.n = 11;
            break;
          }
          m.junta = o;
          _loop13 = _regenerator().m(function _loop13() {
            var y;
            return _regenerator().w(function (_context60) {
              while (1) switch (_context60.n) {
                case 0:
                  y = _arr15[_i22];
                  L.fluxo(function () {
                    return {
                      x: m.x,
                      y: y,
                      z: m.z
                    };
                  }, function () {
                    return {
                      x: o.x,
                      y: y + .1,
                      z: o.z
                    };
                  }, {
                    w: .32,
                    pode: function pode() {
                      return m.junta == o && !m.morto && !o.morto;
                    }
                  });
                case 1:
                  return _context60.a(2);
              }
            }, _loop13);
          });
          _i22 = 0, _arr15 = [.7, 1.4];
        case 1:
          if (!(_i22 < _arr15.length)) {
            _context62.n = 3;
            break;
          }
          return _context62.d(_regeneratorValues(_loop13()), 2);
        case 2:
          _i22++;
          _context62.n = 1;
          break;
        case 3:
          L.solta(o);
          o.junta = m;
          o.ia = _regenerator().m(function _callee7() {
            return _regenerator().w(function (_context61) {
              while (1) switch (_context61.n) {
                case 0:
                  o.a.toca('segura', .1);
                case 1:
                  if (!(o.junta && !m.morto)) {
                    _context61.n = 3;
                    break;
                  }
                  L.vira(o, 8, m);
                  if (dst(o, m) > .8) L.move(o, m.x - o.x, m.z - o.z, 6);
                  if (o.a.ct > .32) o.a.ct = 0;
                  _context61.n = 2;
                  return;
                case 2:
                  _context61.n = 1;
                  break;
                case 3:
                  return _context61.d(_regeneratorValues(L.vive(o, 0)), 4);
                case 4:
                  return _context61.a(2);
              }
            }, _callee7);
          })();
          a.toca('segura', .1);
          t = 0;
          m.aviso = 2.4;
          m.longe = 1;
        case 4:
          if (!(t < 2.4 && m.junta && !o.morto)) {
            _context62.n = 9;
            break;
          }
          if (a.ct > .32) a.ct = 0;
          L.vira(m, 8, o);
          if (!(dst(o, m) < 1)) {
            _context62.n = 6;
            break;
          }
          t += L.dt;
          if (Math.random() < L.dt * 20) L.fx.solta({
            x: m.x + rnd(-.5, .5),
            y: rnd(.5, 1.8),
            z: m.z + rnd(-.5, .5),
            vx: 0,
            vy: 1,
            vz: 0,
            r: .18,
            cor: 0xe8ecd8,
            v: .4,
            cresce: 1.3
          });
          if (!(t > 1.5)) {
            _context62.n = 5;
            break;
          }
          return _context62.a(3, 9);
        case 5:
          _context62.n = 7;
          break;
        case 6:
          L.move(m, o.x - m.x, o.z - m.z, 5);
        case 7:
          _context62.n = 8;
          return;
        case 8:
          _context62.n = 4;
          break;
        case 9:
          m.aviso = 0;
          if (!(m.junta && !o.morto && dst(o, m) < 1.3)) {
            _context62.n = 10;
            break;
          }
          m.junta = null;
          m.gig = 1;
          m.nobreG = 1;
          m.vida = m.max = m.vida + o.vida + 30;
          o.morto = 1;
          o.sumiu = 1;
          o.ia = null;
          o.a.m.g.visible = false;
          m.esc *= 1.6;
          m.r *= 1.5;
          m.a.m.g.scale.setScalar(m.esc);
          m.F = _extends({}, m.F, {
            firme: 1,
            vel: 3.2
          });
          L.hud.fala('Viraram um gigante!');
          L.espirra(m.x, m.z, 1.8, {
            h: 2
          });
          L.vapor(m.x, 1.5, m.z, 14, 1.4, [0xe8ecd8, 0xffffff]);
          a.toca('brado', .1);
          return _context62.d(_regeneratorValues(L.ate(m, 1.4)), 10);
        case 10:
          m.junta = null;
          o.junta = null;
          a.toca(null, .1);
          return _context62.a(2);
        case 11:
          if (!m.gig) {
            _context62.n = 13;
            break;
          }
          return _context62.d(_regeneratorValues(L.bat(m, m.n % 2 ? {
            c: 'chao',
            h: [[.72, 3, 3.2, 18, 10, 2, {
              sobe: 7,
              alto: .6
            }]],
            chega: 1.8,
            br: 1.3,
            toca: function toca() {
              L.treme(.5, m);
              var p = L.frente(m, 1);
              L.fx.poeira(p.x, p.z, 14, 1.6);
              L.fx.cubos(p.x, .1, p.z, 12, 6, L.fx.terra, .3);
            }
          } : {
            c: 'corte',
            h: [[.52, 2.9, 1.2, 15, 11, 4]],
            chega: 1.9,
            br: 1
          })), 12);
        case 12:
          return _context62.a(2);
        case 13:
          return _context62.d(_regeneratorValues(L.bat(m, m.n % 3 ? {
            c: 'duplo',
            h: [[.44, 1.6, 1, 6, 3, 5], [.7, 1.7, 1, 8, 6, 5]],
            chega: 1.4,
            br: .7
          } : {
            c: 'agarra',
            h: [[.44, 1.7, .9, 8, 2, 7]],
            chega: 1.6,
            br: .9
          })), 14);
        case 14:
          return _context62.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (m.junta) {
      var _o7 = m.junta;
      m.junta = null;
      if (_o7.junta) _o7.junta = null;
      L.hud.fala('Separou!');
      return 2;
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.junta;
    });
    if (!m) return;
    if (dst(m, J) > 1.9) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('madeira', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Clones de madeira',
  dica: 'Ele finca a raiz no chão pra se curar. Chute pra arrancar. As raízes andam em linha: saia pro lado, não pra trás.',
  ficha: {
    vida: 78,
    r: .5,
    vel: 3.8,
    roda: 6,
    alt: 2.3,
    tam: 1.15,
    firme: 1
  },
  n: 3,
  longe: 9,
  vagas: 1,
  sobre: 'Armadura vermelha da época das guerras e galhos no lugar do cabelo. A versão alfa é de madeira escura com folha seca.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var mad, t, V, pode, _loop14, i, _i23, _arr16, k;
    return _regenerator().w(function (_context64) {
      while (1) switch (_context64.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          mad = [0x9a6a40, 0x7c5432, 0x6a4a2e];
          if (!(m.vida < m.max * .6 && !m.curou)) {
            _context64.n = 7;
            break;
          }
          m.curou = 1;
          a.toca('chao', .1);
          return _context64.d(_regeneratorValues(L.ate(m, .72)), 1);
        case 1:
          m.raiz = 1;
          L.fx.cubos(m.x, .1, m.z, 8, 4, mad, .2);
          t = 0;
          L.hud.fala('Ele tá se curando!');
          V = {
            e: 'ki',
            c: [0xe0ffc0, 0x5ab83a]
          }, pode = function pode() {
            return m.raiz && !m.morto;
          };
          L.selo(function () {
            return m;
          }, 1.7, 2.7, {
            V: V,
            pode: pode
          });
          _loop14 = _regenerator().m(function _loop14() {
            var w;
            return _regenerator().w(function (_context63) {
              while (1) switch (_context63.n) {
                case 0:
                  w = i * 2.1;
                  L.fluxo(function () {
                    return {
                      x: m.x + Math.sin(w) * 1.7,
                      y: .1,
                      z: m.z + Math.cos(w) * 1.7
                    };
                  }, function () {
                    return {
                      x: m.x,
                      y: 1.3,
                      z: m.z
                    };
                  }, {
                    V: V,
                    w: .16,
                    pode: pode,
                    op: .7
                  });
                case 1:
                  return _context63.a(2);
              }
            }, _loop14);
          });
          i = 0;
        case 2:
          if (!(i < 3)) {
            _context64.n = 4;
            break;
          }
          return _context64.d(_regeneratorValues(_loop14()), 3);
        case 3:
          i++;
          _context64.n = 2;
          break;
        case 4:
          if (!(t < 2.6 && m.raiz)) {
            _context64.n = 6;
            break;
          }
          t += L.dt;
          if (a.ct > 1.2) a.ct = .8;
          m.vida = Math.min(m.max, m.vida + 20 * L.dt);
          if (Math.random() < L.dt * 16) L.fx.solta({
            x: m.x + rnd(-.6, .6),
            y: .2,
            z: m.z + rnd(-.6, .6),
            vx: 0,
            vy: 2.4,
            vz: 0,
            r: .12,
            cor: 0x9be070,
            v: .5
          });
          _context64.n = 5;
          return;
        case 5:
          _context64.n = 4;
          break;
        case 6:
          m.raiz = 0;
          a.toca(null, .2);
          return _context64.a(2);
        case 7:
          if (!(dst(m, J) < 2.8 && m.n % 2)) {
            _context64.n = 9;
            break;
          }
          return _context64.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.9, 1, 10, 4, 4], [.7, 2, 1, 13, 9, 5]],
            chega: 1.5,
            br: .8
          })), 8);
        case 8:
          return _context64.a(2);
        case 9:
          a.toca('chao', .1);
          m.aviso = .7;
          m.longe = 1;
        case 10:
          if (!(a.ct < .62)) {
            _context64.n = 12;
            break;
          }
          L.vira(m, 3.4);
          _context64.n = 11;
          return;
        case 11:
          _context64.n = 10;
          break;
        case 12:
          return _context64.d(_regeneratorValues(L.ate(m, .72)), 13);
        case 13:
          m.aviso = 0;
          L.treme(.25, m);
          for (_i23 = 0, _arr16 = L.alfa ? [-.35, 0, .35] : [0]; _i23 < _arr16.length; _i23++) {
            k = _arr16[_i23];
            L.linha(m, 8, 1.2, {
              r: .8,
              t: .2,
              cada: .08,
              dano: 13,
              alt: 1.8,
              cor: mad,
              n: 6,
              fica: .8,
              pega: function pega() {
                J.trava = .6;
              }
            }, m.yaw + k);
          }
          m.brecha = 1.2;
          return _context64.d(_regeneratorValues(L.ate(m, 1.7)), 14);
        case 14:
          a.toca(null, .1);
        case 15:
          return _context64.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (m.raiz && op.forte) {
      m.raiz = 0;
      L.derruba(m, 'tomba', 2, 2.55, 'Arrancou a raiz!');
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.raiz;
    });
    if (!m) return;
    if (dst(m, J) > 1.8) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('corvo', {
  corpo: 'asa',
  bate: 11,
  abre: 42,
  nome: 'Corvos da ilusão',
  dica: 'O bando é uma ilusão: só um corvo é real, o que deixa rastro vermelho. Acerte ele e o bando some.',
  ficha: {
    vida: 60,
    r: .35,
    vel: 7,
    roda: 4.6,
    alt: .8,
    tam: 1.6,
    voa: 1.5
  },
  n: 7,
  nAlfa: 9,
  vagas: 2,
  longe: 8,
  longeVer: 4.4,
  sobre: 'O corvo do Sharingan, de olho vermelho. A versão alfa tem pena vermelha.',
  monta: function monta(L, n) {
    var v = Math.floor(rnd(n));
    for (var i = 0; i < n; i++) {
      var a = i / n * 6.28,
        m = L.nasce('corvo', Math.sin(a) * 7, Math.cos(a) * 7, 0, i * .07);
      if (i == v) {
        m.real = 1;
      } else {
        m.nobre = 1;
        m.ilus = 1;
      }
    }
  },
  quadro: function quadro(L, m, dt) {
    if (m.real && Math.random() < dt * 9) L.fx.solta({
      x: m.x,
      y: m.alto + .7,
      z: m.z,
      vx: 0,
      vy: 0,
      vz: 0,
      r: .12,
      cor: 0xff3a3a,
      v: .45,
      cresce: .5
    });
  },
  apanha: function apanha(L, m, an, op) {
    if (m.ilus) {
      m.ilus = 2;
      var x = m.x,
        z = m.z;
      L.fx.folha({
        mas: 'estouro',
        est: 'pena',
        c: VIS.corvo.c,
        x: x,
        y: m.alto + .7,
        z: z,
        s: 1.5,
        v: .6,
        p: [0, 7]
      });
      L.fx.folha({
        est: 'pena',
        c: VIS.corvo.c,
        x: x,
        y: m.alto + .7,
        z: z,
        s: 1,
        cresce: 2,
        v: .8
      });
      L.fx.folha({
        est: 'tinta',
        c: VIS.corvo.cx,
        x: x,
        y: m.alto + .7,
        z: z,
        s: .7,
        cresce: 1.8,
        v: .45
      });
      for (var i = 0; i < 4; i++) L.fx.solta({
        cubo: 1,
        x: x,
        y: m.alto + .6,
        z: z,
        vx: rnd(-4, 4),
        vy: rnd(1, 5),
        vz: rnd(-4, 4),
        r: .16,
        cor: i % 3 ? 0x24222e : 0x48465c,
        v: .8,
        g: 7
      });
      L.solta(m);
      L.some(m, 1);
      m.ia = _regenerator().m(function _callee8() {
        var w;
        return _regenerator().w(function (_context65) {
          while (1) switch (_context65.n) {
            case 0:
              return _context65.d(_regeneratorValues(L.esp(1.6)), 1);
            case 1:
              w = rnd(6.28);
              m.x = L.J.x + Math.sin(w) * 6;
              m.z = L.J.z + Math.cos(w) * 6;
              L.some(m, 0);
              return _context65.d(_regeneratorValues(L.vive(m, 0)), 2);
            case 2:
              return _context65.a(2);
          }
        }, _callee8);
      })();
      L.hud.num(V3(x, 1.8, z), 'Ilusão!', 'duro');
      return true;
    }
  },
  mata: function mata(L, m) {
    var n = 0;
    for (var _iterator31 = _createForOfIteratorHelperLoose(L.mobs, true), _step31; !(_step31 = _iterator31()).done;) {
      var _o8 = _step31.value;
      if (_o8.ilus && !_o8.morto) {
        n++;
        _o8.morto = 1;
        _o8.sumiu = 1;
        _o8.a.m.g.visible = false;
        for (var i = 0; i < 6; i++) L.fx.solta({
          cubo: 1,
          x: _o8.x,
          y: 1.5,
          z: _o8.z,
          vx: rnd(-3, 3),
          vy: rnd(1, 5),
          vz: rnd(-3, 3),
          r: .16,
          cor: 0x24222e,
          v: .8,
          g: 7
        });
      }
    }
    if (n) L.hud.fala('Saiu da ilusão!');
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    return _regenerator().w(function (_context66) {
      while (1) switch (_context66.n) {
        case 0:
          a.toca('mira', .1);
          m.aviso = .5;
          m.longe = 1;
        case 1:
          if (!(a.ct < .5)) {
            _context66.n = 3;
            break;
          }
          L.vira(m, 9);
          _context66.n = 2;
          return;
        case 2:
          _context66.n = 1;
          break;
        case 3:
          m.longe = 0;
          a.toca('mergulha', .05);
          m.alto0 = .5;
          m.altoV = 9;
          return _context66.d(_regeneratorValues(L.reta(m, {
            v: 12,
            t: .8,
            R: .5,
            dano: m.real ? 11 : 6,
            emp: 4,
            sobe: 2,
            curva: 1.2,
            cada: function cada() {
              if (a.ct > .45) a.ct = .2;
            }
          })), 4);
        case 4:
          m.altoV = 5;
          m.alto0 = .5;
          m.brecha = m.real ? 1.2 : 0;
          a.toca(m.real ? 'tonto' : 'sobe', .1);
          return _context66.d(_regeneratorValues(L.esp(m.real ? 1.2 : .6)), 5);
        case 5:
          m.alto0 = undefined;
          a.toca(null, .1);
        case 6:
          return _context66.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.real;
    });
    if (m && m.aviso <= 0) {
      var d = dst(m, J);
      if (d > 1.5) return [m.x - J.x, m.z - J.z];
      J.yaw = ang(J, m);
      if (!J.gol) L.golpe('n');
      return [0, 0];
    }
  }
});
mob('sapo', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Sapos ninja',
  dica: 'A língua te puxa pra perto dele. Desvie que ela gruda no chão: bata na língua esticada e ele vem voando até o seu punho.',
  ficha: {
    vida: 100,
    r: .55,
    vel: 4,
    roda: 6,
    alt: 2,
    tam: 1.15
  },
  n: 3,
  longe: 9,
  vagas: 1,
  sobre: 'Sapo de colete e sabre curto, das montanhas dos sapos. A versão alfa é azul de colete roxo.',
  passo: {
    bob: .5
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var al, an, o, g, li, po, tk, l, b, fim, y1, t, s, c, k, q, w, d, T;
    return _regenerator().w(function (_context67) {
      while (1) switch (_context67.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context67.n = 6;
            break;
          }
          a.toca('agacha', .1);
          m.aviso = .6;
          m.longe = 1;
        case 1:
          if (!(a.ct < .58)) {
            _context67.n = 3;
            break;
          }
          L.vira(m, 5);
          _context67.n = 2;
          return;
        case 2:
          _context67.n = 1;
          break;
        case 3:
          al = {
            x: J.x,
            z: J.z
          };
          L.brota(al.x, al.z, {
            r: 1.9,
            t: .78,
            dano: 17,
            alt: .5,
            cor: L.fx.terra,
            fica: .1,
            sobe: 7,
            emp: 6
          });
          return _context67.d(_regeneratorValues(L.bote(m, {
            T: .8,
            max: 9,
            dano: 0,
            alvo: al
          })), 4);
        case 4:
          a.toca('pousa', .03);
          L.golpeFx(m, 'chao', 1.8, 1);
          L.treme(.4, m);
          m.brecha = 1;
          return _context67.d(_regeneratorValues(L.esp(1)), 5);
        case 5:
          a.toca(null, .1);
          return _context67.a(2);
        case 6:
          if (!(dst(m, J) < 2.4)) {
            _context67.n = 8;
            break;
          }
          return _context67.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2, 1.1, 11, 7, 5]],
            br: .6,
            cor: 0xe6eef4
          })), 7);
        case 7:
          return _context67.a(2);
        case 8:
          a.toca('sopra', .1);
          m.aviso = .62;
          m.longe = 1;
        case 9:
          if (!(a.ct < .58)) {
            _context67.n = 11;
            break;
          }
          L.vira(m, 5);
          _context67.n = 10;
          return;
        case 10:
          _context67.n = 9;
          break;
        case 11:
          return _context67.d(_regeneratorValues(L.ate(m, .63)), 12);
        case 12:
          an = m.yaw, o = a.m.ponto('cabeca', 0, 1.47, .35), g = new THREE.Group(), li = new THREE.Mesh(CUBO, matBloco(0xe87a92, 16)), po = new THREE.Mesh(CUBO, matBloco(0xf29ab0, 16));
          g.add(li, po);
          po.scale.set(.42, .26, .42);
          tk = m.tk = {};
          l = .3, b = 0, fim = 0, y1 = o.y;
          L.coisa(function () {
            var dx = Math.sin(an) * l,
              dz = Math.cos(an) * l,
              yb = y1;
            li.position.set(o.x + dx / 2, (o.y + yb) / 2, o.z + dz / 2);
            li.scale.set(.22, .13, Math.hypot(l, o.y - yb));
            li.rotation.set(Math.atan2(o.y - yb, l), an, 0, 'YXZ');
            po.position.set(o.x + dx, yb, o.z + dz);
            if (m.tk != tk) {
              m.lingP = null;
              return false;
            }
            return !fim;
          }, g);
        case 13:
          if (!(l < 8.5)) {
            _context67.n = 16;
            break;
          }
          l += L.dt * 24;
          y1 = lerp(o.y, .15, l / 8.5);
          if (!(dst({
            x: o.x + Math.sin(an) * l,
            z: o.z + Math.cos(an) * l
          }, J) < .75 && J.y < 1.6 && J.inv <= 0)) {
            _context67.n = 14;
            break;
          }
          b = 1;
          return _context67.a(3, 16);
        case 14:
          _context67.n = 15;
          return;
        case 15:
          _context67.n = 13;
          break;
        case 16:
          m.aviso = 0;
          if (!b) {
            _context67.n = 21;
            break;
          }
          L.fere(5, m, 0, {
            sobe: .1
          });
          J.preso = m;
        case 17:
          if (!(l > 1.3 && !J.morto)) {
            _context67.n = 19;
            break;
          }
          l -= L.dt * 14;
          J.x = o.x + Math.sin(an) * l;
          J.z = o.z + Math.cos(an) * l;
          _context67.n = 18;
          return;
        case 18:
          _context67.n = 17;
          break;
        case 19:
          J.preso = null;
          J.inv = 0;
          fim = 1;
          return _context67.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.5, 2.2, 1.4, 13, 9, 3]],
            br: .8,
            cor: 0xe6eef4
          })), 20);
        case 20:
          return _context67.a(2);
        case 21:
          m.brecha = 1.3;
          t = 0;
          m.ling = 1;
        case 22:
          if (!(t < 1.3)) {
            _context67.n = 26;
            break;
          }
          t += L.dt;
          s = Math.sin(an), c = Math.cos(an), k = clamp((J.x - o.x) * s + (J.z - o.z) * c, 1, l), q = {
            x: o.x + s * k,
            z: o.z + c * k
          };
          m.lingP = q;
          if (!(J.gol && J.gol.t > J.gol.dur * J.gol.hit && dst(q, J) < 1.5)) {
            _context67.n = 24;
            break;
          }
          m.lingP = null;
          fim = 1;
          L.hud.fala('Puxou o sapo!');
          L.pausa = .06;
          L.fx.estrela(V3(q.x, .8, q.z), 9, 1.2, 0xffb0c4);
          w = ang(m, J), d = Math.max(0, dst(m, J) - 1.3), T = .3;
          a.toca('voa', .05);
          m.fixo = [Math.sin(w) * d / T, Math.cos(w) * d / T];
          return _context67.d(_regeneratorValues(L.esp(T)), 23);
        case 23:
          m.fixo = null;
          L.bate(m, 24, w + Math.PI, 2, {
            exp: 1,
            forte: 1
          });
          return _context67.a(2);
        case 24:
          _context67.n = 25;
          return;
        case 25:
          _context67.n = 22;
          break;
        case 26:
          m.lingP = null;
          fim = 1;
          a.toca(null, .12);
        case 27:
          return _context67.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.lingP;
    });
    if (!m) return;
    if (dst(m.lingP, J) > 1.3) return [m.lingP.x - J.x, m.lingP.z - J.z];
    J.yaw = ang(J, m.lingP);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('besouro', {
  corpo: 'coisa',
  U: .5,
  nome: 'Besouros gigantes',
  dica: 'Ele abre a asa e vem voando em linha reta. Saia da frente na beirada: bate no chão e cai de pernas pro ar.',
  ficha: {
    vida: 120,
    r: .75,
    vel: 3.8,
    roda: 6,
    alt: 1.5,
    tam: 1.35,
    firme: 1
  },
  n: 3,
  longe: 9,
  vagas: 1,
  cam: 9.8,
  longeVer: 7,
  ladoVer: 2,
  sobre: 'O besouro de chifre que os sapos comem no jantar. A versão alfa é roxa.',
  nasce: function nasce(L, m) {
    m.asa = 0;
    m.a.extra = function (B_, t) {
      m.asa += ((m.voando ? 1 : 0) - m.asa) * .2;
      var w = m.asa * (1 + .25 * Math.sin(t * 70));
      B_.asaE.r[2] += w * .9;
      B_.asaD.r[2] -= w * .9;
      B_.asaE.r[1] += w * .5;
      B_.asaD.r[1] -= w * .5;
    };
  },
  graca: 'brado',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, r;
    return _regenerator().w(function (_context68) {
      while (1) switch (_context68.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(dst(m, J) < 3 && m.n % 2)) {
            _context68.n = 7;
            break;
          }
          a.toca('prepara', .1);
          m.aviso = .5;
        case 1:
          if (!(a.ct < .44)) {
            _context68.n = 3;
            break;
          }
          L.vira(m, 4);
          _context68.n = 2;
          return;
        case 2:
          _context68.n = 1;
          break;
        case 3:
          a.toca('pula', .05);
          L.empurra(m, 7);
          return _context68.d(_regeneratorValues(L.ate(m, .1)), 4);
        case 4:
          L.acerta(m, 2, .8, 14, 4, {
            sobe: 9
          });
          m.aviso = 0;
          m.brecha = .7;
          return _context68.d(_regeneratorValues(L.ate(m, .6)), 5);
        case 5:
          a.toca(null, .15);
          return _context68.d(_regeneratorValues(L.esp(.4)), 6);
        case 6:
          return _context68.a(2);
        case 7:
          a.toca('prepara', .1);
          m.voando = 1;
          L.giro(m, 1.5, function () {
            return m.voando && !m.morto;
          }, {
            k: 2,
            h: .5
          });
          m.alto0 = .7;
          m.aviso = .9;
          m.longe = 1;
          t = 0;
        case 8:
          if (!(t < .9)) {
            _context68.n = 10;
            break;
          }
          t += L.dt;
          if (a.ct > .6) a.ct = .6;
          L.vira(m, 3.5);
          if (Math.random() < L.dt * 26) L.fx.poeira(m.x, m.z, 1, .8);
          _context68.n = 9;
          return;
        case 9:
          _context68.n = 8;
          break;
        case 10:
          m.longe = 0;
          a.toca(null, .1);
          return _context68.d(_regeneratorValues(L.reta(m, {
            v: 14,
            t: 1.3,
            R: .9,
            dano: 18,
            emp: 11,
            sobe: 6
          })), 11);
        case 11:
          r = _context68.v;
          m.voando = 0;
          m.alto0 = undefined;
          L.treme(.3, m);
          L.fx.poeira(m.x, m.z, 9, 1);
          if (!(r == 'pegou')) {
            _context68.n = 13;
            break;
          }
          a.toca('cai', .05);
          return _context68.d(_regeneratorValues(L.esp(.5)), 12);
        case 12:
          a.toca(null, .1);
          _context68.n = 14;
          break;
        case 13:
          L.empurra(m, 5);
          L.hud.fala('Caiu de costas!');
          return _context68.d(_regeneratorValues(L.aberto(m, 'vira', 1.9, 2.5)), 14);
        case 14:
          return _context68.a(2);
      }
    }, ia);
  })
});
var AREAS_NARUTO = {
  folha: {
    nome: 'Vila da Folha',
    tipos: ['renegado', 'ninken']
  },
  morte: {
    nome: 'Floresta da Morte',
    tipos: ['centopeia', 'som', 'sanguessuga']
  },
  vento: {
    nome: 'Deserto do Vento',
    tipos: ['marionetista', 'escorpiao', 'leque']
  },
  nevoa: {
    nome: 'Mar da Névoa',
    tipos: ['espadachim', 'tubarao', 'caranguejo']
  },
  chuva: {
    nome: 'Vila da Chuva',
    tipos: ['chuva', 'garca']
  },
  vale: {
    nome: 'Vale do Fim',
    tipos: ['zetsu', 'madeira', 'corvo']
  },
  myoboku: {
    nome: 'Monte Myoboku',
    tipos: ['sapo', 'besouro']
  }
};
var MALD = [0x6a4a9a, 0x3a2a5e, 0x9a7ad0],
  LAVA = [0xff7a24, 0xffc24a, 0x8a2a1c];
truque({
  bateuEm: function bateuEm(p, R) {
    if (R === void 0) {
      R = 1.3;
    }
    var J = this.J,
      g = J.gol;
    if (!g || g.t < g.dur * g.hit || g.t > g.dur * g.hit + .09) return 0;
    return Math.hypot(J.x + Math.sin(J.yaw) * .7 - p.x, J.z + Math.cos(J.yaw) * .7 - p.z) < R ? g.k == 2 || g.k == 4 || g.k == 3 ? 2 : 1 : 0;
  },
  feixe: function feixe(o, an, l, r, cor, t) {
    if (t === void 0) {
      t = .5;
    }
    var L = this,
      V = L.vis(L.agora),
      c = V ? V.c : [0xffffff, cor[0]],
      R = {
        an: an
      },
      B = {
        ry: an,
        x: o.x,
        y: o.y,
        z: o.z,
        v: t,
        s: [1, 1, l],
        segue: function segue(q) {
          q.fase = .18 + .25 * q.t / t + .05 * Math.sin(q.t * 40);
          if (R.e && R.e.an !== undefined) q.ry = R.e.an;
          if (q.t > t * .8) q.op *= .8;
        }
      };
    L.fx.folha(_extends({}, B, {
      forma: 'faixa',
      est: 'ki',
      c: c,
      p: [r * 1.15, 1, l * .8]
    }));
    L.fx.folha(_extends({}, B, {
      forma: 'faixa',
      est: V && V.e != 'ki' ? V.e : V ? V.x : 'ki',
      c: V && V.e == 'ki' ? V.cx : c,
      p: [r * 1.9, 1.1, l * .7],
      op: .8
    }));
    L.fx.folha(_extends({}, B, {
      mas: 'estouro',
      est: 'ki',
      c: c,
      s: r * 2.4,
      v: t,
      p: [0, 11]
    }));
    return R.e = L.coisa(function (dt, e) {
      if ((e.q = (e.q || 0) - dt) < 0) {
        e.q = .07;
        var d = rnd(.5, l),
          _an2 = e.an === undefined ? R.an : e.an;
        L.fx.folha({
          forma: 'plana',
          mas: 'anel',
          est: 'ki',
          c: c,
          x: o.x + Math.sin(_an2) * d,
          y: o.y,
          z: o.z + Math.cos(_an2) * d,
          ry: _an2,
          s: r * 1.9,
          v: .22,
          p: [0, .2],
          op: .7
        });
      }
      return e.t < t;
    }, null, {
      raio: 1
    });
  }
});
mob('mosca', {
  corpo: 'asa',
  bate: 22,
  abre: 30,
  nome: 'Cabeças de mosca',
  dica: 'Sozinhas são fracas. Quando começarem a girar em volta de uma, chute o bolo antes de ele vir: o enxame desmonta e todas caem tontas.',
  ficha: {
    vida: 30,
    r: .36,
    vel: 6.5,
    roda: 5,
    alt: .8,
    tam: 1.35,
    voa: 1.3
  },
  n: 7,
  nAlfa: 9,
  vagas: 2,
  longe: 8,
  longeVer: 4,
  sobre: 'A maldição mais comum da cidade: cabeçona, olho de mosca e dente de gente. A versão alfa é vermelha.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var livres, _loop15, _iterator32, _step32, t;
    return _regenerator().w(function (_context71) {
      while (1) switch (_context71.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          livres = L.vivos(m).filter(function (o) {
            return !o.vaga && o.pronto && !o.dona;
          });
          if (!(m.n % 3 == 0 && livres.length > 1 && !L.mobs.some(function (o) {
            return o.enx && !o.morto;
          }))) {
            _context71.n = 9;
            break;
          }
          m.enx = 1;
          m.aviso = 1.5;
          m.longe = 1;
          m.alto0 = .7;
          _loop15 = _regenerator().m(function _loop15() {
            var _step32$value, i, o;
            return _regenerator().w(function (_context70) {
              while (1) switch (_context70.n) {
                case 0:
                  _step32$value = _step32.value, i = _step32$value[0], o = _step32$value[1];
                  o.dona = m;
                  L.solta(o);
                  o.ia = _regenerator().m(function _callee9() {
                    var w, x, z, d;
                    return _regenerator().w(function (_context69) {
                      while (1) switch (_context69.n) {
                        case 0:
                          w = i * 1.3;
                        case 1:
                          if (!(o.dona == m && !m.morto && m.enx)) {
                            _context69.n = 3;
                            break;
                          }
                          w += L.dt * 9;
                          o.alto0 = .5 + .6 * Math.sin(w * .7 + i);
                          o.altoV = 9;
                          x = m.x + Math.sin(w) * .85, z = m.z + Math.cos(w) * .85, d = Math.hypot(x - o.x, z - o.z);
                          L.move(o, x - o.x, z - o.z, Math.min(17, d * 14));
                          L.vira(o, 12);
                          _context69.n = 2;
                          return;
                        case 2:
                          _context69.n = 1;
                          break;
                        case 3:
                          L.move(o, 0, 0, 0);
                          o.dona = null;
                          o.alto0 = undefined;
                          return _context69.d(_regeneratorValues(L.vive(o, 0)), 4);
                        case 4:
                          return _context69.a(2);
                      }
                    }, _callee9);
                  })();
                case 1:
                  return _context70.a(2);
              }
            }, _loop15);
          });
          _iterator32 = _createForOfIteratorHelperLoose(livres.slice(0, 5).entries(), true);
        case 1:
          if ((_step32 = _iterator32()).done) {
            _context71.n = 3;
            break;
          }
          return _context71.d(_regeneratorValues(_loop15()), 2);
        case 2:
          _context71.n = 1;
          break;
        case 3:
          L.hud.fala('Enxame!');
          L.giro(m, 1.35, function () {
            return m.enx && !m.morto;
          }, {
            h: 1
          });
          t = 0;
        case 4:
          if (!(t < 1.5 && m.enx)) {
            _context71.n = 6;
            break;
          }
          t += L.dt;
          L.vira(m, 6);
          if (Math.random() < L.dt * 22) L.fx.solta({
            x: m.x + rnd(-1, 1),
            y: rnd(.4, 1.9),
            z: m.z + rnd(-1, 1),
            vx: 0,
            vy: .4,
            vz: 0,
            r: .2,
            cor: MALD[Math.floor(rnd(3))],
            v: .3,
            cresce: 1.3
          });
          _context71.n = 5;
          return;
        case 5:
          _context71.n = 4;
          break;
        case 6:
          m.longe = 0;
          if (!m.enx) {
            _context71.n = 7;
            break;
          }
          return _context71.d(_regeneratorValues(L.reta(m, {
            v: 11,
            t: 1.1,
            R: 1.2,
            dano: 19,
            emp: 11,
            curva: .5
          })), 7);
        case 7:
          m.enx = 0;
          m.alto0 = undefined;
          return _context71.d(_regeneratorValues(L.esp(.5)), 8);
        case 8:
          return _context71.a(2);
        case 9:
          a.toca('mira', .1);
          m.aviso = .5;
          m.longe = 1;
        case 10:
          if (!(a.ct < .48)) {
            _context71.n = 12;
            break;
          }
          L.vira(m, 9);
          _context71.n = 11;
          return;
        case 11:
          _context71.n = 10;
          break;
        case 12:
          m.longe = 0;
          m.alto0 = .35;
          m.altoV = 8;
          a.toca('mergulha', .05);
          return _context71.d(_regeneratorValues(L.reta(m, {
            v: 10,
            t: .7,
            R: .5,
            dano: 7,
            emp: 4,
            sobe: 2,
            cada: function cada() {
              if (a.ct > .45) a.ct = .2;
            }
          })), 13);
        case 13:
          m.brecha = .8;
          a.toca('tonto', .1);
          return _context71.d(_regeneratorValues(L.esp(.8)), 14);
        case 14:
          m.alto0 = undefined;
          m.altoV = 5;
          a.toca(null, .1);
        case 15:
          return _context71.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    var d = m.enx ? m : m.dona;
    if (!d || !op.forte && !op.exp) return;
    d.enx = 0;
    L.hud.fala('Desmontou o enxame!');
    L.pausa = .07;
    for (var _iterator33 = _createForOfIteratorHelperLoose(L.mobs, true), _step33; !(_step33 = _iterator33()).done;) {
      var _o9 = _step33.value;
      if (!_o9.morto && (_o9 == d || _o9.dona == d)) {
        _o9.dona = null;
        _o9.alto0 = 0;
        L.empurra(_o9, 7, ang(d, _o9) + rnd(-.5, .5));
        L.derruba(_o9, 'tonto', 2, 2.5);
        _o9.alto0 = 0;
      }
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.enx && !m.corre;
    });
    if (!m) return;
    if (dst(m, J) > 1.7) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('transfigurado', {
  corpo: 'hum',
  postura: 'curvo',
  nome: 'Humanos transfigurados',
  dica: 'O corpo muda de forma: braço comprido, cabeção que morde ou dois punhos que giram. Enquanto ele muda, a guarda some. É a hora.',
  ficha: {
    vida: 118,
    r: .5,
    vel: 4.6,
    roda: 5.4,
    alt: 2,
    tam: 1.05
  },
  n: 3,
  longe: 8,
  vagas: 1,
  sobre: 'Gente que teve a alma mexida: olho torto, boca na barriga e lágrima no rosto. A versão alfa é azulada.',
  nasce: function nasce(L, m) {
    m.forma = m.id % 3;
    m.f = [0, 0, 0];
    m.a.extra = function (B_, t, dt) {
      for (var i = 0; i < 3; i++) m.f[i] += ((m.forma == i ? 1 : 0) - m.f[i]) * .12;
      var w = m.muda ? 1 + .22 * Math.sin(t * 34) : 1;
      B_.anteD.s = (1 + .9 * m.f[0] + .5 * m.f[2]) * w;
      B_.anteE.s = (1 + .5 * m.f[2]) * w;
      B_.cabeca.s = (1 + .7 * m.f[1]) * w;
    };
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, b, k;
    return _regenerator().w(function (_context72) {
      while (1) switch (_context72.n) {
        case 0:
          m.n = (m.n || 0) + 1;
          if (!(m.n % 2 == 0)) {
            _context72.n = 4;
            break;
          }
          m.muda = 1;
          a.toca('tonto', .1);
          m.brecha = 1.5;
          L.hud.fala('Tá mudando!');
          L.fx.folha({
            forma: 'casca',
            est: 'sangue',
            c: L.vis(m).c,
            v: 1.5,
            op: .8,
            segue: function segue(q) {
              if (!m.muda) {
                q.acaba = 1;
                return;
              }
              q.fase = .45 + .12 * Math.sin(q.t * 17);
              q.x = m.x;
              q.y = 1.05;
              q.z = m.z;
              q.ry = q.t * 2;
              q.s[0] = q.s[2] = .8 + .12 * Math.sin(q.t * 21);
              q.s[1] = 1.2;
            }
          });
          t = 0;
        case 1:
          if (!(t < 1.5)) {
            _context72.n = 3;
            break;
          }
          t += L.dt;
          if (Math.random() < L.dt * 18) L.fx.solta({
            x: m.x + rnd(-.5, .5),
            y: rnd(.6, 1.8),
            z: m.z + rnd(-.5, .5),
            vx: 0,
            vy: .8,
            vz: 0,
            r: .22,
            cor: [0xd8b4c8, 0xa880a0][Math.floor(rnd(2))],
            v: .35,
            cresce: 1.4
          });
          if (t > .9) m.forma = m.formaN = m.formaN === undefined ? (m.forma + 1) % 3 : m.formaN;
          _context72.n = 2;
          return;
        case 2:
          _context72.n = 1;
          break;
        case 3:
          m.formaN = undefined;
          m.muda = 0;
          m.brecha = 0;
          a.toca(null, .12);
          return _context72.d(_regeneratorValues(L.esp(.2)), 4);
        case 4:
          if (!(m.forma == 0)) {
            _context72.n = 6;
            break;
          }
          return _context72.d(_regeneratorValues(L.bat(m, {
            c: 'talho',
            h: [[.84, 3.3, .6, 17, 9, 5]],
            chega: 2.8,
            br: 1.1,
            fim: 2.1,
            cor: 0xd8b4c8,
            toca: function toca() {
              var p = L.frente(m, 2.4);
              L.fx.poeira(p.x, p.z, 10, 1);
              L.treme(.3, m);
            }
          })), 5);
        case 5:
          _context72.n = 20;
          break;
        case 6:
          if (!(m.forma == 1)) {
            _context72.n = 14;
            break;
          }
          a.toca('agacha', .1);
          m.aviso = .5;
          m.longe = 1;
        case 7:
          if (!(a.ct < .48)) {
            _context72.n = 9;
            break;
          }
          L.vira(m, 7);
          _context72.n = 8;
          return;
        case 8:
          _context72.n = 7;
          break;
        case 9:
          m.longe = 0;
          return _context72.d(_regeneratorValues(L.bote(m, {
            T: .45,
            max: 5.5,
            R: 1.1,
            dano: 14,
            emp: 8
          })), 10);
        case 10:
          b = _context72.v;
          if (!b) {
            _context72.n = 12;
            break;
          }
          a.toca('pousa', .05);
          return _context72.d(_regeneratorValues(L.esp(.5)), 11);
        case 11:
          _context72.n = 13;
          break;
        case 12:
          return _context72.d(_regeneratorValues(L.aberto(m, 'capota', 1.3, 1.7)), 13);
        case 13:
          a.toca(null, .1);
          _context72.n = 20;
          break;
        case 14:
          return _context72.d(_regeneratorValues(L.chega(m, 2.6, 1.6, 6)), 15);
        case 15:
          a.toca('gira', .1);
          m.aviso = .5;
          return _context72.d(_regeneratorValues(L.ate(m, .5)), 16);
        case 16:
          k = 0;
        case 17:
          if (!(k < 3)) {
            _context72.n = 19;
            break;
          }
          L.empurra(m, 7, ang(m, J));
          L.acerta(m, 2.1, 3.2, 9, 8);
          k++;
          return _context72.d(_regeneratorValues(L.esp(.2)), 18);
        case 18:
          if (a.ct > .85) a.ct = .52;
          _context72.n = 17;
          break;
        case 19:
          m.aviso = 0;
          return _context72.d(_regeneratorValues(L.aberto(m, 'tonto', 1.1, 1.5)), 20);
        case 20:
          return _context72.a(2);
      }
    }, ia);
  })
});
mob('gafanhoto', {
  corpo: 'hum',
  postura: 'luta',
  nome: 'Gafanhotos',
  dica: 'Ele dá três pulos seguidos. Os dois primeiros são pra te cercar; no terceiro ele crava a perna no chão e fica preso.',
  ficha: {
    vida: 112,
    r: .44,
    vel: 6,
    roda: 6.5,
    alt: 2
  },
  n: 3,
  longe: 9,
  vagas: 1,
  pula: 1.1,
  graca: 'provoca',
  sobre: 'A maldição gafanhoto de Shibuya, de quatro braços e dente de gente. Entrou no lugar do cabeção.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var i, u, lado, al, s, b;
    return _regenerator().w(function (_context73) {
      while (1) switch (_context73.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context73.n = 2;
            break;
          }
          return _context73.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.8, 1, 6, 2, 5], [.57, 1.8, 1, 6, 2, 3], [.7, 1.9, 1, 8, 7, 5]],
            chega: 1.5,
            vel: 9,
            br: .7,
            cor: 0xd8e8a0
          })), 1);
        case 1:
          return _context73.a(2);
        case 2:
          i = 0;
        case 3:
          if (!(i < 3)) {
            _context73.n = 9;
            break;
          }
          a.toca('agacha', .07);
          u = i == 2;
          m.aviso = u ? .6 : .32;
          m.longe = 1;
        case 4:
          if (!(a.ct < (u ? .6 : .3))) {
            _context73.n = 6;
            break;
          }
          L.vira(m, 9);
          _context73.n = 5;
          return;
        case 5:
          _context73.n = 4;
          break;
        case 6:
          m.longe = 0;
          lado = (i ? -1 : 1) * m.lado, al = u ? {
            x: J.x + J.vx * .2,
            z: J.z + J.vz * .2
          } : {
            x: J.x + Math.cos(ang(J, m)) * 3 * lado,
            z: J.z - Math.sin(ang(J, m)) * 3 * lado
          };
          L.fx.poeira(m.x, m.z, 5, .6);
          if (u) {
            m.brecha = 0;
            s = L.coisa(function (dt, e) {
              return e.t < .7;
            }, null, {
              x: al.x,
              z: al.z,
              r: 1.2,
              zona: .68
            });
          }
          return _context73.d(_regeneratorValues(L.bote(m, {
            T: u ? .68 : .4,
            max: 9,
            R: .9,
            dano: u ? 18 : 0,
            emp: 9,
            alvo: al
          })), 7);
        case 7:
          b = _context73.v;
          if (!u) {
            _context73.n = 8;
            break;
          }
          L.golpeFx(m, 'chao', 1.9, 1);
          L.treme(.35, m);
          L.fx.cubos(m.x, .1, m.z, 12, 6, L.fx.terra, .26);
          L.fx.poeira(m.x, m.z, 10, 1.1);
          if (b) {
            _context73.n = 8;
            break;
          }
          L.hud.fala('Ficou preso!');
          return _context73.d(_regeneratorValues(L.aberto(m, 'capota', 1.7, 2.1)), 8);
        case 8:
          i++;
          _context73.n = 3;
          break;
        case 9:
          a.toca(null, .12);
        case 10:
          return _context73.a(2);
      }
    }, ia);
  })
});
mob('verme', {
  corpo: 'coisa',
  U: .5,
  nome: 'Vermes do esgoto',
  dica: 'Quando morre, ele se parte em dois. Acabe com as duas metades em 7 segundos, senão elas se juntam e ele volta inteiro.',
  ficha: {
    vida: 92,
    r: .6,
    vel: 4.2,
    roda: 5.2,
    alt: 1.3,
    tam: 1.25,
    firme: 1
  },
  n: 2,
  nAlfa: 2,
  vagas: 1,
  longe: 8,
  cam: 9,
  longeVer: 6,
  ladoVer: 1.8,
  sobre: 'Verme gordo de cinco olhos, do tipo que mora em túnel. A versão alfa é verde de lodo.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, R, _r;
    return _regenerator().w(function (_context74) {
      while (1) switch (_context74.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context74.n = 6;
            break;
          }
          a.toca('incha', .1);
          m.aviso = .6;
          m.longe = 1;
          t = 0;
        case 1:
          if (!(t < .6)) {
            _context74.n = 3;
            break;
          }
          t += L.dt;
          L.vira(m, 5);
          _context74.n = 2;
          return;
        case 2:
          _context74.n = 1;
          break;
        case 3:
          m.longe = 0;
          R = m.meio ? 7 : 14;
          a.toca('morde', .1);
          return _context74.d(_regeneratorValues(L.reta(m, {
            v: 9.5,
            t: .9,
            R: .7,
            dano: R,
            emp: 9,
            cada: function cada() {
              if (a.ct > .5) a.ct = .2;
              if ((m.lod = (m.lod || 0) - L.dt) < 0) {
                m.lod = .1;
                L.marca(m.x, m.z, .75 * m.esc, 1.6);
              }
            }
          })), 4);
        case 4:
          _r = _context74.v;
          m.brecha = .9;
          a.toca(_r == 'pegou' ? null : 'tonto', .1);
          return _context74.d(_regeneratorValues(L.esp(.9)), 5);
        case 5:
          a.toca(null, .1);
          return _context74.a(2);
        case 6:
          return _context74.d(_regeneratorValues(L.bat(m, {
            c: 'morde',
            h: [[.38, 1.5 * m.esc, .9, m.meio ? 6 : 12, 7, 6]],
            chega: 1.2,
            br: .8
          })), 7);
        case 7:
          return _context74.a(2);
      }
    }, ia);
  }),
  mata: function mata(L, m) {
    if (m.meio) return false;
    L.hud.fala('Partiu em dois!');
    L.espirra(m.x, m.z, 1.5, {
      V: VIS.verme,
      h: 1.6
    });
    L.solta(m);
    m.morto = 1;
    m.sumiu = 1;
    m.a.m.g.visible = false;
    L.fx.cubos(m.x, .6, m.z, 18, 6, MALD, .26);
    L.vapor(m.x, .6, m.z, 10, 1, MALD);
    var P = [];
    for (var _i24 = 0, _arr17 = [-1, 1]; _i24 < _arr17.length; _i24++) {
      var s = _arr17[_i24];
      var c = Math.cos(m.yaw),
        q = Math.sin(m.yaw),
        _o0 = L.nasce('verme', m.x + c * s * 1.1, m.z - q * s * 1.1, 0, .9);
      _o0.meio = 1;
      _o0.vida = _o0.max = L.alfa ? 52 : 38;
      _o0.esc *= .62;
      _o0.r *= .7;
      _o0.a.m.g.scale.setScalar(_o0.esc);
      _o0.kx = c * s * 5;
      _o0.kz = -q * s * 5;
      _o0.ate = L.tt + 8;
      P.push(_o0);
    }
    P[0].par = P[1];
    P[1].par = P[0];
    if (L.J.preso == m) L.J.preso = null;
    return true;
  },
  quadro: function quadro(L, m, dt) {
    if (m.meio && m.par && !m.par.morto && L.tt > m.ate && !(m.brecha > 0)) {
      var _o1 = m.par;
      _o1.morto = 1;
      _o1.sumiu = 1;
      _o1.a.m.g.visible = false;
      m.meio = 0;
      m.par = null;
      m.esc /= .62;
      m.r /= .7;
      m.a.m.g.scale.setScalar(m.esc);
      m.max = m.F.vida;
      m.vida = m.max * .7;
      L.vapor(m.x, .6, m.z, 12, 1.2, MALD);
      L.hud.fala('Ele se juntou de novo!');
    }
  }
});
mob('olhos', {
  corpo: 'coisa',
  U: .5,
  nome: 'Espreitadores',
  dica: 'Só andam quando você não olha. Vire pra ele na hora do bote: ele congela de susto e fica aberto.',
  ficha: {
    vida: 96,
    r: .5,
    vel: 6.4,
    roda: 5,
    alt: 1.4,
    tam: 1.2
  },
  n: 4,
  vagas: 2,
  longe: 8,
  longeVer: 5,
  sobre: 'Um bolo de olhos em cima de perninhas, no escuro da floresta. A versão alfa é vermelha.',
  ronda: _regenerator().m(function ronda(m, L, J, a) {
    var vis, esp, v, d, _o10, w;
    return _regenerator().w(function (_context75) {
      while (1) switch (_context75.n) {
        case 0:
          vis = function vis() {
            return Math.abs(difa(J.yaw, ang(J, m))) < .8;
          };
          esp = rnd(.2, 1.4);
        case 1:
          if (!1) {
            _context75.n = 6;
            break;
          }
          v = vis(), d = dst(m, J);
          m.parado = v;
          if (!v) {
            _context75.n = 2;
            break;
          }
          L.move(m, 0, 0, 0);
          L.vira(m, 3);
          _context75.n = 4;
          break;
        case 2:
          L.vira(m, 10);
          esp -= L.dt;
          _o10 = L.vivos(m).find(function (o) {
            return dst(o, m) < 1.5;
          }), w = ang(m, J) + (_o10 ? .9 * m.lado : 0);
          if (!(d > 1.9)) {
            _context75.n = 3;
            break;
          }
          L.move(m, Math.sin(w), Math.cos(w), m.F.vel);
          _context75.n = 4;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          if (!(esp <= 0)) {
            _context75.n = 4;
            break;
          }
          m.vaga = 1;
          return _context75.a(2);
        case 4:
          _context75.n = 5;
          return;
        case 5:
          _context75.n = 1;
          break;
        case 6:
          return _context75.a(2);
      }
    }, ronda);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var vis;
    return _regenerator().w(function (_context76) {
      while (1) switch (_context76.n) {
        case 0:
          vis = function vis() {
            return Math.abs(difa(J.yaw, ang(J, m))) < .8;
          };
          a.toca('tapa', .08);
          m.aviso = .45;
        case 1:
          if (!(a.ct < .44)) {
            _context76.n = 5;
            break;
          }
          L.vira(m, 7);
          if (!(a.ct > .1 && vis())) {
            _context76.n = 3;
            break;
          }
          L.hud.fala('Você viu!');
          m.a.toca('susto', .05);
          L.fx.estrela(V3(m.x, 1.3, m.z), 7, .9, 0xffe27a);
          return _context76.d(_regeneratorValues(L.aberto(m, 'tonto', 1.5, 2)), 2);
        case 2:
          return _context76.a(2);
        case 3:
          _context76.n = 4;
          return;
        case 4:
          _context76.n = 1;
          break;
        case 5:
          L.empurra(m, 7);
          L.acerta(m, 2, 1.2, 14, 7);
          m.aviso = 0;
          m.brecha = .5;
          return _context76.d(_regeneratorValues(L.ate(m, 1)), 6);
        case 6:
          a.toca(null, .1);
        case 7:
          return _context76.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.aviso > 0 && m.aviso < .3;
    });
    if (m) {
      J.yaw = ang(J, m);
      return [0, 0];
    }
  }
});
mob('utero', {
  corpo: 'coisa',
  U: .5,
  usa: ['portador', 'mosca'],
  nome: 'Útero amaldiçoado',
  dica: 'Ele não anda, só cresce. Arrebente antes de chocar, senão sai um Portador do Dedo de dentro.',
  ficha: {
    vida: 140,
    r: .8,
    vel: 0,
    roda: 9,
    alt: 2,
    tam: 1.35,
    firme: 1,
    solo: 1
  },
  n: 1,
  nAlfa: 2,
  leque: .9,
  longe: 8,
  cam: 9.6,
  longeVer: 7,
  sobre: 'O casulo do começo da história, com a cara de alguém por dentro e cordão pulsando.',
  ronda: _regenerator().m(function ronda(m, L, J, a) {
    var t;
    return _regenerator().w(function (_context77) {
      while (1) switch (_context77.n) {
        case 0:
          t = 1.4;
        case 1:
          if (!(t > 0)) {
            _context77.n = 3;
            break;
          }
          t -= L.dt;
          L.vira(m, 1);
          _context77.n = 2;
          return;
        case 2:
          _context77.n = 1;
          break;
        case 3:
          return _context77.a(2);
      }
    }, ronda);
  }),
  nasce: function nasce(L, m) {
    m.hora = 0;
    m.a.extra = function (B_, t) {
      var k = Math.min(1, m.hora / 26);
      B_.quadril.s = 1 + .03 * Math.sin(t * (3 + 9 * k)) + .16 * k;
    };
  },
  quadro: function quadro(L, m, dt) {
    if (!m.pronto) return;
    m.hora += dt;
    var k = m.hora / 26;
    if (!m.av && k > .7) {
      m.av = 1;
      L.hud.fala('Ele vai chocar!');
    }
    if (k >= 1) {
      m.morto = 1;
      m.sumiu = 1;
      m.a.m.g.visible = false;
      L.fx.cubos(m.x, 1, m.z, 30, 9, [0xbe5c68, 0x7a2c3c, 0xe08a8c], .34);
      L.vapor(m.x, 1, m.z, 16, 1.6, [0xbe5c68, 0xe08a8c]);
      L.treme(.6, m);
      var _o11 = L.nasce('portador', m.x, m.z, 0, .2);
      _o11.vida = _o11.max = L.alfa ? 210 : 190;
      L.hud.fala('Nasceu!');
      L.espirra(m.x, m.z, 2.2, {
        V: VIS.utero,
        n: 8,
        h: 2.4
      });
      L.marca(m.x, m.z, 2.4, 3, VIS.utero);
    }
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var i, w, _o12, q, _i25;
    return _regenerator().w(function (_context78) {
      while (1) switch (_context78.n) {
        case 0:
          m.n = (m.n || 0) + 1;
          if (!(m.n % 3 == 2 && L.vivos(m).filter(function (o) {
            return o.tipo == 'mosca';
          }).length < 2)) {
            _context78.n = 3;
            break;
          }
          a.toca('incha', .1);
          return _context78.d(_regeneratorValues(L.esp(.6)), 1);
        case 1:
          for (i = 0; i < 2; i++) {
            w = m.yaw + lado1() * rnd(.5, 1.2), _o12 = L.nasce('mosca', m.x + Math.sin(w) * 1.6, m.z + Math.cos(w) * 1.6, 0, .4);
            _o12.nobre = 1;
          }
          L.vapor(m.x, 1.2, m.z, 8, .9, MALD);
          a.toca(null, .1);
          return _context78.d(_regeneratorValues(L.esp(1)), 2);
        case 2:
          return _context78.a(2);
        case 3:
          a.toca('incha', .1);
          m.aviso = .9;
          m.longe = 1;
          q = L.alfa ? 5 : 3;
          _i25 = 0;
        case 4:
          if (!(_i25 < q)) {
            _context78.n = 6;
            break;
          }
          L.brota(J.x + J.vx * .25, J.z + J.vz * .25, {
            r: .9,
            t: .65,
            dano: 12,
            alt: 2.2,
            cor: [0x7a2c3c, 0xa04456],
            n: 5,
            fica: .35,
            po: 0xc07880
          });
          return _context78.d(_regeneratorValues(L.esp(.5)), 5);
        case 5:
          _i25++;
          _context78.n = 4;
          break;
        case 6:
          m.aviso = 0;
          m.brecha = 1;
          return _context78.d(_regeneratorValues(L.esp(1)), 7);
        case 7:
          a.toca(null, .1);
        case 8:
          return _context78.a(2);
      }
    }, ia);
  })
});
mob('portador', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Portador do Dedo',
  dica: 'Ele junta energia na mão e arremessa rindo. Chute a esfera no tempo certo que ela volta na cara dele.',
  ficha: {
    vida: 300,
    r: .6,
    vel: 5,
    roda: 5.6,
    alt: 2.3,
    tam: 1.28,
    firme: 1,
    solo: 1
  },
  n: 1,
  nAlfa: 2,
  longe: 10,
  cam: 9.6,
  sobre: 'O de nível especial que carrega um dedo: quatro olhos, sorriso enorme e corpo de parede.',
  graca: 'provoca',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var bravo, q, i, t, p, w;
    return _regenerator().w(function (_context79) {
      while (1) switch (_context79.n) {
        case 0:
          m.n = (m.n || 0) + 1;
          bravo = m.vida < m.max * .5;
          if (!(m.n % 3 == 0 || dst(m, J) > 7)) {
            _context79.n = 8;
            break;
          }
          q = bravo ? 3 : 1;
          i = 0;
        case 1:
          if (!(i < q)) {
            _context79.n = 6;
            break;
          }
          a.toca('aponta', .12);
          m.aviso = .9;
          m.longe = 1;
          t = 0;
          L.junta(function () {
            return a.m.ponto('maoD', -.41, .74, .3);
          }, .5, i ? .5 : .9, {
            pode: function pode() {
              return !m.morto && a.cn == 'aponta';
            }
          });
        case 2:
          if (!(t < (i ? .5 : .9))) {
            _context79.n = 4;
            break;
          }
          t += L.dt;
          if (a.ct > 1.2) a.ct = .8;
          L.vira(m, 5);
          p = a.m.ponto('maoD', -.41, .74, .2);
          if (Math.random() < L.dt * 50) {
            w = rnd(6.28);
            L.fx.solta({
              x: p.x + Math.cos(w) * .7,
              y: p.y + Math.sin(w) * .7,
              z: p.z,
              vx: -Math.cos(w) * 4,
              vy: -Math.sin(w) * 4,
              vz: 0,
              r: .14,
              cor: [0x62c8ff, 0xffffff, 0x3a7ae0][Math.floor(rnd(3))],
              v: .2,
              cresce: .5
            });
          }
          _context79.n = 3;
          return;
        case 3:
          _context79.n = 2;
          break;
        case 4:
          L.tiro(a.m.ponto('maoD', -.41, .74, .3), m.yaw, {
            bola: 1,
            r: .5,
            cor: 0x62c8ff,
            v: 9,
            dano: 15,
            emp: 9,
            raio: .75,
            rebate: 1,
            danoV: 46,
            rastro: 0xa8e4ff,
            vida: 2.2,
            fim: function fim(e, q) {
              L.explosao(e.x, .8, e.z, .9, 0, 0, q);
              if (q == m) L.derruba(m, 'tonto', 1.9, 2.4, 'Devolveu!');
            }
          });
          m.aviso = 0;
          return _context79.d(_regeneratorValues(L.esp(.25)), 5);
        case 5:
          i++;
          _context79.n = 1;
          break;
        case 6:
          m.brecha = .8;
          return _context79.d(_regeneratorValues(L.esp(.8)), 7);
        case 7:
          a.toca(null, .1);
          return _context79.a(2);
        case 8:
          if (!(m.n % 3 == 1)) {
            _context79.n = 10;
            break;
          }
          return _context79.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 2.1, 1, 11, 4, 6], [.7, 2.2, 1, 14, 9, 7]],
            chega: 1.7,
            vel: 8,
            br: .8,
            cor: 0xa8e4ff
          })), 9);
        case 9:
          _context79.n = 11;
          break;
        case 10:
          return _context79.d(_regeneratorValues(L.bat(m, {
            c: 'chao',
            h: [[.72, 2.6, 3.2, 18, 10, 5, {
              sobe: 7,
              alto: .8
            }]],
            chega: 2,
            vel: 8,
            br: 1.1,
            toca: function toca() {
              L.treme(.5, m);
              var p = L.frente(m, 1);
              L.fx.poeira(p.x, p.z, 12, 1.4);
              L.fx.cubos(p.x, .1, p.z, 14, 7, L.fx.terra, .3);
            }
          })), 11);
        case 11:
          return _context79.a(2);
      }
    }, ia);
  })
});
mob('boneco', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Bonecos amaldiçoados',
  dica: 'Cada boneco tem três núcleos. Quando ele cair, chute o núcleo que brilha, senão ele levanta de novo mais bravo.',
  ficha: {
    vida: 76,
    r: .5,
    vel: 5,
    roda: 5.2,
    alt: 2,
    tam: 1.05
  },
  n: 3,
  longe: 8,
  vagas: 1,
  sobre: 'Urso de pano costurado, do tipo que o diretor da escola faz. A versão alfa é cinza com costura vermelha.',
  nasce: function nasce(L, m) {
    m.nuc = 0;
  },
  mata: function mata(L, m) {
    if (m.fimk || m.nuc >= 2) return false;
    m.vida = .1;
    if (m.nucT) return true;
    m.nucT = L.tt + 2.5;
    L.pausa = .06;
    L.derruba(m, 'tomba', 2.5, 2.9, 'Chute o núcleo!');
    var c = [0xffc93a, 0xff5a4a, 0x5ac8ff][m.nuc],
      g = L.peca([[0, 0, 0, .34, .34, .34, c, .6, .6]]);
    L.coisa(function (dt, e) {
      if (m.morto || !m.nucT) return false;
      g.position.set(m.x, 1 + .1 * Math.sin(e.t * 8), m.z);
      g.rotation.y += dt * 4;
      g.children[0].material.uniforms.Flash.value = .35 + .35 * Math.sin(e.t * 14);
      return true;
    }, g);
    return true;
  },
  apanha: function apanha(L, m, an, op) {
    if (m.nucT && op.forte) {
      m.fimk = 1;
      m.nucT = 0;
      m.vida = .1;
      L.hud.fala('Quebrou o núcleo!');
      L.fx.cubos(m.x, 1, m.z, 14, 6, [0xffc93a, 0xffffff], .18);
      return 9;
    }
  },
  quadro: function quadro(L, m) {
    if (m.nucT && L.tt > m.nucT) {
      m.nucT = 0;
      m.nuc++;
      m.vida = m.max * .6;
      m.F = _extends({}, m.F, {
        vel: 5 + m.nuc * 1.4
      });
      L.hud.fala('Levantou com outro núcleo!');
    }
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    return _regenerator().w(function (_context80) {
      while (1) switch (_context80.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.nuc == 1)) {
            _context80.n = 2;
            break;
          }
          return _context80.d(_regeneratorValues(L.bat(m, {
            c: 'chao',
            h: [[.72, 2.5, 3.2, 15, 9, 4, {
              sobe: 7,
              alto: .8
            }]],
            chega: 2,
            br: 1,
            toca: function toca() {
              L.treme(.35, m);
              var p = L.frente(m, .9);
              L.fx.poeira(p.x, p.z, 10, 1.2);
            }
          })), 1);
        case 1:
          _context80.n = 5;
          break;
        case 2:
          if (!(m.nuc == 2 || m.n % 2)) {
            _context80.n = 4;
            break;
          }
          return _context80.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.8, 1, 8, 3, 6], [.7, 1.9, 1, 10, 7, 7]],
            chega: 1.5,
            br: .7,
            cor: 0xffffff
          })), 3);
        case 3:
          _context80.n = 5;
          break;
        case 4:
          return _context80.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2, 1.1, 12, 9, 6]],
            chega: 1.6,
            br: .8,
            cor: 0xffffff
          })), 5);
        case 5:
          return _context80.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.nucT;
    });
    if (!m) return;
    if (dst(m, J) > 1.6) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('kitsune', {
  corpo: 'quad',
  nome: 'Raposas de três caudas',
  dica: 'Ela se disfarça de lanterna de pedra. Procure a que tem rabo de fora e bata. Se errar, ela salta nas suas costas.',
  ficha: {
    vida: 96,
    r: .42,
    vel: 7,
    roda: 6,
    alt: 1.3,
    tam: 1.3
  },
  n: 2,
  nAlfa: 3,
  vagas: 1,
  longe: 8,
  longeVer: 5.4,
  ladoVer: 1.4,
  sobre: 'Raposa dos templos, de máscara vermelha e três caudas. A versão alfa é preta de fogo azul.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var fogo, _P2, n, v, w0, achou, i, _w9, x, z, q, g, t, fora, _loop16, _i26, _P3, _iterator34, _step34, p, _r2, w, k;
    return _regenerator().w(function (_context82) {
      while (1) switch (_context82.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          fogo = L.alfa ? [0x5ac8ff, 0xb8ecff, 0x2a6ae0] : [0xff8a2e, 0xffd24a, 0xf04a24];
          if (!(m.n % 2)) {
            _context82.n = 12;
            break;
          }
          a.toca('some', .1);
          return _context82.d(_regeneratorValues(L.esp(.3)), 1);
        case 1:
          L.vapor(m.x, .8, m.z, 16, 1, FUM);
          L.some(m, 1);
          _P2 = [], n = 4, v = Math.floor(rnd(n)), w0 = rnd(6.28);
          achou = 0;
          for (i = 0; i < n; i++) {
            _w9 = w0 + i / n * 6.28, x = clamp(J.x + Math.sin(_w9) * 3.6, -24, 24), z = clamp(J.z + Math.cos(_w9) * 3.6, -24, 24), q = 0x9a988c, g = L.peca([[0, .12, 0, .7, .24, .7, q], [0, .55, 0, .28, .7, .28, 0x8a887c], [0, .98, 0, .62, .16, .62, q], [0, 1.22, 0, .44, .36, .44, 0xffd88a], [0, 1.48, 0, .8, .16, .8, 0x8a887c], [0, 1.62, 0, .34, .16, .34, q]].concat(i == v ? [[0, .5, -.45, .22, .22, .5, 0xf0ece2, .4], [0, .72, -.72, .18, .2, .26, 0xe2662f, .7]] : []));
            g.position.set(x, 0, z);
            g.rotation.y = rnd(-.6, .6) + ang({
              x: x,
              z: z
            }, J);
            _P2.push({
              x: x,
              z: z,
              g: g,
              v: i == v
            });
            L.vapor(x, .8, z, 6, .7, FUM);
          }
          L.hud.fala('Qual delas é a raposa?');
          t = 0, fora = 0;
          _loop16 = _regenerator().m(function _loop16() {
            var p;
            return _regenerator().w(function (_context81) {
              while (1) switch (_context81.n) {
                case 0:
                  p = _P3[_i26];
                  L.coisa(function (dt, e) {
                    if (p.v) {
                      p.g.children[6].rotation.y = p.g.children[7].rotation.y = .5 * Math.sin(e.t * 9);
                      p.g.children[7].position.x = .16 * Math.sin(e.t * 9);
                    }
                    return !fora && !p.sai;
                  }, p.g, {
                    x: p.x,
                    z: p.z,
                    lanternaV: p.v
                  });
                case 1:
                  return _context81.a(2);
              }
            }, _loop16);
          });
          _i26 = 0, _P3 = _P2;
        case 2:
          if (!(_i26 < _P3.length)) {
            _context82.n = 4;
            break;
          }
          return _context82.d(_regeneratorValues(_loop16()), 3);
        case 3:
          _i26++;
          _context82.n = 2;
          break;
        case 4:
          if (!(t < 4.2 && !achou)) {
            _context82.n = 6;
            break;
          }
          t += L.dt;
          for (_iterator34 = _createForOfIteratorHelperLoose(_P2, true); !(_step34 = _iterator34()).done;) {
            p = _step34.value;
            if (!p.sai && L.bateuEm(p, 1.2)) {
              p.sai = 1;
              L.fx.cubos(p.x, .8, p.z, 12, 5, [0x9a988c, 0x8a887c], .2);
              if (p.v) achou = 1;else {
                L.vapor(p.x, .9, p.z, 6, .7, FUM);
                L.hud.fala('Era só pedra!');
              }
            }
          }
          _context82.n = 5;
          return;
        case 5:
          _context82.n = 4;
          break;
        case 6:
          fora = 1;
          _r2 = _P2.find(function (p) {
            return p.v;
          });
          if (!achou) {
            _context82.n = 8;
            break;
          }
          m.x = _r2.x;
          m.z = _r2.z;
          L.some(m, 0);
          L.vapor(m.x, .8, m.z, 8, .8, FUM);
          L.hud.fala('Achou a raposa!');
          m.vida -= 12;
          m.fl = 1;
          return _context82.d(_regeneratorValues(L.aberto(m, 'capota', 2, 2.4)), 7);
        case 7:
          return _context82.a(2);
        case 8:
          w = J.yaw + Math.PI;
          m.x = J.x + Math.sin(w) * 3.4;
          m.z = J.z + Math.cos(w) * 3.4;
          m.yaw = ang(m, J);
          m.a.yaw = m.yaw;
          L.some(m, 0);
          L.vapor(m.x, .8, m.z, 8, .8, FUM);
          a.toca('agacha', .05);
          m.aviso = .4;
          return _context82.d(_regeneratorValues(L.esp(.4)), 9);
        case 9:
          return _context82.d(_regeneratorValues(L.bote(m, {
            T: .36,
            max: 5,
            R: 1,
            dano: 15,
            emp: 8
          })), 10);
        case 10:
          a.toca('pousa', .05);
          return _context82.d(_regeneratorValues(L.esp(.7)), 11);
        case 11:
          a.toca(null, .1);
          return _context82.a(2);
        case 12:
          a.toca('rugido', .1);
          m.aviso = .5;
          m.longe = 1;
        case 13:
          if (!(a.ct < .45)) {
            _context82.n = 15;
            break;
          }
          L.vira(m, 6);
          _context82.n = 14;
          return;
        case 14:
          _context82.n = 13;
          break;
        case 15:
          L.fx.folha(_extends({
            mas: 'estouro',
            est: 'fogo',
            c: L.vis(m).c
          }, function (_ref19) {
            var x = _ref19.x,
              y = _ref19.y,
              z = _ref19.z;
            return {
              x: x,
              y: y,
              z: z
            };
          }(a.m.ponto('cabeca', 0, .95, .8)), {
            s: 1,
            v: .3,
            p: [0, 9]
          }));
          k = 0;
        case 16:
          if (!(k < 3)) {
            _context82.n = 18;
            break;
          }
          L.tiro(a.m.ponto('cabeca', 0, .95, .8), m.yaw + (k - 1) * .3, {
            bola: 1,
            r: .34,
            cor: fogo[0],
            v: 8.5,
            dano: 9,
            rastro: fogo[1],
            raio: .6,
            vida: 1.5,
            passa: function passa(e, dt) {
              var w = Math.atan2(e.vx, e.vz),
                d = clamp(difa(w, ang(e, J)), -1.1 * dt, 1.1 * dt);
              e.vx = Math.sin(w + d) * 8.5;
              e.vz = Math.cos(w + d) * 8.5;
            }
          });
          return _context82.d(_regeneratorValues(L.esp(.16)), 17);
        case 17:
          k++;
          _context82.n = 16;
          break;
        case 18:
          m.aviso = 0;
          m.brecha = .8;
          return _context82.d(_regeneratorValues(L.esp(.8)), 19);
        case 19:
          a.toca(null, .1);
        case 20:
          return _context82.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J) {
    var e = L.extras.find(function (e) {
      return e.lanternaV;
    });
    if (!e) return;
    if (dst(e, J) > 1.2) return [e.x - J.x, e.z - J.z];
    J.yaw = ang(J, e);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('variola', {
  corpo: 'hum',
  postura: 'reto',
  nome: 'Deus da Varíola',
  dica: 'Ele conta até três e a lápide cai onde você estiver no três. Fique perto dele e saia na hora: ela cai em cima dele.',
  ficha: {
    vida: 150,
    r: .46,
    vel: 4.2,
    roda: 6,
    alt: 2.1,
    tam: 1.1
  },
  n: 2,
  nAlfa: 3,
  longe: 9,
  vagas: 1,
  sobre: 'A maldição do túmulo que conta até três. Entrou no lugar do sino.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var V, _i27, _arr18, _arr18$_i, i, t, q, d, x, z, pd, g, caiu;
    return _regenerator().w(function (_context83) {
      while (1) switch (_context83.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context83.n = 10;
            break;
          }
          a.toca('selo', .12);
          m.aviso = 2.2;
          m.longe = 1;
          V = {
            e: 'mald',
            c: [0xd0e088, 0x3a3048]
          };
          L.selo(function () {
            return J;
          }, 1.35, 2, {
            V: V,
            pode: function pode() {
              return m.aviso > 0 && !m.morto;
            }
          });
          _i27 = 0, _arr18 = [[0, 'Um...'], [1, 'Dois...'], [2, 'Três!']];
        case 1:
          if (!(_i27 < _arr18.length)) {
            _context83.n = 7;
            break;
          }
          _arr18$_i = _arr18[_i27], i = _arr18$_i[0], t = _arr18$_i[1];
          L.hud.fala(t);
          q = 0;
        case 2:
          if (!(q < .62)) {
            _context83.n = 6;
            break;
          }
          q += L.dt;
          if (a.ct > .9) a.ct = .5;
          if (!(i < 2)) {
            _context83.n = 3;
            break;
          }
          L.vira(m, 6);
          d = dst(m, J);
          if (d > 3) L.move(m, J.x - m.x, J.z - m.z, 2.4);else L.move(m, 0, 0, 0);
          _context83.n = 4;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          if (!(q > .3)) {
            _context83.n = 4;
            break;
          }
          return _context83.a(3, 6);
        case 4:
          if (Math.random() < L.dt * 20) L.fx.solta({
            x: J.x + rnd(-.7, .7),
            y: 2.4,
            z: J.z + rnd(-.7, .7),
            vx: 0,
            vy: -2,
            vz: 0,
            r: .14,
            cor: 0x6a5a7a,
            v: .4
          });
          _context83.n = 5;
          return;
        case 5:
          _context83.n = 2;
          break;
        case 6:
          _i27++;
          _context83.n = 1;
          break;
        case 7:
          x = J.x, z = J.z, pd = [0x7c7a80, 0x6a686e], g = L.peca([[0, 1, 0, 1.3, 2, .5, pd[0]], [0, 2.1, 0, .96, .3, .46, pd[1]], [0, 1.2, .26, .7, .9, .06, 0x4a484e], [0, .1, 0, 1.6, .24, .8, pd[1]]]);
          caiu = 0;
          g.rotation.y = ang({
            x: x,
            z: z
          }, m);
          L.coisa(function (dt, e) {
            e.v += 62 * dt;
            e.y = Math.max(0, e.y - e.v * dt);
            g.position.set(x, e.y, z);
            if (!caiu && e.y <= 0) {
              caiu = 1;
              L.espirra(x, z, 1.7, {
                n: 6,
                h: 1.1
              });
              L.fx.folha({
                forma: 'plana',
                mas: 'racha',
                est: 'tinta',
                c: [0x8a8a70, 0x1c1820],
                x: x,
                y: .05,
                z: z,
                rx: -Math.PI / 2,
                s: 2.2,
                v: 2
              });
              L.treme(.6, {
                x: x,
                z: z
              });
              L.fx.poeira(x, z, 16, 1.5);
              L.fx.cubos(x, .2, z, 16, 7, L.fx.terra, .3);
              if (Math.hypot(J.x - x, J.z - z) < 1.35) L.fere(24, {
                x: x,
                z: z
              }, 6, {
                sobe: 5
              });
              for (var _iterator35 = _createForOfIteratorHelperLoose(L.mobs, true), _step35; !(_step35 = _iterator35()).done;) {
                var _o13 = _step35.value;
                if (!_o13.morto && !_o13.oculto && Math.hypot(_o13.x - x, _o13.z - z) < 1.6) {
                  L.hud.fala('Caiu em cima dele!');
                  L.bate(_o13, 34, rnd(6.28), 3, {
                    exp: 1,
                    forte: 1
                  });
                  L.derruba(_o13, 'tomba', 2.1, 2.55);
                }
              }
            }
            if (e.t > 1.7) {
              g.position.y = -(e.t - 1.7) * 4;
            }
            return e.t < 2.4;
          }, g, {
            x: x,
            z: z,
            r: 1.3,
            zona: .5,
            y: 9,
            v: 0
          });
          m.aviso = 0;
          return _context83.d(_regeneratorValues(L.esp(.7)), 8);
        case 8:
          m.brecha = 1;
          return _context83.d(_regeneratorValues(L.esp(.9)), 9);
        case 9:
          a.toca(null, .12);
          return _context83.a(2);
        case 10:
          return _context83.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2, 1.1, 11, 6, 6]],
            chega: 1.6,
            vel: 7,
            br: .8,
            cor: 0xc8d4a8,
            toca: function toca() {
              if (L.J.dor > .25) {
                L.J.lento = 2;
                L.hud.fala('Doença! Você ficou lento.');
              }
            }
          })), 11);
        case 11:
          return _context83.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv, B) {
    var e = L.extras.find(function (e) {
      return e.zona && Math.hypot(e.x - J.x, e.z - J.z) < 1.6 && e.y > 0;
    });
    if (e) {
      L.esquiva();
      return [J.x - e.x || 1, J.z - e.z];
    }
  }
});
mob('kuchisake', {
  corpo: 'hum',
  postura: 'espada',
  nome: 'Mulheres da boca cortada',
  dica: 'Ela pergunta se é bonita. Não bata antes da pergunta acabar, senão ela aparece nas suas costas. Espere, e aí ela se distrai.',
  ficha: {
    vida: 104,
    r: .42,
    vel: 5.4,
    roda: 5.6,
    alt: 2
  },
  n: 3,
  longe: 8,
  vagas: 1,
  sobre: 'A lenda da tesoura, que só ataca depois da resposta. A versão alfa veste branco.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t;
    return _regenerator().w(function (_context84) {
      while (1) switch (_context84.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2 && !L.mobs.some(function (o) {
            return o.perg && !o.morto;
          }))) {
            _context84.n = 6;
            break;
          }
          return _context84.d(_regeneratorValues(L.chega(m, 3.2, 1.6, 4)), 1);
        case 1:
          a.toca('provoca', .12);
          m.perg = 1;
          m.aviso = 1.7;
          m.longe = 1;
          L.hud.fala('"Eu sou bonita?"');
          L.selo(function () {
            return m;
          }, 2.1, 1.8, {
            pode: function pode() {
              return m.perg && !m.morto;
            }
          });
          L.giro(m, 1.2, function () {
            return m.perg && !m.morto;
          }, {
            k: 2,
            h: .9
          });
          t = 0;
        case 2:
          if (!(t < 1.7)) {
            _context84.n = 4;
            break;
          }
          t += L.dt;
          L.vira(m, 7);
          if (a.ct > 1.1) a.ct = .6;
          if (Math.random() < L.dt * 12) L.fx.solta({
            x: m.x + rnd(-.8, .8),
            y: .2,
            z: m.z + rnd(-.8, .8),
            vx: 0,
            vy: 1.6,
            vz: 0,
            r: .16,
            cor: 0xc83a48,
            v: .5,
            cresce: .6
          });
          _context84.n = 3;
          return;
        case 3:
          _context84.n = 2;
          break;
        case 4:
          m.perg = 0;
          L.hud.fala('Ela se distraiu!');
          return _context84.d(_regeneratorValues(L.aberto(m, 'tonto', 1.9, 2.3)), 5);
        case 5:
          return _context84.a(2);
        case 6:
          return _context84.d(_regeneratorValues(L.bat(m, m.n % 4 < 2 ? {
            c: 'estoca',
            h: [[.46, 2.7, .6, 12, 7, 8]],
            chega: 2.2,
            vel: 8,
            br: .8,
            cor: 0xffd8dc
          } : {
            c: 'duplo',
            h: [[.44, 2.4, 1, 8, 3, 5], [.7, 2.5, 1, 10, 7, 6]],
            chega: 1.9,
            vel: 8,
            br: .8,
            cor: 0xffd8dc
          })), 7);
        case 7:
          return _context84.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (!m.perg || op.exp) return;
    m.perg = 0;
    var J = L.J;
    L.hud.fala('Você não respondeu!');
    L.vapor(m.x, 1.1, m.z, 12, .9, [0x3a2a34, 0xa82832]);
    var w = J.yaw + Math.PI;
    m.x = J.x + Math.sin(w) * 1.9;
    m.z = J.z + Math.cos(w) * 1.9;
    m.yaw = ang(m, J);
    m.a.yaw = m.yaw;
    L.vapor(m.x, 1.1, m.z, 8, .8, [0x3a2a34, 0xa82832]);
    L.troca(m, L.bat(m, {
      c: 'corte',
      h: [[.5, 2.6, 1.3, 18, 9, 5]],
      br: .8,
      cor: 0xff8a94
    }));
    return true;
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.perg && dst(m, J) < 3.4;
    });
    if (m) return [J.x - m.x, J.z - m.z];
  }
});
mob('espantalho', {
  corpo: 'hum',
  postura: 'curvo',
  nome: 'Espantalhos do prego',
  dica: 'Ele prega um boneco de palha e quem sente é você, de qualquer distância. Corra e quebre o boneco: o feitiço volta pra ele.',
  ficha: {
    vida: 108,
    r: .44,
    vel: 4.4,
    roda: 7,
    alt: 2.1
  },
  n: 3,
  longe: 9,
  vagas: 1,
  sobre: 'Palha, chapéu e martelo, com a maldição do boneco e do prego. A versão alfa veste vermelho.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var q, pl, c2, g, tk, fim, quebrou, e, k, _i28, _arr19, _k6;
    return _regenerator().w(function (_context85) {
      while (1) switch (_context85.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2 && !L.extras.some(function (e) {
            return e.palha;
          }))) {
            _context85.n = 12;
            break;
          }
          a.toca('chao', .1);
          return _context85.d(_regeneratorValues(L.ate(m, .5)), 1);
        case 1:
          q = L.frente(m, 1), pl = 0xdeba68, c2 = 0xb08a44, g = L.peca([[0, .5, -.12, .12, 1.2, .12, 0x6a4a30], [0, .72, 0, .26, .42, .2, pl], [0, 1.04, 0, .22, .22, .22, pl], [.24, .84, 0, .26, .1, .12, pl], [-.24, .84, 0, .26, .1, .12, pl], [.08, .42, 0, .1, .24, .12, pl], [-.08, .42, 0, .1, .24, .12, pl], [0, .92, 0, .28, .05, .24, c2], [0, .76, .12, .1, .1, .03, 0xb02838]]);
          g.position.set(q.x, 0, q.z);
          g.rotation.y = m.yaw;
          tk = m.tk = {};
          fim = 0, quebrou = 0;
          e = L.coisa(function (dt, e) {
            e.ba = Math.max(0, (e.ba || 0) - dt * 4);
            g.scale.setScalar(1 + .2 * e.ba);
            if (!quebrou && L.bateuEm(q, 1.3)) {
              quebrou = 1;
              L.fx.cubos(q.x, .8, q.z, 20, 6, [pl, c2], .18);
            }
            return !fim && !quebrou && m.tk == tk;
          }, g, {
            x: q.x,
            z: q.z,
            palha: 1
          });
          m.x -= Math.sin(m.yaw) * .1;
          L.hud.fala('Boneco de palha!');
          k = 0;
        case 2:
          if (!(k < (L.alfa ? 6 : 4) && !quebrou)) {
            _context85.n = 8;
            break;
          }
          a.toca('talho', .08);
          m.aviso = .84;
        case 3:
          if (!(a.ct < .84 && !quebrou)) {
            _context85.n = 5;
            break;
          }
          _context85.n = 4;
          return;
        case 4:
          _context85.n = 3;
          break;
        case 5:
          if (!quebrou) {
            _context85.n = 6;
            break;
          }
          return _context85.a(3, 8);
        case 6:
          k++;
          e.ba = 1;
          L.fluxo(function () {
            return {
              x: q.x,
              y: .85,
              z: q.z
            };
          }, function () {
            return {
              x: J.x,
              y: J.y + 1.1,
              z: J.z
            };
          }, {
            V: {
              e: 'mald',
              c: [0xff6a7a, 0x3a0c18]
            },
            w: .13,
            t: .32
          });
          L.fx.folha({
            mas: 'estouro',
            est: 'mald',
            c: [0xff6a7a, 0x3a0c18],
            x: J.x,
            y: J.y + 1.1,
            z: J.z,
            s: 1.1,
            v: .32,
            p: [k, 8]
          });
          L.fx.estrela(V3(q.x, .9, q.z), 7, .9, 0xffd24a);
          L.treme(.15, m);
          if (!J.morto && J.inv <= 0) {
            J.vida -= 6;
            J.dor = .12;
            L.bon.fl = 1;
            L.fx.estrela(V3(J.x, J.y + 1.1, J.z), 6, .9, 0xd03048);
            L.hud.num(V3(J.x, J.y + 2, J.z), 6, 'dor');
            if (J.vida <= 0) {
              J.vida = .1;
              J.inv = 0;
              L.fere(1, m);
            }
          }
          return _context85.d(_regeneratorValues(L.esp(.25)), 7);
        case 7:
          _context85.n = 2;
          break;
        case 8:
          fim = 1;
          m.aviso = 0;
          if (!quebrou) {
            _context85.n = 10;
            break;
          }
          L.hud.fala('O feitiço voltou nele!');
          m.brecha = 0;
          L.bate(m, 30, m.yaw + Math.PI, 5, {
            exp: 1,
            forte: 1
          });
          if (!m.morto) L.derruba(m, 'tomba', 2, 2.55);
          _context85.n = 9;
          return;
        case 9:
          return _context85.a(2);
        case 10:
          a.toca(null, .12);
          m.brecha = .6;
          return _context85.d(_regeneratorValues(L.esp(.6)), 11);
        case 11:
          return _context85.a(2);
        case 12:
          if (!(m.n % 4 == 0)) {
            _context85.n = 18;
            break;
          }
          a.toca('joga', .1);
          m.aviso = .5;
          m.longe = 1;
        case 13:
          if (!(a.ct < .48)) {
            _context85.n = 15;
            break;
          }
          L.vira(m, 6);
          _context85.n = 14;
          return;
        case 14:
          _context85.n = 13;
          break;
        case 15:
          return _context85.d(_regeneratorValues(L.ate(m, .5)), 16);
        case 16:
          for (_i28 = 0, _arr19 = [-.18, 0, .18]; _i28 < _arr19.length; _i28++) {
            _k6 = _arr19[_i28];
            L.tiro(a.m.ponto('maoD', -.41, .74, .1), m.yaw + _k6, {
              m: L.peca([[0, 0, 0, .07, .07, .5, 0x5a5e6a], [0, 0, -.26, .16, .16, .06, 0x8a8e9a]]),
              v: 16,
              dano: 7,
              r: .1,
              rastro: 0xffffff
            });
          }
          m.aviso = 0;
          m.brecha = .7;
          return _context85.d(_regeneratorValues(L.ate(m, 1.1)), 17);
        case 17:
          a.toca(null, .1);
          return _context85.a(2);
        case 18:
          return _context85.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2.3, 1.1, 12, 8, 6]],
            chega: 1.8,
            br: .8,
            cor: 0xf0dca8
          })), 19);
        case 19:
          return _context85.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J) {
    var e = L.extras.find(function (e) {
      return e.palha;
    });
    if (!e) return;
    if (dst(e, J) > 1.2) return [e.x - J.x, e.z - J.z];
    J.yaw = ang(J, e);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('peixe', {
  corpo: 'coisa',
  U: .6,
  nome: 'Cardumes amaldiçoados',
  dica: 'O cardume inteiro segue o peixe da frente. Bata no da frente e o resto cai encalhado na areia.',
  ficha: {
    vida: 26,
    r: .34,
    vel: 7,
    roda: 5.4,
    alt: .7,
    tam: 1.3,
    voa: .7
  },
  n: 8,
  nAlfa: 11,
  chefe: 1,
  vagas: 1,
  longe: 9,
  longeVer: 3.6,
  fim: 'O peixe-guia caiu! O cardume se desfez.',
  sobre: 'Os peixes de dente de gente que saem do mar sem fim. O guia é vermelho e maior.',
  clips: function clips() {
    return {
      debate: clip([0, 1, 2, 3, 4, 5, 6, 7, 8].map(function (i) {
        return [.05 + i * .25, 's', {
          q: [0, 0, 84 + (i % 2 ? 14 : -14), 0, -.18, 0],
          c1: [0, i % 2 ? 30 : -30],
          m: [20]
        }];
      }).concat([[2.3, 's', {}]]))
    };
  },
  ng: {
    debate: 'Encalhado'
  },
  nasce: function nasce(L, m) {
    m.a.extra = function (B_, t) {
      var w = Math.sin(t * 14 + m.id) * .35;
      B_.cauda1.r[1] += w;
      B_.cauda2.r[1] += w;
    };
    if (m.chefe) {
      m.tr = [];
      m.F = _extends({}, m.F, {
        vel: 4.2
      });
      m.vida = m.max = L.alfa ? 120 : 84;
    }
  },
  quadro: function quadro(L, m) {
    if (m.tr) {
      m.tr.unshift([m.x, m.z]);
      m.tr.length = Math.min(m.tr.length, 130);
    }
  },
  ronda: _regenerator().m(function ronda(m, L, J, a) {
    var g, p, s, x, z, d;
    return _regenerator().w(function (_context86) {
      while (1) switch (_context86.n) {
        case 0:
          g = L.mobs.find(function (o) {
            return o.tr && !o.morto;
          });
          if (!(!g || m == g)) {
            _context86.n = 2;
            break;
          }
          return _context86.d(_regeneratorValues(L.ronda(m, L, J, a)), 1);
        case 1:
          return _context86.a(2);
        case 2:
          if (g.morto) {
            _context86.n = 4;
            break;
          }
          m.fila = L.mobs.filter(function (o) {
            return !o.morto && !o.tr;
          }).indexOf(m) + 1;
          p = g.tr[Math.min(g.tr.length - 1, m.fila * 6)] || [g.x, g.z], s = (m.fila % 3 - 1) * .45, x = p[0] + Math.cos(g.yaw) * s, z = p[1] - Math.sin(g.yaw) * s, d = Math.hypot(x - m.x, z - m.z);
          L.move(m, x - m.x, z - m.z, Math.min(16, d * 9));
          if (d > .3) L.vira(m, 12, {
            x: x,
            z: z
          });
          m.alto0 = .5 + .3 * Math.sin(L.tt * 3 + m.id);
          if (g.corre && dst(m, J) < .8 && J.y < 1.5) L.fere(6, m, 4, {
            sobe: 2
          });
          _context86.n = 3;
          return;
        case 3:
          _context86.n = 2;
          break;
        case 4:
          return _context86.a(2);
      }
    }, ronda);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t;
    return _regenerator().w(function (_context87) {
      while (1) switch (_context87.n) {
        case 0:
          if (m.tr) {
            _context87.n = 1;
            break;
          }
          return _context87.a(2);
        case 1:
          m.aviso = .7;
          m.longe = 1;
          a.toca('brado', .1);
          t = 0;
        case 2:
          if (!(t < .7)) {
            _context87.n = 4;
            break;
          }
          t += L.dt;
          L.vira(m, 7);
          _context87.n = 3;
          return;
        case 3:
          _context87.n = 2;
          break;
        case 4:
          m.longe = 0;
          a.toca(null, .1);
          m.alto0 = .5;
          return _context87.d(_regeneratorValues(L.reta(m, {
            v: 9.5,
            t: 2.1,
            R: .55,
            dano: 11,
            emp: 7,
            curva: 1.5,
            para: 0
          })), 5);
        case 5:
          m.brecha = .9;
          a.toca('tonto', .1);
          return _context87.d(_regeneratorValues(L.esp(1.5)), 6);
        case 6:
          m.alto0 = undefined;
          a.toca(null, .1);
        case 7:
          return _context87.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!m.tr || L.tt < (m.enc || 0) || !op.forte && !(m.corre || m.brecha > 0)) return;
    m.enc = L.tt + 4;
    L.hud.fala('O cardume encalhou!');
    L.pausa = .07;
    for (var _iterator36 = _createForOfIteratorHelperLoose(L.mobs, true), _step36; !(_step36 = _iterator36()).done;) {
      var _o14 = _step36.value;
      if (!_o14.morto) {
        _o14.fixo = null;
        L.derruba(_o14, 'debate', 2, 2.4);
        _o14.alto0 = 0;
      }
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.tr;
    });
    if (!m || m.corre && dst(m, J) > 2.2) return;
    if (dst(m, J) > 1.6) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('embriao', {
  corpo: 'coisa',
  U: .45,
  nome: 'Filhotes do mar',
  dica: 'Ele puxa tudo pra boca. Corra pra longe até ele engasgar. Os peixes que ele cospe, devolva no chute.',
  ficha: {
    vida: 180,
    r: .8,
    vel: 3.2,
    roda: 6,
    alt: 1.8,
    tam: 1.25,
    firme: 1
  },
  n: 2,
  longe: 9,
  vagas: 1,
  cam: 9.4,
  longeVer: 6.4,
  sobre: 'Polvo gordinho de olho amarelo, a forma de antes de o dono do mar crescer. A versão alfa é roxa.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, b, qs, d, w, k, f, i, q, _r3, _i29, _i30;
    return _regenerator().w(function (_context88) {
      while (1) switch (_context88.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context88.n = 8;
            break;
          }
          a.toca('incha', .15);
          m.aviso = .5;
          m.longe = 1;
          return _context88.d(_regeneratorValues(L.esp(.5)), 1);
        case 1:
          L.hud.fala('Tá puxando!');
          t = 0, b = 0, qs = 0;
        case 2:
          if (!(t < 2.1 && !b)) {
            _context88.n = 4;
            break;
          }
          t += L.dt;
          L.vira(m, 1.6);
          if (a.ct > .8) a.ct = .5;
          d = dst(m, J), w = Math.abs(difa(m.yaw, ang(m, J)));
          if (w < .75 && d < 11 && J.esq <= 0 && J.inv <= 0) {
            k = ang(J, m), f = (5.2 - d * .22) * L.dt;
            J.x += Math.sin(k) * f;
            J.z += Math.cos(k) * f;
          }
          if ((qs -= L.dt) < 0) {
            qs = .28;
            L.sopro({
              x: m.x + Math.sin(m.yaw) * .8,
              y: .9,
              z: m.z + Math.cos(m.yaw) * .8
            }, m.yaw, 8, 2.6, {
              t: .55,
              puxa: 1,
              op: .4
            });
          }
          if (Math.random() < .5) {
            i = 1, q = m.yaw + rnd(-.6, .6), _r3 = rnd(3, 9);
            L.fx.solta({
              x: m.x + Math.sin(q) * _r3,
              y: rnd(.2, 1.6),
              z: m.z + Math.cos(q) * _r3,
              vx: -Math.sin(q) * 16,
              vy: 0,
              vz: -Math.cos(q) * 16,
              r: .14,
              cor: i ? 0xcfeaf4 : L.fx.po,
              v: .3,
              cresce: .6
            });
          }
          if (d < m.r + .9 && w < .9) b = L.fere(18, m, 13, {
            sobe: 6
          });
          _context88.n = 3;
          return;
        case 3:
          _context88.n = 2;
          break;
        case 4:
          m.aviso = 0;
          if (!b) {
            _context88.n = 6;
            break;
          }
          a.toca(null, .1);
          return _context88.d(_regeneratorValues(L.esp(.6)), 5);
        case 5:
          _context88.n = 7;
          break;
        case 6:
          L.hud.fala('Engasgou!');
          for (_i29 = 0; _i29 < 8; _i29++) L.fx.cubos(m.x + Math.sin(m.yaw), 1, m.z + Math.cos(m.yaw), 1, 5, AGUA, .2);
          return _context88.d(_regeneratorValues(L.aberto(m, 'tonto', 2, 2.4)), 7);
        case 7:
          return _context88.a(2);
        case 8:
          _i30 = 0;
        case 9:
          if (!(_i30 < 3)) {
            _context88.n = 14;
            break;
          }
          a.toca('cospe', .08);
          m.aviso = .5;
          m.longe = 1;
        case 10:
          if (!(a.ct < .46)) {
            _context88.n = 12;
            break;
          }
          L.vira(m, 6);
          _context88.n = 11;
          return;
        case 11:
          _context88.n = 10;
          break;
        case 12:
          L.tiro(a.m.ponto('cabeca', 0, .85, .8), m.yaw, {
            m: L.peca([[0, 0, 0, .3, .34, .5, 0x4c8ca4], [0, 0, -.34, .08, .36, .24, 0x34606c], [0, -.1, .2, .26, .1, .2, 0xf0ecd8], [.16, .06, .14, .04, .12, .12, 0xfff0a0], [-.16, .06, .14, .04, .12, .12, 0xfff0a0]]),
            r: .3,
            v: 9,
            dano: 9,
            rebate: 1,
            danoV: 34,
            rastro: 0xbfe8f4,
            raio: .6,
            vida: 1.8,
            fim: function fim(e, q) {
              L.fx.cubos(e.x, e.y, e.z, 8, 4, AGUA, .16);
              if (q == m) L.hud.fala('Engoliu de volta!');
            }
          });
          m.aviso = 0;
          return _context88.d(_regeneratorValues(L.ate(m, .8)), 13);
        case 13:
          _i30++;
          _context88.n = 9;
          break;
        case 14:
          m.brecha = .8;
          return _context88.d(_regeneratorValues(L.esp(.7)), 15);
        case 15:
          a.toca(null, .1);
        case 16:
          return _context88.a(2);
      }
    }, ia);
  })
});
mob('broto', {
  corpo: 'coisa',
  U: .4,
  nome: 'Brotos amaldiçoados',
  dica: 'Chute um broto em cima dos outros. Ele voa feito bola e derruba quem tiver na frente.',
  ficha: {
    vida: 42,
    r: .38,
    vel: 5,
    roda: 4.4,
    alt: 1,
    tam: 1.4
  },
  n: 6,
  nAlfa: 8,
  vagas: 2,
  longe: 7.5,
  longeVer: 4,
  graca: 'pula',
  sobre: 'Semente com cara de bravo e flor na cabeça, que nasce no campo florido. A versão alfa é roxa.',
  entra: _regenerator().m(function entra(L, m, J, a) {
    return _regenerator().w(function (_context89) {
      while (1) switch (_context89.n) {
        case 0:
          a.toca('surge', .01);
          L.fx.cubos(m.x, .1, m.z, 8, 5, L.fx.terra, .2);
          return _context89.d(_regeneratorValues(L.ate(m, .8)), 1);
        case 1:
          a.toca(null, .1);
        case 2:
          return _context89.a(2);
      }
    }, entra);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var i, b;
    return _regenerator().w(function (_context90) {
      while (1) switch (_context90.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          a.toca('prepara', .1);
          m.aviso = .5;
          m.longe = 1;
        case 1:
          if (!(a.ct < .5)) {
            _context90.n = 3;
            break;
          }
          L.vira(m, 8);
          _context90.n = 2;
          return;
        case 2:
          _context90.n = 1;
          break;
        case 3:
          m.longe = 0;
          if (!(m.n % 3 == 0)) {
            _context90.n = 6;
            break;
          }
          a.toca('cospe', .05);
          return _context90.d(_regeneratorValues(L.esp(.2)), 4);
        case 4:
          for (i = 0; i < 3; i++) L.tiro(a.m.ponto('cabeca', 0, .6, .3), m.yaw + (i - 1) * .2, {
            bola: 1,
            r: .2,
            cor: 0xf078a0,
            v: 9,
            dano: 6,
            rastro: 0xffc8da,
            vida: 1.2
          });
          m.aviso = 0;
          m.brecha = .6;
          return _context90.d(_regeneratorValues(L.esp(.8)), 5);
        case 5:
          a.toca(null, .1);
          return _context90.a(2);
        case 6:
          return _context90.d(_regeneratorValues(L.bote(m, {
            c: 'pula',
            T: .42,
            max: 5,
            R: .8,
            dano: 8,
            emp: 5
          })), 7);
        case 7:
          b = _context90.v;
          if (!b) {
            _context90.n = 9;
            break;
          }
          a.toca('cai', .05);
          return _context90.d(_regeneratorValues(L.esp(.5)), 8);
        case 8:
          a.toca(null, .1);
          _context90.n = 10;
          break;
        case 9:
          return _context90.d(_regeneratorValues(L.aberto(m, 'tonto', 1, 1.4)), 10);
        case 10:
          return _context90.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!op.forte || m.bola) return;
    m.bola = 1;
    L.solta(m);
    m.voo = 0;
    m.y = .02;
    m.vy = 4;
    m.gr = 14;
    m.a.toca('gira', .03);
    m.ia = _regenerator().m(function _callee0() {
      var t, v, _iterator37, _step37, _o15;
      return _regenerator().w(function (_context91) {
        while (1) switch (_context91.n) {
          case 0:
            t = 0;
            v = new Set([m]);
            m.fixo = [Math.sin(an) * 17, Math.cos(an) * 17];
          case 1:
            if (!(t < .62)) {
              _context91.n = 3;
              break;
            }
            t += L.dt;
            if (m.a.ct > .36) m.a.ct -= .36;
            for (_iterator37 = _createForOfIteratorHelperLoose(L.vivos(m), true); !(_step37 = _iterator37()).done;) {
              _o15 = _step37.value;
              if (!v.has(_o15) && dst(_o15, m) < .8 + _o15.r) {
                v.add(_o15);
                if (v.size == 2) L.hud.fala('Strike!');
                L.pausa = .05;
                L.fx.estrela(V3(_o15.x, .8, _o15.z), 9, 1.3, 0xffc93a);
                L.bate(_o15, 34, an + rnd(-.5, .5), 11, {
                  exp: 1
                });
              }
            }
            if (Math.random() < L.dt * 30) L.fx.solta({
              x: m.x,
              y: .5,
              z: m.z,
              vx: 0,
              vy: .4,
              vz: 0,
              r: .18,
              cor: 0xffc8da,
              v: .3,
              cresce: 1.2
            });
            _context91.n = 2;
            return;
          case 2:
            _context91.n = 1;
            break;
          case 3:
            m.fixo = null;
            m.bola = 0;
            return _context91.d(_regeneratorValues(L.aberto(m, 'tonto', 1, 1.4)), 4);
          case 4:
            return _context91.d(_regeneratorValues(L.vive(m, 0)), 5);
          case 5:
            return _context91.a(2);
        }
      }, _callee0);
    })();
  },
  piloto: function piloto(L, J, viv) {
    var b = null,
      k = 9;
    for (var _iterator38 = _createForOfIteratorHelperLoose(viv, true), _step38; !(_step38 = _iterator38()).done;) {
      var m = _step38.value;
      var d = dst(m, J);
      if (d < 2.4 && d < k && m.y <= 0) {
        k = d;
        b = m;
      }
    }
    if (!b || J.gol || viv.length < 2) return;
    J.yaw = ang(J, b);
    L.golpe('f');
    return [0, 0];
  }
});
mob('guardiao', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Guardiões da floresta',
  dica: 'A flor do ombro abre e varre o campo com um raio. Pule por cima. Depois a flor murcha e ele fica sem força.',
  ficha: {
    vida: 175,
    r: .56,
    vel: 4.2,
    roda: 6.5,
    alt: 2.4,
    tam: 1.2,
    firme: 1
  },
  n: 2,
  longe: 10,
  vagas: 1,
  cam: 9.4,
  sobre: 'Corpo branco rachado, galhos no lugar dos olhos e uma flor no ombro. A versão alfa é escura.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var s, t, p, w, de, T, f, q, b, _w0, d, i, _r4, _i31, _w1;
    return _regenerator().w(function (_context92) {
      while (1) switch (_context92.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context92.n = 8;
            break;
          }
          a.toca('aponta', .15);
          m.aviso = 1;
          m.longe = 1;
          s = lado1();
          t = 0;
          L.hud.fala('A flor abriu!');
          L.junta(function () {
            return a.m.ponto('tronco', .33, 1.55, 0);
          }, .55, 1, {
            pode: function pode() {
              return !m.morto && a.cn == 'aponta';
            }
          });
        case 1:
          if (!(t < 1)) {
            _context92.n = 3;
            break;
          }
          t += L.dt;
          if (a.ct > 1.2) a.ct = .8;
          L.vira(m, 5);
          p = a.m.ponto('tronco', .33, 1.55, 0);
          if (Math.random() < L.dt * 46) {
            w = rnd(6.28);
            L.fx.solta({
              x: m.x + Math.sin(w) * 2.4,
              y: .2,
              z: m.z + Math.cos(w) * 2.4,
              vx: -Math.sin(w) * 6,
              vy: 4,
              vz: -Math.cos(w) * 6,
              r: .15,
              cor: [0xffe27a, 0xf8b0cc, 0xffffff][Math.floor(rnd(3))],
              v: .35,
              cresce: .5
            });
          }
          _context92.n = 2;
          return;
        case 2:
          _context92.n = 1;
          break;
        case 3:
          de = m.yaw - s * 1.15, T = 1.15;
          f = L.feixe({
            x: m.x,
            y: .55,
            z: m.z
          }, de, 11, .55, [0xffd24a, 0xf890b8], T + .1);
          q = 0, b = 0;
        case 4:
          if (!(q < T)) {
            _context92.n = 6;
            break;
          }
          q += L.dt;
          if (a.ct > 1.2) a.ct = .8;
          _w0 = de + s * 2.3 * (q / T);
          m.yaw = _w0;
          m.a.yaw = _w0;
          f.an = _w0;
          d = Math.abs(difa(_w0, ang(m, J))) * dst(m, J);
          if (!b && d < .6 && Math.abs(difa(_w0, ang(m, J))) < 1 && dst(m, J) < 11 && J.y < .62) b = L.fere(13, m, 8, {
            sobe: 5
          });
          for (i = 0; i < 2; i++) {
            _r4 = rnd(1, 10);
            L.fx.solta({
              x: m.x + Math.sin(_w0) * _r4,
              y: .2,
              z: m.z + Math.cos(_w0) * _r4,
              vx: 0,
              vy: 1,
              vz: 0,
              r: .22,
              cor: i ? 0xffe9a0 : L.fx.po,
              v: .35,
              cresce: 1.3
            });
          }
          _context92.n = 5;
          return;
        case 5:
          _context92.n = 4;
          break;
        case 6:
          m.aviso = 0;
          return _context92.d(_regeneratorValues(L.aberto(m, 'tonto', 1.8, 2.3)), 7);
        case 7:
          return _context92.a(2);
        case 8:
          if (!(dst(m, J) < 3)) {
            _context92.n = 10;
            break;
          }
          return _context92.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 2.1, 1, 11, 4, 5], [.7, 2.2, 1, 13, 9, 6]],
            chega: 1.7,
            br: .8
          })), 9);
        case 9:
          return _context92.a(2);
        case 10:
          a.toca('chao', .1);
          m.aviso = .7;
          m.longe = 1;
        case 11:
          if (!(a.ct < .6)) {
            _context92.n = 13;
            break;
          }
          L.vira(m, 5);
          _context92.n = 12;
          return;
        case 12:
          _context92.n = 11;
          break;
        case 13:
          return _context92.d(_regeneratorValues(L.ate(m, .72)), 14);
        case 14:
          m.aviso = 0;
          for (_i31 = 0; _i31 < 6; _i31++) {
            _w1 = _i31 / 6 * 6.28;
            L.brota(J.x + Math.sin(_w1) * 2, J.z + Math.cos(_w1) * 2, {
              r: .6,
              t: .45 + _i31 * .04,
              dano: 11,
              alt: 2.3,
              cor: [0x8a6a44, 0x6a4e34],
              n: 4,
              fica: 1.1
            });
          }
          L.brota(J.x, J.z, {
            r: .9,
            t: 1.15,
            dano: 14,
            alt: 1.6,
            cor: [0x8a6a44, 0x6aa048],
            n: 6,
            fica: .3
          });
          m.brecha = .9;
          return _context92.d(_regeneratorValues(L.ate(m, 1.7)), 15);
        case 15:
          a.toca(null, .1);
        case 16:
          return _context92.a(2);
      }
    }, ia);
  }),
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.a.cn == 'aponta' && m.aviso > 0;
    });
    if (!m || dst(m, J) > 11) return;
    var d = difa(m.a.yaw, ang(m, J));
    if (L.extras.some(function (e) {
      return e.raio;
    }) && Math.abs(d) < .42 && J.y <= 0) {
      L.pula();
      return [0, 0];
    }
  }
});
mob('inseto', {
  corpo: 'asa',
  bate: 26,
  abre: 24,
  nome: 'Insetos de brasa',
  dica: 'Eles gritam e explodem. A explosão de um acende os outros: junte o bando e estoure um só.',
  ficha: {
    vida: 20,
    r: .32,
    vel: 6.8,
    roda: 5,
    alt: .7,
    tam: 1.5,
    voa: 1.1
  },
  n: 9,
  nAlfa: 12,
  vagas: 2,
  longe: 9,
  longeVer: 4,
  sobre: 'O besouro de fogo que grita antes de estourar, do dono do vulcão. A versão alfa é vermelha.',
  mata: function mata(L, m) {
    m.morto = 1;
    m.a.toca('tonto', .03);
    m.brilha = 1;
    var x = m.x,
      z = m.z;
    m.ia = null;
    L.contaMorte(m);
    L.coisa(function (dt, e) {
      m.fl = Math.sin(e.t * 60) > 0 ? 1 : 0;
      if (e.t < .32) return true;
      m.sumiu = 1;
      m.a.m.g.visible = false;
      L.explosao(m.x, .8, m.z, 1.5, m.solto ? 15 : 9, 26, m);
      return false;
    }, null, {
      x: x,
      z: z,
      r: 1.7,
      zona: .32
    });
    return true;
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var t, g, d;
    return _regenerator().w(function (_context93) {
      while (1) switch (_context93.n) {
        case 0:
          a.toca('mira', .1);
          m.aviso = 1.5;
          m.longe = 1;
        case 1:
          if (!(a.ct < .4)) {
            _context93.n = 3;
            break;
          }
          L.vira(m, 9);
          _context93.n = 2;
          return;
        case 2:
          _context93.n = 1;
          break;
        case 3:
          m.longe = 0;
          m.alto0 = .3;
          m.altoV = 7;
          t = 0, g = 0;
        case 4:
          if (!(t < 1.6)) {
            _context93.n = 7;
            break;
          }
          t += L.dt;
          L.vira(m, 10);
          d = dst(m, J);
          L.move(m, J.x - m.x, J.z - m.z, d > .9 ? 7.5 : 0);
          if (d < 1.3) g += L.dt;
          m.brilha = 1;
          if (Math.random() < L.dt * 30) L.fx.solta({
            x: m.x,
            y: m.alto + .7,
            z: m.z,
            vx: rnd(-2, 2),
            vy: rnd(1, 3),
            vz: rnd(-2, 2),
            r: .13,
            cor: LAVA[Math.floor(rnd(2))],
            v: .3,
            cresce: .6
          });
          if (!(g > .35)) {
            _context93.n = 5;
            break;
          }
          return _context93.a(3, 7);
        case 5:
          _context93.n = 6;
          return;
        case 6:
          _context93.n = 4;
          break;
        case 7:
          L.move(m, 0, 0, 0);
          m.solto = 1;
          m.vida = 0;
          ESPEC.inseto.mata(L, m);
          _context93.n = 8;
          return;
        case 8:
          return _context93.a(2);
      }
    }, ia);
  })
});
mob('vulcao', {
  corpo: 'coisa',
  U: .4,
  nome: 'Vulcõezinhos',
  dica: 'Ele treme e enche antes de cuspir. Chute nessa hora pra entupir: a lava estoura lá dentro e pega os vizinhos.',
  ficha: {
    vida: 84,
    r: .55,
    vel: 3,
    roda: 6.4,
    alt: 1.2,
    tam: 1.4,
    firme: 1
  },
  n: 4,
  vagas: 1,
  longe: 9,
  longeVer: 5,
  sobre: 'Um vulcão de quatro pés e um olho só, filhote da terra do fogo. A versão alfa tem lava azul.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var lv, t, _loop17, i;
    return _regenerator().w(function (_context95) {
      while (1) switch (_context95.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(dst(m, J) < 2.6 && m.n % 2)) {
            _context95.n = 2;
            break;
          }
          return _context95.d(_regeneratorValues(L.bat(m, {
            c: 'morde',
            h: [[.38, 1.9, 1, 10, 7, 6]],
            br: .8
          })), 1);
        case 1:
          return _context95.a(2);
        case 2:
          lv = L.alfa ? [0x6ab8ff, 0xc8ecff, 0x2a5ab0] : LAVA;
          a.toca('incha', .1);
          m.cheio = 1;
          m.aviso = 1.15;
          m.longe = 1;
          t = 0;
        case 3:
          if (!(t < 1.15 && m.cheio)) {
            _context95.n = 5;
            break;
          }
          t += L.dt;
          L.vira(m, 3);
          m.x += rnd(-.02, .02);
          if (a.ct > .8) a.ct = .5;
          if (Math.random() < L.dt * 30) L.fx.solta({
            x: m.x,
            y: 1.4,
            z: m.z,
            vx: rnd(-1, 1),
            vy: rnd(2, 4),
            vz: rnd(-1, 1),
            r: .2,
            cor: Math.random() < .5 ? 0x5a4a4a : lv[0],
            v: .5,
            cresce: 1.4
          });
          _context95.n = 4;
          return;
        case 4:
          _context95.n = 3;
          break;
        case 5:
          m.cheio = 0;
          a.toca('cospe', .06);
          L.treme(.3, m);
          _loop17 = _regenerator().m(function _loop17() {
            var px, pz, T, b, x0, z0, el;
            return _regenerator().w(function (_context94) {
              while (1) switch (_context94.n) {
                case 0:
                  px = i ? J.x + rnd(-2.6, 2.6) : J.x + J.vx * .3, pz = i ? J.z + rnd(-2.6, 2.6) : J.z + J.vz * .3, T = .8 + i * .07, b = new THREE.Mesh(L.gBola, new THREE.MeshBasicMaterial({
                    color: lv[i % 2]
                  })), x0 = m.x, z0 = m.z;
                  b.scale.setScalar(.24);
                  el = L.coisa(function (dt, e) {
                    var k = e.t / T;
                    b.position.set(lerp(x0, px, k), 1.4 * (1 - k) + 5 * k * (1 - k) * 2.2, lerp(z0, pz, k));
                    var P = e.pos = b.position;
                    if (Math.random() < dt * 22) L.fx.folha({
                      est: 'fogo',
                      c: [lv[1], lv[0]],
                      x: P.x,
                      y: P.y,
                      z: P.z,
                      s: .42,
                      v: .3
                    });
                    if (k < 1) return true;
                    L.espirra(px, pz, .9, {
                      n: 4,
                      h: .8
                    });
                    L.marca(px, pz, 1.1, 1.8);
                    L.fx.cubos(px, .2, pz, 8, 5, lv, .18);
                    L.fx.poeira(px, pz, 6, .8, 1, 0x5a4a4a);
                    if (Math.hypot(J.x - px, J.z - pz) < 1.05 && J.y < 1) L.fere(10, {
                      x: px,
                      z: pz
                    }, 5);
                    return false;
                  }, b, {
                    x: px,
                    z: pz,
                    r: 1,
                    zona: T
                  });
                  el.pos = b.position;
                  L.orbe(el, .36);
                case 1:
                  return _context94.a(2);
              }
            }, _loop17);
          });
          i = 0;
        case 6:
          if (!(i < (L.alfa ? 7 : 5))) {
            _context95.n = 8;
            break;
          }
          return _context95.d(_regeneratorValues(_loop17()), 7);
        case 7:
          i++;
          _context95.n = 6;
          break;
        case 8:
          m.aviso = 0;
          m.brecha = .8;
          return _context95.d(_regeneratorValues(L.esp(1)), 9);
        case 9:
          a.toca(null, .1);
        case 10:
          return _context95.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!m.cheio || !op.forte) return;
    m.cheio = 0;
    L.hud.fala('Entupiu!');
    m.brecha = 0;
    L.explosao(m.x, 1, m.z, 2.4, 0, 40, m);
    m.vida -= 34;
    if (m.vida <= 0) {
      m.vida = .1;
    }
    L.derruba(m, 'vira', 2, 2.5);
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.cheio;
    });
    if (!m || dst(m, J) > 7) return;
    if (dst(m, J) > 1.8) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('golem', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Golens de lava',
  dica: 'Quente, ele quase não sente soco. Depois do murro no chão ele esfria e vira pedra quebradiça: aí é chute.',
  ficha: {
    vida: 250,
    r: .7,
    vel: 3.6,
    roda: 5.6,
    alt: 2.4,
    tam: 1.28,
    firme: 1
  },
  n: 2,
  longe: 9,
  vagas: 1,
  cam: 9.8,
  sobre: 'Pedra preta com lava por dentro, do pé do vulcão. A versão alfa tem brasa rosa.',
  passo: {
    bob: .3
  },
  quadro: function quadro(L, m, dt) {
    if (m.frio) {
      if (Math.random() < dt * 9) L.fx.solta({
        x: m.x + rnd(-.6, .6),
        y: rnd(.8, 2.2),
        z: m.z + rnd(-.6, .6),
        vx: 0,
        vy: 1.4,
        vz: 0,
        r: .3,
        cor: 0xe6e6ea,
        v: .7,
        cresce: 1.5
      });
    } else if (Math.random() < dt * 7) L.fx.solta({
      x: m.x + rnd(-.7, .7),
      y: rnd(.6, 2),
      z: m.z + rnd(-.7, .7),
      vx: 0,
      vy: 1.6,
      vz: 0,
      r: .12,
      cor: LAVA[Math.floor(rnd(2))],
      v: .5,
      cresce: .5
    });
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var p, i, w;
    return _regenerator().w(function (_context96) {
      while (1) switch (_context96.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context96.n = 9;
            break;
          }
          return _context96.d(_regeneratorValues(L.chega(m, 3, 2.4, 4.6)), 1);
        case 1:
          a.toca('chao', .1);
          m.aviso = .72;
          m.alc = 4;
        case 2:
          if (!(a.ct < .64)) {
            _context96.n = 4;
            break;
          }
          L.vira(m, 4);
          _context96.n = 3;
          return;
        case 3:
          _context96.n = 2;
          break;
        case 4:
          return _context96.d(_regeneratorValues(L.ate(m, .72)), 5);
        case 5:
          p = L.frente(m, 1.3);
          L.treme(.6, m);
          L.fx.cubos(p.x, .1, p.z, 20, 8, LAVA, .28);
          L.fx.poeira(p.x, p.z, 14, 1.6, 1, 0x5a4a4a);
          L.acerta(m, 2.9, 3.2, 20, 11, {
            sobe: 7,
            alto: .6
          });
          for (i = 0; i < 5; i++) {
            w = m.yaw + (i - 2) * .5;
            L.brota(m.x + Math.sin(w) * 4.2, m.z + Math.cos(w) * 4.2, {
              r: .8,
              t: .35,
              dano: 11,
              alt: 1.2,
              cor: LAVA,
              n: 5,
              fica: .3,
              luz: 0xff7a24,
              po: 0x6a5a5a
            });
          }
          m.aviso = 0;
          m.frio = 1;
          L.hud.fala('Esfriou! Chuta agora!');
          return _context96.d(_regeneratorValues(L.esp(.3)), 6);
        case 6:
          a.toca('tonto', .15);
          m.brecha = 2;
          return _context96.d(_regeneratorValues(L.esp(2)), 7);
        case 7:
          m.frio = 0;
          m.brecha = 0;
          a.toca('brado', .12);
          L.fx.cubos(m.x, 1.2, m.z, 10, 6, LAVA, .2);
          return _context96.d(_regeneratorValues(L.esp(.7)), 8);
        case 8:
          a.toca(null, .12);
          return _context96.a(2);
        case 9:
          return _context96.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2.4, 1.2, 14, 10, 5]],
            chega: 1.9,
            br: .5,
            cor: 0xff9a3a
          })), 10);
        case 10:
          return _context96.a(2);
      }
    }, ia);
  }),
  apanha: function apanha(L, m, an, op) {
    if (op.exp) return;
    if (!m.frio) {
      L.fx.cubos(m.x - Math.sin(an) * .7, 1.2, m.z - Math.cos(an) * .7, 5, 4, LAVA, .13);
      return .4;
    }
    L.fx.cubos(m.x - Math.sin(an) * .6, 1.2, m.z - Math.cos(an) * .6, 8, 5, [0x54505a, 0x3a3640], .2);
    return op.forte ? 1.9 : 1;
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.frio;
    });
    if (!m) return;
    if (dst(m, J) > 2) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('f');
    return [0, 0];
  }
});
mob('mechamaru', {
  corpo: 'hum',
  postura: 'reto',
  nome: 'Bonecos mecânicos',
  dica: 'Bata enquanto o canhão carrega: ele superaquece e estoura na própria mão. De longe, saia da frente do raio.',
  ficha: {
    vida: 120,
    r: .46,
    vel: 5,
    roda: 7,
    alt: 2.1,
    tam: 1.08
  },
  n: 3,
  longe: 10,
  vagas: 1,
  sobre: 'O boneco de madeira e cobre que alguém controla de longe, da escola de Kyoto. A versão alfa é azul.',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var cor, t, _p6, w, p, _an3, q, b, dx, dz, f, l;
    return _regenerator().w(function (_context97) {
      while (1) switch (_context97.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context97.n = 8;
            break;
          }
          cor = L.vis(m).c;
          a.toca('aponta', .12);
          m.carga = 1;
          m.aviso = 1.5;
          m.longe = 1;
          t = 0;
          L.junta(function () {
            return a.m.ponto('maoD', -.41, .7, .3);
          }, .5, 1.5, {
            pode: function pode() {
              return m.carga && !m.morto;
            }
          });
        case 1:
          if (!(t < 1.5)) {
            _context97.n = 3;
            break;
          }
          t += L.dt;
          if (a.ct > 1.2) a.ct = .8;
          if (t < 1.25) L.vira(m, 4);
          _p6 = a.m.ponto('maoD', -.41, .7, .15);
          if (Math.random() < L.dt * 50) {
            w = rnd(6.28);
            L.fx.solta({
              x: _p6.x + Math.cos(w) * .6,
              y: _p6.y + Math.sin(w) * .6,
              z: _p6.z,
              vx: -Math.cos(w) * 3.5,
              vy: -Math.sin(w) * 3.5,
              vz: 0,
              r: .07 + t * .08,
              cor: cor[Math.floor(rnd(2))],
              v: .2,
              cresce: .5
            });
          }
          _context97.n = 2;
          return;
        case 2:
          _context97.n = 1;
          break;
        case 3:
          m.carga = 0;
          p = a.m.ponto('maoD', -.41, .7, .25), _an3 = m.yaw;
          L.feixe(p, _an3, 13, .6, cor, .5);
          L.treme(.35, m);
          q = 0, b = 0;
        case 4:
          if (!(q < .4)) {
            _context97.n = 6;
            break;
          }
          q += L.dt;
          dx = J.x - p.x, dz = J.z - p.z, f = dx * Math.sin(_an3) + dz * Math.cos(_an3), l = Math.abs(dx * Math.cos(_an3) - dz * Math.sin(_an3));
          if (!b && f > 0 && f < 13 && l < .75 && J.y < 1.6) b = L.fere(19, m, 12, {
            sobe: 5
          });
          _context97.n = 5;
          return;
        case 5:
          _context97.n = 4;
          break;
        case 6:
          m.aviso = 0;
          m.brecha = 1;
          return _context97.d(_regeneratorValues(L.esp(1)), 7);
        case 7:
          a.toca(null, .12);
          return _context97.a(2);
        case 8:
          return _context97.d(_regeneratorValues(L.bat(m, m.n % 4 ? {
            c: 'gira',
            h: [[.56, 2.3, 3.2, 12, 9, 7]],
            chega: 1.8,
            vel: 8,
            br: .7,
            cor: 0xe6eef4
          } : {
            c: 'estoca',
            h: [[.46, 2.3, .7, 11, 8, 8]],
            chega: 1.9,
            vel: 8,
            br: .7,
            cor: 0xe6eef4
          })), 9);
        case 9:
          return _context97.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!m.carga || op.exp) return;
    m.carga = 0;
    L.hud.fala('Superaqueceu!');
    L.explosao(m.x + Math.sin(m.yaw) * .6, 1, m.z + Math.cos(m.yaw) * .6, 1.2, 0, 24, m);
    m.vida = Math.max(.1, m.vida - 26);
    L.derruba(m, 'tomba', 2, 2.55);
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.carga;
    });
    if (!m) return;
    if (dst(m, J) > 1.6) {
      var w = ang(J, m),
        s = Math.abs(difa(m.yaw, ang(m, J))) < .35 && m.aviso < .4 ? 1.2 : .25;
      return [Math.sin(w + s), Math.cos(w + s)];
    }
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('oni', {
  corpo: 'hum',
  postura: 'bruto',
  nome: 'Oni do portão',
  dica: 'Dois chutes na canela e ele ajoelha. Quando o porrete bate no chão sai uma onda: pule.',
  ficha: {
    vida: 270,
    r: .66,
    vel: 4,
    roda: 5.6,
    alt: 2.7,
    tam: 1.38,
    firme: 1
  },
  n: 1,
  nAlfa: 2,
  longe: 9,
  vagas: 1,
  cam: 10,
  sobre: 'Oni de tanga de tigre e porrete de ferro, do portão dos templos. A versão alfa é azul.',
  graca: 'brado',
  passo: {
    bob: .3
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var p;
    return _regenerator().w(function (_context98) {
      while (1) switch (_context98.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2)) {
            _context98.n = 7;
            break;
          }
          return _context98.d(_regeneratorValues(L.chega(m, 3.2, 2.2, 5.4)), 1);
        case 1:
          a.toca('talho', .1);
          m.aviso = .84;
          m.alc = 4.4;
        case 2:
          if (!(a.ct < .74)) {
            _context98.n = 4;
            break;
          }
          L.vira(m, 3.6);
          _context98.n = 3;
          return;
        case 3:
          _context98.n = 2;
          break;
        case 4:
          return _context98.d(_regeneratorValues(L.ate(m, .84)), 5);
        case 5:
          L.golpeFx(m, 'talho', 3.4, .6);
          p = L.frente(m, 2.5);
          L.treme(.7, m);
          L.fx.poeira(p.x, p.z, 16, 1.6);
          L.fx.cubos(p.x, .2, p.z, 18, 8, L.fx.terra, .34);
          if (dst(p, J) < 1.6) L.fere(24, m, 11, {
            sobe: 7
          });
          L.extras.push({
            tipo: 'onda',
            x: p.x,
            z: p.z,
            r: 1,
            v: 9,
            max: 8.5,
            p: 0,
            dono: m
          });
          m.aviso = 0;
          m.brecha = .9;
          return _context98.d(_regeneratorValues(L.ate(m, 2.1)), 6);
        case 6:
          a.toca(null, .15);
          return _context98.a(2);
        case 7:
          return _context98.d(_regeneratorValues(L.bat(m, {
            c: 'gira',
            h: [[.58, 3.2, 3.2, 17, 13, 5]],
            chega: 2.4,
            vel: 5.6,
            br: .8,
            cor: 0xffe0c0
          })), 8);
        case 8:
          return _context98.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!op.forte || op.exp || L.tt < (m.can || 0)) return;
    m.ch = (m.ch || 0) + 1;
    L.hud.num(V3(m.x, 1, m.z), 'Canela!', 'duro');
    if (m.ch < 2) return;
    m.ch = 0;
    m.can = L.tt + 6;
    L.treme(.4, m);
    L.fx.poeira(m.x, m.z, 10, 1.2);
    L.derruba(m, 'tomba', 2.2, 2.55, 'Ajoelhou!');
  },
  piloto: function piloto(L, J, viv) {
    var o = L.extras.find(function (e) {
      return e.tipo == 'onda' && Math.abs(dst(e, J) - e.r) < 1.1;
    });
    if (o && J.y <= 0) {
      L.pula();
      return [0, 0];
    }
    var m = viv[0];
    if (m && !m.aviso && dst(m, J) < 2.3 && !J.gol && L.tt > (m.can || 0)) {
      J.yaw = ang(J, m);
      L.golpe('f');
      return [0, 0];
    }
  }
});
mob('lanterna', {
  corpo: 'coisa',
  U: .4,
  nome: 'Lanternas assombradas',
  dica: 'Bata enquanto ela cospe fogo: ela se queima sozinha e sai correndo, botando fogo nas outras.',
  ficha: {
    vida: 50,
    r: .42,
    vel: 5,
    roda: 5.6,
    alt: 1.3,
    tam: 1.3,
    voa: .5
  },
  n: 5,
  nAlfa: 5,
  vagas: 1,
  longe: 8.5,
  longeVer: 5,
  sobre: 'A lanterna de papel que virou assombração, de um olho só e língua pra fora. A versão alfa é vermelha.',
  graca: 'brado',
  nasce: function nasce(L, m) {
    m.a.extra = function (B_, t) {
      B_.cauda1.r[1] += Math.sin(t * 4 + m.id) * .3;
      B_.cauda2.r[0] += Math.sin(t * 5 + m.id) * .25;
    };
  },
  ia: _regenerator().m(function ia(L, m, J, a) {
    var qf, t, b, _loop18, i, _i32, w, v;
    return _regenerator().w(function (_context100) {
      while (1) switch (_context100.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(dst(m, J) > 4.2)) {
            _context100.n = 1;
            break;
          }
          return _context100.d(_regeneratorValues(L.chega(m, 3.8, 1.5, 6)), 1);
        case 1:
          a.toca('cospe', .12);
          m.fogueira = 1;
          qf = 0;
          m.aviso = .5;
          m.longe = 1;
        case 2:
          if (!(a.ct < .46)) {
            _context100.n = 4;
            break;
          }
          L.vira(m, 6);
          _context100.n = 3;
          return;
        case 3:
          _context100.n = 2;
          break;
        case 4:
          t = 0, b = 0;
        case 5:
          if (!(t < 1.1)) {
            _context100.n = 10;
            break;
          }
          t += L.dt;
          if (a.ct > .62) a.ct = .5;
          L.vira(m, 1.1);
          if (!((qf -= L.dt) < 0)) {
            _context100.n = 8;
            break;
          }
          qf = .11;
          L.fx.folha({
            forma: 'cone',
            est: 'fogo',
            c: L.vis(m).c,
            x: m.x + Math.sin(m.yaw) * .5,
            y: m.alto + .8,
            z: m.z + Math.cos(m.yaw) * .5,
            ry: m.yaw + rnd(-.06, .06),
            s: [1, 1, 3.6],
            p: [.08, .5, 3],
            v: .3,
            op: .55
          });
          _loop18 = _regenerator().m(function _loop18() {
            var w, v;
            return _regenerator().w(function (_context99) {
              while (1) switch (_context99.n) {
                case 0:
                  w = m.yaw + rnd(-.16, .16), v = rnd(7, 10);
                  L.fx.folha({
                    est: 'fogo',
                    c: L.vis(m).c,
                    x: m.x + Math.sin(w) * .6,
                    y: m.alto + .8,
                    z: m.z + Math.cos(w) * .6,
                    s: .34,
                    cresce: 2.3,
                    v: .46,
                    p: [rnd(6)],
                    segue: function segue(q, dt) {
                      q.x += Math.sin(w) * v * dt;
                      q.z += Math.cos(w) * v * dt;
                      q.y += .5 * dt;
                    }
                  });
                case 1:
                  return _context99.a(2);
              }
            }, _loop18);
          });
          i = 0;
        case 6:
          if (!(i < 2)) {
            _context100.n = 8;
            break;
          }
          return _context100.d(_regeneratorValues(_loop18()), 7);
        case 7:
          i++;
          _context100.n = 6;
          break;
        case 8:
          if (Math.random() < .6) {
            _i32 = Math.random() < .5, w = m.yaw + rnd(-.22, .22), v = rnd(7, 11);
            L.fx.solta({
              x: m.x + Math.sin(m.yaw) * .6,
              y: m.alto + .8,
              z: m.z + Math.cos(m.yaw) * .6,
              vx: Math.sin(w) * v,
              vy: rnd(-.6, .8),
              vz: Math.cos(w) * v,
              r: rnd(.2, .38),
              cor: _i32 ? 0xff8a2e : 0xffd24a,
              v: .42,
              cresce: 1.7
            });
          }
          if (!b && dst(m, J) < 4.3 && Math.abs(difa(m.yaw, ang(m, J))) < .32) b = L.fere(7, m, 5);
          _context100.n = 9;
          return;
        case 9:
          _context100.n = 5;
          break;
        case 10:
          m.fogueira = 0;
          m.aviso = 0;
          m.brecha = .7;
          return _context100.d(_regeneratorValues(L.esp(.7)), 11);
        case 11:
          a.toca(null, .1);
        case 12:
          return _context100.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (m.fogueira && !m.queima && !op.exp) {
      L.hud.fala('Pegou fogo!');
      L.acende(m);
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.fogueira;
    });
    if (!m || dst(m, J) > 6) return;
    if (dst(m, J) > 1.5) {
      var w = ang(J, m) + (Math.abs(difa(m.yaw, ang(m, J))) < .5 ? .8 : 0);
      return [Math.sin(w), Math.cos(w)];
    }
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
truque({
  acende: function acende(m) {
    var L = this;
    L.solta(m);
    m.fogueira = 0;
    m.queima = 1;
    m.fixo = null;
    m.a.toca('susto', .05);
    m.ia = _regenerator().m(function _callee1() {
      var t, w, q, _o16, _iterator39, _step39, _o17;
      return _regenerator().w(function (_context101) {
        while (1) switch (_context101.n) {
          case 0:
            t = 0, w = rnd(6.28), q = 0;
          case 1:
            if (!(t < 2.8)) {
              _context101.n = 5;
              break;
            }
            t += L.dt;
            if (m.a.ct > .4) m.a.ct = .1;
            if ((q -= L.dt) < 0) {
              q = rnd(.3, .6);
              _o16 = L.vivos(m).find(function (o) {
                return !o.queima;
              });
              w = _o16 && Math.random() < .7 ? ang(m, _o16) : rnd(6.28);
            }
            m.yaw = w;
            L.move(m, Math.sin(w), Math.cos(w), 8);
            m.brecha = 1;
            m.vida -= 9 * L.dt;
            if (Math.random() < L.dt * 34) L.fx.solta({
              x: m.x + rnd(-.3, .3),
              y: m.alto + rnd(.5, 1.6),
              z: m.z + rnd(-.3, .3),
              vx: 0,
              vy: 2.6,
              vz: 0,
              r: .26,
              cor: LAVA[Math.floor(rnd(2))],
              v: .35,
              cresce: .6
            });
            for (_iterator39 = _createForOfIteratorHelperLoose(L.vivos(m), true); !(_step39 = _iterator39()).done;) {
              _o17 = _step39.value;
              if (!_o17.queima && _o17.tipo == 'lanterna' && dst(_o17, m) < 1.3) L.acende(_o17);
            }
            if (!(m.vida <= 0)) {
              _context101.n = 3;
              break;
            }
            m.vida = 0;
            L.mata(m, w, 3);
            _context101.n = 2;
            return;
          case 2:
            return _context101.a(2);
          case 3:
            _context101.n = 4;
            return;
          case 4:
            _context101.n = 1;
            break;
          case 5:
            m.queima = 0;
            L.move(m, 0, 0, 0);
            return _context101.d(_regeneratorValues(L.aberto(m, 'tonto', 1.4, 1.8)), 6);
          case 6:
            return _context101.d(_regeneratorValues(L.vive(m, 0)), 7);
          case 7:
            return _context101.a(2);
        }
      }, _callee1);
    })();
  }
});
mob('barata', {
  corpo: 'coisa',
  U: .6,
  nome: 'Baratas da colônia',
  dica: 'Quando uma morre, outra corre pra comer e fica gigante. Interrompa quem tá comendo.',
  ficha: {
    vida: 32,
    r: .36,
    vel: 7.5,
    roda: 4.6,
    alt: .6,
    tam: 1.5
  },
  n: 8,
  nAlfa: 11,
  vagas: 3,
  longe: 8,
  longeVer: 4,
  sobre: 'As crias da barata de nível especial da colônia. Entraram no lugar da larva. A versão alfa é preta de olho vermelho.',
  nasce: function nasce(L, m) {
    m.asa = 0;
    m.a.extra = function (B_, t) {
      m.asa += ((m.y > .05 ? 1 : 0) - m.asa) * .25;
      var w = m.asa * (1 + .2 * Math.sin(t * 60));
      B_.asaE.r[1] += w * .7;
      B_.asaD.r[1] -= w * .7;
      B_.asaE.r[2] += w * .5;
      B_.asaD.r[2] -= w * .5;
    };
  },
  mata: function mata(L, m) {
    if (!m.gorda) (L.restos = (L.restos || []).filter(function (r) {
      return L.tt < r.t && L.tt > r.t - 6;
    })).push({
      x: m.x,
      z: m.z,
      t: L.tt + 5.5
    });
    return false;
  },
  ronda: _regenerator().m(function ronda(m, L, J, a) {
    var r, t;
    return _regenerator().w(function (_context102) {
      while (1) switch (_context102.n) {
        case 0:
          r = (L.restos || []).find(function (r) {
            return !r.de && L.tt < r.t && L.tt > r.t - 6 && dst(r, m) < 9;
          });
          if (!(r && !m.gorda && Math.random() < .8)) {
            _context102.n = 8;
            break;
          }
          r.de = m;
          m.come = 1;
          t = 0;
        case 1:
          if (!(dst(r, m) > .5 && t < 2)) {
            _context102.n = 3;
            break;
          }
          t += L.dt;
          L.vira(m, 12, r);
          L.move(m, r.x - m.x, r.z - m.z, 8);
          _context102.n = 2;
          return;
        case 2:
          _context102.n = 1;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          t = 0;
          m.brecha = 2;
        case 4:
          if (!(t < 1.9)) {
            _context102.n = 6;
            break;
          }
          t += L.dt;
          if (!a.cn || a.ct > .6) a.toca('morde', .05);
          if (Math.random() < L.dt * 14) L.fx.cubos(r.x, .2, r.z, 1, 3, [0x7a4428, 0xc8a070], .12);
          _context102.n = 5;
          return;
        case 5:
          _context102.n = 4;
          break;
        case 6:
          m.brecha = 0;
          m.come = 0;
          m.gorda = 1;
          r.t = 0;
          m.esc *= 1.65;
          m.r *= 1.5;
          m.a.m.g.scale.setScalar(m.esc);
          m.max = m.vida = 70;
          m.F = _extends({}, m.F, {
            vel: 5.5,
            firme: 1
          });
          L.hud.fala('Ela comeu e cresceu!');
          L.espirra(m.x, m.z, 1.3, {
            V: L.vis(m),
            h: 1.2
          });
          L.fx.poeira(m.x, m.z, 8, .9);
          a.toca('brado', .05);
          return _context102.d(_regeneratorValues(L.esp(.7)), 7);
        case 7:
          a.toca(null, .1);
        case 8:
          return _context102.d(_regeneratorValues(L.ronda(m, L, J, a)), 9);
        case 9:
          return _context102.a(2);
      }
    }, ronda);
  }),
  ia: _regenerator().m(function ia(L, m, J, a) {
    var b;
    return _regenerator().w(function (_context103) {
      while (1) switch (_context103.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 3 == 0)) {
            _context103.n = 8;
            break;
          }
          a.toca('prepara', .1);
          m.aviso = .45;
          m.longe = 1;
        case 1:
          if (!(a.ct < .45)) {
            _context103.n = 3;
            break;
          }
          L.vira(m, 9);
          _context103.n = 2;
          return;
        case 2:
          _context103.n = 1;
          break;
        case 3:
          m.longe = 0;
          return _context103.d(_regeneratorValues(L.bote(m, {
            c: 'pula',
            T: .5,
            max: 6,
            R: .9,
            dano: m.gorda ? 14 : 8,
            emp: 6
          })), 4);
        case 4:
          b = _context103.v;
          if (!b) {
            _context103.n = 6;
            break;
          }
          a.toca('cai', .05);
          return _context103.d(_regeneratorValues(L.esp(.4)), 5);
        case 5:
          a.toca(null, .1);
          _context103.n = 7;
          break;
        case 6:
          return _context103.d(_regeneratorValues(L.aberto(m, 'vira', 1.4, 1.9)), 7);
        case 7:
          return _context103.a(2);
        case 8:
          return _context103.d(_regeneratorValues(L.bat(m, {
            c: 'morde',
            h: [[.38, m.gorda ? 2 : 1.4, 1, m.gorda ? 12 : 6, 5, 7]],
            chega: 1.1,
            vel: 9,
            br: .6
          })), 9);
        case 9:
          return _context103.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (m.come) {
      m.come = 0;
      m.brecha = 0;
      for (var _iterator40 = _createForOfIteratorHelperLoose(L.restos || [], true), _step40; !(_step40 = _iterator40()).done;) {
        var _r5 = _step40.value;
        if (_r5.de == m) _r5.de = null;
      }
      L.derruba(m, 'vira', 1.3, 1.8);
    }
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.come;
    });
    if (!m || dst(m, J) > 7) return;
    if (dst(m, J) > 1.4) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
mob('jogador', {
  corpo: 'hum',
  postura: 'luta',
  nome: 'Jogadores do abate',
  dica: 'A roleta escolhe a técnica dele. Acerte enquanto os cubos giram e sai azar: o golpe falha na mão.',
  ficha: {
    vida: 110,
    r: .42,
    vel: 5.6,
    roda: 6,
    alt: 2
  },
  n: 4,
  longe: 9,
  vagas: 1,
  sobre: 'Feiticeiro novato de jaqueta e óculos, que entrou no jogo atrás de ponto. A versão alfa tem cabelo verde.',
  graca: 'provoca',
  ia: _regenerator().m(function ia(L, m, J, a) {
    var C4, g, tk, fim, k, t, _loop19, i, V, w, n, _loop20, _i33, _arr20, q, _w10;
    return _regenerator().w(function (_context106) {
      while (1) switch (_context106.n) {
        case 0:
          m.n = (m.n || m.id) + 1;
          if (!(m.n % 2 == 0)) {
            _context106.n = 2;
            break;
          }
          return _context106.d(_regeneratorValues(L.bat(m, {
            c: 'duplo',
            h: [[.44, 1.8, 1, 7, 3, 6], [.7, 1.9, 1, 9, 7, 6]],
            chega: 1.5,
            vel: 8,
            br: .7,
            cor: 0xffe27a
          })), 1);
        case 1:
          return _context106.a(2);
        case 2:
          C4 = [0xff6a3a, 0x5ac8ff, 0xb46aff], g = L.peca([[-.34, 0, 0, .26, .26, .26, C4[0]], [0, 0, 0, .26, .26, .26, C4[1]], [.34, 0, 0, .26, .26, .26, C4[2]]]);
          tk = m.tk = {};
          fim = 0;
          k = Math.floor(rnd(3));
          m.roleta = 1;
          L.selo(function () {
            return m;
          }, 1.3, 1.2, {
            pode: function pode() {
              return m.roleta && !m.morto;
            }
          });
          a.toca('selo', .1);
          m.aviso = 1.1;
          m.longe = 1;
          L.coisa(function (dt, e) {
            g.position.set(m.x, 2.55 * m.esc, m.z);
            g.rotation.y = L.cy;
            g.children.forEach(function (b, i) {
              b.rotation.x += dt * (e.t < .8 ? 16 : 0);
              b.scale.setScalar(.26 * (e.t > .8 ? i == k ? 1.7 : .5 : 1));
            });
            return !fim && m.tk == tk;
          }, g);
          t = 0;
        case 3:
          if (!(t < 1.1 && m.roleta)) {
            _context106.n = 5;
            break;
          }
          t += L.dt;
          L.vira(m, 7);
          if (a.ct > .9) a.ct = .5;
          _context106.n = 4;
          return;
        case 4:
          _context106.n = 3;
          break;
        case 5:
          fim = 1;
          m.roleta = 0;
          m.aviso = 0;
          if (!(k == 0)) {
            _context106.n = 12;
            break;
          }
          L.hud.fala('Técnica: explosão!');
          a.toca('joga', .06);
          m.aviso = .5;
        case 6:
          if (!(a.ct < .5)) {
            _context106.n = 8;
            break;
          }
          L.vira(m, 6);
          _context106.n = 7;
          return;
        case 7:
          _context106.n = 6;
          break;
        case 8:
          _loop19 = _regenerator().m(function _loop19() {
            var px, pz, b, x0, z0;
            return _regenerator().w(function (_context104) {
              while (1) switch (_context104.n) {
                case 0:
                  px = J.x + (i - 1) * 1.9 * Math.cos(m.yaw), pz = J.z - (i - 1) * 1.9 * Math.sin(m.yaw), b = L.peca([[0, 0, 0, .3, .3, .3, 0xff6a3a]]), x0 = m.x, z0 = m.z;
                  L.coisa(function (dt, e) {
                    var q = Math.min(1, e.t / .6);
                    b.position.set(lerp(x0, px, q), 1.4 * (1 - q) + 3.4 * q * (1 - q) + .15, lerp(z0, pz, q));
                    b.rotation.x += dt * 9;
                    if (e.t < .95) return true;
                    L.explosao(px, .5, pz, 1.1, 12, 18, m);
                    return false;
                  }, b, {
                    x: px,
                    z: pz,
                    r: 1.3,
                    zona: .95
                  });
                case 1:
                  return _context104.a(2);
              }
            }, _loop19);
          });
          i = 0;
        case 9:
          if (!(i < 3)) {
            _context106.n = 11;
            break;
          }
          return _context106.d(_regeneratorValues(_loop19()), 10);
        case 10:
          i++;
          _context106.n = 9;
          break;
        case 11:
          m.aviso = 0;
          _context106.n = 23;
          break;
        case 12:
          if (!(k == 1)) {
            _context106.n = 15;
            break;
          }
          L.hud.fala('Técnica: teleporte!');
          V = {
            e: 'raio',
            c: [0xe0f8ff, 0x3aa8f0]
          };
          L.fx.folha({
            est: 'raio',
            c: V.c,
            x: m.x,
            y: 1.1,
            z: m.z,
            s: 1.3,
            v: .35
          });
          L.fx.aro(m.x, m.z, 1.5, 'raio', V.c);
          L.vapor(m.x, 1, m.z, 10, .8, [0x5ac8ff, 0xffffff]);
          L.some(m, 1);
          return _context106.d(_regeneratorValues(L.esp(.35)), 13);
        case 13:
          w = J.yaw + Math.PI;
          m.x = J.x + Math.sin(w) * 1.8;
          m.z = J.z + Math.cos(w) * 1.8;
          m.yaw = ang(m, J);
          m.a.yaw = m.yaw;
          L.some(m, 0);
          L.vapor(m.x, 1, m.z, 8, .8, [0x5ac8ff, 0xffffff]);
          return _context106.d(_regeneratorValues(L.bat(m, {
            c: 'estoca',
            h: [[.46, 2, .9, 14, 9, 6]],
            br: .9,
            cor: 0x9ae0ff
          })), 14);
        case 14:
          return _context106.a(2);
        case 15:
          L.hud.fala('Técnica: puxão!');
          n = 1;
          _loop20 = _regenerator().m(function _loop20() {
            var k;
            return _regenerator().w(function (_context105) {
              while (1) switch (_context105.n) {
                case 0:
                  k = _arr20[_i33];
                  L.fluxo(function () {
                    return a.m.ponto('maoD', -.41, .74, .1);
                  }, function () {
                    return {
                      x: J.x,
                      y: J.y + 1.1 + k,
                      z: J.z
                    };
                  }, {
                    V: {
                      e: 'mald',
                      c: [0xd8a0ff, 0x3a1a6a]
                    },
                    w: .24,
                    pode: function pode() {
                      return a.cn == 'agarra' && !m.morto;
                    }
                  });
                case 1:
                  return _context105.a(2);
              }
            }, _loop20);
          });
          _i33 = 0, _arr20 = [-.2, .2];
        case 16:
          if (!(_i33 < _arr20.length)) {
            _context106.n = 18;
            break;
          }
          return _context106.d(_regeneratorValues(_loop20()), 17);
        case 17:
          _i33++;
          _context106.n = 16;
          break;
        case 18:
          a.toca('agarra', .06);
          m.aviso = .9;
          q = 0;
        case 19:
          if (!(q < .8 && dst(m, J) > 1.6)) {
            _context106.n = 21;
            break;
          }
          q += L.dt;
          _w10 = ang(J, m);
          if (J.esq <= 0 && J.inv <= 0) {
            J.x += Math.sin(_w10) * 7 * L.dt;
            J.z += Math.cos(_w10) * 7 * L.dt;
          }
          L.fx.solta({
            x: J.x,
            y: 1,
            z: J.z,
            vx: 0,
            vy: 1,
            vz: 0,
            r: .2,
            cor: 0xb46aff,
            v: .3,
            cresce: 1.4
          });
          if (a.ct > .4) a.ct = .3;
          _context106.n = 20;
          return;
        case 20:
          _context106.n = 19;
          break;
        case 21:
          return _context106.d(_regeneratorValues(L.bat(m, {
            c: 'corte',
            h: [[.52, 2, 1.1, 13, 10, 4]],
            br: .9,
            cor: 0xd0a0ff
          })), 22);
        case 22:
          return _context106.a(2);
        case 23:
          m.brecha = .8;
          return _context106.d(_regeneratorValues(L.esp(.8)), 24);
        case 24:
          a.toca(null, .1);
        case 25:
          return _context106.a(2);
      }
    }, ia);
  }),
  sentiu: function sentiu(L, m, an, op) {
    if (!m.roleta) return;
    m.roleta = 0;
    L.pausa = .06;
    L.derruba(m, 'tonto', 1.7, 2.2, 'Azar!');
  },
  piloto: function piloto(L, J, viv) {
    var m = viv.find(function (m) {
      return m.roleta;
    });
    if (!m || dst(m, J) > 7) return;
    if (dst(m, J) > 1.5) return [m.x - J.x, m.z - J.z];
    J.yaw = ang(J, m);
    if (!J.gol) L.golpe('n');
    return [0, 0];
  }
});
var AREAS_JUJUTSU = {
  shibuya: {
    nome: 'Shibuya',
    tipos: ['mosca', 'transfigurado', 'gafanhoto']
  },
  negra: {
    nome: 'Floresta Negra',
    tipos: ['verme', 'olhos', 'utero']
  },
  templos: {
    nome: 'Templos',
    tipos: ['boneco', 'kitsune', 'variola']
  },
  aldeia: {
    nome: 'Aldeia Amaldiçoada',
    tipos: ['kuchisake', 'espantalho']
  },
  dagon: {
    nome: 'Mar de Dagon',
    tipos: ['peixe', 'embriao', 'caranguejo']
  },
  hanami: {
    nome: 'Campos de Hanami',
    tipos: ['broto', 'guardiao']
  },
  jogo: {
    nome: 'Terras do Jogo',
    tipos: ['inseto', 'vulcao', 'golem']
  },
  kyoto: {
    nome: 'Kyoto',
    tipos: ['mechamaru', 'oni', 'lanterna']
  },
  colonia: {
    nome: 'Colônia',
    tipos: ['barata', 'jogador', 'portador']
  }
};
var NADA = function NADA() {},
  TIPOS = Object.keys(FICHA);
function Jogador() {
  return {
    x: 0,
    z: 0,
    y: 0,
    vy: 0,
    vx: 0,
    vz: 0,
    yaw: 0,
    cy: 0,
    vida: 100,
    inv: 0,
    areia: 0,
    esq: 0,
    dor: 0,
    vel: 0,
    gol: null,
    comb: 0,
    ct: 0,
    fila: null,
    ix: 0,
    iz: 1,
    lento: 0,
    trava: 0,
    base: 0,
    id: -1
  };
}
var LutaMod = function (_Luta) {
  function LutaMod(P) {
    var _this16;
    _this16 = _Luta.call(this, {
      add: NADA,
      remove: NADA
    }) || this;
    _this16.P = P;
    _this16.js = [];
    _this16.objs = [];
    _this16.nobj = 0;
    _this16.recados = [];
    _this16.hud = {
      num: function num(p, t, c) {
        if (c == 'duro') P.duro(p.x, p.y, p.z);
      },
      fala: function fala(t) {
        return P.fala('' + t, _this16.J.id);
      },
      acabou: NADA,
      proxima: NADA,
      mostra: NADA
    };
    _this16.mundo = {
      pedras: [],
      poePedras: NADA,
      mato: []
    };
    var L = _this16;
    _this16.S = {
      add: function add() {
        for (var _len12 = arguments.length, a = new Array(_len12), _key12 = 0; _key12 < _len12; _key12++) {
          a[_key12] = arguments[_key12];
        }
        for (var _i34 = 0, _a7 = a; _i34 < _a7.length; _i34++) {
          var _o18 = _a7[_i34];
          if (_o18.children && L.objs.indexOf(_o18) < 0) {
            _o18.id_ = ++L.nobj;
            L.objs.push(_o18);
          }
        }
      },
      remove: function remove() {
        for (var _len13 = arguments.length, a = new Array(_len13), _key13 = 0; _key13 < _len13; _key13++) {
          a[_key13] = arguments[_key13];
        }
        L.objs = L.objs.filter(function (o) {
          return a.indexOf(o) < 0;
        });
      }
    };
    _this16.fx = new Visual(_this16);
    _this16.fx.luta = _this16;
    _this16.bon = {
      fl: 0,
      g: new THREE.Group(),
      passa: NADA,
      flash: NADA
    };
    _this16.mobs = [];
    _this16.extras = [];
    _this16.almas = [];
    _this16.J = Jogador();
    _this16.cam = {
      position: V3(0, 0, 0)
    };
    return _this16;
  }
  _inheritsLoose(LutaMod, _Luta);
  var _proto0 = LutaMod.prototype;
  _proto0.abre = function abre(tipo, alfa, ents) {
    this.tipo = tipo;
    this.alfa = !!alfa;
    this.saco = null;
    this.fim = null;
    this.tt = 0;
    this.resp = .8;
    this.cy = 0;
    this.bot = {
      t: 0
    };
    var E = this.E = ESPEC[tipo];
    this.vagas = E ? E.vagas || 1 : /soldado|saibaman|bandido/.test(tipo) ? 2 : 1;
    if (alfa) this.vagas++;
    this.lista = ents;
    var n = ents.filter(function (e) {
      return e.tipo == tipo;
    }).length;
    this.abrindo = 1;
    if (E && E.monta) E.monta(this, n);else {
      for (var _iterator41 = _createForOfIteratorHelperLoose(ents.slice(), true), _step41; !(_step41 = _iterator41()).done;) {
        var e = _step41.value;
        if (e.tipo == tipo) this.nasce(tipo, 0, 0, e.chefe, this.mobs.length * .17);
      }
    }
    while (this.lista.length) {
      var _e4 = this.lista[0];
      this.nasce(_e4.tipo, 0, 0, _e4.chefe, .2);
    }
    this.abrindo = 0;
    if (tipo == 'chifrudo') {
      for (var _iterator42 = _createForOfIteratorHelperLoose(this.mobs, true), _step42; !(_step42 = _iterator42()).done;) {
        var m = _step42.value;
        m.manso = m.ent.brava ? 0 : 1;
      }
    }
  };
  _proto0.entra = function entra(e) {
    this.lista = [e];
    return this.nasce(e.tipo, 0, 0, e.chefe, .1);
  };
  _proto0.sorteia = function sorteia(tipo) {
    var T = ESPEC[tipo] && ESPEC[tipo].modelos;
    return T ? T[this.vem ? this.vem.modelo % T.length : Math.floor(Math.random() * T.length)] : undefined;
  };
  _proto0.nasce = function nasce(tipo, x, z, chefe, atraso) {
    if (atraso === void 0) {
      atraso = 0;
    }
    var i = this.lista ? this.lista.findIndex(function (e) {
      return e.tipo == tipo;
    }) : -1;
    var e = i >= 0 ? this.lista.splice(i, 1)[0] : null;
    if (!e) {
      var c = this.abrindo && this.mobs.length ? this.mobs[this.mobs.length - 1] : this.abrindo ? this.J : {
        x: 0,
        z: 0
      };
      e = this.P.nasce(tipo, this.abrindo ? c.x + Math.random() * 3 - 1.5 : x, this.abrindo ? c.z + Math.random() * 3 - 1.5 : z, !!chefe, !!this.alfa, !this.abrindo);
    }
    if (!e) e = {
      x: x,
      z: z,
      yaw: 0,
      chefe: chefe,
      modelo: 0,
      P: null,
      tipo: tipo
    };
    this.vem = e;
    var m = _Luta.prototype.nasce.call(this, tipo, e.x, e.z, e.chefe || chefe ? 1 : 0, atraso);
    this.vem = null;
    m.ent = e;
    m.corpo = m.a.corpo = e.P;
    m.yaw = m.a.yaw = e.yaw;
    m.J = this.J;
    m.base = e.base || 0;
    m.parado = 0;
    if (e.ferido < 1) m.vida = m.max * e.ferido;
    if (e.alto > 0) m.alto = e.alto;
    if (e.P) e.P.liga(m);
    return m;
  };
  _proto0.explosao = function explosao(x, y, z, R, dj, dm, de) {
    _Luta.prototype.explosao.call(this, x, y, z, R, 0, dm, de);
    var a = this.J;
    if (dj) {
      for (var _iterator43 = _createForOfIteratorHelperLoose(this.js, true), _step43; !(_step43 = _iterator43()).done;) {
        var J = _step43.value;
        if (!J.morto && dst({
          x: x,
          z: z
        }, J) < R + .5 && J.y < y + R + 1) {
          this.poeJ(J);
          this.fere(dj, {
            x: x,
            z: z
          }, 9, {
            sobe: 5
          });
        }
      }
    }
    this.poeJ(a);
  };
  _proto0.acaba = function acaba(m) {
    if (!m.morto) {
      this.agora = null;
      m.vida = 0;
      this.mata(m, 0, 0);
      if (!m.morto) {
        m.morto = 1;
        m.ia = null;
        this.contaMorte(m);
      }
    }
  };
  _proto0.apaga = function apaga(m) {
    if (!m.morto) {
      m.morto = 1;
      m.ia = null;
      if (m.J && m.J.preso == m) m.J.preso = null;
      this.solta(m);
    }
    m.sumiu = 1;
  };
  _proto0.parede = function parede(m) {
    return m.bateu > 0;
  };
  _proto0.longe_ = function longe_(m) {
    return Math.hypot(m.x, m.z) > 46;
  };
  _proto0.quebra = function quebra() {
    this.fx.poeira(this.agora ? this.agora.x : 0, this.agora ? this.agora.z : 0, 12, 1.6, 1.2);
  };
  _proto0.treme = function treme(k, p) {
    var c = p || this.agora || this.J;
    if (k >= .05) this.P.treme(k, c.x === undefined ? this.J.x : c.x, c.z === undefined ? this.J.z : c.z);
  };
  _proto0.camera = function camera() {};
  _proto0.lentoJ = function lentoJ() {};
  _proto0.poeJ = function poeJ(J) {
    this.J = J;
    this.cy = J.cy;
  };
  _proto0.fere = function fere(dano, de, emp, op) {
    if (emp === void 0) {
      emp = 5;
    }
    if (op === void 0) {
      op = {};
    }
    var J = this.J;
    if (!J || J.id < 0 || J.inv > 0 || J.morto || this.fim) return false;
    var q = de && de.corpo ? de : this.agora || this.quem,
      a = ang(de, J),
      y = de && de.corpo ? (de.base || 0) + de.y + Math.max(0, de.alto || 0) : null;
    if (!this.P.fere(J.id, q && q.corpo ? q.corpo : null, dano * (this.alfa ? 1.25 : 1), Math.sin(a) * emp, op.sobe || 2.5, Math.cos(a) * emp, y === null ? NaN : y, q ? q.r : .5)) return false;
    J.inv = .75;
    J.dor = .32;
    J.gol = null;
    J.levou = 1;
    this.tocou(q && q.tipo && VIS[q.tipo] ? q : null);
    return true;
  };
  _proto0.contaMorte = function contaMorte(m) {
    var _this17 = this;
    var viv = this.mobs.filter(function (o) {
      return !o.morto;
    });
    this.P.morreu(m.corpo);
    if (m.nobre) {
      if (!viv.length) this.fim = {
        t: 0
      };
      return;
    }
    if (m.chefe && viv.length) {
      viv.forEach(function (o) {
        o.foge = 1;
        if (o.a.cl == null || o.vaga == 0) o.ia = _this17.foge(o);
      });
      this.hud.fala({
        raptor: 'O chefe caiu! O bando fugiu.',
        bandido: 'O chefe caiu! Largaram o saque e correram.'
      }[m.tipo] || ESPEC[m.tipo] && ESPEC[m.tipo].fim || 'Sargento derrotado! Os recrutas se renderam.');
      this.fim = {
        t: 0
      };
    } else if (!viv.length) this.fim = {
      t: 0
    };
  };
  _proto0.apanha = function apanha(m, dano, an, forte, exp, J) {
    var v = m.vida;
    if (J) {
      m.J = J;
      this.poeJ(J);
    }
    var ag = this.agora;
    this.agora = null;
    this.bate(m, dano, an, forte ? 10 : 3, {
      forte: !!forte,
      exp: exp ? 1 : 0
    });
    if (m.manso) this.acorda();
    this.agora = ag;
    return v - m.vida;
  };
  _proto0.soco = function soco(J, forte) {
    this.poeJ(J);
    J.gol = {
      k: forte ? 4 : 0,
      t: .15,
      dur: .3,
      hit: .4,
      feito: 0,
      al: null
    };
    var c = forte ? 4 : 0;
    for (var _iterator44 = _createForOfIteratorHelperLoose(this.extras, true), _step44; !(_step44 = _iterator44()).done;) {
      var e = _step44.value;
      if (e.tipo == 'granada' && !e.volta && Math.hypot(e.x - J.x, e.z - J.z) < 3) {
        var _o19 = e.de && !e.de.morto ? e.de : this.mobs.find(function (m) {
          return !m.morto;
        });
        if (_o19) {
          var T = .5;
          e.vx = (_o19.x - e.x) / T;
          e.vz = (_o19.z - e.z) / T;
          e.vy = (.8 - e.y + e.g * T * T / 2) / T;
          e.volta = 1;
          e.pav = 9;
          e.t = 0;
          this.fx.estrela(V3(e.x, e.y + .3, e.z), 10, 1.4, 0xffc93a);
          this.hud.fala('Devolvida!');
        }
      }
      if (e.rebate && !e.volta && Math.hypot(e.x - J.x, e.z - J.z) < 3 && Math.abs(difa(J.yaw, ang(J, e))) < 1.3) {
        var _o20 = e.dono && !e.dono.morto ? e.dono : this.vivos()[0],
          v = Math.hypot(e.vx, e.vz) * 1.35;
        if (_o20) {
          var w = ang(e, _o20);
          e.vx = Math.sin(w) * v;
          e.vz = Math.cos(w) * v;
          e.vy = e.g0 || 0;
          e.volta = 1;
          e.t = 0;
          this.fx.estrela(V3(e.x, e.y, e.z), 10, 1.4, 0xffc93a);
          this.hud.fala('Devolvida!');
        }
      }
      if (e.apanha && dst(e, J) - (e.r || .5) < 2.4 && Math.abs(difa(J.yaw, ang(J, e))) < 1.3) {
        var a = this.agora;
        this.agora = e.de;
        e.apanha(c, e);
        this.agora = a;
      }
    }
  };
  _proto0.perto_ = function perto_(m) {
    var k = null,
      d = 1e9;
    for (var _iterator45 = _createForOfIteratorHelperLoose(this.js, true), _step45; !(_step45 = _iterator45()).done;) {
      var J = _step45.value;
      if (!J.morto) {
        var q = dst(m, J) - (J == m.J ? 2.5 : 0);
        if (q < d) {
          d = q;
          k = J;
        }
      }
    }
    return k;
  };
  _proto0.passa = function passa(dt) {
    var _this18 = this;
    this.dt = dt;
    this.tt += dt;
    this.pausa = this.lento = 0;
    var fx = this.fx;
    for (var _iterator46 = _createForOfIteratorHelperLoose(this.js, true), _step46; !(_step46 = _iterator46()).done;) {
      var J = _step46.value;
      for (var _i35 = 0, _arr21 = ['inv', 'esq', 'dor', 'ct', 'areia', 'lento', 'trava']; _i35 < _arr21.length; _i35++) {
        var k = _arr21[_i35];
        J[k] = Math.max(0, J[k] - dt);
      }
      if (J.gol && (J.gol.t += dt) > J.gol.dur) J.gol = J.golV = null;
    }
    var viv = this.mobs.filter(function (m) {
      return !m.morto;
    });
    for (var _iterator47 = _createForOfIteratorHelperLoose(viv, true), _step47; !(_step47 = _iterator47()).done;) {
      var m = _step47.value;
      m.desc -= dt;
      if (!m.vaga && !m.preso_ || !m.J || m.J.morto || this.js.indexOf(m.J) < 0) {
        var _J = this.perto_(m);
        if (_J) m.J = _J;
      }
    }
    this.resp -= dt;
    if (this.resp < 0 && !this.fim) {
      var _loop21 = function _loop21() {
        var J = _step48.value;
        if (J.morto) return 1;
        var at = viv.filter(function (m) {
          return m.vaga && m.J == J;
        }).length;
        if (at < _this18.vagas) {
          var c = viv.filter(function (m) {
            return m.J == J && !m.parado && Math.abs(difa(J.cy, ang(J, m))) > .7 && m.pronto && !m.vaga && !m.foge && m.desc < 0 && m.ia;
          }).sort(function (a, b) {
            return dst(a, J) - dst(b, J);
          });
          if (c.length) {
            c[Math.floor(Math.random() * Math.min(2, c.length))].vaga = 1;
            _this18.resp = _this18.alfa ? .3 : .65;
          }
        }
      };
      for (var _iterator48 = _createForOfIteratorHelperLoose(this.js, true), _step48; !(_step48 = _iterator48()).done;) {
        if (_loop21()) continue;
      }
    }
    for (var _iterator49 = _createForOfIteratorHelperLoose(this.mobs, true), _step49; !(_step49 = _iterator49()).done;) {
      var _m2 = _step49.value;
      if (_m2.sumiu) continue;
      _m2.dx = _m2.dz = 0;
      this.poeJ(_m2.J || this.js[0] || this.J);
      var _J2 = this.J;
      this.agora = _m2;
      if (_m2.ia && !_m2.parado) _m2.ia.next();
      this.agora = null;
      if (_m2.parado) {
        _m2.dx = _m2.dz = 0;
      }
      for (var _i36 = 0, _arr22 = ['brecha', 'aviso']; _i36 < _arr22.length; _i36++) {
        var _k7 = _arr22[_i36];
        if (_m2[_k7] > 0) _m2[_k7] = Math.max(_m2[_k7] - dt, _k7 == 'aviso' && _m2.brilha ? 9 : 0);
      }
      if (_m2.fixo && !_m2.parado) {
        _m2.dx = _m2.fixo[0];
        _m2.dz = _m2.fixo[1];
      }
      _m2.x += (_m2.dx + _m2.kx) * dt;
      _m2.z += (_m2.dz + _m2.kz) * dt;
      var kk = Math.exp(-dt * (_m2.y > 0 ? 1.5 : 6));
      _m2.kx *= kk;
      _m2.kz *= kk;
      if (_m2.y > 0 && !_m2.gruda) {
        _m2.y += _m2.vy * dt;
        _m2.vy -= _m2.gr * dt;
        if (_m2.y <= 0) {
          _m2.y = 0;
          if (_m2.bomba) {
            this.boom(_m2);
            continue;
          }
          if (_m2.lanca) fx.poeira(_m2.x, _m2.z, 5, .5);
        }
      }
      if (_m2.lanca > 0) {
        _m2.lanca -= dt;
        for (var _iterator50 = _createForOfIteratorHelperLoose(this.mobs, true), _step50; !(_step50 = _iterator50()).done;) {
          var _o21 = _step50.value;
          if (_o21 != _m2 && !_o21.morto && _o21.tipo != 'tiranossauro' && dst(_o21, _m2) < 1.1) {
            _m2.lanca = 0;
            this.bate(_o21, 12, Math.atan2(_m2.kx, _m2.kz), 7);
            break;
          }
        }
      }
      if (_m2.bomba) {
        for (var _iterator51 = _createForOfIteratorHelperLoose(this.mobs, true), _step51; !(_step51 = _iterator51()).done;) {
          var _o22 = _step51.value;
          if (_o22 != _m2 && !_o22.morto && dst(_o22, _m2) < 1.15) {
            this.boom(_m2);
            break;
          }
        }
      }
      if (_m2.sumiu) continue;
      if (!_m2.morto && !_m2.gruda && !_m2.voo && !_m2.oculto && _m2.alto < 1.6) {
        if (_J2.preso != _m2) {
          var q = perto(_m2, _J2),
            d = dst(q, _J2),
            Q = _m2.r + .32;
          if (d < Q && _J2.esq <= 0 && _J2.y < 1 && !_m2.corre) {
            var _a8 = ang(q, _J2),
              e = Math.min(Q - d, 6 * dt);
            _m2.x -= Math.sin(_a8) * e;
            _m2.z -= Math.cos(_a8) * e;
          }
        }
        for (var _iterator52 = _createForOfIteratorHelperLoose(this.mobs, true), _step52; !(_step52 = _iterator52()).done;) {
          var _o23 = _step52.value;
          if (_o23 != _m2 && !_o23.morto && !_o23.oculto && !_m2.corre && !_o23.corre) {
            var _e5 = _m2.r + _o23.r - dst(_o23, _m2);
            if (_e5 > 0) {
              var _a9 = ang(_o23, _m2);
              _m2.x += Math.sin(_a9) * _e5 * .5;
              _m2.z += Math.cos(_a9) * _e5 * .5;
            }
          }
        }
      }
      var a = _m2.a,
        c = Math.cos(_m2.yaw),
        s = Math.sin(_m2.yaw);
      a.vel = Math.hypot(_m2.dx, _m2.dz) / _m2.esc;
      a.mov = [(_m2.dx * c - _m2.dz * s) / _m2.esc, (_m2.dx * s + _m2.dz * c) / _m2.esc];
      a.olha = difa(_m2.yaw, ang(_m2, _J2));
      _m2.alto += ((_m2.alto0 === undefined ? _m2.morto ? 0 : _m2.F.voa || 0 : _m2.alto0) - _m2.alto) * (1 - Math.exp(-dt * (_m2.morto ? 9 : _m2.altoV || 5)));
      if (ESPEC[_m2.tipo] && ESPEC[_m2.tipo].quadro && !_m2.morto) {
        this.agora = _m2;
        ESPEC[_m2.tipo].quadro(this, _m2, dt);
        this.agora = null;
      }
      var g = a.m.g;
      g.position.set(_m2.x, _m2.y + _m2.alto, _m2.z);
      g.rotation.y = _m2.yaw;
      a.passa(dt);
      a.coice *= Math.exp(-dt * 18);
      if (_m2.corre || _m2.voo) if (!_m2.morto && !_m2.oculto) this.rastro(_m2, dt);
      var av = _m2.brilha ? .55 + .45 * Math.sin(this.tt * (_m2.gruda ? 40 : 18)) : _m2.aviso > 0 ? .45 * sst(0, .12, _m2.aviso) : 0;
      a.m.u.AvisoF.value += (av - a.m.u.AvisoF.value) * (_m2.brilha ? 1 : .5);
      if (_m2.tonto || _m2.brecha > .3 && _m2.tipo != 'tiranossauro') {
        _m2.ts = (_m2.ts || 0) - dt;
        if (_m2.ts < 0) {
          _m2.ts = .16;
          var w = this.tt * 7,
            _k8 = _m2.r * .7;
          this.fx.puf = 1;
          fx.solta({
            x: _m2.x + s * .1 + Math.cos(w) * _k8,
            y: _m2.y + Math.max(0, _m2.alto) + _m2.F.alt * _m2.esc * 1.02,
            z: _m2.z + Math.sin(w) * _k8,
            vx: 0,
            vy: .3,
            vz: 0,
            r: .07 * (_m2.tipo == 'tiranossauro' ? 3 : 1.2),
            cor: 0xffe14a,
            v: .4,
            cru: 1
          });
          this.fx.puf = 0;
        }
      }
      if (_m2.morto) {
        var b = _m2.tm || 0;
        _m2.tm = b + dt;
        var _q3 = _m2.tipo == 'tiranossauro' ? 1.05 : .38;
        if (b < _q3 && _m2.tm >= _q3) {
          fx.poeira(_m2.x, _m2.z, _m2.r > 1 ? 24 : 7, _m2.r > 1 ? 2.4 : .7);
          this.treme(_m2.r > 1 ? .8 : .1, _m2);
        }
        var f = _m2.tipo == 'tiranossauro' ? 2.4 : 1.2;
        a.m.u.Some.value = sst(f, f + .9, _m2.tm);
        if (_m2.tm > f + 1) {
          _m2.sumiu = 1;
          g.visible = false;
        }
      }
    }
    this.extras = this.extras.filter(function (e) {
      if (!e.J) e.J = _this18.J;
      _this18.poeJ(_this18.js.indexOf(e.J) >= 0 ? e.J : _this18.js[0] || e.J);
      if (e.perigo && e.bateu) {
        if (e.fimP) e.fimP(e);
        if (e.m) _this18.S.remove(e.m);
        return false;
      }
      return _this18.extra(e, dt);
    });
    this.almas.length = 0;
    fx.passa(dt);
    if (this.fim) this.fim.t += dt;
  };
  return LutaMod;
}(Luta);
Visual.prototype.passa = function (dt) {
  var s = [];
  for (var _iterator53 = _createForOfIteratorHelperLoose(this.f, true), _step53; !(_step53 = _iterator53()).done;) {
    var _o24 = _step53.value;
    _o24.t += dt;
    if (_o24.t >= _o24.v || _o24.acaba) {
      _o24.acaba = 1;
      if (_o24.id_ && _o24.segue) this.fora.push(_o24.id_);
      continue;
    }
    s.push(_o24);
    if (_o24.t >= 0 && _o24.segue) _o24.segue(_o24, dt);
  }
  this.f = s;
};
Visual.prototype.folha = function (o) {
  if (this.f.length >= 260) return o;
  o = _extends({
    t: -(o.espera || 0),
    v: .3,
    op: 1,
    rx: 0,
    ry: 0,
    rz: 0,
    x: 0,
    y: 0,
    z: 0,
    s: 1,
    sem: Math.random(),
    forma: 'vira',
    mas: 'mancha',
    est: 'fumo',
    c: [0xffffff, 0x888888],
    p: [0, .2, 1]
  }, o);
  o.s = Array.isArray(o.s) ? o.s.slice() : [o.s, o.s, o.s];
  o.p = o.p.slice();
  o.nova = 1;
  o.de = this.luta.agora || this.luta.quem;
  o.id_ = this.nid = (this.nid || 0) % 30000 + 1;
  this.f.push(o);
  return o;
};
var cor_ = function cor_(k) {
    return typeof k == 'number' ? k : new THREE.Color(k).getHex();
  },
  voltas = function voltas(r) {
    return r > 31 || r < -31 ? r % (Math.PI * 2) : r;
  };
function peca(q, so) {
  var M = q.material || {},
    k = q.g ? q.g.k : 1,
    f = (q.g ? q.g.f : 0) | (M.luz ? 4 : 0) | (q.visible === false ? 8 : 0) | (M.uniforms && M.uniforms.Flash.value > .1 ? 16 : 0),
    c = M.cor ? M.cor.getHex() : 0xffffff,
    op = Math.round((M.opacity === undefined ? 1 : M.opacity) * 255),
    p = q.position,
    r = q.rotation,
    e = q.scale;
  return so ? [f, c, op, 0, 0, 0, 0, 0, 0, e.x * k, e.y * k, e.z * k] : [f, c, op, p.x, p.y, p.z, voltas(r.x), voltas(r.y), voltas(r.z), e.x * k, e.y * k, e.z * k];
}
function escreve(L, B, tudo) {
  var fx = L.fx;
  B.v(L.mobs.length);
  for (var _iterator54 = _createForOfIteratorHelperLoose(L.mobs, true), _step54; !(_step54 = _iterator54()).done;) {
    var m = _step54.value;
    var a = m.a;
    B.v(m.corpo ? m.corpo.id() : 0);
    B.o(m.corpo);
    B.b((m.oculto ? 1 : 0) | (m.sumiu ? 2 : 0) | (m.morto ? 4 : 0) | (a.chifre ? 8 : 0) | (a.semArma ? 16 : 0) | (m.brilha ? 32 : 0) | (m.brecha > 0 ? 64 : 0) | (m.a.m.u.Var.value ? 128 : 0));
    B.b(a.cn ? CLIPN[m.tipo][a.cn] + 1 : 0);
    B.b(a.ser);
    B.b(Math.min(255, a.mt * 100));
    B.h(a.ct);
    B.h(a.vel);
    B.h(a.mov[0]);
    B.h(a.mov[1]);
    B.g(a.olha);
    B.g(voltas(m.yaw));
    B.b(Math.max(0, Math.min(255, a.m.u.AvisoF.value * 255)));
    B.b(a.m.u.Some.value * 255);
    B.b(Math.max(0, Math.min(255, a.coice * 200)));
    B.h(a.tx);
    B.h(a.tz);
    a.tx = a.tz = 0;
    B.h(m.esc);
    var M = [];
    if (a.extra) {
      a.mexe(L.pdt);
      var i = 0;
      for (var k in a.OB) {
        var b = a.OB[k];
        if (b.s != 1 || b.r[0] || b.r[1] || b.r[2]) M.push(i, b);
        i++;
      }
    }
    B.b(M.length / 2);
    for (var _i39 = 0; _i39 < M.length; _i39 += 2) {
      var _b5 = M[_i39 + 1];
      B.b(M[_i39]);
      B.h(_b5.s);
      B.g(voltas(_b5.r[0]));
      B.g(voltas(_b5.r[1]));
      B.g(voltas(_b5.r[2]));
    }
  }
  var nv = [],
    an = [];
  for (var _iterator55 = _createForOfIteratorHelperLoose(fx.f, true), _step55; !(_step55 = _iterator55()).done;) {
    var _o27 = _step55.value;
    if (_o27.nova || tudo && _o27.segue) nv.push(_o27);else if (_o27.segue && _o27.t >= 0) an.push(_o27);
  }
  var anda = function anda(o) {
    B.h(o.x);
    B.h(o.y + L.chao(o.x, o.z, o.de));
    B.h(o.z);
    B.h(o.s[0]);
    B.h(o.s[1]);
    B.h(o.s[2]);
    B.g(voltas(o.rx));
    B.g(voltas(o.ry));
    B.g(voltas(o.rz));
    B.h(o.op);
    B.h(o.p[0] || 0);
    B.h(o.p[1] || 0);
    B.h(o.p[2] === undefined ? 1 : o.p[2]);
    B.h(o.fase === undefined ? -1 : o.fase);
  };
  B.v(nv.length);
  for (var _i37 = 0, _nv = nv; _i37 < _nv.length; _i37++) {
    var _o25 = _nv[_i37];
    _o25.nova = 0;
    B.v(_o25.id_);
    B.b(FOR[_o25.forma] | MAS[_o25.mas] << 4);
    B.b(EST[_o25.est]);
    B.c(cor_(_o25.c[0]));
    B.c(cor_(_o25.c[1]));
    anda(_o25);
    B.h(_o25.t);
    B.h(_o25.v);
    B.h(_o25.cresce || 0);
    B.h(_o25.sem);
    B.b((_o25.segue ? 1 : 0) | (_o25.luz ? 2 : 0));
    B.v(_o25.de && _o25.de.corpo ? _o25.de.corpo.id() : 0);
  }
  B.v(an.length);
  for (var _i38 = 0, _an4 = an; _i38 < _an4.length; _i38++) {
    var _o26 = _an4[_i38];
    B.v(_o26.id_);
    anda(_o26);
  }
  B.v(fx.fora.length);
  for (var _iterator56 = _createForOfIteratorHelperLoose(fx.fora, true), _step56; !(_step56 = _iterator56()).done;) {
    var _i40 = _step56.value;
    B.v(_i40);
  }
  fx.fora.length = 0;
  B.v(fx.p.length);
  for (var _iterator57 = _createForOfIteratorHelperLoose(fx.p, true), _step57; !(_step57 = _iterator57()).done;) {
    var p = _step57.value;
    B.h(p.x);
    B.h(p.y + L.chao(p.x, p.z, null));
    B.h(p.z);
    B.h(p.vx);
    B.h(p.vy);
    B.h(p.vz);
    B.h(p.r);
    B.c(cor_(p.cor));
    B.h(p.v);
    B.h(p.cresce || 1);
    B.b((p.cubo ? 1 : 0) | (p.fogo ? 2 : 0) | (p.cru ? 4 : 0));
    B.h(p.g || 0);
  }
  fx.p.length = 0;
  var ob = L.objs.filter(function (o) {
    return o.visible !== false;
  });
  B.v(ob.length);
  for (var _iterator58 = _createForOfIteratorHelperLoose(ob, true), _step58; !(_step58 = _iterator58()).done;) {
    var _o28 = _step58.value;
    var so = !_o28.children.length,
      _pe = so ? [_o28] : _o28.children,
      _p7 = _o28.position,
      _r6 = _o28.rotation,
      n = Math.min(_pe.length, 255),
      nova = !_o28.env_ || _o28.env_.length != n;
    if (nova) _o28.env_ = [];
    B.v(_o28.id_);
    B.b(n);
    B.b(_r6.order == 'YXZ' ? 1 : 0);
    B.h(_p7.x);
    B.h(_p7.y + L.chao(_p7.x, _p7.z, null));
    B.h(_p7.z);
    B.g(voltas(_r6.x));
    B.g(voltas(_r6.y));
    B.g(voltas(_r6.z));
    B.h(so ? 1 : _o28.scale.x);
    var mu = [];
    if (nova || tudo || !_o28.gg) for (var _i41 = 0; _i41 < n; _i41++) {
      var _a0 = peca(_pe[_i41], so),
        _b6 = _o28.env_[_i41];
      var dif = !_b6 || tudo;
      for (var _k9 = 0; !dif && _k9 < 12; _k9++) dif = Math.abs(_a0[_k9] - _b6[_k9]) > .003;
      if (dif) {
        mu.push(_i41);
        _o28.env_[_i41] = _a0;
      }
    }
    B.b(mu.length);
    for (var _i42 = 0, _mu = mu; _i42 < _mu.length; _i42++) {
      var _i43 = _mu[_i42];
      var _a1 = _o28.env_[_i43];
      B.b(_i43);
      B.b(_a1[0]);
      B.c(_a1[1]);
      B.b(_a1[2]);
      for (var _k0 = 3; _k0 < 12; _k0++) {
        if (_k0 > 5 && _k0 < 9) B.g(_a1[_k0]);else B.h(_a1[_k0]);
      }
    }
  }
}
LutaMod.prototype.chao = function (x, z, de) {
  return this.P.chao(x, z, de && de.corpo ? de.base : NaN);
};
LutaMod.prototype.pdt = .05;
var CLIPN = {};
var _loop22 = function _loop22(t) {
  CLIPN[t] = {};
  Object.keys(CLIPS[t]).forEach(function (k, i) {
    return CLIPN[t][k] = i;
  });
};
for (var t in CLIPS) {
  _loop22(t);
}
{
  var M_ = ESPEC.marionete,
    r_ = M_.ronda;
  M_.ronda = _regenerator().m(function _callee10(m, L, J, a) {
    var _t0, w, x, z, d;
    return _regenerator().w(function (_context107) {
      while (1) switch (_context107.n) {
        case 0:
          if (!(L.tipo == 'marionete' && (!m.dono || m.dono.so))) {
            _context107.n = 4;
            break;
          }
          m.dono = {
            so: 1,
            morto: 0,
            x: m.x,
            z: m.z
          };
          _t0 = .7;
        case 1:
          if (!(_t0 > 0)) {
            _context107.n = 3;
            break;
          }
          _t0 -= L.dt;
          w = ang(J, m) + .5, x = J.x + Math.sin(w) * 3, z = J.z + Math.cos(w) * 3, d = Math.hypot(x - m.x, z - m.z);
          L.vira(m, 8);
          L.move(m, x - m.x, z - m.z, Math.min(6, d * 4));
          _context107.n = 2;
          return;
        case 2:
          _context107.n = 1;
          break;
        case 3:
          L.move(m, 0, 0, 0);
          return _context107.a(2);
        case 4:
          return _context107.d(_regeneratorValues(r_.call(this, m, L, J, a)), 5);
        case 5:
          return _context107.a(2);
      }
    }, _callee10, this);
  });
}
LutaMod.prototype.chaoCor = function (po, a, b, c) {
  this.fx.po = po;
  this.fx.terra = [a, b, c];
};
globalThis_.LutaMod = LutaMod;
globalThis_.Jogador = Jogador;
globalThis_.escreve = escreve;
globalThis_.T_ = {
  CLIPS: CLIPS,
  CLIPN: CLIPN,
  BASE: BASE,
  PASSO: PASSO,
  ESPEC: ESPEC,
  FICHA: FICHA,
  CH: CH,
  EZ: EZ,
  vet: vet,
  LUTAS: LUTAS
};