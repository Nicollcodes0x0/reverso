import type { ReactNode } from 'react'
import mundoIslas from '../assets/arte/mundo-islas.webp'
import { Robi } from '../robi/Robi'

/**
 * E1/E2 del Figma: a la izquierda el mundo de islas flotantes de Chile y a la derecha
 * el formulario sobre la noche violeta, con Robi saludando.
 */
export function LayoutAuth({ titulo, subtitulo, children }: { titulo: string; subtitulo: string; children: ReactNode }) {
  return (
    <div data-tema="oscuro" className="min-h-dvh bg-noche text-white lg:grid lg:grid-cols-[53fr_47fr]">
      <section aria-label="REVERSO" className="relative h-64 overflow-hidden sm:h-80 lg:sticky lg:top-0 lg:h-dvh">
        <img src={mundoIslas} alt="Islas flotantes con Valparaíso, una feria, araucarias y las Torres del Paine"
          className="absolute inset-0 size-full object-cover object-top" />
        <div aria-hidden className="degradado-arte absolute inset-0" />
        <div className="absolute inset-x-0 bottom-0 px-5 pb-6 sm:px-10 lg:pb-14 lg:pl-14">
          <p className="font-titulo text-4xl font-bold tracking-wide lg:text-[40px]">REVERSO</p>
          <p className="mt-1 max-w-md font-titulo text-base font-medium text-texto-2 lg:text-lg">
            Aprende enseñando. Explícale a Robi y descubre los porcentajes jugando.
          </p>
        </div>
      </section>

      <main className="relative flex justify-center overflow-hidden px-4 pb-12 pt-6 sm:px-8 lg:items-center lg:py-12">
        <div aria-hidden className="pointer-events-none absolute -top-24 right-10 size-[360px] rounded-full bg-violeta/30 blur-[90px]" />
        <div className="relative w-full max-w-[408px]">
          <Robi className="-mt-16 size-24 ring-0 shadow-[0_0_40px_rgb(124_92_255/0.55)] lg:mt-0 lg:size-[120px]" />
          <h1 className="mt-5 text-[28px] font-bold leading-tight lg:text-[32px]">{titulo}</h1>
          <p className="mt-1.5 text-texto-2">{subtitulo}</p>
          <div className="mt-6">{children}</div>
        </div>
      </main>
    </div>
  )
}
