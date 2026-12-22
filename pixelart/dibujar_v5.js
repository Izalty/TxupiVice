// Rizos v5: 64x84, contorno negro, sombra violeta y tramado. Uso: node dibujar_v5.js
const fs = require('fs'), zlib = require('zlib'), path = require('path');
const W = 64, H = 84, NEGRO = '#0f0b14';
const lienzo = Array.from({ length: H }, () => Array(W).fill(null));

// Material: [línea interior, sombra, base, luz]
const PELO = ['#38192a', '#5e2f3a', '#8f5230', '#cf8d4a'];
const PELO_S = ['#2c1428', '#4a2438', '#5e2f3a', '#8f5230'];     // lado en sombra
const PIEL = ['#6b3038', '#c97a62', '#f3b88c', '#ffdcb4'];
const SUDA = ['#0f2f34', '#1d5a4c', '#2f9a58', '#6fd07a'];
const SUDA_S = ['#0f2434', '#1a4348', '#1d5a4c', '#2f9a58'];
const PANT = ['#1b1838', '#33306a', '#4a5fa8', '#7d9add'];
const PANT_S = ['#15122e', '#272452', '#33306a', '#4a5fa8'];
const ZAPA = ['#453a5c', '#a59cc0', '#e9e6f0', '#ffffff'];
const ZAPA_S = ['#352c4a', '#7f7699', '#a59cc0', '#e9e6f0'];
const CALC = ['#5a3040', '#b9685a', '#ee9a4a', '#ffc36e'];

const poli = (...p) => (x, y) => {
  let d = false;
  for (let i = 0, j = p.length - 1; i < p.length; j = i++) {
    const [a, b] = p[i], [c, e] = p[j];
    if ((b > y) !== (e > y) && x < (c - a) * (y - b) / (e - b) + a) d = !d;
  }
  return d;
};
const elipse = (cx, cy, rx, ry = rx) => (x, y) => ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1;
const union = (...f) => (x, y) => f.some(g => g(x, y));
const LUZ = [-0.72, -0.69];                        // la luz viene de arriba a la izquierda

// Miembro formado por tramos [x1,y1,r1,x2,y2,r2]; sabe si un punto está dentro y cuánta luz recibe
function miembro(...tramos) {
  const cerca = (x, y) => {
    let m = null;
    for (const [x1, y1, r1, x2, y2, r2] of tramos) {
      const vx = x2 - x1, vy = y2 - y1;
      const k = Math.max(0, Math.min(1, ((x - x1) * vx + (y - y1) * vy) / (vx * vx + vy * vy || 1)));
      const r = r1 + (r2 - r1) * k, nx = (x - x1 - k * vx) / r, ny = (y - y1 - k * vy) / r, d = Math.hypot(nx, ny);
      if (!m || d < m.d) m = { d, l: nx * LUZ[0] + ny * LUZ[1] };
    }
    return m;
  };
  const f = (x, y) => cerca(x, y).d <= 1;
  f.luz = (x, y) => cerca(x, y).l;
  return f;
}
// Luz según lo cerca que está cada punto del borde izquierdo de su fila
const luzFila = forma => (x, y) => {
  let a = x, b = x;
  while (forma(a - 1, y) && a > 0) a--;
  while (forma(b + 1, y) && b < W) b++;
  return b === a ? 0 : 0.75 - 1.4 * (x - a) / (b - a);
};
function pieza(forma, mat, { luz = forma.luz || luzFila(forma), tonos = [], linea = true } = {}) {
  const dentro = (x, y) => forma(x + 0.5, y + 0.5);
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
    if (!dentro(x, y)) continue;
    const l = luz(x + 0.5, y + 0.5), par = (x + y) % 2;
    let t = l > 0.5 ? 3 : l > -0.12 ? 2 : l > -0.36 ? 1 + par : 1;
    for (const [f, k] of tonos) if (f(x + 0.5, y + 0.5)) t = k === 'trama' ? 1 + par : k;
    if (linea && !(dentro(x - 1, y) && dentro(x + 1, y) && dentro(x, y - 1) && dentro(x, y + 1))) t = 0;
    lienzo[y][x] = mat[t];
  }
}
function pixeles(x0, y0, filas, colores) {
  filas.forEach((f, j) => [...f].forEach((c, i) => { if (colores[c]) lienzo[y0 + j][x0 + i] = colores[c]; }));
}

