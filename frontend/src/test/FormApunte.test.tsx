import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../api/cliente'
import { FormApunte } from '../components/FormApunte'
import { NotificacionesProvider } from '../components/Notificaciones'

const asignaturas = [{ id: 1, codigo: 'MA', nombre: 'Matemática', color: '#000', icono: '➗' }]

describe('FormApunte', () => {
  it('muestra el error del servidor junto al campo, también si lo envía el docente', async () => {
    const alGuardar = vi.fn().mockRejectedValue(new ApiError(400, 'Revisa los campos', { 'apunte.titulo': 'No escribas correos aquí.' }))
    render(
      <NotificacionesProvider>
        <FormApunte apunte={null} asignaturas={asignaturas} estudiantes={[{ id: 7, nombre: 'Ana' }]} alGuardar={alGuardar} alCancelar={() => {}} />
      </NotificacionesProvider>,
    )
    await userEvent.click(screen.getByRole('button', { name: 'Crear apunte' }))
    expect(await screen.findByText('Elige un estudiante.')).toBeInTheDocument()
    expect(alGuardar).not.toHaveBeenCalled()

    await userEvent.selectOptions(screen.getByLabelText('Estudiante'), '7')
    await userEvent.type(screen.getByLabelText('Título'), 'ana@correo.cl')
    await userEvent.type(screen.getByLabelText('Contenido'), 'Un contenido cualquiera')
    await userEvent.click(screen.getByRole('button', { name: 'Crear apunte' }))
    expect(await screen.findByText('No escribas correos aquí.')).toBeInTheDocument()
    expect(alGuardar).toHaveBeenCalledWith(expect.objectContaining({ titulo: 'ana@correo.cl' }), 7)
  })
})
