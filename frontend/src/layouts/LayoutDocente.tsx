import { useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { Logo } from '../components/Logo'

const ENLACES = [
  { a: '/docente', texto: 'Panel', icono: '🏠', fin: true },
  { a: '/docente/misiones', texto: 'Misiones', icono: '🚩', fin: false },
  { a: '/docente/cursos', texto: 'Cursos', icono: '🏫', fin: false },
  { a: '/docente/cuadernos', texto: 'Cuadernos', icono: '📓', fin: false },
  { a: '/docente/ia', texto: 'Asistente IA', icono: '✨', fin: false },
  { a: '/docente/resumen', texto: 'Resultados', icono: '📊', fin: false },
  { a: '/docente/historial', texto: 'Historial', icono: '🕘', fin: false },
  { a: '/docente/papelera', texto: 'Papelera', icono: '🗑️', fin: false },
]
/** En el teléfono caben cuatro; el resto va en «Más». */
const EN_BARRA = 4

/**
 * Layout del docente (D1–D6 del Figma): tema claro, barra lateral blanca en escritorio
 * y barra de pestañas inferior en el teléfono.
 */
export function LayoutDocente() {
  const { usuario, cerrar } = useAuth()
  const navegar = useNavigate()
  const [mas, setMas] = useState(false)
  const { pathname } = useLocation()
  const enMas = ENLACES.slice(EN_BARRA).some((e) => pathname.startsWith(e.a))
  const salir = () => { cerrar(); navegar('/login') }

  return (
    <div className="min-h-dvh bg-docente-fondo text-oscuro">
      <a href="#contenido" className="sr-only focus:not-sr-only focus:absolute focus:left-4 focus:top-4 focus:z-50 focus:rounded-sm focus:bg-white focus:p-3">Saltar al contenido</a>

      {/* Barra lateral (escritorio) */}
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-60 flex-col border-r border-docente-borde bg-white overflow-y-auto px-4 py-8 lg:flex">
        <Link to="/docente" aria-label="REVERSO, ir al panel" className="px-2"><Logo docente /></Link>
        <nav aria-label="Principal" className="mb-6 mt-8 flex flex-col gap-1">
          {ENLACES.map((e) => (
            <NavLink key={e.a} to={e.a} end={e.fin}
              className={({ isActive }) => `flex min-h-12 items-center gap-3 rounded-[14px] px-3 text-[15px] font-medium transition ${isActive ? 'bg-violeta-suave text-violeta-oscuro' : 'text-oscuro-2 hover:bg-docente-fondo hover:text-oscuro'}`}>
              <span aria-hidden className="w-5 text-center text-base">{e.icono}</span>{e.texto}
            </NavLink>
          ))}
        </nav>
        <div className="mt-auto shrink-0 rounded-[16px] bg-docente-fondo p-3">
          <p className="text-[13px] text-oscuro-2">Sesión de</p>
          <p className="truncate font-semibold">{usuario?.nombre}</p>
          <button onClick={salir} className="mt-1 min-h-10 text-sm font-semibold text-violeta hover:underline">Cerrar sesión</button>
        </div>
      </aside>

      {/* Encabezado (teléfono y tablet) */}
      <header className="sticky top-0 z-30 flex items-center justify-between border-b border-docente-borde bg-white/95 px-4 py-3 backdrop-blur lg:hidden">
        <Link to="/docente" aria-label="REVERSO, ir al panel"><Logo docente /></Link>
        <button onClick={salir} className="min-h-11 rounded-full px-3 text-sm font-semibold text-violeta hover:bg-violeta-suave">Salir</button>
      </header>

      <div className="lg:pl-60">
        <main id="contenido" className="mx-auto max-w-[1100px] px-4 pb-28 pt-6 sm:px-6 lg:px-10 lg:pb-12 lg:pt-10">
          <Outlet />
        </main>
      </div>

      {/* Pestañas inferiores (teléfono y tablet) */}
      {mas && (
        <>
          <button aria-label="Cerrar menú" className="fixed inset-0 z-20 bg-oscuro/40 lg:hidden" onClick={() => setMas(false)} />
          <div id="menu-mas" className="aparece fixed inset-x-3 bottom-[88px] z-30 grid grid-cols-2 gap-2 rounded-[24px] bg-white p-3 shadow-elevada lg:hidden">
            {ENLACES.slice(EN_BARRA).map((e) => (
              <NavLink key={e.a} to={e.a} onClick={() => setMas(false)}
                className={({ isActive }) => `flex min-h-14 items-center gap-3 rounded-[14px] px-3 text-[15px] font-semibold ${isActive ? 'bg-violeta-suave text-violeta-oscuro' : 'text-oscuro-2'}`}>
                <span aria-hidden className="text-lg">{e.icono}</span>{e.texto}
              </NavLink>
            ))}
          </div>
        </>
      )}
      <nav aria-label="Principal" className="fixed inset-x-0 bottom-0 z-30 grid grid-cols-5 gap-1 border-t border-docente-borde bg-white px-2 pb-[max(0.5rem,env(safe-area-inset-bottom))] pt-2 lg:hidden">
        {ENLACES.slice(0, EN_BARRA).map((e) => (
          <NavLink key={e.a} to={e.a} end={e.fin} onClick={() => setMas(false)}
            className={({ isActive }) => `flex min-h-14 flex-col items-center justify-center gap-0.5 rounded-[14px] text-[11px] font-semibold ${isActive ? 'bg-violeta-suave text-violeta-oscuro' : 'text-oscuro-2'}`}>
            <span aria-hidden className="text-lg leading-none">{e.icono}</span>{e.texto}
          </NavLink>
        ))}
        <button type="button" aria-expanded={mas} aria-controls="menu-mas" onClick={() => setMas((v) => !v)}
          className={`flex min-h-14 flex-col items-center justify-center gap-0.5 rounded-[14px] text-[12px] font-semibold ${mas || enMas ? 'bg-violeta-suave text-violeta-oscuro' : 'text-oscuro-2'}`}>
          <span aria-hidden className="text-lg leading-none">☰</span>Más
        </button>
      </nav>
    </div>
  )
}
