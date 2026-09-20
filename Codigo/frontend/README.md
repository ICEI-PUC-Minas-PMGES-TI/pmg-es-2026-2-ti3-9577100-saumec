# Frontend - SAUMEC

Frontend da aplicação **SAUMEC**, desenvolvido para a interface de gerenciamento e acompanhamento de solicitações de compra.

O sistema tem como objetivo permitir que o administrador acompanhe o andamento das solicitações realizadas pelos usuários, visualize os dados de cada solicitação, pesquise e filtre os registros e inicie o processo de cotação dos materiais solicitados.

Neste momento, o projeto está concentrado no desenvolvimento do **frontend**, utilizando dados simulados para representar as informações que futuramente serão fornecidas por um backend desenvolvido em **Java com Spring Boot**.

A estrutura do frontend foi organizada pensando desde o início na futura integração com a API Java, mantendo separadas as páginas, componentes visuais, estilos e arquivos responsáveis pela comunicação com a API.

---

# Tecnologias

O projeto utiliza as seguintes tecnologias:

- **React**
- **JavaScript (JSX)**
- **Vite**
- **CSS**
- **Axios**

## React

Utilizado para construção da interface da aplicação por meio de componentes reutilizáveis.

## JavaScript (JSX)

Utilizado para desenvolver a lógica da aplicação e a estrutura dos componentes React.

## Vite

Utilizado como ferramenta de desenvolvimento e build do projeto React.

## CSS

Utilizado para definir o layout, cores, espaçamentos, tabelas, filtros, botões e demais elementos visuais da aplicação.

## Axios

Utilizado para realizar a comunicação HTTP entre o frontend e o futuro backend desenvolvido em Java.

---

# Estrutura do projeto

A estrutura atual do frontend é:

```text
frontend/

├── node_modules/
│
├── src/
│   │
│   ├── api/
│   │   ├── axios.js
│   │   └── solicitacoesAPI.js
│   │
│   ├── assets/
│   │
│   ├── components/
│   │   │
│   │   ├── Filters/
│   │   │   └── FiltroSolicitacoes.jsx
│   │   │
│   │   ├── Layout/
│   │   │   ├── Header.jsx
│   │   │   ├── Layout.jsx
│   │   │   └── Sidebar.jsx
│   │   │
│   │   ├── Table/
│   │   │   └── TabelaSolicitacoes.jsx
│   │   │
│   │   └── ModalSolicitacao.jsx
│   │
│   ├── pages/
│   │   └── Solicitacoes.jsx
│   │
│   ├── styles/
│   │   └── solicitacoes.css
│   │
│   ├── App.css
│   ├── App.jsx
│   ├── index.css
│   └── main.jsx
│
├── .gitignore
├── eslint.config.js
├── index.html
├── package-lock.json
├── package.json
├── README.md
└── vite.config.js
```

> A pasta `node_modules/` não deve ser versionada no Git. Ela é criada automaticamente pelo `npm install`.

---

# Organização das pastas

O projeto foi dividido de acordo com a responsabilidade de cada parte da aplicação.

A ideia é evitar concentrar toda a interface e toda a lógica em um único arquivo.

A organização atual segue o seguinte conceito:

```text
src/
│
├── api/          → Comunicação com o backend
├── assets/       → Arquivos visuais
├── components/   → Componentes reutilizáveis
├── pages/        → Páginas completas
└── styles/       → Estilos específicos
```

Os arquivos que ficam diretamente dentro de `src/` são responsáveis principalmente pela inicialização da aplicação, componente principal e estilos globais.

---

# `src/api/`

A pasta `api/` é responsável pela comunicação do frontend com o backend.

Atualmente contém:

```text
api/

├── axios.js
└── solicitacoesAPI.js
```

Essa separação foi feita pensando na futura API desenvolvida em Java com Spring Boot.

---

## `axios.js`

Responsável pela configuração da instância do Axios utilizada pela aplicação.

A ideia é centralizar a configuração da comunicação com o backend, principalmente a URL base da API.

Futuramente, o backend poderá estar disponível, por exemplo, em:

```text
http://localhost:8080
```

O frontend poderá então utilizar a instância configurada para realizar as requisições.

Exemplo:

```javascript
import api from './axios';

api.get('/solicitacoes');
```

Dessa forma, a URL e outras configurações da comunicação ficam centralizadas.

---

## `solicitacoesAPI.js`

