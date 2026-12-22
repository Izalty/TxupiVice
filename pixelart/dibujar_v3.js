// Rizos v3: 48x64, de medio lado y con pose relajada. Uso: node dibujar_v3.js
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
// Tramo de brazo o pierna: de (x1,y1) a (x2,y2), con grosor r1 -> r2
const tramo = (x1, y1, r1, x2, y2, r2) => (x, y) => {
  const vx = x2 - x1, vy = y2 - y1;
  const k = Math.max(0, Math.min(1, ((x - x1) * vx + (y - y1) * vy) / (vx * vx + vy * vy)));
  return Math.hypot(x - x1 - k * vx, y - y1 - k * vy) <= r1 + (r2 - r1) * k;
};
let OX = 0, OY = 0;                                // desplaza lo que se pinta (para mover la cabeza)
const union = (...f) => (x, y) => f.some(g => g(x, y));

// Pinta una pieza con contorno propio; tonos = [[forma, índice de tono], ...]
function pieza(forma, mat, tonos = [], contorno = true) {
  const dentro = (x, y) => forma(x + 0.5 - OX, y + 0.5 - OY);
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
    if (!dentro(x, y)) continue;
    let t = 2;
    for (const [f, k] of tonos) if (f(x + 0.5 - OX, y + 0.5 - OY)) t = k;
    if (contorno && !(dentro(x - 1, y) && dentro(x + 1, y) && dentro(x, y - 1) && dentro(x, y + 1))) t = 0;
    lienzo[y][x] = mat[t];
  }
}
// Retoques a mano: filas de texto a partir de (x0, y0)
function pixeles(x0, y0, filas, colores) {
  filas.forEach((f, j) => [...f].forEach((c, i) => { if (colores[c]) lienzo[y0 + j + OY][x0 + i + OX] = colores[c]; }));
}

const todo = () => true;
// --- Pierna del fondo: relajada, con la rodilla hacia fuera ---
pieza(union(tramo(27, 43, 3.9, 30.4, 49.5, 3.3), tramo(30.4, 49.5, 3.3, 30.6, 55, 2.9)), VAQ, [[todo, 1], [tramo(29.6, 44, 1, 32, 50, 1), 2], [tramo(32, 50, 1, 31.8, 55, 0.8), 2]]);
pieza(union(elipse(31.4, 56.6, 3.2, 2.6), tramo(32, 58, 1.9, 35.8, 58.2, 1.7)), ZAPA, [[poli([26, 58.4], [39, 58.4], [39, 61], [26, 61]), 1]]);
// --- Pierna cercana: aguanta el peso ---
pieza(union(tramo(21, 43, 4.3, 19.6, 50, 3.7), tramo(19.6, 50, 3.7, 19.2, 57, 3.2)), VAQ, [
  [tramo(17, 43, 1.8, 16.2, 58, 1.8), 1], [tramo(22.6, 45, 0.9, 21.4, 50, 0.8), 3], [tramo(20.6, 53, 0.6, 20.8, 56, 0.6), 3], [tramo(17.5, 51.4, 0.6, 21.5, 52, 0.5), 1]]);
pieza(union(elipse(19.6, 59.4, 3.6, 2.8), tramo(20.5, 60.9, 2, 24.6, 61.2, 1.8)), ZAPA, [[poli([14, 61.4], [28, 61.4], [28, 64], [14, 64]), 1], [elipse(20.4, 58.6, 1.4, 1), 3]]);
pixeles(20, 58, ['..N.', '.NN.', 'nn..'], { N: '#e8833a', n: '#b85f2a' });
pixeles(31, 55, ['..N.', '.NN.', 'nn..'], { N: '#e8833a', n: '#b85f2a' });
// --- Taza de café y brazo del fondo ---
pixeles(37, 27, [
  '.KKKKK..',
  'KccccwK.',
  'KRRRRWKK',
  'KRRRRWK.K',
  'KRRRRWK.K',
  'KRRRRWKK',
  '.KKKKK..'], { K: '#4a1d2a', c: '#5a3325', w: '#7d4a2f', R: '#c8434f', W: '#e8757a' });
