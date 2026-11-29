import Cabecalho from './components/Cabecalho'
import StatusConexao from './components/StatusConexao'
import { useAuth } from './contexts/auth'
import { useRota } from './hooks/useRota'
import Gestor from './pages/Gestor'
import Guiche from './pages/Guiche'
import Inicio from './pages/Inicio'
import Login from './pages/Login'
import Painel from './pages/Painel'
import Totem from './pages/Totem'

function Pagina({ rota }) {
  const { logado, gestor } = useAuth()

  switch (rota) {
    case '/totem':
      return <Totem />
    case '/painel':
      return <Painel />
    case '/login':
      return <Login />
    case '/guiche':
      return logado ? <Guiche /> : <Login perfilInicial="ATENDENTE" />
    case '/gestor':
      if (!logado) return <Login perfilInicial="GESTOR" />
      return gestor ? <Gestor /> : <SemPermissao />
    default:
      return <Inicio />
  }
}

function SemPermissao() {
  return (
    <main className="pagina pagina-centro">
      <div className="cartao estado-vazio">
        <h1>Acesso restrito</h1>
        <p>Esta área é exclusiva do perfil gestor.</p>
        <a href="#/guiche" className="botao botao-primario">Ir para o guichê</a>
      </div>
    </main>
  )
}

export default function App() {
  const rota = useRota()
  // Totem e painel ocupam a tela toda (são exibidos em monitores dedicados)
  const telaCheia = rota === '/painel' || rota === '/totem'

  return (
    <div className={telaCheia ? 'app app-tela-cheia' : 'app'}>
      {/* O hash é usado pelas rotas, então o atalho move o foco via script */}
      <a
        href="#conteudo"
        className="pular-conteudo"
        onClick={(e) => {
          e.preventDefault()
          document.getElementById('conteudo')?.focus()
        }}
      >
        Pular para o conteúdo
      </a>
      {!telaCheia && <Cabecalho rota={rota} />}
      {rota !== '/painel' && <StatusConexao />}
      <div id="conteudo" tabIndex={-1} className="conteudo">
        <Pagina rota={rota} />
      </div>
      {telaCheia && (
        <a href="#/" className="voltar-inicio" aria-label="Voltar ao início">⌂</a>
      )}
    </div>
  )
}
