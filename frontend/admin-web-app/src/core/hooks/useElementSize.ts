/*
 * ============================================================
 *  useElementSize — "¿cuánto mide este elemento?"
 * ============================================================
 *  Un HOOK PERSONALIZADO es una función que empieza con "use" y
 *  usa otros hooks. Sirve para reutilizar lógica entre componentes.
 *
 *  Las gráficas SVG necesitan saber su ancho en píxeles para
 *  calcular dónde va cada punto. Este hook lo mide y se actualiza
 *  solo cuando cambia el tamaño de la ventana o del contenedor.
 * ============================================================
 */

import { useEffect, useRef, useState } from 'react';

export function useElementSize<T extends HTMLElement>() {
  // <T extends HTMLElement> = "genérico": funciona con div, section, etc.
  const ref = useRef<T>(null);
  const [size, setSize] = useState({ width: 0, height: 0 });

  /*
   * useEffect corre DESPUÉS de que React pinta el componente.
   * Es el lugar para "salir" de React: medir el DOM, timers, eventos...
   * El [] del final = "solo al montar el componente, una vez".
   */
  useEffect(() => {
    const element = ref.current;
    if (!element) return;

    /*
     * ResizeObserver: API del navegador que avisa cada vez que
     * un elemento cambia de tamaño (mejor que escuchar "resize" de
     * la ventana, porque también detecta cambios del layout).
     */
    const observer = new ResizeObserver(([entry]) => {
      const { width, height } = entry.contentRect;
      setSize({ width, height });
    });
    observer.observe(element);

    /*
     * La función que se RETORNA es la "limpieza": React la llama
     * cuando el componente desaparece. Si no desconectamos el
     * observer, seguiría vivo en memoria (fuga de memoria).
     */
    return () => observer.disconnect();
  }, []);

  // Devolvemos el ref (para ponerlo en el elemento) y el tamaño medido
  return { ref, ...size };
}
