import { useEffect, useState } from 'react'

/** Caja de búsqueda. Avisa 300 ms después de la última tecla para no consultar en cada letra. */
export function Buscador({ etiqueta, valor, alBuscar }: { etiqueta: string; valor: string; alBuscar: (q: string) => void }) {
  const [texto, setTexto] = useState(valor)
  useEffect(() => {
    if (texto === valor) return
    const id = setTimeout(() => alBuscar(texto), 300)
    return () => clearTimeout(id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [texto])
  return (
    <label className="relative block w-full sm:w-[320px]">
      <span className="sr-only">{etiqueta}</span>
      <span aria-hidden className="pointer-events-none absolute left-4 top-1/2 -translate-y-1/2">🔍</span>
      <input type="search" placeholder={`${etiqueta}…`} value={texto} onChange={(e) => setTexto(e.target.value)}
        className="h-[52px] w-full rounded-full border-2 border-docente-borde bg-white pl-11 pr-4 text-[15px] outline-none focus:border-violeta oscuro:border-borde oscuro:bg-superficie-2 oscuro:placeholder:text-texto-2" />
    </label>
  )
}
