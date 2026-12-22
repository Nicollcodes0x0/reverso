import { describe, expect, it } from 'vitest'
import { LUGARES, buscarLugar, lugarDe } from '../mundo/lugares'
import { datosDe, personalizar } from '../robi/companero'

const conCodigo = (codigo: string) => ({ asignatura: { codigo } }) as Parameters<typeof lugarDe>[0]

describe('lugares del mundo', () => {
  it('cada asignatura tiene su lugar y su personaje', () => {
    expect(lugarDe(conCodigo('MA')).clave).toBe('feria')
    expect(lugarDe(conCodigo('EF')).personaje.nombre).toBe('Huemi')
    expect(lugarDe(conCodigo('AR')).clave).toBe('patagonia')
    expect(lugarDe(conCodigo('XX')).clave).toBe(LUGARES[LUGARES.length - 1].clave)
  })
  it('ninguna asignatura queda en dos lugares', () => {
    const todas = LUGARES.flatMap((l) => l.asignaturas)
    expect(new Set(todas).size).toBe(todas.length)
  })
  it('busca por clave y rechaza lugares que no existen', () => {
    expect(buscarLugar('atacama')?.nombre).toBeTruthy()
    expect(buscarLugar('narnia')).toBeUndefined()
  })
})

describe('el robot del estudiante', () => {
  it('sin perfil usa a Robi', () => {
    expect(datosDe(null, () => {}).nombre).toBe('Robi')
  })
  it('respeta el nombre y el trato elegidos', () => {
    const d = datosDe({ nombre: 'Ana', companero: 'RUBI', nombreCompanero: 'Estrella', tratamiento: 'ELLA' }, () => {})
    expect(d).toMatchObject({ tipo: 'RUBI', nombre: 'Estrella', pronombre: 'ella' })
  })
  it('cambia «Robi» por el nombre elegido en los textos del docente', () => {
    expect(personalizar('Robi quiere bailar cueca.', 'Rubí')).toBe('Rubí quiere bailar cueca.')
    expect(personalizar('Robinson y Robi', 'Rubí')).toBe('Robinson y Rubí')
  })
})