Responsável por concentrar as funções relacionadas às requisições de solicitações.

A ideia é evitar que componentes visuais realizem diretamente todas as chamadas HTTP.

Futuramente, esse arquivo poderá conter funções como:

```javascript
buscarSolicitacoes()
```

```javascript
buscarSolicitacaoPorId(id)
```

```javascript
criarSolicitacao(dados)
```

```javascript
atualizarSolicitacao(id, dados)
```

```javascript
criarCotacao(id, dados)
```

Essas funções serão responsáveis por chamar os endpoints correspondentes da API Java.

---

# `src/assets/`

A pasta `assets/` é destinada aos arquivos estáticos utilizados pela aplicação.

Podem ser adicionados futuramente:

- Logotipo;
- Ícones;
- Imagens;
- Imagens institucionais;
- Outros arquivos visuais.

No momento, a pasta faz parte da estrutura inicial do projeto.

---

# `src/components/`

A pasta `components/` contém os componentes reutilizáveis da interface.

A ideia é dividir a aplicação em partes menores, onde cada componente possui uma responsabilidade específica.

A estrutura atual é:

```text
components/

├── Filters/
│   └── FiltroSolicitacoes.jsx
│
├── Layout/
│   ├── Header.jsx
│   ├── Layout.jsx
│   └── Sidebar.jsx
│
├── Table/
│   └── TabelaSolicitacoes.jsx
│
└── ModalSolicitacao.jsx
```

---

# `components/Filters/`

Contém os componentes relacionados aos filtros das solicitações.

## `FiltroSolicitacoes.jsx`

Responsável pela área de filtros presente no Painel de Solicitações.

Atualmente a tela possui filtros para:

- Pesquisa;
- Número da solicitação;
- Material;
- Solicitante;
- Status;
- Prioridade;
- Data inicial;
- Data final;
- Setor / Projeto.

O campo de pesquisa pode ser utilizado para localizar uma solicitação pelo número, material ou solicitante.

Exemplos:

```text
023
```

```text
Cabo elétrico
```

```text
João Silva
```

Também é possível filtrar por:

```text
Status
Prioridade
Data inicial
Data final
Setor / Projeto
```

O componente é responsável principalmente pela apresentação dos campos e pelo envio das informações dos filtros para a página de solicitações.

---

# `components/Layout/`

A pasta `Layout/` contém os componentes responsáveis pela estrutura fixa da aplicação.

A estrutura é:

```text
Layout/

├── Header.jsx
├── Layout.jsx
└── Sidebar.jsx
```

O `Header` e o `Sidebar` fazem parte da estrutura compartilhada entre as diferentes telas do sistema.

---

## `Header.jsx`

Responsável pelo cabeçalho superior da aplicação.

O cabeçalho apresenta informações como:

```text
SAUMEC
Usuário: João Silva
Perfil
```

A ideia é manter o mesmo cabeçalho nas diferentes páginas do sistema.

---

## `Sidebar.jsx`

Responsável pelo menu lateral de navegação.

O menu possui atualmente:

```text
Dashboard

Solicitações

Nova solicitação

Orçamentos

Estoque

Projetos

Usuários

Sair
```

A opção referente à página atual recebe destaque visual.

O `Sidebar` será reutilizado nas diferentes telas do sistema para manter o padrão de navegação.

---

## `Layout.jsx`

Responsável por reunir os elementos estruturais compartilhados pelas páginas.

O layout possui a seguinte ideia:

```text
Layout
│
├── Header
│
├── Sidebar
│
└── Conteúdo da página
```

Dessa forma, o `Header` e o `Sidebar` não precisam ser recriados dentro de cada página.

Exemplo:

```text
Layout
│
├── Header
├── Sidebar
│
└── Solicitações
```

Posteriormente:

```text
Layout
│
├── Header
├── Sidebar
│
└── Dashboard
```

E:

```text
Layout
│
├── Header
├── Sidebar
│
└── Estoque
```

Isso permite manter uma estrutura visual consistente em todo o sistema.

---

# `components/Table/`

A pasta `Table/` contém os componentes relacionados à tabela de solicitações.

## `TabelaSolicitacoes.jsx`

Responsável pela apresentação das solicitações em formato de tabela.

A tabela possui atualmente as seguintes informações:

```text
Nº
Material
Solicitante
Projeto / Setor
Data
Prioridade
Status
Ações
```

