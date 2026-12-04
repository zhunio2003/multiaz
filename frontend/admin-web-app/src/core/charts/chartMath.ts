/*
 * ============================================================
 *  MATEMÁTICA DE GRÁFICAS
 * ============================================================
 *  Toda gráfica hace lo mismo: convertir DATOS (ej: 12.480
 *  predicciones) en PÍXELES (ej: y = 84px). Aquí están las
 *  funciones para eso. Son funciones puras: fáciles de testear.
 * ============================================================
 */

export type Point = [x: number, y: number];

/*
 * ESCALA LINEAL: la idea central de cualquier gráfica.
 * Recibe un rango de DATOS (domain) y un rango de PÍXELES (range)
 * y devuelve una función que convierte uno en otro.
 *
 * Ejemplo: domain [0, 100], range [300, 0]
 *   → 0 datos = 300px (abajo),  100 datos = 0px (arriba),  50 = 150px
 * (el range va "al revés" porque en SVG la y crece hacia ABAJO)
 */
export function scaleLinear(
  [d0, d1]: [number, number],
  [r0, r1]: [number, number],
): (value: number) => number {
  const ratio = (r1 - r0) / (d1 - d0 || 1); // "|| 1" evita dividir entre 0
  return (value) => r0 + (value - d0) * ratio;
}

/*
 * "NÚMERO BONITO" para el tope del eje Y.
 * Si el máximo es 13.742, un eje que termine en 13.742 se ve feo.
 * Esta función lo redondea hacia arriba a 15.000.
 * Truco: separa el número en  fracción × 10^exponente  y redondea la fracción
 * a 1, 2, 2.5, 5 o 10.
 */
export function niceMax(value: number): number {
  if (value <= 0) return 1;
  const exponent = Math.floor(Math.log10(value)); // 13742 → 4
  const magnitude = 10 ** exponent; // → 10000
  const fraction = value / magnitude; // → 1.3742
  const niceFraction = [1, 1.5, 2, 2.5, 3, 4, 5, 6, 8, 10].find((n) => fraction <= n) ?? 10;
  return niceFraction * magnitude; // → 15000
}

/** Divide [0, max] en "count" partes iguales: las líneas guía del eje Y. */
export function ticks(max: number, count = 4): number[] {
  return Array.from({ length: count + 1 }, (_, i) => (max / count) * i);
}

/*
 * CURVA SUAVE "MONÓTONA" (algoritmo de Fritsch–Carlson).
 * Unir puntos con rectas se ve "quebrado". Una curva cualquiera
 * (Catmull-Rom) se ve suave pero puede INVENTAR picos que no
 * existen en los datos (pasarse por encima o por debajo).
 * La curva monótona es suave Y nunca se pasa: es la que usan
 * las gráficas profesionales (d3 la llama "curveMonotoneX").
 *
 * Devuelve el texto para <path d="...">:
 *   M = mover el lápiz,  C = curva Bézier cúbica (2 puntos de control + destino)
 */
export function smoothPath(points: Point[]): string {
  const n = points.length;
  if (n === 0) return '';
  if (n === 1) return `M${points[0][0]},${points[0][1]}`;

  // 1. Pendiente de cada tramo (cuánto sube y por cada x)
  const slopes: number[] = [];
  for (let i = 0; i < n - 1; i++) {
    const [x0, y0] = points[i];
    const [x1, y1] = points[i + 1];
    slopes.push((y1 - y0) / (x1 - x0));
  }

  // 2. Tangente (inclinación) en cada punto interior:
  //    - si el tramo de la izquierda sube y el de la derecha baja (o al revés),
  //      el punto es un pico o un valle → tangente 0 (plana): así NO se pasa.
  //    - si no, un promedio ponderado, limitado para no exagerar.
  const tangents: number[] = [slopes[0]]; // en los extremos usamos la pendiente vecina
  for (let i = 1; i < n - 1; i++) {
    const s0 = slopes[i - 1];
    const s1 = slopes[i];
    const h0 = points[i][0] - points[i - 1][0]; // ancho del tramo izquierdo
    const h1 = points[i + 1][0] - points[i][0]; // ancho del tramo derecho
    const weighted = (s0 * h1 + s1 * h0) / (h0 + h1);
    // Math.sign da 1, -1 o 0. Si los signos son opuestos, la suma es 0 → tangente 0.
    const t = (Math.sign(s0) + Math.sign(s1)) * Math.min(Math.abs(s0), Math.abs(s1), 0.5 * Math.abs(weighted));
    tangents.push(t);
  }
  tangents.push(slopes[n - 2]);

  // 3. Con las tangentes, calculamos los puntos de control de cada curva
  let d = `M${points[0][0]},${points[0][1]}`;
  for (let i = 0; i < n - 1; i++) {
    const [x0, y0] = points[i];
    const [x1, y1] = points[i + 1];
    const dx = (x1 - x0) / 3; // los controles van a 1/3 de distancia
    d += ` C${x0 + dx},${y0 + dx * tangents[i]} ${x1 - dx},${y1 - dx * tangents[i + 1]} ${x1},${y1}`;
  }
  return d;
}

/*
 * Formateadores de números con Intl (viene con el navegador, sin librerías).
 * 'es-EC' = español de Ecuador: 12.480 usa punto de miles.
 */
const integerFormat = new Intl.NumberFormat('es-EC');
const compactFormat = new Intl.NumberFormat('es-EC', { notation: 'compact', maximumFractionDigits: 1 });

/** 12480 → "12.480" */
export function formatInteger(value: number): string {
  return integerFormat.format(Math.round(value));
}

const decimalFormat = new Intl.NumberFormat('es-EC', { minimumFractionDigits: 1, maximumFractionDigits: 1 });

/** 93.4 → "93,4"  (siempre 1 decimal, con coma como se usa en Ecuador) */
export function formatDecimal(value: number): string {
  return decimalFormat.format(value);
}

/** 12480 → "12,5 mil"  (para ejes, donde hay poco espacio) */
export function formatCompact(value: number): string {
  return compactFormat.format(value);
}
