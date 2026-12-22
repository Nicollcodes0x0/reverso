const COLORES = ['#FFD23F', '#2EE6D6', '#FF7A93', '#7C5CFF', '#3DDC84']

/** Lluvia de confeti para celebrar (decorativa). Posiciones fijas para que no cambie en cada render. */
export function Confeti({ cantidad = 36 }: { cantidad?: number }) {
  return (
    <div aria-hidden className="pointer-events-none fixed inset-0 z-[60] overflow-hidden">
      {Array.from({ length: cantidad }, (_, i) => (
        <span key={i} className="confeti absolute top-0 block rounded-[2px]"
          style={{
            left: `${(i * 37) % 100}%`, width: 8 + (i % 3) * 3, height: 12 + (i % 4) * 3,
            backgroundColor: COLORES[i % COLORES.length],
            animationDuration: `${2.4 + (i % 5) * 0.5}s`, animationDelay: `${(i % 9) * 0.12}s`,
          }} />
      ))}
    </div>
  )
}
