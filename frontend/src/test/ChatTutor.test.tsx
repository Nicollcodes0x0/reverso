import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from '../api/cliente'
import { estudianteApi, iaApi } from '../api/servicios'
import type { Conversacion } from '../api/tipos'
import { ChatTutor } from '../pages/estudiante/ChatTutor'

const vacia: Conversacion = { id: null, misionId: 1, mision: 'Mochila', estudiante: 'Ana', alerta: false, actualizadaEn: null, mensajes: [] }

describe('ChatTutor', () => {
  beforeEach(() => {
    vi.restoreAllMocks()
    vi.spyOn(iaApi, 'estado').mockResolvedValue({ plan: 'GRATIS', usadasHoy: 1, limiteDiario: 15, proveedor: 'IA local' })
    vi.spyOn(estudianteApi, 'tutor').mockResolvedValue(vacia)
  })

  it('avisa que es una IA y muestra la respuesta del tutor', async () => {
    vi.spyOn(estudianteApi, 'escribirTutor').mockResolvedValue({
      ...vacia, mensajes: [
        { autor: 'ESTUDIANTE', texto: 'no entiendo', origen: null, fecha: '2026-12-22T10:00:00Z' },
        { autor: 'TUTOR', texto: '¿Qué parte del precio es el 20 %?', origen: 'IA_LOCAL', fecha: '2026-12-22T10:00:02Z' },
      ],
    })
    render(<ChatTutor misionId={1} />)
    expect(screen.getByText(/Es una inteligencia artificial y puede equivocarse/)).toBeInTheDocument()
    await userEvent.type(await screen.findByLabelText('Tu mensaje para el tutor'), 'no entiendo')
    await userEvent.click(screen.getByRole('button', { name: 'Enviar' }))
    expect(await screen.findByText('¿Qué parte del precio es el 20 %?')).toBeInTheDocument()
  })

  it('si el servidor rechaza el mensaje, muestra el motivo y conserva el texto', async () => {
    vi.spyOn(estudianteApi, 'escribirTutor').mockRejectedValue(new ApiError(503, 'Esta función no está disponible en este momento.'))
    render(<ChatTutor misionId={1} />)
    const campo = await screen.findByLabelText('Tu mensaje para el tutor')
    await userEvent.type(campo, 'ayuda porfa')
    await userEvent.click(screen.getByRole('button', { name: 'Enviar' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('no está disponible')
    expect(campo).toHaveValue('ayuda porfa')
  })
})
