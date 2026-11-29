import { useAuth } from '../contexts/auth'
import { navegar } from '../hooks/useRota'
import Logo from './Logo'

const LINKS = [
  { caminho: '/totem', rotulo: 'Totem' },
  { caminho: '/painel', rotulo: 'Painel' },
  { caminho: '/guiche', rotulo: 'Guichê' },
  { caminho: '/gestor', rotulo: 'Gestão', somenteGestor: true },
]

export default function Cabecalho({ rota }) {
  const { usuario, logado, gestor, logout } = useAuth()

  function sair() {
    logout()
    navegar('/')
  }

  return (
    <header className="cabecalho">
      <a href="#/" className="marca" aria-label="nassauTickets - início">
        <Logo />
        <span>nassau<strong>Tickets</strong></span>
      </a>
      {/* Na tela principal (sem login) o cabeçalho mostra só a marca e o botão Entrar */}
      {logado && (
        <nav aria-label="Principal">
          <ul>
            {LINKS.filter((l) => !l.somenteGestor || gestor).map((l) => (
              <li key={l.caminho}>
                <a href={`#${l.caminho}`} aria-current={rota === l.caminho ? 'page' : undefined}>
                  {l.rotulo}
                </a>
              </li>
            ))}
          </ul>
        </nav>
      )}
      <div className="usuario">
        {logado ? (
          <>
            <span className="usuario-nome">
              {usuario.nome} <small>({usuario.perfil === 'GESTOR' ? 'gestor' : 'atendente'})</small>
            </span>
            <button type="button" className="botao botao-fantasma" onClick={sair}>Sair</button>
          </>
        ) : (
          rota !== '/login' && <a href="#/login" className="botao botao-primario">Entrar</a>
        )}
      </div>
    </header>
  )
}
