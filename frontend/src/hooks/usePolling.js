import { useEffect, useRef, useState } from 'react'

/**
 * Busca dados periodicamente. Em caso de falha, mantém os últimos dados recebidos
 * e continua tentando — assim o painel e o guichê não ficam em branco se o backend cair.
 *
 * @param buscar     função assíncrona que retorna os dados
 * @param intervaloMs intervalo entre as buscas
 * @param chave       quando muda, reinicia a busca imediatamente (ex.: guichê selecionado)
 */
export function usePolling(buscar, intervaloMs, chave = null) {
  const [dados, setDados] = useState(null)
  const [erro, setErro] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [versao, setVersao] = useState(0)
  const buscarRef = useRef(buscar)

  useEffect(() => {
    buscarRef.current = buscar
  })

  useEffect(() => {
    let ativo = true
    let timer

    async function ciclo() {
      try {
        const resultado = await buscarRef.current()
        if (ativo) {
          setDados(resultado)
          setErro(null)
        }
      } catch (e) {
        if (ativo) setErro(e)
      } finally {
        if (ativo) {
          setCarregando(false)
          timer = setTimeout(ciclo, intervaloMs)
        }
      }
    }

    ciclo()
    return () => {
      ativo = false
      clearTimeout(timer)
    }
  }, [intervaloMs, chave, versao])

  return { dados, erro, carregando, recarregar: () => setVersao((v) => v + 1) }
}
