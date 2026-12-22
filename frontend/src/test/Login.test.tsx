import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import { AuthProvider } from '../auth/AuthContext'
import { NotificacionesProvider } from '../components/Notificaciones'
import Login from '../pages/auth/Login'

vi.mock('../robi/Robi', () => ({ Robi: () => null }))

describe('Login', () => {
  it('muestra los errores junto a cada campo si se envía vacío', async () => {
    render(<AuthProvider><NotificacionesProvider><MemoryRouter><Login /></MemoryRouter></NotificacionesProvider></AuthProvider>)
    await userEvent.click(screen.getByRole('button', { name: 'Entrar al mundo' }))
    expect(await screen.findByText('Ingresa tu correo.')).toBeInTheDocument()
    expect(screen.getByText('Ingresa tu contraseña.')).toBeInTheDocument()
    expect(screen.getByLabelText('Correo del colegio')).toHaveAttribute('aria-invalid', 'true')
  })
})
