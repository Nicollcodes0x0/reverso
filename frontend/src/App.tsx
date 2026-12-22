import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, inicioDe, useAuth } from './auth/AuthContext'
import { RutaProtegida } from './auth/RutaProtegida'
import { NotificacionesProvider } from './components/Notificaciones'
import { Cargando } from './components/ui'
import { LayoutDocente } from './layouts/LayoutDocente'
import { LayoutEstudiante } from './layouts/LayoutEstudiante'
import { LimiteErrores, PaginaError } from './pages/ErrorServidor'

// Cada página se carga solo cuando se visita (code splitting).
const Login = lazy(() => import('./pages/auth/Login'))
const Registro = lazy(() => import('./pages/auth/Registro'))
const PanelDocente = lazy(() => import('./pages/docente/PanelDocente'))
const ListaMisiones = lazy(() => import('./pages/docente/ListaMisiones'))
const FormMision = lazy(() => import('./pages/docente/FormMision'))
const DetalleMision = lazy(() => import('./pages/docente/DetalleMision'))
const Papelera = lazy(() => import('./pages/docente/Papelera'))
const CursoDocente = lazy(() => import('./pages/docente/CursoDocente'))
const Cursos = lazy(() => import('./pages/docente/Cursos'))
const DetalleCurso = lazy(() => import('./pages/docente/DetalleCurso'))
const Cuadernos = lazy(() => import('./pages/docente/Cuadernos'))
const Historial = lazy(() => import('./pages/docente/Historial'))
const AsistenteIA = lazy(() => import('./pages/docente/AsistenteIA'))
const Cuaderno = lazy(() => import('./pages/estudiante/Cuaderno'))
const Mundo = lazy(() => import('./pages/estudiante/Mundo'))
const MisionesEstudiante = lazy(() => import('./pages/estudiante/MisionesEstudiante'))
const Logros = lazy(() => import('./pages/estudiante/Logros'))
const MisionEstudiante = lazy(() => import('./pages/estudiante/MisionEstudiante'))
const LugarPagina = lazy(() => import('./pages/estudiante/Lugar'))
const ElegirRobot = lazy(() => import('./pages/estudiante/ElegirRobot'))
const NoEncontrada = lazy(() => import('./pages/NoEncontrada'))

function Inicio() {
  const { usuario } = useAuth()
  return <Navigate to={usuario ? inicioDe(usuario) : '/login'} replace />
}

export default function App() {
  return (
    <LimiteErrores>
      <AuthProvider>
        <NotificacionesProvider>
          <BrowserRouter>
            <Suspense fallback={<Cargando />}>
              <Routes>
                <Route path="/" element={<Inicio />} />
                <Route path="/login" element={<Login />} />
                <Route path="/registro" element={<Registro />} />

                <Route element={<RutaProtegida rol="DOCENTE" />}>
                  <Route path="/docente" element={<LayoutDocente />}>
                    <Route index element={<PanelDocente />} />
                    <Route path="misiones" element={<ListaMisiones />} />
                    <Route path="misiones/nueva" element={<FormMision />} />
                    <Route path="misiones/:id" element={<DetalleMision />} />
                    <Route path="misiones/:id/editar" element={<FormMision />} />
                    <Route path="cursos" element={<Cursos />} />
                    <Route path="cursos/:id" element={<DetalleCurso />} />
                    <Route path="cuadernos" element={<Cuadernos />} />
                    <Route path="ia" element={<AsistenteIA />} />
                    <Route path="resumen" element={<CursoDocente />} />
                    <Route path="historial" element={<Historial />} />
                    <Route path="papelera" element={<Papelera />} />
                  </Route>
                </Route>

                <Route element={<RutaProtegida rol="ESTUDIANTE" />}>
                  <Route path="/estudiante" element={<LayoutEstudiante />}>
                    <Route index element={<Mundo />} />
                    <Route path="misiones" element={<MisionesEstudiante />} />
                    <Route path="cuaderno" element={<Cuaderno />} />
                    <Route path="logros" element={<Logros />} />
                    <Route path="robot" element={<ElegirRobot />} />
                  </Route>
                  <Route path="/estudiante/lugar/:clave" element={<LayoutEstudiante conNavegacion={false} />}>
                    <Route index element={<LugarPagina />} />
                  </Route>
                  <Route path="/estudiante/misiones/:id" element={<LayoutEstudiante conNavegacion={false} />}>
                    <Route index element={<MisionEstudiante />} />
                  </Route>
                </Route>

                <Route path="/error" element={<PaginaError />} />
                <Route path="*" element={<NoEncontrada />} />
              </Routes>
            </Suspense>
          </BrowserRouter>
        </NotificacionesProvider>
      </AuthProvider>
    </LimiteErrores>
  )
}
