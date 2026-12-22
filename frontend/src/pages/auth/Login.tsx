import { useForm } from 'react-hook-form'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { authApi } from '../../api/servicios'
import { inicioDe, useAuth } from '../../auth/AuthContext'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, BotonLink, Campo } from '../../components/ui'
import { LayoutAuth } from '../../layouts/LayoutAuth'
import { aplicarErroresServidor } from '../../utils/formato'

interface Datos { email: string; password: string }

export default function Login() {
  const { usuario, iniciar } = useAuth()
  const notificar = useNotificar()
  const navegar = useNavigate()
  const desde = (useLocation().state as { desde?: string } | null)?.desde
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<Datos>()

  if (usuario) return <Navigate to={inicioDe(usuario)} replace />

  const enviar = async (datos: Datos) => {
    try {
      const r = await authApi.login(datos.email, datos.password)
      iniciar(r)
      notificar('exito', `¡Hola, ${r.usuario.nombre.split(' ')[0]}!`)
      navegar(desde && desde.startsWith(inicioDe(r.usuario)) ? desde : inicioDe(r.usuario), { replace: true })
    } catch (e) {
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }

  return (
    <LayoutAuth titulo="¡Robi te estaba esperando!" subtitulo="Entra para seguir tu aventura.">
      <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-4">
        <Campo etiqueta="Correo del colegio" type="email" autoComplete="email" placeholder="nombre@colegio.cl" error={errors.email?.message}
          {...register('email', { required: 'Ingresa tu correo.', pattern: { value: /^\S+@\S+\.\S+$/, message: 'Ingresa un correo válido.' } })} />
        <Campo etiqueta="Contraseña" type="password" autoComplete="current-password" error={errors.password?.message}
          {...register('password', { required: 'Ingresa tu contraseña.' })} />
        <Boton type="submit" cargando={isSubmitting} className="mt-4">Entrar al mundo</Boton>
        <BotonLink to="/registro" variante="secundario">Crear cuenta nueva</BotonLink>
      </form>
    </LayoutAuth>
  )
}
