import Alerta from '../components/Alerta'
import Comprovante from '../components/Comprovante'
import EscolhaTipoSenha from '../components/EscolhaTipoSenha'
import { useEmissaoSenha } from '../hooks/useEmissaoSenha'

export default function Totem() {
  const { senha, emitindo, erro, emitir, limpar, limparErro } = useEmissaoSenha()

  return (
    <main className="pagina totem">
      {senha ? (
        <Comprovante senha={senha} aoConcluir={limpar} />
      ) : (
        <section aria-labelledby="totem-titulo">
          <h1 id="totem-titulo" className="totem-titulo">Bem-vindo! Toque no tipo de atendimento</h1>
          <Alerta aoFechar={limparErro}>{erro}</Alerta>
          <EscolhaTipoSenha aoEscolher={emitir} desabilitado={emitindo} />
        </section>
      )}
    </main>
  )
}
