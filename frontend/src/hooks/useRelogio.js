import { useEffect, useState } from 'react'

/** Retorna o horário atual (Date), atualizado a cada intervalo. */
export function useRelogio(intervaloMs = 1000) {
  const [agora, setAgora] = useState(() => new Date())

  useEffect(() => {
    const id = setInterval(() => setAgora(new Date()), intervaloMs)
    return () => clearInterval(id)
  }, [intervaloMs])

  return agora
}
