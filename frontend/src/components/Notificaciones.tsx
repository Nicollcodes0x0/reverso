import { createContext, useCallback, useContext, useState, type ReactNode } from 'react'

type Tipo = 'exito' | 'error' | 'info'
interface Aviso { id: number; tipo: Tipo; texto: string }

const NotificacionesContext = createContext<(tipo: Tipo, texto: string) => void>(() => {})

const ESTILO: Record<Tipo, string> = {
  exito: 'bg-verde text-oscuro',
  error: 'bg-coral text-oscuro',
  info: 'bg-violeta text-white',
}
const ICONO: Record<Tipo, string> = { exito: '✓', error: '!', info: 'i' }

/** Muestra un mensaje breve después de cada acción (requisito: «mensaje tras cada acción»). */
export function NotificacionesProvider({ children }: { children: ReactNode }) {
  const [avisos, setAvisos] = useState<Aviso[]>([])

  const notificar = useCallback((tipo: Tipo, texto: string) => {
    const id = Date.now() + Math.random()
    setAvisos((a) => [...a, { id, tipo, texto }])
    setTimeout(() => setAvisos((a) => a.filter((x) => x.id !== id)), 4500)
  }, [])

  return (
    <NotificacionesContext.Provider value={notificar}>
      {children}
      <div aria-live="polite" className="pointer-events-none fixed inset-x-0 bottom-4 z-50 flex flex-col items-center gap-2 px-4">
        {avisos.map((a) => (
          <div key={a.id} role={a.tipo === 'error' ? 'alert' : 'status'}
            className={`pointer-events-auto flex w-full max-w-md items-start gap-3 rounded-md px-4 py-3 text-sm font-medium shadow-elevada ${ESTILO[a.tipo]}`}>
            <span aria-hidden className="grid size-6 shrink-0 place-items-center rounded-full bg-black/15 font-bold">{ICONO[a.tipo]}</span>
            <span className="pt-0.5">{a.texto}</span>
          </div>
        ))}
      </div>
    </NotificacionesContext.Provider>
  )
}

// eslint-disable-next-line react-refresh/only-export-components
export const useNotificar = () => useContext(NotificacionesContext)
