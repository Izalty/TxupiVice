// Dibuja a Rizos (32x32) a partir de texto y lo guarda como PNG. Uso: node dibujar.js
const fs = require('fs'), zlib = require('zlib'), path = require('path');

const PALETA = {
  o: '#2b1a1e',                                  // contorno
  h: '#7d4a2b', H: '#ab6c3d', d: '#54301e',      // pelo
  s: '#f4c49e', S: '#d9976f', b: '#ec9180',      // piel y colorete
  g: '#23263a', w: '#eef7f8', e: '#3a2a20',      // gafas y ojos
  m: '#9c4a44',                                  // boca
  v: '#3f9a56', V: '#2b7142', L: '#66c179',      // sudadera
  c: '#f3efe0', j: '#40558f', z: '#f3efe0',      // cordones, vaqueros, zapatillas
};

// Mitad izquierda; la derecha se refleja y luego se sombrea.
const MITAD = [
  '................',
  '................',
  '................',
  '................',
  '................',
  '................',
  '.......sssssssss',
  '......ssssssssss',
  '.....sssssssssss',
  '.....sssssssssss',
  '.....sssssssssss',
  '.....sssssssssss',
  '....osssSggggSss',
  '...osSssgSSSSgss',
  '...osSssgSSSSggg',
  '...osSssgoeeogss',
  '....oossgswwsgss',
  '.....osssggggssm',
  '.....ossbbsssssm',
  '......osssssssss',
  '.......ooossssss',
  '.......ooooSSSSS',
  '......oLvVVVVVVV',
  '.....oLvvvvvcVVV',
  '....oLvvovvvcvvv',
  '....oLvVovvvvvvv',
  '....ovvVovVVVVVV',
  '....osSsovVvvvvv',
  '.....oooooVVVVVV',
  '........ojjjjjjo',
  '.......ozzzzzzoo',
  '.......oooooooo.',
];
// Rizos del pelo: centro x, centro y. Los últimos quedan por delante.
const RIZOS = [
  [9, 4.6], [22.8, 4.8], [13.6, 3.2], [18.4, 3.4],
  [5, 8.2], [26.6, 8.4], [11, 7], [15.8, 6.6], [20.6, 7],
  [4.4, 11.6], [27.4, 11.6], [7.6, 9.4], [23.8, 9.4], [12.2, 8.8], [19.4, 8.9], [15.8, 8.2],
];
const N = 32;
MITAD.forEach((f, i) => { if (f.length !== 16) throw new Error(`fila ${i}: ${f.length}`); });
if (MITAD.length !== N) throw new Error(`filas: ${MITAD.length}`);

const SOMBRA = { H: 'h', L: 'v' };
const rejilla = MITAD.map(f => {
  const der = [...f].reverse().map(c => SOMBRA[c] || c);
  for (let x = 15; x > 1; x--) {                 // borde derecho en sombra
    if (der[x] === 'o' && der[x - 1] === 'v') { der[x - 1] = 'V'; break; }
    if (der[x] === 'o' && der[x - 1] === 'h') { der[x - 1] = 'd'; break; }
  }
  return [...f, ...der];
});

const esPelo = new Set();
for (const [cx, cy] of RIZOS) {
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) {
    const dx = x - cx, dy = y - cy, r = Math.hypot(dx, dy);
    if (r > 2.75) continue;
    rejilla[y][x] = r > 1.75 && dx + dy > 0.6 ? 'd' : (dx + dy < -0.6 && r > 0.7 && r < 2.2 ? 'H' : 'h');
    esPelo.add(y * N + x);
  }
}
for (const p of esPelo) {                        // contorno del pelo
  const x = p % N, y = p / N | 0;
  for (const [i, j] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
    if (rejilla[y + j]?.[x + i] === '.') rejilla[y + j][x + i] = 'o';
  }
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
function guardar(nombre, escala, fondo) {
  const T = N * escala, filas = [];
  for (let y = 0; y < T; y++) {
    const fila = Buffer.alloc(1 + T * 4);
    for (let x = 0; x < T; x++) {
      const color = PALETA[rejilla[y / escala | 0][x / escala | 0]] || fondo;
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
guardar('rizos_32.png', 1);                      // original
guardar('rizos.png', 16);                        // 512x512 transparente, para la app
guardar('rizos_vista.png', 24, '#E3EBD3');       // con el fondo de la pantalla
