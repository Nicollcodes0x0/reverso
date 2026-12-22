import { useAuth, inicioDe } from '../auth/AuthContext'
import { BotonLink } from '../components/ui'
import { Robi } from '../robi/Robi'

/** Página 404 propia (caso 8 de la pauta). */
export default function NoEncontrada() {
  const { usuario } = useAuth()
  return (
    <div data-tema="oscuro" className="cielo grid min-h-dvh place-items-center px-4 text-white">
      <main className="flex max-w-md flex-col items-center text-center">
        <Robi animo="confundido" className="size-36" />
        <p className="mt-4 font-titulo text-6xl font-bold text-violeta-claro">404</p>
        <h1 className="mt-2 text-2xl font-bold">Robi buscó por todo el mapa y no encontró esta página</h1>
        <p className="mt-2 text-texto-2">Puede que el enlace esté mal escrito o que la página ya no exista.</p>
        <BotonLink to={usuario ? inicioDe(usuario) : '/login'} className="mt-6">Volver al inicio</BotonLink>
      </main>
    </div>
  )
}
