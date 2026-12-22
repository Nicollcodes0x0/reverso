import { Component, type ReactNode } from 'react'
import { Robi } from '../robi/Robi'

/** Página de error propia (500): se muestra si la interfaz falla de forma inesperada. */
export function PaginaError() {
  return (
    <div data-tema="oscuro" className="cielo grid min-h-dvh place-items-center px-4 text-white">
      <main className="flex max-w-md flex-col items-center text-center">
        <Robi animo="confundido" className="size-36" />
        <p className="mt-4 font-titulo text-6xl font-bold text-coral">500</p>
        <h1 className="mt-2 text-2xl font-bold">Algo se desconfiguró</h1>
        <p className="mt-2 text-texto-2">Ocurrió un error inesperado. Ya quedó registrado; intenta nuevamente en unos minutos.</p>
        <a href="/" className="mt-6 inline-flex min-h-12 items-center rounded-md bg-violeta px-5 font-titulo font-semibold">Volver al inicio</a>
      </main>
    </div>
  )
}

export class LimiteErrores extends Component<{ children: ReactNode }, { error: boolean }> {
  state = { error: false }
  static getDerivedStateFromError() { return { error: true } }
  componentDidCatch(error: unknown) { console.error('Error no controlado en la interfaz', error) }
  render() { return this.state.error ? <PaginaError /> : this.props.children }
}