// --- Pierna del fondo ---
pieza(miembro([36.4, 70, 2.4, 36.4, 75, 2.3]), CALC, { luz: () => -1 });
pieza(union(elipse(37, 76, 4.2, 3.6), miembro([38.6, 77.6, 2.7, 43.6, 77.9, 2.3])), ZAPA_S);
pieza(miembro([34.6, 57, 4.9, 35.8, 64, 4.6], [35.8, 64, 4.6, 36.4, 69.6, 4.3]), PANT_S);
// --- Pierna cercana ---
pieza(miembro([25.6, 73, 2.6, 25.5, 78, 2.5]), CALC);
pieza(union(elipse(25.9, 78.8, 4.7, 3.9), miembro([27.7, 80.6, 2.9, 33.2, 80.9, 2.5])), ZAPA);
pieza(miembro([27.2, 57, 5.4, 26.2, 65, 5], [26.2, 65, 5, 25.7, 71.6, 4.7]), PANT, {
  tonos: [[miembro([23, 64.6, 0.7, 28, 65.8, 0.6]), 1], [miembro([25, 67.8, 0.6, 29, 67.2, 0.6]), 1]] });
// Vueltas del pantalón, suelas, tiras y cordones
const Z = { a: '#e2553f', A: '#a8344a', o: '#453a5c', s: '#c9c3da', S: '#7f7699', v: '#7d9add', V: '#4a5fa8', n: '#1b1838' };
pixeles(21, 73, ['vvvvVVVVV', 'vvvVVVVVV', 'nnnnnnnnn'], Z);
pixeles(32, 71, ['VVVVVVVVV', 'VVVVVVVVV', 'nnnnnnnnn'], { V: '#33306a', n: '#15122e' });
pixeles(22, 81, ['aaaaaaaaaaaAA', 'ssssssssssSSS'], Z);
pixeles(34, 78, ['AAAAAAAAAAA', 'SSSSSSSSSSS'], Z);
pixeles(26, 77, ['o.o..', '.o.o.', '..o.o'], Z);
pixeles(37, 74, ['o.o..', '.o.o.', '..o.o'], Z);
pixeles(22, 78, ['a..', 'aa.', '.aa'], Z);

// --- Taza y brazo del fondo ---
pixeles(48, 34, [
  '.kkkkkkk...',
  'kccccccwk..',
  'krccccwRk..',
  'kLrrrrrRkkk',
  'kLrrrrRRk.k',
  'kLrrrrRRk.k',
  'krrrrRrRk.k',
  'krrrrrRRkkk',
  'krrrrRRRk..',
  '.kkkkkkk...'], { k: '#3f1230', c: '#5a2f30', w: '#a86a3c', r: '#d8433f', R: '#96284a', L: '#ff8a68' });
pixeles(50, 25, ['...v...', '..v....', '..v...v', '...v.v.', '...v.v.', '..v...v', '......v'], { v: '#c4d2dc' });
pieza(miembro([36.4, 40.6, 3.6, 41, 49, 3.4], [41, 49, 3.4, 46.2, 45, 2.7]), SUDA_S);
pieza(miembro([48, 42, 2.8, 49, 40.6, 2.5]), PIEL, { luz: (x, y) => y > 42.6 ? -1 : 0.2 });
pixeles(48, 41, ['ll', '..', 'll'], { l: PIEL[1] });

