import type { MisionDisponible } from '../../api/tipos'

/** Progreso del robot: un nivel por misión completada y energía = % de misiones completadas. */
export function progresoRobi(misiones: MisionDisponible[]) {
  const completadas = misiones.filter((m) => m.miEstado === 'COMPLETADA').length
  return { completadas, nivel: completadas + 1, energia: misiones.length ? (completadas / misiones.length) * 100 : 0 }
}