Exemplo:

```text
#023   Cabo elétrico       João Silva      Pendente
#022   Tinta acrílica      Maria Souza     Em análise
#021   Parafuso sextavado  Carlos Lima     Cotado
```

Cada solicitação possui ações:

```text
Ver
Cotar
```

### Ver

Permite visualizar os dados da solicitação selecionada.

### Cotar

Permite iniciar o processo de cotação do material solicitado.

A integração definitiva da cotação será realizada posteriormente através do backend Java.

---

# `components/ModalSolicitacao.jsx`

Responsável pelo modal utilizado para apresentar e manipular informações relacionadas a uma solicitação.

O modal recebe a solicitação selecionada e o tipo de ação que deverá ser realizada.

Atualmente é utilizado nas ações:

```text
Ver
```

e:

```text
Cotar
```

A utilização de um componente separado permite manter a página principal mais organizada.

Posteriormente, as informações da cotação poderão ser enviadas para o backend através da API.

---

# `src/pages/`

A pasta `pages/` contém as páginas completas da aplicação.

A diferença entre `pages` e `components` é:

```text
components/
    Partes reutilizáveis da interface

pages/
    Telas completas do sistema
```

Atualmente existe:

```text
pages/

└── Solicitacoes.jsx
```

---

# `pages/Solicitacoes.jsx`

Representa a tela principal de **Painel de Solicitações**.

Essa é a tela baseada no wireframe desenvolvido para o sistema.

Sua finalidade é permitir que o administrador acompanhe o andamento das solicitações de compra.

A página reúne:

```text
Filtros
   ↓
Tabela de solicitações
   ↓
Ações
   ├── Ver
   └── Cotar
```

Atualmente a página também controla:

- Dados simulados;
- Filtros;
- Paginação;
- Solicitação selecionada;
- Abertura do modal;
- Fechamento do modal;
- Alteração temporária do status;
- Integração entre os componentes da tela.

Os dados utilizados atualmente são simulados no frontend.

Posteriormente serão substituídos pelos dados provenientes da API Java.

---

# `src/styles/`

A pasta `styles/` contém os estilos específicos das páginas.

Atualmente existe:

```text
styles/

└── solicitacoes.css
```

---

## `solicitacoes.css`

Contém os estilos utilizados na tela de solicitações.

Entre os elementos estilizados estão:

- Layout;
- Cabeçalho;
- Menu lateral;
- Área de conteúdo;
- Filtros;
- Campos de pesquisa;
- Tabela;
- Status;
- Prioridade;
- Botões;
- Paginação;
- Modal;
- Elementos gerais da tela.

Os estilos específicos da tela ficam separados dos estilos globais da aplicação.

---

# `App.jsx`

É o componente principal da aplicação React.

Ele será responsável por organizar a estrutura geral da aplicação e, conforme o projeto crescer, poderá também ser utilizado para configurar as rotas das páginas.

A aplicação poderá futuramente possuir páginas como:

```text
Dashboard
Solicitações
Nova solicitação
Orçamentos
Estoque
Projetos
Usuários
```

---

# `App.css`

Arquivo destinado aos estilos relacionados ao componente principal da aplicação.

Os estilos específicos da tela de solicitações permanecem no:

```text
src/styles/solicitacoes.css
```

Enquanto os estilos realmente globais permanecem no:

```text
src/index.css
```

---

# `index.css`

Contém os estilos globais da aplicação.

É utilizado para configurações que devem afetar toda a aplicação, como:

- Reset de margens;
- `box-sizing`;
- Fonte padrão;
- Fundo geral;
- Configurações básicas do `body`;
- Outras regras globais.

---

# `main.jsx`

É o ponto de entrada da aplicação React.

Responsável por inicializar o React e renderizar o componente principal dentro do elemento `root` do HTML.

Fluxo:

```text
main.jsx
   ↓
App.jsx
   ↓
Layout
   ├── Header
   ├── Sidebar
   └── Página atual
```

---

# `index.html`

Arquivo HTML principal utilizado pelo Vite.

É onde existe o elemento utilizado pelo React para montar a aplicação.

Exemplo:

```html
<div id="root"></div>
```

O React utiliza esse elemento como ponto de montagem da aplicação.

---

# `vite.config.js`

Arquivo de configuração do Vite.

É utilizado para configurar o ambiente de desenvolvimento e o processo de build da aplicação.