// --- Torso ---
const torso = poli([23.4, 37], [35.6, 36.6], [39.4, 40], [38.6, 47], [40, 54], [38, 59], [23.4, 59.4], [20.6, 55], [22, 47], [21.4, 41]);
pieza(torso, SUDA, { tonos: [
  [poli([20, 56], [41, 55.4], [41, 60], [20, 60]), 1], [poli([25, 57], [33, 56.8], [33, 58], [25, 58.2]), 2],
  [miembro([34, 44, 0.7, 37.6, 47, 0.6]), 1], [miembro([25, 41, 1, 25.4, 45, 0.8]), 3]] });
pixeles(27, 47, ['..DDDDDDDD.', '.D........D', 'D.........D', 'D.........D', 'D.........D', 'D.........D', 'D.........D', 'DDDDDDDDDDD'], { D: SUDA[0] });
pixeles(29, 40, ['C...C', 'C...C', 'c...C', 'C....C', '.K...C', '.....c', '.....K'], { C: '#fff6e0', c: '#d5c6c0', K: '#8d7f94' });
// --- Brazo cercano, con la mano en el bolsillo ---
pieza(miembro([24, 41, 4, 18.6, 48.6, 3.6], [18.6, 48.6, 3.6, 26.4, 52.4, 2.9]), SUDA, {
  tonos: [[miembro([21, 47, 0.6, 23.6, 48.6, 0.6]), 1], [miembro([17, 49.6, 0.6, 19.4, 47.8, 0.6]), 1]] });
pixeles(27, 50, ['lPp', 'PPp', 'PPp', 'Ppp', 'lll'], { P: PIEL[2], p: PIEL[1], l: PIEL[0] });
pixeles(30, 49, ['X', 'X', 'X', 'X', 'X', 'X'], { X: SUDA[0] });

// --- Cuello y capucha ---
pieza(poli([28, 30], [35, 30], [35, 38], [28, 38]), ['', '#a85a54'], { luz: () => -1, linea: false });
pieza(miembro([22.6, 35.6, 2.9, 29, 38.2, 2.3], [29, 38.2, 2.3, 36.8, 35.8, 2.1]), SUDA);

// --- Cabeza ---
const cara = union(elipse(32, 21, 9.8, 9.6), poli([23, 21], [41.8, 21], [41.4, 27], [39, 31.4], [36.2, 34.8], [32.8, 34.8], [26.2, 30.6]));
pieza(cara, PIEL, { luz: () => 0, tonos: [
  [poli([23, 29], [25.6, 29], [31, 33], [31, 36], [23, 36]), 1],
  [poli([22, 18], [25, 18], [25.6, 29], [22, 29]), 1]] });
pieza(elipse(24, 24.6, 2.6, 3.2), PIEL, { luz: () => 0, tonos: [[elipse(24.6, 24.8, 1.2, 1.7), 1]] });
pixeles(23, 20, [
  '....FFFFF...GGGG.',
  '...F.....F.G....G',
  'FFFF.sss.FFG.ss.G',
  '...FoooooF.GooooG',
  '...FwwipoF.GwipoG',
  '...F.wip.F.G.ip.G',
  '...F.....F.G....G',
  '....FFFFF...GGGG.',
  '....bb.....n..b..',
  '...........nn....',
  '.................',
  '.................',
  '.........mmm.....',
], { F: '#3d7fd0', G: '#2c4f9e', s: '#dd9a78', o: '#2a1220', w: '#ffffff', i: '#9a5a2c', p: '#2a1220', b: '#f0957f', n: '#d98c6c', m: '#8a3a44' });
pixeles(35, 31, ['m'], { m: '#8a3a44' });

