import { useEffect, useState } from 'react'
import { api } from '../services/api'

const TEMPO_COMPROVANTE_MS = 10000

/** Estado da emissão de senha: emitir, comprovante (que some sozinho) e erro. */
export function useEmissaoSenha(aoEmitir) {
  const [senha, setSenha] = useState(null)
  const [emitindo, setEmitindo] = useState(false)
  const [erro, setErro] = useState(null)

  useEffect(() => {
    if (!senha) return
    const id = setTimeout(() => setSenha(null), TEMPO_COMPROVANTE_MS)
    return () => clearTimeout(id)
  }, [senha])

  async function emitir(tipo) {
    setEmitindo(true)
    setErro(null)
    try {
      setSenha(await api.emitirSenha(tipo))
      aoEmitir?.()
    } catch (e) {
      setErro(e.message)
    } finally {
      setEmitindo(false)
    }
  }

  return {
    senha,
    emitindo,
    erro,
    emitir,
    limpar: () => setSenha(null),
    limparErro: () => setErro(null),
  }
}
