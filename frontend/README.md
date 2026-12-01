# nassauTickets — Frontend

Interface em **React 19 + Vite** do sistema de controle de atendimento.

## Execução

Com o backend rodando em `http://localhost:8080`:

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`. Em desenvolvimento, o Vite repassa as chamadas de `/api` para o backend (ver `vite.config.js`), então não é preciso configurar CORS.

Para apontar para outro endereço de API, crie um arquivo `.env.local` com `VITE_API_URL=http://servidor:8080/api`.

## Telas

| Rota        | Agente / perfil   | O que faz                                                                     |
|-------------|-------------------|-------------------------------------------------------------------------------|
| `#/`        | Tela principal    | Botão "Emitir senha", próxima senha prevista e as próximas da fila            |
| `#/totem`   | Agente Cliente    | Emissão anônima de senhas SP, SE e SG, com comprovante                        |
| `#/painel`  | Sala de espera    | 5 últimas chamadas, destaque visual e áudio ("Última chamada" ao rechamar)    |
| `#/login`   | Atendente/Gestor  | Escolha do perfil (atendente ou gestor) e login com token JWT                 |
| `#/guiche`  | Atendente         | Chamar próxima, chamar novamente, iniciar, finalizar, registrar ausência      |
| `#/gestor`  | Gestor            | Relatórios diário e mensal, auditoria, usuários, guichês, expediente          |

O áudio do painel usa a síntese de voz do navegador. Clique em **Ativar som** uma vez, porque os navegadores só liberam áudio depois de uma interação.

## Estrutura

```
src/
├── components/   componentes reutilizáveis (cabeçalho, alerta, badge de tipo...)
├── contexts/     contexto de autenticação (login/logout, sessão)
├── hooks/        usePolling, useRota, useRelogio
├── pages/        telas (Totem, Painel, Guiche, Login, Gestor e abas da gestão)
├── services/     api.js (REST/JSON) e audio.js (voz das chamadas)
└── utils/        formatação de datas, tipos e status
```

## Falhas do backend

- As telas consultam a API periodicamente e **mantêm os últimos dados recebidos** quando a conexão cai.
- Uma faixa vermelha avisa quando o servidor ou o banco está indisponível. Ela some sozinha quando a conexão volta.
- O painel guarda as últimas chamadas no navegador e continua exibindo-as mesmo se for recarregado sem servidor.
