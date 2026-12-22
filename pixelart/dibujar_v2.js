// Rizos v2: 48x64, de medio lado. Uso: node dibujar_v2.js
const fs = require('fs'), zlib = require('zlib'), path = require('path');
const W = 48, H = 64;
const lienzo = Array.from({ length: H }, () => Array(W).fill(null));

// Cada material: contorno, sombra, base, luz
const PELO = ['#2e1a1c', '#5a3325', '#84502f', '#b67a45'];
const PIEL = ['#7a3f35', '#d08a68', '#f0b990', '#fbd7b4'];
const SUDA = ['#143528', '#23683f', '#379355', '#63bd76'];
const VAQ  = ['#1a2140', '#2c3a6b', '#40558f', '#5f79b5'];
const ZAPA = ['#3a3040', '#b3aab8', '#ece6e6', '#ffffff'];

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

// Pinta una pieza con contorno propio; tonos = [[forma, índice de tono], ...]
function pieza(forma, mat, tonos = [], contorno = true) {
  const dentro = (x, y) => forma(x + 0.5, y + 0.5);
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
    if (!dentro(x, y)) continue;
    let t = 2;
    for (const [f, k] of tonos) if (f(x + 0.5, y + 0.5)) t = k;
    if (contorno && !(dentro(x - 1, y) && dentro(x + 1, y) && dentro(x, y - 1) && dentro(x, y + 1))) t = 0;
    lienzo[y][x] = mat[t];
  }
}
// Retoques a mano: filas de texto a partir de (x0, y0)
function pixeles(x0, y0, filas, colores) {
  filas.forEach((f, j) => [...f].forEach((c, i) => { if (colores[c]) lienzo[y0 + j][x0 + i] = colores[c]; }));
}

// --- Brazo y pierna del fondo ---
pieza(elipse(34, 41.5, 2.3), PIEL, [[poli([30, 42], [38, 42], [38, 46], [30, 46]), 1]]);
pieza(poli([28, 27], [32, 28.5], [35, 33], [36.6, 40], [32, 41.2], [30, 36]), SUDA, [[() => true, 1], [poli([32, 29], [34, 32], [36, 39], [34.6, 39], [32.5, 33]), 2]]);
pieza(poli([24, 41], [31.5, 41], [32.6, 55], [26, 55]), VAQ, [[() => true, 1], [poli([28.5, 42], [30.5, 42], [31.5, 54], [30, 54]), 2]]);
pieza(poli([26, 53], [32, 53], [35.6, 56.4], [35.6, 59], [26, 59]), ZAPA, [[poli([25, 57], [37, 57], [37, 60], [25, 60]), 1]]);
// --- Pierna cercana ---
pieza(poli([16.4, 41], [25.6, 41], [25, 57], [17, 57]), VAQ, [[poli([16, 41], [19, 41], [19.4, 57], [16, 57]), 1], [poli([21.5, 43], [23.5, 43], [23.3, 54], [22, 54]), 3], [poli([18, 49], [23, 50], [23, 51], [18, 50.6]), 1]]);
pieza(poli([17, 55], [24.4, 55], [28, 58.4], [28, 62], [16.4, 62], [16.2, 58]), ZAPA, [[poli([15, 60], [29, 60], [29, 63], [15, 63]), 1], [poli([19, 56], [23, 56], [25, 58], [20, 58]), 3]]);
// Detalles de las zapatillas y bajos del vaquero
const TIRA = { N: '#e8833a', n: '#b85f2a', G: '#b3aab8', J: '#5f79b5', K: '#2c3a6b' };
pixeles(18, 57, ['....NN.G', '...NN...', '..nn....'], TIRA);
pixeles(28, 54, ['...NG', '..NN.', '.nn..'], TIRA);
pixeles(18, 53, ['JJJJJJ', 'KKKKKK'], TIRA);
pixeles(27, 51, ['JJJJ', 'KKKK'], TIRA);
// --- Torso ---
pieza(poli([17.5, 26], [29, 26], [31.8, 30], [32, 43.6], [16, 43.6], [15.6, 31]), SUDA, [
  [poli([15, 26], [19.6, 28], [19.4, 44], [15, 44]), 1], [poli([25, 29], [29, 29], [30, 33], [29.4, 36], [25.6, 35]), 3],
  [poli([15, 41.6], [33, 41.6], [33, 44], [15, 44]), 1]]);
