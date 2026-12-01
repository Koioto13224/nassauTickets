// Funções de formatação usadas nas telas.

export const TIPOS = {
  SP: { nome: 'Prioritária', classe: 'tipo-sp' },
  SE: { nome: 'Retirada de Exames', classe: 'tipo-se' },
  SG: { nome: 'Geral', classe: 'tipo-sg' },
}

export const STATUS = {
  EMITIDA: 'Emitida',
  AGUARDANDO: 'Aguardando',
  CHAMADA: 'Chamada',
  CHAMADA_NOVAMENTE: 'Chamada novamente',
  EM_ATENDIMENTO: 'Em atendimento',
  ATENDIDA: 'Atendida',
  NAO_COMPARECEU: 'Não compareceu',
  DESCARTADA: 'Descartada',
}

export function dataHora(valor) {
  if (!valor) return ''
  return new Date(valor).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'medium' })
}

export function hora(valor) {
  if (!valor) return ''
  return new Date(valor).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

export function minutos(valor) {
  if (valor === null || valor === undefined) return '—'
  const total = Math.round(valor * 60)
  const m = Math.floor(total / 60)
  const s = total % 60
  return `${m}min ${String(s).padStart(2, '0')}s`
}

export function duracaoDesde(inicio, agora) {
  if (!inicio) return ''
  const seg = Math.max(0, Math.floor((agora - new Date(inicio).getTime()) / 1000))
  const m = Math.floor(seg / 60)
  return `${String(m).padStart(2, '0')}:${String(seg % 60).padStart(2, '0')}`
}

/** Data de hoje no formato AAAA-MM-DD (fuso local). */
export function hojeIso() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

export function lerStorage(chave, padrao) {
  try {
    const valor = localStorage.getItem(chave)
    return valor === null ? padrao : JSON.parse(valor)
  } catch {
    return padrao
  }
}

export function gravarStorage(chave, valor) {
  try {
    if (valor === null || valor === undefined) localStorage.removeItem(chave)
    else localStorage.setItem(chave, JSON.stringify(valor))
  } catch {
    // armazenamento indisponível (aba anônima, bloqueio): segue sem persistir
  }
}
