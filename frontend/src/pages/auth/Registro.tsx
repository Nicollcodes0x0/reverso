import { useForm } from 'react-hook-form'
import { Navigate, useNavigate } from 'react-router-dom'
import { authApi } from '../../api/servicios'
import type { Rol } from '../../api/tipos'
import { inicioDe, useAuth } from '../../auth/AuthContext'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, BotonLink, Campo } from '../../components/ui'
import { LayoutAuth } from '../../layouts/LayoutAuth'
import { aplicarErroresServidor } from '../../utils/formato'

interface Datos { nombre: string; email: string; password: string; rol: Rol; codigoCurso: string }

const ROLES: { valor: Rol; titulo: string; icono: string }[] = [
  { valor: 'ESTUDIANTE', titulo: 'Soy estudiante', icono: '🎒' },
  { valor: 'DOCENTE', titulo: 'Soy docente', icono: '🍎' },
]

export default function Registro() {
  const { usuario, iniciar } = useAuth()
  const notificar = useNotificar()
  const navegar = useNavigate()
  const { register, handleSubmit, watch, setError, formState: { errors, isSubmitting } } =
    useForm<Datos>({ defaultValues: { rol: 'ESTUDIANTE' } })
  const rol = watch('rol')

  if (usuario) return <Navigate to={inicioDe(usuario)} replace />

  const enviar = async (datos: Datos) => {
    try {
      const r = await authApi.registro({ ...datos, codigoCurso: datos.rol === 'ESTUDIANTE' ? datos.codigoCurso : undefined })
      iniciar(r)
      notificar('exito', 'Cuenta creada. ¡Bienvenida o bienvenido a REVERSO!')
      navegar(inicioDe(r.usuario), { replace: true })
    } catch (e) {
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }

  return (
    <LayoutAuth titulo="¡Crea tu cuenta!" subtitulo="Elige tu rol y únete a tu curso.">
      <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-3.5">
        <fieldset>
          <legend className="sr-only">Rol</legend>
          <div className="grid grid-cols-2 gap-2.5">
            {ROLES.map((r) => (
              <label key={r.valor} className={`flex min-h-[52px] cursor-pointer items-center justify-center gap-2 rounded-[14px] border-2 px-3 font-titulo text-[15px] font-semibold transition has-[:focus-visible]:ring-3 has-[:focus-visible]:ring-cian ${rol === r.valor ? 'border-violeta bg-violeta text-white shadow-brillo' : 'border-borde bg-superficie text-texto-2 hover:border-violeta-claro'}`}>
                <input type="radio" value={r.valor} className="sr-only" {...register('rol')} />
                <span aria-hidden>{r.icono}</span>{r.titulo}
              </label>
            ))}
          </div>
        </fieldset>
        <Campo etiqueta="Nombre completo" autoComplete="name" error={errors.nombre?.message}
          {...register('nombre', { required: 'Ingresa tu nombre.', minLength: { value: 2, message: 'Debe tener al menos 2 caracteres.' }, maxLength: { value: 80, message: 'Máximo 80 caracteres.' } })} />
        <Campo etiqueta="Correo del colegio" type="email" autoComplete="email" placeholder="nombre@colegio.cl" error={errors.email?.message}
          {...register('email', { required: 'Ingresa tu correo.', pattern: { value: /^\S+@\S+\.\S+$/, message: 'Ingresa un correo válido.' } })} />
        <Campo etiqueta="Contraseña" type="password" autoComplete="new-password" error={errors.password?.message}
          ayuda="Mínimo 8 caracteres, con al menos una letra y un número."
          {...register('password', {
            required: 'Crea una contraseña.',
            minLength: { value: 8, message: 'Debe tener al menos 8 caracteres.' },
            validate: (v) => (/[A-Za-z]/.test(v) && /\d/.test(v)) || 'Debe tener al menos una letra y un número.',
          })} />
        {rol === 'ESTUDIANTE' && (
          <Campo etiqueta="Código del curso (te lo da tu profe)" placeholder="Ej: 7B-2026" autoComplete="off" error={errors.codigoCurso?.message}
            {...register('codigoCurso', { validate: (v) => rol !== 'ESTUDIANTE' || !!v?.trim() || 'Ingresa el código de tu curso.' })} />
        )}
        <Boton type="submit" cargando={isSubmitting} className="mt-2">Crear cuenta</Boton>
        <BotonLink to="/login" variante="secundario">Ya tengo cuenta</BotonLink>
      </form>
    </LayoutAuth>
  )
}
