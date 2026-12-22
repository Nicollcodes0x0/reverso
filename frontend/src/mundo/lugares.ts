// Lugares del mundo de REVERSO (Figma: E4, W1–W4, E17–E20, E33). Solo presentación:
// a qué lugar va cada misión se decide por su asignatura.
import type { MisionDisponible } from '../api/tipos'
import araucania from '../assets/arte/mundo/araucania.webp'
import atacama from '../assets/arte/mundo/atacama.webp'
import feria from '../assets/arte/mundo/feria.webp'
import patagonia from '../assets/arte/mundo/patagonia.webp'
import valparaiso from '../assets/arte/mundo/valparaiso.webp'
import alpi from '../assets/arte/personajes/alpi.webp'
import chispa from '../assets/arte/personajes/chispa.webp'
import condor from '../assets/arte/personajes/condor.webp'
import huemi from '../assets/arte/personajes/huemi.webp'
import pancho from '../assets/arte/personajes/pancho.webp'

export type ClaveLugar = 'valparaiso' | 'feria' | 'atacama' | 'araucania' | 'patagonia'

export interface Personaje {
  nombre: string
  quien: string
  imagen: string
  color: string
  /** Ánimo mientras tiene misiones pendientes y cuando ya lo ayudaste (como en E17: «Alpi está enojada» → «Alpi se calma»). */
  animo: { pendiente: string; ayudado: string }
  saludo: string
  gracias: string
  /** Posición en la escena (% del escenario) y tamaño relativo. */
  x: number
  y: number
  alto: number
}

export interface Lugar {
  clave: ClaveLugar
  nombre: string
  region: string
  escena: string
  sonido: string
  asignaturas: string[]
  /** Posición del lugar sobre el mapa de islas (% del mapa). */
  mapa: { x: number; y: number }
  personaje: Personaje
}

export const LUGARES: Lugar[] = [
  {
    clave: 'valparaiso', nombre: 'Cerro Alegre', region: 'Valparaíso', escena: valparaiso, sonido: 'Gaviotas y organillo',
    asignaturas: ['HI', 'LE', 'IN', 'DA'], mapa: { x: 62, y: 10 },
    personaje: {
      nombre: 'Chispa', quien: 'la gati-bot', imagen: chispa, color: '#2EE6D6',
      animo: { pendiente: '😺 Chispa tiene preguntas', ayudado: '😻 Chispa ronronea feliz' },
      saludo: '¡Miau! En el cerro todos cuentan historias, bailan cueca y escriben cartas. ¿Me ayudas a entenderlas?',
      gracias: '¡Gracias! Ahora le cuento todo a los gatos del puerto.', x: 74, y: 66, alto: 24,
    },
  },
  {
    clave: 'feria', nombre: 'La Feria', region: 'Isla de la Feria', escena: feria, sonido: 'Pregones y risas',
    asignaturas: ['MA'], mapa: { x: 44, y: 36 },
    personaje: {
      nombre: 'Don Pancho', quien: 'el feriante', imagen: pancho, color: '#A996FF',
      animo: { pendiente: '😟 Don Pancho está preocupado', ayudado: '😄 Don Pancho sonríe' },
      saludo: '¡Ay, mijito! Los precios cambian todo el día: descuentos, IVA, ofertas… Ayúdame a que no me engañen.',
      gracias: '¡Gracias! Ahora los precios de mi puesto están perfectos.', x: 70, y: 72, alto: 30,
    },
  },
  {
    clave: 'atacama', nombre: 'Desierto de Atacama', region: 'Mundo 1 · Norte Grande', escena: atacama, sonido: 'Viento y charango suave',
    asignaturas: ['CN', 'TE'], mapa: { x: 13, y: 17 },
    personaje: {
      nombre: 'Alpi', quien: 'la alpaca', imagen: alpi, color: '#FF7A93',
      animo: { pendiente: '😠 Alpi está enojada', ayudado: '😌 Alpi se calma' },
      saludo: '¡Uf! En el observatorio hacen experimentos y no entiendo nada. ¿Me enseñas a hacerlo paso a paso?',
      gracias: '¡Ahora sí entiendo! Te tejo una manta de lana.', x: 72, y: 68, alto: 30,
    },
  },
  {
    clave: 'araucania', nombre: 'Bosque de araucarias', region: 'Mundo 3 · Araucanía', escena: araucania, sonido: 'Pájaros y río',
    asignaturas: ['EF', 'MU'], mapa: { x: 54, y: 66 },
    personaje: {
      nombre: 'Huemi', quien: 'el huemul', imagen: huemi, color: '#FFB3C7',
      animo: { pendiente: '🥺 Huemi está tímido', ayudado: '🤗 Huemi da saltitos' },
      saludo: 'Ho-hola… Quiero correr y hacer música en el bosque, pero no sé en qué orden hacer las cosas.',
      gracias: '¡Lo logré! Ahora corro sin cansarme y el bosque suena lindo.', x: 76, y: 66, alto: 32,
    },
  },
  {
    clave: 'patagonia', nombre: 'Torres del Paine', region: 'Mundo 4 · Patagonia', escena: patagonia, sonido: 'Viento y hielo',
    asignaturas: ['AR'], mapa: { x: 50, y: 92 },
    personaje: {
      nombre: 'Tata Cóndor', quien: 'el sabio', imagen: condor, color: '#FFD23F',
      animo: { pendiente: '🧐 Tata Cóndor te observa', ayudado: '🦅 Tata Cóndor está orgulloso' },
      saludo: 'Llegaste lejos. Mira la aurora: tiene todos los colores del mundo. ¿Me enseñas a mezclarlos?',
      gracias: 'Volaste alto. Ahora la aurora tiene tus colores.', x: 70, y: 64, alto: 30,
    },
  },
]

/** Lugar al que pertenece una misión según su asignatura (lo que no calza va a la Patagonia). */
export function lugarDe(m: Pick<MisionDisponible, 'asignatura'>): Lugar {
  return LUGARES.find((l) => l.asignaturas.includes(m.asignatura.codigo)) ?? LUGARES[LUGARES.length - 1]
}

export const buscarLugar = (clave: string | undefined) => LUGARES.find((l) => l.clave === clave)

const CLAVE_POSICION = 'reverso.lugar'

/** Dónde quedó el robot en el mapa (comodidad del navegador, no es un dato del curso). */
export function lugarGuardado(): ClaveLugar {
  try {
    const v = localStorage.getItem(CLAVE_POSICION)
    return buscarLugar(v ?? undefined)?.clave ?? 'feria'
  } catch {
    return 'feria'
  }
}

export function guardarLugar(clave: ClaveLugar) {
  try { localStorage.setItem(CLAVE_POSICION, clave) } catch { /* sin almacenamiento: no pasa nada */ }
}
