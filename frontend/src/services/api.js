// Comunicação com a API REST do backend (Spring Boot).
// Em desenvolvimento o Vite repassa /api para http://localhost:8080 (ver vite.config.js).
const BASE_URL = import.meta.env.VITE_API_URL ?? '/api'

export class ApiError extends Error {
  constructor(status, mensagem, campos = null) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }

  /** true quando o backend (ou o banco) está fora do ar. */
  get indisponivel() {
    return this.status === 0 || this.status === 502 || this.status === 503 || this.status === 504
  }
}

let tokenAtual = null
let aoSessaoExpirar = null

export function definirToken(token) {
  tokenAtual = token
}

export function registrarSessaoExpirada(callback) {
  aoSessaoExpirar = callback
}

async function requisicao(metodo, caminho, corpo) {
  const headers = { Accept: 'application/json' }
  if (corpo !== undefined) headers['Content-Type'] = 'application/json'
  if (tokenAtual) headers.Authorization = `Bearer ${tokenAtual}`

  let resposta
  try {
    resposta = await fetch(BASE_URL + caminho, {
      method: metodo,
      headers,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor. Verifique se o backend está em execução.')
  }

  if (resposta.status === 204) return null

  const texto = await resposta.text()
  let dados
  try {
    dados = texto ? JSON.parse(texto) : null
  } catch {
    dados = null // resposta não-JSON (ex.: página de erro do proxy)
  }

  if (!resposta.ok) {
    if (resposta.status === 401 && tokenAtual && aoSessaoExpirar) aoSessaoExpirar()
    // Sem corpo JSON e erro 5xx: o proxy não alcançou o backend
    if (!dados && resposta.status >= 500) {
      throw new ApiError(503, 'Servidor indisponível no momento. Tentando reconectar...')
    }
    throw new ApiError(resposta.status, dados?.mensagem ?? `Erro ${resposta.status}`, dados?.campos ?? null)
  }
  return dados
}

const get = (caminho) => requisicao('GET', caminho)
const post = (caminho, corpo) => requisicao('POST', caminho, corpo)
const put = (caminho, corpo) => requisicao('PUT', caminho, corpo)
const del = (caminho) => requisicao('DELETE', caminho)

export const api = {
  // Público
  status: () => get('/status'),
  expediente: () => get('/expediente'),
  painel: () => get('/painel'),
  fila: () => get('/senhas/fila'),
  proximas: (limite = 10) => get(`/senhas/proximas?limite=${limite}`),
  emitirSenha: (tipo) => post('/senhas', { tipo }),
  buscarSenha: (codigo) => get(`/senhas/${encodeURIComponent(codigo)}`),

  // Autenticação
  login: (login, senha) => post('/auth/login', { login, senha }),
  eu: () => get('/auth/me'),

  // Atendente
  guiches: (somenteAtivos = false) => get(`/guiches?somenteAtivos=${somenteAtivos}`),
  senhaAtual: (guicheId) => get(`/atendimentos/guiche/${guicheId}/atual`),
  chamarProxima: (guicheId) => post('/atendimentos/chamar-proxima', { guicheId }),
  chamarNovamente: (senhaId) => post(`/atendimentos/${senhaId}/chamar-novamente`),
  iniciar: (senhaId) => post(`/atendimentos/${senhaId}/iniciar`),
  finalizar: (senhaId) => post(`/atendimentos/${senhaId}/finalizar`),
  naoCompareceu: (senhaId) => post(`/atendimentos/${senhaId}/nao-compareceu`),

  // Gestor
  usuarios: () => get('/usuarios'),
  criarUsuario: (dados) => post('/usuarios', dados),
  atualizarUsuario: (id, dados) => put(`/usuarios/${id}`, dados),
  desativarUsuario: (id) => del(`/usuarios/${id}`),
  criarGuiche: (dados) => post('/guiches', dados),
  atualizarGuiche: (id, dados) => put(`/guiches/${id}`, dados),
  desativarGuiche: (id) => del(`/guiches/${id}`),
  relatorioDiario: (data) => get(`/relatorios/diario${data ? `?data=${data}` : ''}`),
  relatorioMensal: (mes) => get(`/relatorios/mensal${mes ? `?mes=${mes}` : ''}`),
  encerrarExpediente: () => post('/expediente/encerrar'),
  simular: (data, quantidade) => post('/simulacao', { data: data || null, quantidade }),
}
