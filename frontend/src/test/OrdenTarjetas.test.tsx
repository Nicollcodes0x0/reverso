import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it } from 'vitest'
import { OrdenTarjetas } from '../pages/estudiante/OrdenTarjetas'

const TARJETAS = [{ id: 1, texto: 'Trotar suave' }, { id: 2, texto: 'Estirar' }, { id: 3, texto: 'Tomar bebida energética' }]

function Prueba({ alCambiar }: { alCambiar: (o: number[]) => void }) {
  const [orden, setOrden] = useState<number[]>([])
  return <OrdenTarjetas tarjetas={TARJETAS} orden={orden} alCambiar={(o) => { setOrden(o); alCambiar(o) }} />
}

describe('OrdenTarjetas (misiones de secuencia)', () => {
  it('arma la secuencia eligiendo tarjetas y permite reordenarlas', async () => {
    let ultimo: number[] = []
    render(<Prueba alCambiar={(o) => { ultimo = o }} />)
    await userEvent.click(screen.getByRole('button', { name: '+ Estirar' }))
    await userEvent.click(screen.getByRole('button', { name: '+ Trotar suave' }))
    expect(ultimo).toEqual([2, 1])
    await userEvent.click(screen.getByRole('button', { name: 'Subir «Trotar suave»' }))
    expect(ultimo).toEqual([1, 2])
    await userEvent.click(screen.getByRole('button', { name: 'Quitar «Estirar»' }))
    expect(ultimo).toEqual([1])
    // La tarjeta quitada vuelve al banco de disponibles.
    expect(screen.getByRole('button', { name: '+ Estirar' })).toBeInTheDocument()
  })
})
