# Plano de reparos — falhas encontradas na release da Sprint 2

**Data:** 07/10/2026 · **Base:** branch `main`, commit `81516a6`
**Escopo:** backend (`Codigo/backend`) e frontend (`Codigo/frontend`)

As falhas foram encontradas lendo todo o código e usando o sistema localmente com os quatro perfis. As marcadas
como **confirmada** foram reproduzidas na API ou no navegador (os passos estão em cada item). Os 27 testes
automatizados atuais passam e o build e o lint do frontend não acusam erro — nenhuma das falhas abaixo é pega por eles.

IDs: **B** = backend, **F** = frontend. Esforço: **P** até 1 h · **M** até meio dia · **G** mais de meio dia.

## Situação da execução (07/10/2026)

Os reparos foram executados na ordem de gravidade (Críticas → Altas → Médias → Baixas), na branch local
`fix/plano-de-reparos`, **sem commit**.

| Situação | Itens |
| --- | --- |
| Corrigidos (32) | Críticas: B01, B04, F01, F03 · Altas: B02, B03, B05, B10, F02, F04, F12 · Médias: B06, B07, B08, B09, B11, F05, F06, F07, F08, F09, F10, F11 · Baixas: B13, B14, B15, F13, F14, F15, F16, F18, F20 |
| Adiados (4) | B16 (tabela de permissões — é a tela T12 da Sprint 3), B12 (paginação das solicitações no servidor), F17 (envio do arquivo anexo — depende do RF14, Bloco 2), F19 (padronização visual de todas as telas) |
| Encontrado nos testes e corrigido | Senha atual errada na troca de senha respondia 401 e o frontend deslogava o usuário; agora responde 400 com a mensagem. |

**Como foi verificado**

- Backend: 40 testes automatizados passando (27 antigos + 13 novos em `AcessoPorPerfilTest` e
  `FluxoDeCompraTest`, que reproduzem B01, B02, B03, B04, B05, B07, B08, B09 e B11).
- Frontend: `npm run lint` e `npm run build` sem erros.
- Interface, com o sistema rodando: o Funcionário criou a solicitação #027 escolhendo o material no
  catálogo; o Comprador registrou a cotação, aprovou e registrou a compra pelo botão da tela (PC-2026-0002);
  o Almoxarifado recebeu e o saldo do material passou de 120 para 130; o painel do Funcionário mostrou
  “Entregue” sem recarregar; o catálogo ficou somente leitura para o Funcionário; a edição de usuário
  lista os grupos da API e mostra o erro ao tentar inativar o único Administrador; a troca de senha
  mostra erro e sucesso.
- Perfil de produção: a API subiu com banco em arquivo, criou o primeiro Administrador e, ao reiniciar,
  os dados continuavam lá.

**Mudanças de comportamento que a equipe precisa conhecer**

- A nova solicitação exige escolher o material no catálogo; categoria e unidade vêm dele.
- `POST /api/usuarios/cadastro` só funciona com token de Administrador.
- O token vale 8 horas e muda a cada login: entrar em outro navegador encerra a sessão anterior.
- A cotação agora aceita várias propostas por solicitação (tabela `proposta_fornecedor`); a aprovada é
  copiada para a solicitação e a compra fica ligada ao fornecedor cadastrado.
- Senhas precisam de pelo menos 6 caracteres.
- Os nomes dos status continuam os atuais (Pendente, Cotado, Aprovado, Compra realizada, Entregue), agora
  centralizados em `StatusSolicitacao.java` e `data/statusSolicitacao.js`. Alinhar com os nomes do RF27
  depende de validação com a cliente.

## 1. Resumo

| Gravidade | Backend | Frontend | Total |
| --- | :---: | :---: | :---: |
| Crítica — bloqueia o fluxo principal ou é falha de segurança grave | 2 | 2 | 4 |
| Alta — perde dados, quebra regra de negócio ou expõe operações | 4 | 3 | 7 |
| Média — comportamento errado com contorno | 6 | 7 | 13 |
| Baixa — acabamento, consistência e manutenção | 4 | 8 | 12 |
| **Total** | **16** | **20** | **36** |