// Bolsillo y cordones
pixeles(20, 36, ['.DDDDDDDDD.', 'D.........D', 'D.........D', 'D.........D'], { D: SUDA[1] });
pixeles(24, 29, ['C..C', 'C..C', 'C..C', 'K..C', '...K'], { C: '#f3efe0', K: '#b9b2a0' });
// --- Brazo cercano ---
pieza(elipse(14, 42, 2.6), PIEL, [[poli([10, 43], [18, 43], [18, 46], [10, 46]), 1]]);
pieza(poli([16.4, 27.4], [20, 29], [20, 34], [17.6, 41.6], [11.6, 40.6], [12.4, 33.5], [14, 29]), SUDA, [
  [poli([18, 30], [21, 30], [18, 42], [15.6, 42]), 1], [poli([14.5, 30], [16.5, 29], [15, 35], [13.5, 35]), 3], [poli([11, 38.8], [19, 39.8], [19, 42], [11, 42]), 1]]);
// --- Capucha y cuello ---
pieza(poli([21, 23], [28, 23], [28, 28], [21, 28]), PIEL, [[() => true, 1]], false);
pieza(poli([16.5, 25], [20, 24], [23, 27], [29, 27], [31, 25.6], [31.6, 28], [28, 30], [21, 30], [16.5, 28.6]), SUDA, [[poli([20, 27.6], [30, 27.6], [30, 31], [20, 31]), 1], [poli([17, 25], [20, 24.6], [21, 26.6], [18, 27]), 3]]);
pixeles(28, 25, ['DD', 'DD'], { D: SUDA[1] });
// --- Cabeza ---
pieza(union(elipse(25, 15, 9.6, 9.4), poli([17, 17], [34.2, 17], [33.2, 22], [29.4, 26], [25, 26], [19, 23])), PIEL, [
  [poli([15, 14], [20.4, 14], [21.4, 22], [26, 25.4], [26, 27], [15, 27]), 1], [poli([28, 19], [33, 19], [32, 22.6], [28.4, 22]), 3]]);
pieza(elipse(18, 18.6, 2.3, 2.8), PIEL, [[elipse(18.6, 18.8, 1.1, 1.4), 1]]);
// Cara: cejas, gafas, ojos dormidos, nariz y bostezo
pixeles(20, 15, [
  '..FFFF...FFF.',
  '.FssssF.FsssF',
  'FFooooFFFoooF',
  '.FwipwF.FwipF',
  '.FwipwF.FwipF',
  '..FFFF...FFF.',
  '.bb.....n.bb.',
  '.............',
  '......mmm....',
  '......mtm....',
], { F: '#3f72b0', p: '#2a1713', s: '#dfa07c', o: '#40221f', w: '#f7fbfa', i: '#8a5a30', b: '#ee9a80', n: '#d08a68', m: '#7d3034', t: '#d9707a' });
// --- Pelo: rizos de atrás hacia delante ---
const RIZOS = [
  [15.4, 20, 2.6], [14.6, 16.4, 3], [14.8, 12, 3.2], [17, 7.8, 3.3], [21, 4.9, 3.3], [25.8, 4, 3.3], [30.4, 5.2, 3.2], [33.6, 8.4, 3], [34.8, 12, 2.4],
  [18.4, 14.4, 2.6], [18.8, 11, 3.1], [23, 8.6, 3.2], [27.6, 8, 3.1], [31.6, 10.6, 2.8], [22.4, 12.2, 2.5], [26.6, 11.8, 2.5], [30, 12.6, 2],
];
const pelo = union(...RIZOS.map(([x, y, r]) => elipse(x, y, r)));
pieza(pelo, PELO);
for (const [cx, cy, r] of RIZOS) for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
  const dx = x + 0.5 - cx, dy = y + 0.5 - cy, d = Math.hypot(dx, dy);
  if (d > r || lienzo[y][x] === PELO[0]) continue;
  const luz = dx * 0.5 - dy;                       // la luz viene de arriba a la derecha
  lienzo[y][x] = PELO[d > r - 1 && luz < -0.3 ? 1 : (luz > 0.7 && d > r - 2.1 && d < r - 0.6 ? 3 : 2)];
}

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
// Guarda en un cuadrado de 64x64 píxeles (el personaje centrado), ampliado "escala" veces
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
guardar('rizos_v2_64.png', 1);
guardar('rizos_v2.png', 8);
guardar('rizos_v2_vista.png', 14, '#E3EBD3');
