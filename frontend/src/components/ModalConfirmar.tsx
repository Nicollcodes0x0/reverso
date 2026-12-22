import { useEffect, useRef, type ReactNode } from 'react'
import { Boton } from './ui'

interface Props {
  abierto: boolean
  titulo: string
  children: ReactNode
  textoConfirmar: string
  cargando?: boolean
  icono?: string
  alConfirmar: () => void
  alCancelar: () => void
}

/** D4b: confirmación antes de una acción destructiva. Usa <dialog> nativo (foco y Escape accesibles). */
export function ModalConfirmar({ abierto, titulo, children, textoConfirmar, cargando, icono = '🗑️', alConfirmar, alCancelar }: Props) {
  const ref = useRef<HTMLDialogElement>(null)

  useEffect(() => {
    const dialogo = ref.current
    if (!dialogo) return
    if (abierto && !dialogo.open) dialogo.showModal?.()
    if (!abierto && dialogo.open) dialogo.close?.()
  }, [abierto])

  return (
    <dialog ref={ref} onCancel={(e) => { e.preventDefault(); alCancelar() }} aria-labelledby="titulo-modal"
      className="m-auto w-[calc(100%-2rem)] max-w-[440px] rounded-[24px] border-0 bg-white p-0 text-oscuro shadow-elevada backdrop:bg-oscuro/50 backdrop:backdrop-blur-sm">
      {abierto && (
        <div className="flex flex-col items-center gap-4 p-7 text-center">
          <div aria-hidden className="grid size-16 place-items-center rounded-full bg-coral-suave text-3xl">{icono}</div>
          <h2 id="titulo-modal" className="text-[22px] font-bold leading-tight">{titulo}</h2>
          <div className="text-[15px] text-oscuro-2">{children}</div>
          <div className="mt-2 flex w-full flex-col gap-2.5">
            <Boton variante="peligro" onClick={alConfirmar} cargando={cargando} className="w-full">{textoConfirmar}</Boton>
            <Boton variante="secundario" onClick={alCancelar} autoFocus className="w-full">Cancelar</Boton>
          </div>
        </div>
      )}
    </dialog>
  )
}
