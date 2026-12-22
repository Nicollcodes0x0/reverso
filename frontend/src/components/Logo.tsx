/** Logotipo de texto del Figma: REVERSO en violeta (Fredoka), con «DOCENTE» en el panel del docente. */
export function Logo({ claro = false, docente = false }: { claro?: boolean; docente?: boolean }) {
  return (
    <span className="inline-flex items-baseline gap-2">
      <span className={`font-titulo text-[22px] font-bold tracking-wide ${claro ? 'text-white' : 'text-violeta'}`}>REVERSO</span>
      {docente && <span className="font-titulo text-[11px] font-semibold tracking-widest text-oscuro-2">DOCENTE</span>}
    </span>
  )
}
