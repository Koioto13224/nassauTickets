import { createContext, useContext } from 'react'

export const AuthContext = createContext(null)

/** Dados do usuário logado e funções de login/logout. */
export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) throw new Error('useAuth deve ser usado dentro de <AuthProvider>')
  return contexto
}
