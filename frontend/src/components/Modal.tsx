import { useEffect, useRef, type ReactNode } from 'react'

/** Ventana con formulario. Usa <dialog> nativo: atrapa el foco y se cierra con Escape. */
export function Modal({ abierto, titulo, oscuro = false, alCerrar, children }: {
  abierto: boolean
  titulo: string
  oscuro?: boolean
  alCerrar: () => void
  children: ReactNode
}) {
  const ref = useRef<HTMLDialogElement>(null)
  useEffect(() => {
    const dialogo = ref.current
    if (!dialogo) return
    if (abierto && !dialogo.open) dialogo.showModal?.()
    if (!abierto && dialogo.open) dialogo.close?.()
  }, [abierto])

  return (
    <dialog ref={ref} data-tema={oscuro ? 'oscuro' : undefined} aria-label={titulo}
      onCancel={(e) => { e.preventDefault(); alCerrar() }}
      className="modal m-auto max-h-[92dvh] w-[calc(100%-1.5rem)] max-w-[560px] overflow-y-auto rounded-[24px] border-0 bg-white p-0 text-oscuro shadow-elevada backdrop:bg-oscuro/60 backdrop:backdrop-blur-sm oscuro:border oscuro:border-borde oscuro:bg-superficie oscuro:text-white">
      {abierto && (
        <div className="p-5 sm:p-7">
          <div className="mb-5 flex items-start justify-between gap-3">
            <h2 className="text-[22px] font-bold leading-tight">{titulo}</h2>
            <button type="button" onClick={alCerrar} aria-label="Cerrar"
              className="-mr-2 -mt-2 grid size-11 shrink-0 place-items-center rounded-full text-lg hover:bg-docente-fondo oscuro:hover:bg-superficie-2">✕</button>
          </div>
          {children}
        </div>
      )}
    </dialog>
  )
}
