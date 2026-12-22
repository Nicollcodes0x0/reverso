import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../api/cliente'
import { aplicarErroresServidor, describirOperando } from '../utils/formato'
import { aEditable, operando } from '../pages/estudiante/pasos'

describe('aplicarErroresServidor', () => {
  it('lleva cada error del backend a su campo en React Hook Form', () => {
    const setError = vi.fn()
    const mensaje = aplicarErroresServidor(
      new ApiError(422, 'Un descuento no puede ser mayor que 100 %.', { 'desafios[2].porcentaje': 'Máximo 100 %', titulo: 'Duplicado' }),
      setError,
    )
    expect(mensaje).toBe('Un descuento no puede ser mayor que 100 %.')
    expect(setError).toHaveBeenCalledWith('desafios.2.porcentaje', { type: 'server', message: 'Máximo 100 %' })
    expect(setError).toHaveBeenCalledWith('titulo', { type: 'server', message: 'Duplicado' })
  })
})

describe('operandos de los pasos', () => {
  it('convierte entre el formulario y el formato de la API', () => {
    expect(operando('numero', ' 100,5 ')).toBe('100.5')
    expect(operando('paso:2', '')).toBe('paso:2')
    expect(aEditable('DIVIDIR', 'paso:1', '100')).toEqual({ operacion: 'DIVIDIR', tipoA: 'paso:1', numeroA: '', tipoB: 'numero', numeroB: '100' })
    expect(describirOperando('paso:3')).toBe('resultado del paso 3')
  })
})
