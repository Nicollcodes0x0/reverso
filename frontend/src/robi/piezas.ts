// Piezas del arte de Robi y Rubí para animarlas como una marioneta 2D (sin 3D).
// Las coordenadas están en píxeles del dibujo original, de 520 de alto.
import robiPiernaI from '../assets/arte/personajes/robi-piernaI.webp'
import robiPiernaD from '../assets/arte/personajes/robi-piernaD.webp'
import robiTorso from '../assets/arte/personajes/robi-torso.webp'
import robiAntebrazoI from '../assets/arte/personajes/robi-antebrazoI.webp'
import robiAntebrazoD from '../assets/arte/personajes/robi-antebrazoD.webp'
import robiCabeza from '../assets/arte/personajes/robi-cabeza.webp'
import rubiColetaI from '../assets/arte/personajes/rubi-coletaI.webp'
import rubiColetaD from '../assets/arte/personajes/rubi-coletaD.webp'
import rubiPiernaI from '../assets/arte/personajes/rubi-piernaI.webp'
import rubiPiernaD from '../assets/arte/personajes/rubi-piernaD.webp'
import rubiTorso from '../assets/arte/personajes/rubi-torso.webp'
import rubiAntebrazoD from '../assets/arte/personajes/rubi-antebrazoD.webp'
import rubiCabeza from '../assets/arte/personajes/rubi-cabeza.webp'

export interface Pieza { clase: string; src: string; x: number; y: number; w: number; h: number }
export interface Marioneta {
  ancho: number
  /** De atrás hacia adelante. */
  piezas: Pieza[]
  ojos: { x: number; y: number; rx: number; ry: number; giro: number }[]
  parpado: string
  trazo: string
}

export const ALTO = 520
export const MARIONETA: Record<'ROBI' | 'RUBI', Marioneta> = {
  ROBI: {
    ancho: 329,
    piezas: [
      { clase: 'piernaI', src: robiPiernaI, x: 8, y: 344, w: 139, h: 176 },
      { clase: 'piernaD', src: robiPiernaD, x: 127, y: 345, w: 120, h: 164 },
      { clase: 'torso', src: robiTorso, x: 0, y: 197, w: 242, h: 179 },
      { clase: 'antebrazoI', src: robiAntebrazoI, x: 14, y: 288, w: 67, h: 98 },
      { clase: 'antebrazoD', src: robiAntebrazoD, x: 217, y: 133, w: 112, h: 140 },
      { clase: 'cabeza', src: robiCabeza, x: 2, y: 0, w: 241, h: 212 },
    ],
    ojos: [{ x: 97, y: 153, rx: 26, ry: 28, giro: -6 }, { x: 181, y: 136, rx: 22, ry: 28, giro: -6 }],
    parpado: '#05061A',
    trazo: '#3BE9F5',
  },
  RUBI: {
    ancho: 292,
    piezas: [
      { clase: 'coletaI', src: rubiColetaI, x: 0, y: 0, w: 103, h: 130 },
      { clase: 'coletaD', src: rubiColetaD, x: 207, y: 30, w: 85, h: 123 },
      { clase: 'piernaI', src: rubiPiernaI, x: 23, y: 312, w: 128, h: 204 },
      { clase: 'piernaD', src: rubiPiernaD, x: 157, y: 322, w: 111, h: 190 },
      { clase: 'torso', src: rubiTorso, x: 48, y: 201, w: 168, h: 145 },
      { clase: 'antebrazoD', src: rubiAntebrazoD, x: 189, y: 274, w: 67, h: 117 },
      { clase: 'cabeza', src: rubiCabeza, x: 37, y: 43, w: 212, h: 170 },
    ],
    ojos: [{ x: 111, y: 139, rx: 26, ry: 28, giro: 12 }, { x: 191, y: 155, rx: 25, ry: 26, giro: 12 }],
    parpado: '#06040F',
    trazo: '#CFE9FF',
  },
}
