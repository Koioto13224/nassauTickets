# nassauTickets

## Objetivo

Sistema de controle de atendimento para um laboratório de análises clínicas.


## Tecnologias 

**Frontend**: Será usado React 19 conforme solicitado pelo cliente.

**Backend**: Será utilizado Java 21 por questões de familiaridade com a linguagem, além de ser uma exelente escolha para um sistema robusto.

## Instalação

Este guia mostra como instalar e executar o **nassauTickets** em um computador com Windows. Em Linux ou macOS os passos são os mesmos; só mudam os comandos indicados.

### 1. Pré-requisitos

Instale os programas abaixo antes de começar:

| Programa       | Versão          | Download                                      |
|----------------|-----------------|-----------------------------------------------|
| Java (JDK)     | 21              | https://www.oracle.com/java/technologies/downloads/#java21 |
| Node.js        | 22 LTS ou mais recente | https://nodejs.org                     |
| PostgreSQL     | 14 ou mais recente | https://www.postgresql.org/download/       |
| Git            | qualquer        | https://git-scm.com                           |
| Postman (opcional) | qualquer    | https://www.postman.com/downloads/            |

> Não é preciso instalar o Maven: o backend já traz o *Maven Wrapper* (`mvnw`), que baixa tudo sozinho.

Para conferir se a instalação deu certo, abra o PowerShell e rode:

```powershell
java -version
```

```powershell
node -v
```

### 2. Baixar o projeto

```powershell
git clone https://github.com/Koioto13224/nassauTickets
```

```powershell
cd nassauTickets
```

### 3. Criar o banco de dados

Durante a instalação do PostgreSQL você definiu uma **senha para o usuário `postgres`**. Guarde essa senha, ela será usada no passo 4.

Abra o **pgAdmin** (ou o **SQL Shell (psql)**), conecte com o usuário `postgres` e execute:

```sql
CREATE DATABASE nassau_tickets;
```

As tabelas são criadas automaticamente na primeira vez que o backend rodar.

### 4. Executar o backend (API)

Abra uma janela do PowerShell, entre na pasta do backend e inicie a API, trocando `SUA_SENHA` pela senha do PostgreSQL:

```powershell
cd backend
```

```powershell
$env:DB_PASSWORD="SUA_SENHA"; .\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
cd backend
DB_PASSWORD="SUA_SENHA" ./mvnw spring-boot:run
```

A primeira execução demora alguns minutos, porque as dependências são baixadas. A API está pronta quando aparecer:

```
Started NassauTicketsApplication
```

Ela fica disponível em `http://localhost:8080/api`. **Deixe essa janela aberta.**

#### Configurações opcionais

| Variável             | Padrão                                            | Para que serve                                    |
|----------------------|---------------------------------------------------|---------------------------------------------------|
| `DB_URL`             | `jdbc:postgresql://localhost:5432/nassau_tickets` | Endereço do banco                                  |
| `DB_USER`            | `postgres`                                        | Usuário do banco                                   |
| `DB_PASSWORD`        | `postgres`                                        | Senha do banco                                     |
| `VALIDAR_EXPEDIENTE` | `true`                                            | `false` permite emitir senhas fora do horário 7h–17h |

Exemplo para testar fora do horário de expediente:

```powershell
$env:DB_PASSWORD="SUA_SENHA"; $env:VALIDAR_EXPEDIENTE="false"; .\mvnw.cmd spring-boot:run
```

### 5. Executar o frontend (React)

Abra **outra** janela do PowerShell na pasta do projeto e rode:

```powershell
cd frontend
```

```powershell
npm install
```

```powershell
npm run dev
```

O `npm install` só é necessário na primeira vez. Quando aparecer `Local: http://localhost:5173/`, abra esse endereço no navegador.

### 6. Primeiro acesso

Na primeira execução o sistema cria automaticamente:

- o usuário **gestor**: login `admin`, senha `admin123`;
- os **guichês 1, 2 e 3**.

Na tela principal, clique em **Entrar**, escolha **Atendente** ou **Gestor** e use esse usuário. Pela tela de Gestão, cadastre os atendentes e troque a senha do gestor.

| Tela             | Endereço                         |
|------------------|----------------------------------|
| Tela principal   | `http://localhost:5173/#/`       |
| Totem (tela cheia) | `http://localhost:5173/#/totem` |
| Painel de chamadas | `http://localhost:5173/#/painel` |
| Guichê           | `http://localhost:5173/#/guiche` |
| Gestão           | `http://localhost:5173/#/gestor` |

> No painel, clique em **Ativar som** uma vez para liberar o áudio das chamadas, porque o navegador só toca áudio depois de um clique.

### 7. Testar a API no Postman (opcional)

1. No Postman, clique em **Import** e escolha o arquivo `backend/nassauTickets.postman_collection.json`.
2. Execute as pastas na ordem, de **0** a **5**. A requisição **Login (gestor)** guarda o token automaticamente.
3. Para rodar tudo de uma vez: botão direito na coleção → **Run collection**.

### 8. Testes automatizados (opcional)

```powershell
cd backend
```

```powershell
.\mvnw.cmd test
```

Os testes usam um PostgreSQL temporário embutido e não precisam do banco instalado.

### Problemas comuns

| Mensagem | Causa | Solução |
|----------|-------|---------|
| `O token '&&' não é um separador de instruções válido` | O PowerShell 5 não aceita `&&` | Rode um comando por vez, ou separe com `;` |
| `autenticação do tipo senha falhou para o usuário "postgres"` | Senha do banco errada | Informe a senha certa em `$env:DB_PASSWORD` |
| `database "nassau_tickets" does not exist` | Banco não criado | Execute o passo 3 |
| `Could not read package.json` | `npm` rodado fora da pasta `frontend` | Rode `cd frontend` antes |
| `Port 8080 was already in use` | O backend já está aberto em outra janela | Feche a outra janela ou use `$env:PORT="8081"` |
| Faixa vermelha "Sem conexão com o servidor" | O backend não está rodando | Volte ao passo 4 |
| "Fora do horário de expediente" ao emitir senha | Fora do horário 7h–17h | Use `VALIDAR_EXPEDIENTE=false` (passo 4) |

## Membros

|Nome                             |Matrícula|Papel         |
|---------------------------------|---------|--------------|
|Levy Vinicius Ribeiro Albuquerque|01902327 | Scrum Master, documentador, desenvolvedor, testador|
