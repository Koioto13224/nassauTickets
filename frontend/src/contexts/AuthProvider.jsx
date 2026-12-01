import { useEffect, useState } from 'react'
import { api, definirToken, registrarSessaoExpirada } from '../services/api'
import { gravarStorage, lerStorage } from '../utils/formatar'
import { AuthContext } from './auth'

const CHAVE = 'nassauTickets.sessao'

function sessaoInicial() {
  const salva = lerStorage(CHAVE, null)
  const valida = salva && salva.token && new Date(salva.expiraEm) > new Date()
  // O token precisa estar disponível antes das primeiras requisições das telas
  definirToken(valida ? salva.token : null)
  return valida ? salva : null
}

export function AuthProvider({ children }) {
  const [sessao, setSessao] = useState(sessaoInicial)
  const [aviso, setAviso] = useState(null)

  function salvar(nova) {
    definirToken(nova?.token ?? null)
    gravarStorage(CHAVE, nova)
    setSessao(nova)
  }

  async function login(usuario, senha) {
    const resposta = await api.login(usuario, senha)
    salvar(resposta)
    setAviso(null)
    return resposta.usuario
  }

  function logout() {
    salvar(null)
  }

  useEffect(() => {
    registrarSessaoExpirada(() => {
      definirToken(null)
      gravarStorage(CHAVE, null)
      setSessao(null)
      setAviso('Sua sessão expirou. Faça login novamente.')
    })
    return () => registrarSessaoExpirada(null)
  }, [])

  const valor = {
    usuario: sessao?.usuario ?? null,
    logado: Boolean(sessao),
    gestor: sessao?.usuario?.perfil === 'GESTOR',
    aviso,
    login,
    logout,
  }

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}
