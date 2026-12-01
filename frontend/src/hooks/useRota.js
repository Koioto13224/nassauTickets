import { useEffect, useState } from 'react'

function rotaAtual() {
  const hash = window.location.hash.replace(/^#/, '')
  return hash || '/'
}

/** Roteamento simples baseado no hash da URL (#/totem, #/painel...). */
export function useRota() {
  const [rota, setRota] = useState(rotaAtual)

  useEffect(() => {
    const aoMudar = () => {
      setRota(rotaAtual())
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', aoMudar)
    return () => window.removeEventListener('hashchange', aoMudar)
  }, [])

  return rota
}

export function navegar(caminho) {
  window.location.hash = caminho
}
