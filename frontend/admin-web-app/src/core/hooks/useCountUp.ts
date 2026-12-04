/*
 * ============================================================
 *  useCountUp — números que "suben" animados (0 → 12.480)
 * ============================================================
 *  Usa requestAnimationFrame: el navegador llama a nuestra
 *  función justo antes de pintar cada fotograma (~60 veces por
 *  segundo). Es la forma correcta de animar con JavaScript.
 * ============================================================
 */

import { useEffect, useState } from 'react';

/*
 * "Easing" (suavizado): convierte el progreso lineal (0 → 1) en uno
 * que arranca rápido y frena al final. Se siente más natural.
 *   easeOutCubic(0.5) = 0.875  → a mitad de tiempo ya va en 87.5%
 */
function easeOutCubic(t: number): number {
  return 1 - (1 - t) ** 3;
}

/** ¿El usuario pidió "reducir movimiento" en su sistema operativo? */
function prefersReducedMotion(): boolean {
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}

export function useCountUp(target: number, durationMs = 1400, delayMs = 0): number {
  const [value, setValue] = useState(0);

  useEffect(() => {
    let frameId = 0;
    let timeoutId = 0;

    // Si pidió menos movimiento, saltamos directo al valor final
    if (prefersReducedMotion()) {
      frameId = requestAnimationFrame(() => setValue(target));
      return () => cancelAnimationFrame(frameId);
    }

    let start = 0;

    // Esta función se llama en cada fotograma
    function tick(now: number) {
      if (start === 0) start = now; // el primer fotograma marca el inicio
      const progress = Math.min((now - start) / durationMs, 1); // de 0 a 1
      setValue(target * easeOutCubic(progress));
      if (progress < 1) frameId = requestAnimationFrame(tick); // pide el siguiente fotograma
    }

    timeoutId = window.setTimeout(() => {
      frameId = requestAnimationFrame(tick);
    }, delayMs);

    // Limpieza: si el componente desaparece a mitad de animación, la cancelamos
    return () => {
      window.clearTimeout(timeoutId);
      cancelAnimationFrame(frameId);
    };
    // Se vuelve a animar si cambia el valor objetivo
  }, [target, durationMs, delayMs]);

  return value;
}
