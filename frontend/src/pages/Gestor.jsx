import { useState } from 'react'
import AbaExpediente from './gestor/AbaExpediente'
import AbaGuiches from './gestor/AbaGuiches'
import AbaRelatorios from './gestor/AbaRelatorios'
import AbaUsuarios from './gestor/AbaUsuarios'

const ABAS = [
  { id: 'relatorios', rotulo: 'Relatórios', Componente: AbaRelatorios },
  { id: 'usuarios', rotulo: 'Usuários', Componente: AbaUsuarios },
  { id: 'guiches', rotulo: 'Guichês', Componente: AbaGuiches },
  { id: 'expediente', rotulo: 'Expediente', Componente: AbaExpediente },
]

/** Área do perfil gestor: relatórios e cadastros. */
export default function Gestor() {
  const [aba, setAba] = useState('relatorios')
  const { Componente } = ABAS.find((a) => a.id === aba)

  return (
    <main className="pagina">
      <h1>Gestão</h1>
      <div className="abas" role="tablist" aria-label="Seções da gestão">
        {ABAS.map((a) => (
          <button
            key={a.id}
            type="button"
            role="tab"
            id={`aba-${a.id}`}
            aria-selected={aba === a.id}
            aria-controls="painel-aba"
            className="aba"
            onClick={() => setAba(a.id)}
          >
            {a.rotulo}
          </button>
        ))}
      </div>
      <div id="painel-aba" role="tabpanel" aria-labelledby={`aba-${aba}`}>
        <Componente />
      </div>
    </main>
  )
}
