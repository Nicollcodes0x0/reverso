import { createContext, useContext, type ReactNode } from 'react'
import type { Companero, PerfilEstudiante, Tratamiento } from '../api/tipos'

/** Datos del robot del estudiante que usan todas las pantallas del mundo. */
export interface DatosCompanero {
  tipo: Companero
  nombre: string
  tratamiento: Tratamiento
  /** Artículo para frases: «a Robi», «a ella», «a él». */
  pronombre: string
  recargar: () => void
}

const POR_DEFECTO: DatosCompanero = { tipo: 'ROBI', nombre: 'Robi', tratamiento: 'EL', pronombre: 'él', recargar: () => {} }

const Contexto = createContext<DatosCompanero>(POR_DEFECTO)

export function datosDe(perfil: PerfilEstudiante | null, recargar: () => void): DatosCompanero {
  if (!perfil?.companero) return { ...POR_DEFECTO, recargar }
  const nombre = perfil.nombreCompanero ?? (perfil.companero === 'RUBI' ? 'Rubí' : 'Robi')
  const tratamiento = perfil.tratamiento ?? 'NOMBRE'
  const pronombre = tratamiento === 'ELLA' ? 'ella' : tratamiento === 'EL' ? 'él' : nombre
  return { tipo: perfil.companero, nombre, tratamiento, pronombre, recargar }
}

export function CompaneroProvider({ valor, children }: { valor: DatosCompanero; children: ReactNode }) {
  return <Contexto.Provider value={valor}>{children}</Contexto.Provider>
}

/** El robot del estudiante (Robi por defecto, por ejemplo en las vistas del docente). */
export const useCompanero = () => useContext(Contexto)

/** Las misiones las escribe el docente nombrando a "Robi"; si el estudiante eligió otro robot o nombre, se lo cambiamos al mostrar. */
export function personalizar(texto: string, nombre: string): string {
  return nombre === 'Robi' ? texto : texto.replace(/\bRobi\b/g, nombre)
}
