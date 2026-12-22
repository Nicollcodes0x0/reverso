import { Navigate, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { estudianteApi } from '../api/servicios'
import { useAuth } from '../auth/AuthContext'
import { Cargando } from '../components/ui'
import { CompaneroProvider, datosDe } from '../robi/companero'
import { useCarga } from '../utils/useCarga'

const ENLACES = [
  { a: '/estudiante', texto: 'Mundo', icono: '🌍', fin: true },
  { a: '/estudiante/misiones', texto: 'Misiones', icono: '🚩', fin: true },
  { a: '/estudiante/cuaderno', texto: 'Cuaderno', icono: '📓', fin: true },
  { a: '/estudiante/logros', texto: 'Logros', icono: '🏆', fin: true },
  { a: '/estudiante/robot', texto: 'Mi robot', icono: '🤖', fin: true },
]

/**
 * Layout del estudiante (E4 del Figma): mundo nocturno con navegación lateral en escritorio
 * y barra inferior en el teléfono. Carga el robot elegido (Robi o Rubí) para todas las pantallas;
 * si el estudiante aún no elige, lo lleva primero a «Elige a tu robot» (E29).
 */
export function LayoutEstudiante({ conNavegacion = true }: { conNavegacion?: boolean }) {
  const { cerrar } = useAuth()
  const navegar = useNavigate()
  const { pathname } = useLocation()
  const { datos: perfil, cargando, recargar } = useCarga(estudianteApi.perfil, [])
  const salir = () => { cerrar(); navegar('/login') }
  const item = ({ isActive }: { isActive: boolean }) =>
    `flex flex-col items-center justify-center gap-1 rounded-[16px] text-[11px] font-semibold transition sm:text-[12px] ${isActive ? 'bg-superficie-2 text-cian' : 'text-texto-2 hover:text-white'}`

  if (cargando && !perfil) return <div data-tema="oscuro" className="cielo min-h-dvh text-white"><Cargando /></div>
  if (perfil && !perfil.companero && pathname !== '/estudiante/robot') return <Navigate to="/estudiante/robot" replace />

  return (
    <CompaneroProvider valor={datosDe(perfil, recargar)}>
      <div data-tema="oscuro" className="cielo min-h-dvh text-white">
        <a href="#contenido" className="sr-only focus:not-sr-only focus:absolute focus:left-4 focus:top-4 focus:z-50 focus:rounded-sm focus:bg-superficie focus:p-3">Saltar al contenido</a>
        {conNavegacion && (
          <>
            <nav aria-label="Principal" className="fixed inset-y-0 left-0 z-40 hidden w-24 flex-col items-center gap-2 border-r border-borde/60 bg-noche/95 py-6 lg:flex">
              <span aria-hidden className="mb-6 font-titulo text-3xl font-bold text-cian">R</span>
              {ENLACES.map((e) => (
                <NavLink key={e.a} to={e.a} end={e.fin} className={(p) => `${item(p)} h-16 w-[72px]`}>
                  <span aria-hidden className="text-xl leading-none">{e.icono}</span>{e.texto}
                </NavLink>
              ))}
              <button onClick={salir} className="mt-auto flex h-16 w-[72px] flex-col items-center justify-center gap-1 rounded-[16px] text-[12px] font-semibold text-texto-2 hover:text-white">
                <span aria-hidden className="text-xl leading-none">🚪</span>Salir
              </button>
            </nav>
            <nav aria-label="Principal" className="fixed inset-x-0 bottom-0 z-40 grid grid-cols-6 gap-1 border-t border-borde/60 bg-noche/95 px-0.5 pb-[max(0.5rem,env(safe-area-inset-bottom))] pt-2 backdrop-blur lg:hidden">
              {ENLACES.map((e) => (
                <NavLink key={e.a} to={e.a} end={e.fin} className={(p) => `${item(p)} min-h-14`}>
                  <span aria-hidden className="text-lg leading-none">{e.icono}</span>{e.texto}
                </NavLink>
              ))}
              <button onClick={salir} className="flex min-h-14 flex-col items-center justify-center gap-1 rounded-[16px] text-[11px] font-semibold text-texto-2 sm:text-[12px]">
                <span aria-hidden className="text-lg leading-none">🚪</span>Salir
              </button>
            </nav>
          </>
        )}
        <main id="contenido" className={conNavegacion ? 'pb-24 lg:pb-0 lg:pl-24' : ''}>
          <Outlet />
        </main>
      </div>
    </CompaneroProvider>
  )
}