| ID | Gravidade | Falha | Esforço |
| --- | --- | --- | :---: |
| [B01](#b01) | Crítica | Cadastro de usuário público permite criar Administrador | P |
| [B04](#b04) | Crítica | Não há como aprovar uma cotação | M |
| [F01](#f01) | Crítica | Tela Compras quebra ao selecionar um orçamento | P |
| [F03](#f03) | Crítica | Tela de cotação só visual, com dados fixos | G |
| [B02](#b02) | Alta | Operações de solicitação e catálogo sem controle por perfil | M |
| [B03](#b03) | Alta | Status sem regra de transição; recotar “some” com a compra | M |
| [B05](#b05) | Alta | Recebimento não entra no estoque quando o nome do material difere | G |
| [B10](#b10) | Alta | Banco em memória: todos os dados se perdem ao reiniciar | M |
| [F02](#f02) | Alta | Botão “Registrar Compra” do painel não faz nada | P |
| [F04](#f04) | Alta | Erros da API viram “backend desligado” e a ação é simulada | M |
| [F12](#f12) | Alta | Nova solicitação aceita material em texto livre | M |
| [B06](#b06) | Média | Tabela `EstoqueItem` gravada e nunca lida | P |
| [B07](#b07) | Média | Excluir material com movimentação retorna erro 500 | P |
| [B08](#b08) | Média | Senha vazia é aceita | P |
| [B09](#b09) | Média | Token de acesso nunca expira nem muda | M |
| [B11](#b11) | Média | Validações de dados ausentes | M |
| [B16](#b16) | Média | Permissões presas ao nome do grupo | G |
| [F05](#f05) | Média | “Cotar” habilitado depois da aprovação e da compra | P |
| [F06](#f06) | Média | Filtro sem “Aprovado”; listas de status espalhadas | P |
| [F07](#f07) | Média | Rascunho salvo nunca é recarregado | P |
| [F08](#f08) | Média | Painel não atualiza depois de ações em outras telas | P |
| [F09](#f09) | Média | Regras do menu duplicadas em dois arquivos | P |
| [F10](#f10) | Média | Janela de edição de usuário com grupos fixos | P |
| [F11](#f11) | Média | Todos os perfis alteram o catálogo | P |
| [B12](#b12) | Baixa | Lista de solicitações sem paginação no servidor | M |
| [B13](#b13) | Baixa | Mensagens de erro sem acento e em formatos diferentes | P |
| [B14](#b14) | Baixa | Testes não cobrem compra, recebimento, solicitação e usuários | M |
| [B15](#b15) | Baixa | READMEs desatualizados | P |
| [F13](#f13) | Baixa | Moeda, data e idioma fora do padrão pt-BR | P |
| [F14](#f14) | Baixa | Itens do menu do perfil sem ação | P |
| [F15](#f15) | Baixa | “Sair” não limpa o estado da aplicação | P |
| [F16](#f16) | Baixa | Código morto e chamadas para rotas inexistentes | P |
| [F17](#f17) | Baixa | Anexo da solicitação não é enviado | M |
| [F18](#f18) | Baixa | Rótulos sem vínculo e avisos com `alert()` | P |
| [F19](#f19) | Baixa | Dois estilos visuais convivendo | M |
| [F20](#f20) | Baixa | Login mostra “senha inválida” para qualquer erro | P |

## 2. Ordem sugerida de correção

| Onda | Quando | Itens | Objetivo |
| --- | --- | --- | --- |
| 1 | Primeira semana da Sprint 3 | B01, B02, F01, F02, B04 + F03, B03 + F05, F04 | Fechar as brechas de segurança e fazer o ciclo solicitação → cotação → aprovação → compra → recebimento funcionar pela interface. |
| 2 | Segunda semana | B05 + F12, B07, B08, B06, B10, F08 | Garantir que estoque e dados não se percam nem fiquem inconsistentes. |
| 3 | Ao longo da sprint | F06, F07, F09 + B16, F10, F11, B09, B11, B12, B13, B14, B15, F13–F20 | Consistência, acabamento e testes. |

Cada correção deve vir com um teste automatizado (backend) ou um roteiro de teste manual (frontend) que reproduza o problema descrito.

## 3. Backend

### B01
**Cadastro de usuário público permite criar Administrador** · Crítica · Esforço P · **confirmada**

- **Onde:** [`VerificadorDeAcesso.java:51`](../../Codigo/backend/src/main/java/br/com/saumec/comum/VerificadorDeAcesso.java#L51) libera `/api/usuarios/cadastro` sem token; [`UsuarioService.cadastrar`](../../Codigo/backend/src/main/java/br/com/saumec/usuario/UsuarioService.java#L29) aceita qualquer grupo.
- **Reprodução:** `POST /api/usuarios/cadastro` sem token, com `"grupo": {"id": 3}` → 200; o novo usuário entra e lista todos os usuários (`GET /api/usuarios` → 200).
- **Correção:** retirar a exceção de `/api/usuarios/cadastro` no verificador (a tela de Usuários já envia o token do Administrador) ou mover o cadastro para `POST /api/usuarios` restrito ao Administrador.
- **Aceite:** cadastro sem token → 401; com token de Funcionário → 403; com token de Administrador → 200. Acrescentar o caso em `AcessoAdministradorTest`.

### B02
**Operações de solicitação e catálogo sem controle por perfil** · Alta · Esforço M · **confirmada**

- **Onde:** [`VerificadorDeAcesso.java:64-107`](../../Codigo/backend/src/main/java/br/com/saumec/comum/VerificadorDeAcesso.java#L64) só verifica perfil em compras, fornecedores, recebimentos, estoque, usuários e grupos. Ficam abertas a qualquer usuário logado: [`POST /solicitacoes/{id}/cotacoes`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoController.java#L71), [`PUT /solicitacoes/{id}/status`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoController.java#L76), `POST/PUT/DELETE /api/materiais` e [`GET /solicitacoes/{id}`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoController.java#L56) (devolve solicitação de outra pessoa).
- **Reprodução:** com o token do Funcionário (joao): cotou a #23, mudou o status para “Aprovado” e depois para “qualquer coisa”; criou um material no catálogo; leu a #19, que é do Carlos. Todas as chamadas → 200.
- **Correção:** cotação e status só para Comprador/Administrador; escrita no catálogo para Comprador, Almoxarifado e Administrador; `GET /solicitacoes/{id}` só para o solicitante, Comprador e Administrador. A médio prazo, trocar o `if` por nome de grupo por uma tabela de permissões (B16).
- **Aceite:** as mesmas chamadas com token de Funcionário → 403; testes no estilo de `EstoqueAcessoTest`.

### B03
**Status sem regra de transição; recotar “some” com a compra** · Alta · Esforço M · **confirmada**

- **Onde:** [`SolicitacaoService.atualizarStatus`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoService.java#L177) grava qualquer texto; [`SolicitacaoService.cotar`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoService.java#L156) aceita qualquer status e volta para “Cotado”.
- **Reprodução:** a #19 tem compra registrada (“Compra realizada”). Cotar a #19 muda o status para “Cotado”; a compra PC-2026-0001 some do Recebimento (que só lista “Compra realizada”) e a solicitação não volta para Compras (já tem compra). O pedido fica órfão.
- **Correção:** criar `enum StatusSolicitacao` com as transições permitidas (Pendente → Cotado → Aprovado → Compra realizada → Entregue, mais Cancelado); cotar só em Pendente/Cotado; `atualizarStatus` rejeita transição inválida com 400. Alinhar os nomes com o RF27 e usar a mesma lista no frontend (F06).
- **Aceite:** cotar solicitação com compra → 400; status desconhecido → 400.

### B04
**Não há como aprovar uma cotação** · Crítica · Esforço M (aprovar) + G (várias cotações)

- **Onde:** [`CompraService.java:114`](../../Codigo/backend/src/main/java/br/com/saumec/compra/CompraService.java#L114) exige status “Aprovado”, mas nenhuma tela grava esse status e `Cotacao.dataAprovacao` nunca é preenchida pelo código. Só o item de exemplo #024 chega a Compras.
- **Correção:** criar `POST /api/solicitacoes/{id}/aprovar` (Comprador/Administrador) que valida a cotação, grava `dataAprovacao` e muda para “Aprovado”; ligar ao botão “Encaminhar/Aprovar” da tela de cotação (F03). Para atender o RF25 (comparar cotações), transformar `Cotacao` em entidade (várias por solicitação, com `fornecedor_id` e indicador de aprovada).
- **Aceite:** solicitação nova percorre Pendente → Cotado → Aprovado → Compra realizada → Entregue só pela interface.

### B05
**Recebimento não entra no estoque quando o nome do material difere** · Alta · Esforço G · **confirmada**

- **Onde:** [`EstoqueService.registrarEntrada`](../../Codigo/backend/src/main/java/br/com/saumec/estoque/EstoqueService.java#L100) procura o material do catálogo pelo nome e, se não achar, só registra um aviso no log ([linha 118](../../Codigo/backend/src/main/java/br/com/saumec/estoque/EstoqueService.java#L118)). A solicitação guarda o material como texto livre ([`Solicitacao.java:20`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/Solicitacao.java#L20)).
- **Reprodução:** solicitação de “Cabo elétrico” (o catálogo tem “Cabo elétrico 10 mm²”) → cotação → aprovação → compra → recebimento de 10 m: status “Entregue”, mas o saldo continua igual.
- **Correção:** `Solicitacao` passa a ter `@ManyToOne MaterialCatalogo material` (a nova solicitação escolhe o material do catálogo — F12); o recebimento usa o id do material; se faltar o vínculo, responder 400 em vez de concluir em silêncio. Migrar os dados de exemplo.
- **Aceite:** todo recebimento confirmado gera uma movimentação de entrada; teste em `EstoqueServiceTest`.

### B06
**Tabela `EstoqueItem` gravada e nunca lida** · Média · Esforço P

- **Onde:** [`RecebimentoService.java:77`](../../Codigo/backend/src/main/java/br/com/saumec/recebimento/RecebimentoService.java#L77) e [`registrarEntradaEstoque`](../../Codigo/backend/src/main/java/br/com/saumec/recebimento/RecebimentoService.java#L87) atualizam `EstoqueItem`, mas a consulta de estoque usa só `MovimentacaoEstoque`. São dois “saldos” que podem divergir.
- **Correção:** apagar `EstoqueItem`, `EstoqueItemRepository` e a chamada no recebimento.
- **Aceite:** testes de estoque continuam passando; o diagrama de classes perde a classe legada.

### B07
**Excluir material com movimentação retorna erro 500** · Média · Esforço P · **confirmada**

- **Onde:** [`MaterialCatalogoService.excluir`](../../Codigo/backend/src/main/java/br/com/saumec/materialcatalogo/MaterialCatalogoService.java#L48) chama `deleteById` sem checar as movimentações; [`TratadorDeErros`](../../Codigo/backend/src/main/java/br/com/saumec/comum/TratadorDeErros.java#L22) não trata `DataIntegrityViolationException`.
- **Reprodução:** `DELETE /api/materiais/2` (Cimento CP-II, com movimentações) → 500 “Internal Server Error”.
- **Correção:** bloquear a exclusão com mensagem (“Material com movimentação de estoque; inative-o”) ou fazer exclusão lógica (`ativo = false`). Tratar `DataIntegrityViolationException` como 409 no `TratadorDeErros`.
- **Aceite:** a mesma chamada → 409 com `{ "erro": "..." }`.

### B08
**Senha vazia é aceita** · Média · Esforço P · **confirmada**

- **Onde:** [`UsuarioService.alterarSenha`](../../Codigo/backend/src/main/java/br/com/saumec/usuario/UsuarioService.java#L115), `cadastrar` e `atualizar` não validam a nova senha; `alterarSenha` também não confere se o usuário logado é o dono do id.
- **Reprodução:** `PUT /api/usuarios/2/senha` com `novaSenha: ""` → 200; em seguida o login com senha vazia funciona.
- **Correção:** exigir senha não vazia com tamanho mínimo (ex.: 6); em `alterarSenha`, comparar o id com o usuário do token.
- **Aceite:** senha vazia ou curta → 400; trocar a senha de outro usuário → 403.

### B09
**Token de acesso nunca expira nem muda** · Média · Esforço M · **confirmada**

- **Onde:** [`UsuarioService.java:79`](../../Codigo/backend/src/main/java/br/com/saumec/usuario/UsuarioService.java#L79) só gera token se ainda não existir; não há rota de logout.
- **Reprodução:** dois logins seguidos devolvem o mesmo token. Como “Sair” não chama a API, o token continua válido depois de sair.
- **Correção:** gerar token novo a cada login, com validade (ex.: 8 h) e `POST /api/usuarios/logout` que apaga o token. Alternativa: Spring Security com JWT.
- **Aceite:** token antigo → 401 depois do logout ou da expiração.

### B10
**Banco em memória: todos os dados se perdem ao reiniciar** · Alta · Esforço M

- **Onde:** [`application.properties`](../../Codigo/backend/src/main/resources/application.properties) usa `jdbc:h2:mem` com `ddl-auto=create-drop` e recria os dados do `data.sql` a cada início; o console H2 fica ligado.
- **Impacto:** inviabiliza o uso real e o RNF10 (backup diário).
- **Correção:** perfil `dev` (como hoje) e perfil `prod` com banco persistente (PostgreSQL/MySQL ou H2 em arquivo), `ddl-auto=validate` com migrações (Flyway), `data.sql` só no `dev`, console H2 desligado e rotina de backup diário.
- **Aceite:** reiniciar a API no perfil `prod` mantém as solicitações criadas.

### B11
**Validações de dados ausentes** · Média · Esforço M

- **Onde:** [`UsuarioService.atualizar`](../../Codigo/backend/src/main/java/br/com/saumec/usuario/UsuarioService.java#L136) aceita nome e e-mail vazios e permite desativar o último Administrador; `CompraService.registrar` aceita previsão de entrega anterior à data do pedido; `FornecedorService` não valida o formato do CNPJ (o mesmo CNPJ com e sem máscara passa como diferente); a solicitação aceita data de necessidade no passado.
- **Correção:** Bean Validation (`@NotBlank`, `@Email`, `@FutureOrPresent`, `@Pattern` para CNPJ) com `@Valid` nos controladores; normalizar o CNPJ (só dígitos); impedir desativar o último Administrador.
- **Aceite:** cada caso → 400 com mensagem clara.

### B12
**Lista de solicitações sem paginação no servidor** · Baixa · Esforço M

- **Onde:** [`SolicitacaoService.listar`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoService.java#L26) carrega todas as solicitações ([linha 43](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoService.java#L43)) e filtra na memória; o frontend baixa tudo e filtra de novo.
- **Correção:** consulta com filtros no banco (Specification) e paginação, como já é feito no estoque; o painel passa a pedir página a página.
- **Aceite:** teste de carga com 5.000 solicitações em menos de 3 s (RNF05).

### B13
**Mensagens de erro sem acento e em formatos diferentes** · Baixa · Esforço P

- **Onde:** mensagens como “O campo material e obrigatorio” nos serviços; `ResponseStatusException` (usuários, verificador) devolve o JSON padrão do Spring, não `{ "erro": ... }` ([`TratadorDeErros`](../../Codigo/backend/src/main/java/br/com/saumec/comum/TratadorDeErros.java)).
- **Correção:** acentuar as mensagens e tratar `ResponseStatusException` no `TratadorDeErros`; registrar no log os erros 500 com detalhes, sem enviá-los ao usuário (RNF14).

### B14
**Testes não cobrem compra, recebimento, solicitação e usuários** · Baixa · Esforço M

- **Onde:** `src/test` tem só os testes de estoque e de acesso (27 testes).
- **Correção:** um teste por falha corrigida (B01–B11) e um teste do fluxo completo (solicitação → cotação → aprovação → compra → recebimento → saldo).

### B15
**READMEs desatualizados** · Baixa · Esforço P

- **Onde:** [`Codigo/backend/README.md`](../../Codigo/backend/README.md) descreve só o módulo de solicitações e o solicitante como texto; o [README da raiz](../../README.md) não tem instruções de execução.
- **Correção:** atualizar com todos os módulos, usuários de teste, comandos para rodar backend e frontend e perfis `dev`/`prod`.

### B16
**Permissões presas ao nome do grupo** · Média · Esforço G

- **Onde:** [`VerificadorDeAcesso.java:64-107`](../../Codigo/backend/src/main/java/br/com/saumec/comum/VerificadorDeAcesso.java#L64), [`SolicitacaoService.java:26-45`](../../Codigo/backend/src/main/java/br/com/saumec/solicitacao/SolicitacaoService.java#L26), [`permissoes.js`](../../Codigo/frontend/src/auth/permissoes.js) e [`Sidebar.jsx`](../../Codigo/frontend/src/components/Layout/Sidebar.jsx) comparam o texto “Comprador”, “Almoxarifado” etc. Um grupo novo criado por `POST /api/grupos` não acessa nada, e renomear um grupo quebra o acesso.
- **Correção:** tabela de permissões (grupo × funcionalidade) lida pelo backend e enviada ao frontend no login; base da tela de controle de acesso (T9) e do RF02.

## 4. Frontend

### F01
**Tela Compras quebra ao selecionar um orçamento** · Crítica · Esforço P · **confirmada**

- **Onde:** [`Compra.jsx:14`](../../Codigo/frontend/src/pages/Compra/Compra.jsx#L14) mostra `{orcamento.solicitante}`, que é um objeto (id, nome, e-mail, grupo).
- **Reprodução:** entrar como Comprador → Compras → marcar o ORC-024. A tela fica em branco; console: “Objects are not valid as a React child”.
- **Correção:** `{orcamento.solicitante?.nome}`.
- **Aceite:** o formulário de pedido aparece e a compra é registrada.

### F02
**Botão “Registrar Compra” do painel não faz nada** · Alta · Esforço P · **confirmada**

- **Onde:** [`App.jsx:193-197`](../../Codigo/frontend/src/App.jsx#L193) não passa `abrirPaginaCompra` ao `PainelSolicitacoes`; o botão chama `abrirPaginaCompra?.(...)` e nada acontece. `CompraPage` também não aceita uma solicitação pré-selecionada.
- **Correção:** criar `abrirPaginaCompra(solicitacao)` no `App` (guarda a seleção e abre `compras`) e uma prop `orcamentoInicial` em `CompraPage`, que seleciona o item depois de carregar a lista.
- **Aceite:** clicar no botão abre Compras com o orçamento já marcado.

### F03
**Tela de cotação só visual, com dados fixos** · Crítica · Esforço G · **confirmada**

- **Onde:** [`CotacaoPage.jsx:7`](../../Codigo/frontend/src/pages/Cotacao/CotacaoPage.jsx#L7) ignora a solicitação recebida do `App`; [`Cotacao.jsx`](../../Codigo/frontend/src/pages/Cotacao/Cotacao.jsx) mostra “#023” fixo; [`TabelaCotacao.jsx`](../../Codigo/frontend/src/components/Table/TabelaCotacao.jsx) tem três cotações fixas; [`CotacaoForm.jsx:35-37`](../../Codigo/frontend/src/pages/Cotacao/CotacaoForm.jsx#L35) só faz `console.log` e `alert`; “Encaminhar” só exibe `alert`.
- **Correção:** receber a solicitação; listar as cotações da API; o formulário grava pela API (fornecedor escolhido da lista de fornecedores ativos, valor, prazo, condição de pagamento, validade); “Aprovar” chama a rota de B04. Sem solicitação escolhida (menu “Orçamentos”), mostrar a lista de solicitações pendentes de cotação.
- **Aceite:** cotação gravada aparece no “Ver” do painel; a aprovação leva o item para Compras.

### F04
**Erros da API viram “backend desligado” e a ação é simulada** · Alta · Esforço M

- **Onde:** [`SolicitacaoMaterial.jsx:80-87`](../../Codigo/frontend/src/pages/SolicitacaoMaterial.jsx#L80) — qualquer erro (inclusive 400 de validação) adiciona a solicitação só na tela; [`App.jsx:101-112`](../../Codigo/frontend/src/App.jsx#L101) — erro ao cotar marca “Cotado” localmente; [`App.jsx:60`](../../Codigo/frontend/src/App.jsx#L60) e as telas de Catálogo, Fornecedores e Recebimento — qualquer erro (403, 500) carrega dados de exemplo.
- **Correção:** usar o modo demonstração só quando não houver resposta (`!erro.response`); nos demais casos mostrar `erro.response.data.erro`. Para a release, considerar remover o modo demonstração.
- **Aceite:** uma solicitação inválida mostra a mensagem da API e não aparece no painel.

### F05
**“Cotar” habilitado depois da aprovação e da compra** · Média · Esforço P

- **Onde:** [`TabelaPainelSolicitacoes.jsx:164-171`](../../Codigo/frontend/src/components/Table/TabelaPainelSolicitacoes.jsx#L164) desabilita só em Finalizado, Recebido e Entregue. Junto com B03, recotar um item com compra deixa o pedido órfão.
- **Correção:** habilitar “Cotar” só em Pendente e Cotado (mesma regra do backend).

### F06
**Filtro sem “Aprovado”; listas de status espalhadas** · Média · Esforço P

- **Onde:** [`FiltroPainelSolicitacoes.jsx:36-56`](../../Codigo/frontend/src/components/Filters/FiltroPainelSolicitacoes.jsx#L36) não tem “Aprovado”; os status também estão fixos em `TabelaPainelSolicitacoes` e `App`; a lista de setores ([linha 114](../../Codigo/frontend/src/components/Filters/FiltroPainelSolicitacoes.jsx#L114)) repete `opcoesSolicitacaoMaterial.js`.
- **Correção:** um único arquivo de constantes de status (alinhado ao enum de B03) e de setores, usado pelo filtro, pela tabela e pelo formulário.

### F07
**Rascunho salvo nunca é recarregado** · Média · Esforço P

- **Onde:** [`SolicitacaoMaterial.jsx:47`](../../Codigo/frontend/src/pages/SolicitacaoMaterial.jsx#L47) grava `rascunhoSolicitacaoMaterial` no navegador, mas nada lê esse dado.
- **Correção:** iniciar o formulário com o rascunho salvo (se existir) e oferecer “Descartar rascunho”. Alternativa do caso de uso UC02: gravar no servidor com status “Rascunho”.

### F08
**Painel não atualiza depois de ações em outras telas** · Média · Esforço P

- **Onde:** [`App.jsx:47-64`](../../Codigo/frontend/src/App.jsx#L47) busca as solicitações só quando o usuário entra.
- **Efeito esperado pelo código:** depois de confirmar um recebimento, o painel continua mostrando “Compra realizada” até a página ser recarregada.
- **Correção:** buscar de novo ao abrir o painel (dependência de `paginaAtual === 'painel'`) ou após cada ação que muda status.

### F09
**Regras do menu duplicadas em dois arquivos** · Média · Esforço P

- **Onde:** [`Sidebar.jsx:2-6`](../../Codigo/frontend/src/components/Layout/Sidebar.jsx#L2) decide o menu por nome de grupo, enquanto [`permissoes.js`](../../Codigo/frontend/src/auth/permissoes.js) já tem `paginasPorPerfil` e `itensMenu` (não usados pelo menu).
- **Correção:** o menu passa a ser `itensMenu.filter(item => usuarioPodeAcessar(usuario, item.pagina))`; depois, ler as permissões da API (B16).

### F10
**Janela de edição de usuário com grupos fixos** · Média · Esforço P

- **Onde:** [`ModalEditarUsuario.jsx:80-88`](../../Codigo/frontend/src/components/modal/ModalEditarUsuario.jsx#L80) lista os grupos 1 a 4 fixos e não recebe a lista `grupos` carregada pela tela de Usuários; os dois modais começam com `grupoId: 1` (Funcionário) sem o usuário escolher.
- **Correção:** passar `grupos` para o modal de edição e montar as opções a partir dela; começar sem grupo selecionado.

### F11
**Todos os perfis alteram o catálogo** · Média · Esforço P

- **Onde:** [`CatalogoMateriaisPage.jsx`](../../Codigo/frontend/src/pages/CatalogoMateriaisPage.jsx#L133) mostra formulário, “Editar” e “Excluir” para o Funcionário (e a API aceita — B02).
- **Correção:** Funcionário só consulta; formulário e ações para Compras, Almoxarifado e Administrador (como na especificação da T4).

### F12
**Nova solicitação aceita material em texto livre** · Alta · Esforço M

- **Onde:** [`FormularioSolicitacaoMaterial.jsx:31-40`](../../Codigo/frontend/src/components/FormularioSolicitacaoMaterial.jsx#L31).
- **Impacto:** é a origem de B05 (estoque não recebe) e impede o alerta de saldo (RF30).
- **Correção:** campo de busca/seleção no catálogo (`/api/materiais`) que preenche categoria e unidade; para material novo, orientar o pedido de cadastro ao Compras.

### F13
**Moeda, data e idioma fora do padrão pt-BR** · Baixa · Esforço P

- **Onde:** valores com `toFixed(2)` aparecem como “R$ 10.00” ([`Compra.jsx:42`](../../Codigo/frontend/src/pages/Compra/Compra.jsx#L42), [`CompraForm.jsx:90`](../../Codigo/frontend/src/pages/Compra/CompraForm.jsx#L90), [`TabelaCompra.jsx:72`](../../Codigo/frontend/src/components/Table/TabelaCompra.jsx#L72), [`ModalPainelSolicitacao.jsx:148`](../../Codigo/frontend/src/components/ModalPainelSolicitacao.jsx#L148)); a previsão no recebimento aparece como aaaa-mm-dd ([`RecebimentoMateriaisPage.jsx:255`](../../Codigo/frontend/src/pages/RecebimentoMateriaisPage.jsx#L255)); [`index.html`](../../Codigo/frontend/index.html) tem `lang="en"`, título “frontend” e aponta para um `favicon.svg` que não existe.
- **Correção:** utilitário único com `Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })` e `formatarData`; `lang="pt-BR"`, título “SAUMEC” e ícone em `public/`.

### F14
**Itens do menu do perfil sem ação** · Baixa · Esforço P

- **Onde:** [`Header.jsx:88-101`](../../Codigo/frontend/src/components/Layout/Header.jsx#L88) — “Meu perfil”, “Configurações” e “Ajuda” só fecham o menu.
- **Correção:** “Meu perfil” abre a troca de senha (RF04, usando a API existente); retirar os demais até existirem.

### F15
**“Sair” não limpa o estado da aplicação** · Baixa · Esforço P

- **Onde:** [`Sidebar.jsx:8-12`](../../Codigo/frontend/src/components/Layout/Sidebar.jsx#L8) apaga o `localStorage` e muda de página, mas o `App` mantém `usuarioLogado` e a lista de solicitações do usuário anterior; o token não é invalidado (B09).
- **Correção:** uma função `sair()` no `App` que limpa o estado, chama o logout da API e volta ao login; usada pelo menu lateral e pelo menu do perfil.

### F16
**Código morto e chamadas para rotas inexistentes** · Baixa · Esforço P

- **Onde:** [`pages/Solicitacoes.jsx`](../../Codigo/frontend/src/pages/Solicitacoes.jsx) importa componentes que não existem (`FiltroSolicitacoes`, `TabelaSolicitacoes`) e não é usada; [`data/solicitacoesIniciais.js`](../../Codigo/frontend/src/data/solicitacoesIniciais.js); [`FormularioCadastro.jsx`](../../Codigo/frontend/src/components/Login/FormularioCadastro.jsx) todo comentado; o formulário de cotação dentro do [`ModalPainelSolicitacao.jsx`](../../Codigo/frontend/src/components/ModalPainelSolicitacao.jsx#L47) nunca é aberto; [`atualizarSolicitacao`](../../Codigo/frontend/src/services/solicitacoesApi.js#L57) chama `PUT /solicitacoes/{id}`, que não existe; `cadastrarUsuario` e `irParaRecuperarSenha` vazios no [`App.jsx:136-144`](../../Codigo/frontend/src/App.jsx#L136).
- **Correção:** remover.

### F17
**Anexo da solicitação não é enviado** · Baixa · Esforço M

- **Onde:** [`SolicitacaoMaterial.jsx:71`](../../Codigo/frontend/src/pages/SolicitacaoMaterial.jsx#L71) envia só `anexo.name`.
- **Correção:** rota de upload (multipart) com armazenamento do arquivo, ou esconder o campo até existir (RF14 está no Bloco 2).

### F18
**Rótulos sem vínculo e avisos com `alert()`** · Baixa · Esforço P

- **Onde:** [`FormularioSolicitacaoMaterial.jsx:154`](../../Codigo/frontend/src/components/FormularioSolicitacaoMaterial.jsx#L154) (`htmlFor="observacao"` para o campo `observacoes`); rótulos dos filtros sem `htmlFor`; mensagens com `alert()` em [`UsuariosPage.jsx`](../../Codigo/frontend/src/pages/UsuariosPage.jsx#L34).
- **Correção:** ligar rótulos e campos; trocar `alert()` pela mensagem na própria tela, como nas demais páginas.

### F19
**Dois estilos visuais convivendo** · Baixa · Esforço M

- **Onde:** Login, Fornecedores e Catálogo usam o visual novo (faixa azul); Painel, Nova solicitação, Cotação, Compras, Recebimento, Estoque e Usuários continuam no estilo cinza.
- **Correção:** aplicar o mesmo padrão (cores, cabeçalho de página, botões) a todas as telas.

### F20
**Login mostra “senha inválida” para qualquer erro** · Baixa · Esforço P

- **Onde:** [`LoginCadastro.jsx:50-55`](../../Codigo/frontend/src/pages/LoginCadastro.jsx#L50) — sem conexão ou erro 500 também aparece “E-mail ou senha inválidos.”
- **Correção:** distinguir 401 (credenciais), 403 (usuário desativado) e falta de resposta (“Não foi possível conectar ao servidor”).

## 5. Verificação após as correções

Roteiro mínimo para fechar a onda 1, com o backend reiniciado (dados do `data.sql`):

1. Sem token, `POST /api/usuarios/cadastro` → 401.
2. Funcionário cria solicitação de um material do catálogo → aparece no painel como Pendente.
3. Funcionário tenta cotar ou mudar status pela API → 403.
4. Comprador cota (escolhendo o fornecedor da lista) e aprova → status Aprovado.
5. Comprador clica em “Registrar Compra” no painel → abre Compras com o item marcado; registra → Compra realizada.
6. Almoxarifado confirma o recebimento → Entregue; o saldo do material aumenta na Consulta de Estoque.
7. O painel mostra o novo status sem recarregar a página.
