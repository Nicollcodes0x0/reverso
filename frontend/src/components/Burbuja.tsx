import type { MensajeTutor } from '../api/tipos'

/** Un mensaje de la conversación con el tutor. Siempre dice si la respuesta viene de una IA. */
export function Burbuja({ mensaje, propio = true }: { mensaje: MensajeTutor; propio?: boolean }) {
  const estudiante = mensaje.autor === 'ESTUDIANTE'
  const quien = estudiante ? (propio ? 'Tú' : 'Estudiante') : mensaje.origen === 'GUIA' ? 'Pregunta guía (sin IA)' : 'Tutor IA'
  return (
    <li className={`aparece max-w-[88%] rounded-[18px] px-3.5 py-2.5 text-[15px] leading-snug ${estudiante
      ? 'self-end rounded-br-[6px] bg-violeta text-white'
      : 'self-start rounded-bl-[6px] bg-docente-fondo text-oscuro oscuro:bg-superficie-2 oscuro:text-white'}`}>
      <p className={`text-[12px] font-semibold ${estudiante ? 'text-white/85' : 'text-violeta oscuro:text-cian'}`}>{quien}</p>
      <p className="whitespace-pre-line break-words">{mensaje.texto}</p>
    </li>
  )
}
