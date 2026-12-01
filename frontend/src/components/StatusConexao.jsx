import { api } from '../services/api'
import { usePolling } from '../hooks/usePolling'

/**
 * Faixa exibida quando o backend ou o banco de dados está fora do ar.
 * Verifica /api/status periodicamente e some sozinha quando a conexão volta.
 */
export default function StatusConexao() {
  const { erro, carregando } = usePolling(api.status, 10000)

  if (carregando || !erro) return null

  const mensagem = erro.status === 503 && erro.message.includes('Banco')
    ? 'O banco de dados está indisponível.'
    : 'Sem conexão com o servidor.'

  return (
    <div className="faixa-offline" role="alert">
      <strong>{mensagem}</strong> Os dados exibidos podem estar desatualizados. Tentando reconectar...
    </div>
  )
}