---

# `package.json`

Contém as configurações do projeto e suas dependências.

Entre as principais tecnologias utilizadas estão:

```text
React
Axios
Vite
```

Também contém os scripts utilizados para executar o projeto.

---

# Painel de Solicitações

O principal objetivo desenvolvido atualmente é o **Painel de Solicitações**.

A tela permite que o administrador acompanhe as solicitações de compra cadastradas no sistema.

Cada solicitação possui informações como:

```text
Número
Material
Solicitante
Setor / Projeto
Data
Prioridade
Status
```

E ações:

```text
Ver
Cotar
```

---

# Pesquisa

O campo de pesquisa permite localizar solicitações através de diferentes informações.

A pesquisa pode utilizar:

- Número da solicitação;
- Nome do material;
- Nome do solicitante.

Exemplo:

```text
Pesquisar: Cabo elétrico
```

Retornará solicitações relacionadas ao material.

Também é possível pesquisar:

```text
Pesquisar: João Silva
```

ou:

```text
Pesquisar: 023
```

---

# Filtros

Além da pesquisa, a tela possui filtros específicos.

## Status

Permite selecionar somente solicitações de determinado status.

Exemplos:

```text
Pendente
Em análise
Cotado
Aguardando aprovação
Compra realizada
Recebido
Finalizado
```

## Prioridade

Permite filtrar pela prioridade:

```text
Alta
Média
Baixa
```

## Período

Permite definir:

```text
Data inicial
Data final
```

Assim é possível visualizar solicitações realizadas dentro de determinado período.

## Setor / Projeto

Permite filtrar solicitações pertencentes a determinado setor ou projeto.

Exemplos:

```text
Reforma Galpão A
Setor Manutenção
Linha de Montagem
Almoxarifado
Subestação
```

---

# Paginação

A tabela possui paginação para controlar a quantidade de solicitações apresentadas por vez.

Atualmente são exibidas:

```text
6 solicitações por página
```

Os controles disponíveis são:

```text
Anterior
Página atual / Total de páginas
Próxima
```

Atualmente a paginação é realizada no frontend.

Quando o backend Java estiver implementado, poderá ser adaptada para utilizar paginação diretamente na API.

---

# Status das solicitações

Os status representam as diferentes etapas do processo de compra.

Atualmente são utilizados:

```text
Pendente

Em análise

Cotado

Aguardando aprovação

Compra realizada

Recebido

Finalizado
```

O fluxo esperado do processo é:

```text
Pendente
    ↓
Em análise
    ↓
Cotado
    ↓
Aguardando aprovação
    ↓
Compra realizada
    ↓
Recebido
    ↓
Finalizado
```

A alteração definitiva dos status será posteriormente controlada pelo backend.

---

# Prioridade

Cada solicitação possui uma prioridade:

```text
Alta
Média
Baixa
```

A prioridade será utilizada para representar a urgência definida para a solicitação de compra.

---

# Número da solicitação

Cada solicitação possui um número identificador.

Atualmente os dados simulados utilizam valores como:

```text
23
22
21
20
19
18
```

Na interface esses valores são apresentados como:

```text
#023
#022
#021
#020
#019
#018
```

No futuro, o número será gerado automaticamente pelo backend e pelo banco de dados.

O frontend não deverá ser responsável por definir manualmente o número de uma nova solicitação.

---

# Dados de uma solicitação

Uma solicitação poderá possuir informações como:

```text
ID
Material
Descrição
Solicitante
Setor / Projeto
Data da solicitação
Prioridade
Status
Quantidade
Unidade
Observação
```

Exemplo de objeto utilizado atualmente no frontend:

```javascript
{
  id: 23,
  material: 'Cabo elétrico',
  descricao: 'Cabo elétrico flexível 2,5 mm²',
  solicitante: 'João Silva',
  setorProjeto: 'Reforma Galpão A',
  dataSolicitacao: '2026-09-12',
  prioridade: 'Alta',
  status: 'Pendente',
  quantidade: 100,
  unidade: 'metros',
  observacao: 'Material necessário para a reforma.'
}
```

Esse objeto representa apenas os dados utilizados atualmente para desenvolvimento do frontend.

A estrutura definitiva será definida junto ao backend Java e ao banco de dados.

---

# Cotação

A cotação é uma das principais funcionalidades da tela.

Quando o usuário clicar em:

```text
Cotar
```

o sistema abrirá o modal relacionado à solicitação.

Fluxo atual:

```text
Solicitação
      ↓
Cotar
      ↓
ModalSolicitacao
      ↓
Informações da cotação
```

Posteriormente:

```text
Informações da cotação
      ↓
Axios
      ↓
API Java
      ↓
Backend Spring Boot
      ↓
Banco de dados
```

O objetivo é permitir que o processo de cotação seja armazenado e associado à solicitação correspondente.

---

# Integração com o Backend Java

O frontend está sendo desenvolvido pensando na integração futura com um backend em:

```text
Java
Spring Boot
```

A arquitetura planejada é:

```text
Frontend React
      │
      │ HTTP / Axios
      ▼
Backend Java / Spring Boot
      │
      ▼
Banco de dados
```

O frontend será responsável pela interface e interação com o usuário.

O backend será responsável pela:

- Regras de negócio;
- Persistência;
- Validação;
- Controle dos dados;
- Gerenciamento das solicitações;
- Gerenciamento das cotações;
- Comunicação com o banco de dados.

---

# Arquitetura planejada

A comunicação completa deverá seguir uma estrutura semelhante a:

```text
                    FRONTEND
                       │
                       ▼
                     React
                       │
                       ▼
                   Pages
                       │
                       ▼
                 Components
                       │
                       ▼
                solicitacoesAPI
                       │
                       ▼
                    Axios
                       │
                     HTTP
                       │
                       ▼
              Spring Boot API
                       │
                       ▼
                  Controller
                       │
                       ▼
                   Service
                       │
                       ▼
                 Repository
                       │
                       ▼
                 Banco de dados
```

O frontend não terá acesso direto ao banco de dados.

Toda comunicação deverá passar pela API do backend.

---

# Exemplo de comunicação futura

Uma consulta de solicitações poderá seguir o fluxo:

```text
Usuário abre o Painel
        ↓
Solicitacoes.jsx
        ↓
solicitacoesAPI.js
        ↓
Axios
        ↓
GET /solicitacoes
        ↓
Spring Boot
        ↓
Banco de dados
        ↓
Resposta JSON
        ↓
React
        ↓
TabelaSolicitacoes
```

Da mesma forma, ao realizar uma cotação:

```text
Usuário
   ↓
Cotar
   ↓
ModalSolicitacao
   ↓
solicitacoesAPI.js
   ↓
Axios
   ↓
POST /solicitacoes/{id}/cotacao
   ↓
Spring Boot
   ↓
Banco de dados
```

Os endpoints apresentados acima são apenas exemplos de arquitetura e poderão ser alterados durante o desenvolvimento do backend.

---

# Fluxo geral da aplicação

O fluxo visual atual pode ser representado como:

```text
Usuário
   │
   ▼
Layout
   │
   ├── Header
   │
   ├── Sidebar
   │
   └── Solicitacoes
          │
          ├── FiltroSolicitacoes
          │
          └── TabelaSolicitacoes
                  │
                  ├── Ver
                  │      │
                  │      ▼
                  │   ModalSolicitacao
                  │
                  └── Cotar
                         │
                         ▼
                    ModalSolicitacao
```

---

# Fluxo do usuário

O fluxo esperado para o administrador é:

```text
Acessar o sistema
       ↓
Abrir Solicitações
       ↓
Visualizar solicitações
       ↓
Pesquisar ou aplicar filtros
       ↓
Selecionar uma solicitação
       ↓
Ver detalhes ou realizar cotação
       ↓
Acompanhar alteração do status
```

O objetivo é permitir que o administrador tenha uma visão centralizada do processo de compra.

---

# Dados simulados

Enquanto o backend ainda não está implementado, o frontend utiliza dados simulados.

Esses dados servem para:

- Desenvolver a interface;
- Testar os filtros;
- Testar a paginação;
- Testar a tabela;
- Testar os status;
- Testar as prioridades;
- Testar o modal;
- Simular o processo de cotação.

Quando a API Java estiver disponível, os dados simulados serão substituídos pelas respostas do backend.

---

# Separação entre frontend e backend

A aplicação foi organizada para manter uma separação clara entre interface e regras de negócio.

## Frontend

Responsável por:

- Interface;
- Formulários;
- Tabelas;
- Filtros;
- Navegação;
- Modais;
- Interação com o usuário;
- Consumo da API.

