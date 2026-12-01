// Áudio das chamadas usando a síntese de voz do navegador (Web Speech API).

export function audioDisponivel() {
  return typeof window !== 'undefined' && 'speechSynthesis' in window
}

function vozPortugues() {
  const vozes = window.speechSynthesis.getVoices()
  return vozes.find((v) => v.lang === 'pt-BR') ?? vozes.find((v) => v.lang?.startsWith('pt')) ?? null
}

/** Toca um "ding" curto e depois fala o texto. */
export function anunciar(texto) {
  if (!audioDisponivel()) return
  tocarAviso()
  window.speechSynthesis.cancel()
  const fala = new SpeechSynthesisUtterance(texto)
  fala.lang = 'pt-BR'
  fala.rate = 0.9
  const voz = vozPortugues()
  if (voz) fala.voice = voz
  // pequeno atraso para o "ding" terminar
  setTimeout(() => window.speechSynthesis.speak(fala), 600)
}

function tocarAviso() {
  try {
    const AudioCtx = window.AudioContext ?? window.webkitAudioContext
    if (!AudioCtx) return
    const ctx = new AudioCtx()
    const notas = [880, 660]
    notas.forEach((freq, i) => {
      const osc = ctx.createOscillator()
      const ganho = ctx.createGain()
      osc.frequency.value = freq
      osc.connect(ganho)
      ganho.connect(ctx.destination)
      const inicio = ctx.currentTime + i * 0.25
      ganho.gain.setValueAtTime(0.25, inicio)
      ganho.gain.exponentialRampToValueAtTime(0.001, inicio + 0.24)
      osc.start(inicio)
      osc.stop(inicio + 0.25)
    })
    setTimeout(() => ctx.close(), 1000)
  } catch {
    // sem áudio: o painel continua funcionando só com o visual
  }
}