pixeles(38, 20, ['..V..', '.V...', '.V.V.', '..V.V', '..V.V', '...V.'], { V: '#b9c9cc' });
pieza(union(tramo(29, 30, 3, 32.6, 36.6, 2.8), tramo(32.6, 36.6, 2.8, 35.8, 34, 2.3)), SUDA, [[todo, 1], [tramo(31, 30.5, 1, 34, 35, 1), 2]]);
pieza(elipse(37.4, 32, 2.1, 2.3), PIEL, [[poli([34, 32.8], [40, 32.8], [40, 36], [34, 36]), 1]]);
// --- Torso: hombros caídos y sudadera ancha que se recoge abajo ---
pieza(poli([18.6, 27], [28.4, 27], [31, 30], [30.8, 36], [31.4, 41], [29.6, 44.6], [18.6, 45], [16.6, 41.6], [17.2, 36], [16.4, 31]), SUDA, [
  [tramo(17.6, 30, 2, 18.4, 44, 2.4), 1], [tramo(27.4, 31, 2, 27.8, 34.4, 1.4), 3],
  [poli([16, 42.4], [32, 42], [32, 46], [16, 46]), 1], [poli([22, 43], [28, 42.8], [28, 43.8], [22, 44]), 2]]);
pixeles(22, 36, ['.DDDDDDD', 'D.......D', 'D.......D', 'D.......D', 'D.......D'], { D: SUDA[1] });
pixeles(24, 30, ['C..C', 'C..C', 'C...C', '.K..C', '....K'], { C: '#f3efe0', K: '#b9b2a0' });
// --- Brazo cercano: codo hacia atrás y mano en el bolsillo ---
pieza(union(tramo(18.8, 30.4, 3.4, 14.6, 36, 2.9), tramo(14.6, 36, 2.9, 20.6, 39.6, 2.4)), SUDA, [
  [tramo(13, 38, 1.8, 20, 41.6, 1.6), 1], [tramo(17.6, 29.6, 1.3, 14.4, 34, 1), 3], [tramo(17, 35.6, 0.7, 18.6, 36.8, 0.6), 1]]);
pixeles(21, 38, ['Pp', 'Pp', 'qp'], { P: PIEL[2], p: PIEL[1], q: PIEL[1] });
pixeles(23, 37, ['X', 'X', 'X', 'X'], { X: SUDA[0] });
// --- Capucha caída y cuello ---
OX = 1; OY = 1;
pieza(poli([20, 22], [28, 22], [28, 28], [20, 28]), PIEL, [[todo, 1]], false);
pieza(union(tramo(16.6, 26.4, 2.4, 22, 28, 1.8), tramo(22, 28, 1.8, 29, 26.8, 1.6)), SUDA, [[poli([19, 28], [31, 27.6], [31, 31], [19, 31]), 1], [tramo(16.6, 25.6, 1, 19, 26.4, 0.8), 3]]);
// --- Cabeza ---
pieza(union(elipse(25, 15, 9.6, 9.4), poli([17, 17], [34.2, 17], [33.2, 22], [29.4, 26], [25, 26], [19, 23])), PIEL, [
  [poli([15, 14], [20.4, 14], [21.4, 22], [26, 25.4], [26, 27], [15, 27]), 1], [poli([28, 19], [33, 19], [32, 22.6], [28.4, 22]), 3]]);
pieza(elipse(18, 18.6, 2.3, 2.8), PIEL, [[elipse(18.6, 18.8, 1.1, 1.4), 1]]);
// Cara: cejas, gafas, ojos dormidos, nariz y bostezo
pixeles(20, 15, [
  '..FFFF...FFF.',
  '.FssssF.FsssF',
  'FFssssFFFsssF',
  '.FooooF.FoooF',
  '.FwipwF.FwipF',
  '..FFFF...FFF.',
  '.bb.....n.bb.',
  '.............',
  '.........m...',
  '......mmm....',
], { F: '#3f72b0', p: '#2a1713', s: '#dfa07c', o: '#40221f', w: '#f7fbfa', i: '#8a5a30', b: '#ee9a80', n: '#d08a68', m: '#7d3034', t: '#d9707a' });
// --- Pelo: rizos de atrás hacia delante ---
const RIZOS = [
  [16, 19, 2.2], [14.6, 16.4, 3], [14.8, 12, 3.2], [17, 7.8, 3.3], [21, 4.9, 3.3], [25.8, 4, 3.3], [30.4, 5.2, 3.2], [33.6, 8.4, 3], [34.8, 12, 2.4],
  [18.4, 14.4, 2.6], [18.8, 11, 3.1], [23, 8.6, 3.2], [27.6, 8, 3.1], [31.6, 10.6, 2.8], [22.4, 12.2, 2.5], [26.6, 11.8, 2.5], [30, 12.6, 2],
];
const pelo = union(...RIZOS.map(([x, y, r]) => elipse(x, y, r)));
pieza(pelo, PELO);
for (const [cx, cy, r] of RIZOS) for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
  const dx = x + 0.5 - OX - cx, dy = y + 0.5 - OY - cy, d = Math.hypot(dx, dy);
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
guardar('rizos_v3_64.png', 1);
guardar('rizos_v3.png', 8);
guardar('rizos_v3_vista.png', 14, '#E3EBD3');