## Backend

Responsável futuramente por:

- Regras de negócio;
- Autenticação;
- Autorização;
- Persistência;
- Banco de dados;
- Validação;
- Solicitações;
- Cotações;
- Status;
- Usuários.

Essa separação facilita a manutenção e evolução do sistema.

---

# Execução do projeto

Para instalar as dependências do projeto, execute:

```bash
npm install
```

Depois, para iniciar o servidor de desenvolvimento:

```bash
npm run dev
```

O Vite exibirá no terminal o endereço local para acessar a aplicação.

Normalmente será algo semelhante a:

```text
http://localhost:5173
```

O endereço pode variar dependendo da configuração do ambiente.

---

# Build para produção

Para gerar a versão de produção:

```bash
npm run build
```

O Vite irá gerar os arquivos otimizados para publicação.

Para testar a versão de produção localmente:

```bash
npm run preview
```

---

# Desenvolvimento

Durante o desenvolvimento, recomenda-se manter a seguinte separação:

```text
pages/
    Organização das telas

components/
    Componentes reutilizáveis

api/
    Comunicação com backend

styles/
    Estilos específicos

assets/
    Arquivos visuais
```

Evitar colocar toda a lógica de uma funcionalidade dentro de um único componente ajuda a manter o projeto organizado conforme novas funcionalidades forem adicionadas.

---

# Evolução planejada

Conforme o projeto evoluir, novas funcionalidades poderão ser adicionadas.

Possíveis áreas futuras:

```text
Dashboard
Solicitações
Nova solicitação
Orçamentos
Estoque
Projetos
Usuários
```

Também poderão ser criados novos componentes quando existir uma necessidade real, como:

```text
components/

├── Forms/
├── Cards/
└── Modals/
```

Novas páginas poderão ser adicionadas em:

```text
pages/

├── Dashboard.jsx
├── Solicitacoes.jsx
├── Orcamentos.jsx
├── Estoque.jsx
├── Projetos.jsx
└── Usuarios.jsx
```

A estrutura não deve crescer de forma desnecessária. Novos arquivos e pastas devem ser criados conforme novas funcionalidades realmente forem implementadas.

---

# Estado atual do projeto

Atualmente o frontend possui:

- React configurado;
- Vite configurado;
- JavaScript com JSX;
- Axios;
- Layout principal;
- Header;
- Sidebar;
- Página de solicitações;
- Filtros;
- Pesquisa;
- Tabela;
- Paginação;
- Status;
- Prioridade;
- Modal de solicitação;
- Estrutura inicial de comunicação com a API;
- Dados simulados.

A integração real com o backend Java ainda será implementada.

---

# Objetivo final

O objetivo do frontend é fornecer uma interface centralizada para acompanhamento das solicitações de compra.

O administrador deverá conseguir:

- Visualizar solicitações;
- Pesquisar pelo número;
- Pesquisar pelo material;
- Pesquisar pelo solicitante;
- Filtrar por status;
- Filtrar por prioridade;
- Filtrar por período;
- Filtrar por setor ou projeto;
- Visualizar os detalhes de uma solicitação;
- Realizar uma cotação;
- Acompanhar o status da solicitação;
- Navegar entre as diferentes áreas do sistema.

A aplicação deverá funcionar em conjunto com o backend Java para transformar os dados atualmente simulados em dados reais armazenados no banco de dados.

---

# Resumo da arquitetura

```text
SAUMEC
│
├── Frontend
│   │
│   ├── React
│   ├── JavaScript / JSX
│   ├── Vite
│   ├── CSS
│   └── Axios
│
│   ├── Layout
│   │   ├── Header
│   │   ├── Sidebar
│   │   └── Conteúdo
│   │
│   ├── Solicitações
│   │   ├── Filtros
│   │   ├── Tabela
│   │   ├── Paginação
│   │   └── Modal
│   │
│   └── API
│       └── Axios
│
└── Futuramente
    │
    └── Backend
        │
        ├── Java
        ├── Spring Boot
        ├── Controllers
        ├── Services
        ├── Repositories
        └── Banco de dados
```

---

# Status do projeto

**Em desenvolvimento.**

O frontend está sendo desenvolvido inicialmente com foco na estrutura visual e funcional do Painel de Solicitações.

A próxima etapa será realizar a integração com o backend Java, substituindo os dados simulados pelas informações reais fornecidas pela API.