// --- Pelo: cada rizo es una bola, de atrás hacia delante ---
const RIZOS = [
  [15.8, 18.4, 2.2], [16.6, 12.6, 2.3], [20.6, 7.4, 2.4], [25.4, 3.9, 2.3], [31.4, 2.9, 2.2], [37.4, 3.9, 2.3], [43, 7.8, 2.4], [46, 13, 2.3], [17.6, 25, 2.2],
  [21, 25.6, 2.8], [19.2, 21.4, 3.6], [19.4, 15.8, 3.9], [22.4, 11, 4.1], [27, 7.8, 4.1], [32.6, 6.8, 4.1], [38, 8.2, 4], [42.2, 11.8, 3.7], [43.6, 16.4, 3],
  [23.6, 18.8, 3], [24.8, 15, 3.8], [29.4, 11.8, 3.9], [35, 11.6, 3.8], [39.6, 15, 3.4],
  [29, 16.2, 3.3], [34, 16.2, 3.1], [37.8, 17, 2.4],
  [40.6, 18.4, 2], [36.8, 18.8, 2.2], [27.2, 18.6, 2.5], [32.2, 17.6, 2.6],
];
const pelo = union(...RIZOS.map(([x, y, r]) => elipse(x, y, r)));
pieza(pelo, PELO);
for (const [cx, cy, r] of RIZOS) for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
  const dx = x + 0.5 - cx, dy = y + 0.5 - cy, d = Math.hypot(dx, dy);
  if (d > r || lienzo[y][x] === PELO[0]) continue;
  const l = (dx * LUZ[0] + dy * LUZ[1]) / r, mat = cx > 39 || cy > 20 ? PELO_S : PELO;
  const t = l < -0.62 ? 1 : l < -0.4 ? 1 + (x + y) % 2 : (l > 0.3 && d > r - 2.3 && d < r - 0.9 ? 3 : 2);
  lienzo[y][x] = mat[t];
}

// --- Contorno negro alrededor de toda la figura ---
const vacio = (x, y) => !lienzo[y]?.[x];
const VAPOR = '#c4d2dc', borde = [];
for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
  if (vacio(x, y) || lienzo[y][x] === VAPOR) continue;
  if (vacio(x - 1, y) || vacio(x + 1, y) || vacio(x, y - 1) || vacio(x, y + 1)) borde.push([x, y]);
}
for (const [x, y] of borde) lienzo[y][x] = NEGRO;

function crc(buf) {
  let c = ~0;
  for (const b of buf) { c ^= b; for (let k = 0; k < 8; k++) c = (c >>> 1) ^ (c & 1 ? 0xedb88320 : 0); }
  return ~c >>> 0;
}
function trozo(tipo, datos) {
  const t = Buffer.concat([Buffer.from(tipo), datos]), l = Buffer.alloc(4), k = Buffer.alloc(4);
  l.writeUInt32BE(datos.length); k.writeUInt32BE(crc(t));
  return Buffer.concat([l, t, k]);
}
// Guarda en un cuadrado de 84x84 (el personaje centrado), ampliado "escala" veces
function guardar(nombre, escala, fondo) {
  const T = H * escala, margen = (H - W) / 2, filas = [];
  for (let y = 0; y < T; y++) {
    const fila = Buffer.alloc(1 + T * 4);
    for (let x = 0; x < T; x++) {
      const color = lienzo[y / escala | 0][(x / escala | 0) - margen] || fondo;
      if (color) { fila.writeUIntBE(parseInt(color.slice(1), 16), 1 + x * 4, 3); fila[4 + x * 4] = 255; }
    }
    filas.push(fila);
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(T, 0); ihdr.writeUInt32BE(T, 4); ihdr[8] = 8; ihdr[9] = 6;
  fs.writeFileSync(path.join(__dirname, nombre), Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    trozo('IHDR', ihdr), trozo('IDAT', zlib.deflateSync(Buffer.concat(filas))), trozo('IEND', Buffer.alloc(0)),
  ]));
}
guardar('rizos_v5_84.png', 1);
guardar('rizos_v5.png', 6);
guardar('rizos_v5_vista.png', 12, '#E3EBD3');
