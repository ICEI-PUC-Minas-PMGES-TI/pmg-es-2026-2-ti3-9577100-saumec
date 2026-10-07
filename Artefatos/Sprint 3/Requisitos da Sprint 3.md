# Requisitos da Sprint 3

**Projeto:** SAUMEC Flow — Sistema de Gestão de Projetos, Compras e Estoque
**Período:** 07/10/2026 a 28/10/2026 · **Entrega de documentação:** 21/10/2026 · **Release e apresentação:** 28/10/2026
**Base:** [Análise de requisitos da Sprint 2](<../Sprint 2/Análise de requisitos - Sprint 2.md>) e [Plano de reparos](<Plano de reparos.md>)

## 1. Meta da sprint

**Fechar o Bloco 1 do Documento de Visão (compras e estoque) de ponta a ponta pela interface**: corrigir as falhas
que hoje impedem o ciclo solicitação → cotação → aprovação → compra → recebimento, completar o controle de estoque
(baixa e sobras) e tornar as permissões configuráveis. Em paralelo, iniciar o diagrama de classes implementadas, como
pede o cronograma.

A coluna “Prioridade” separa o que é obrigatório para a meta (**Must**), o que deve entrar se o obrigatório estiver
pronto (**Should**) e o que fica para a Sprint 4 se faltar tempo (**Could**). Os responsáveis ficam a definir no
planejamento da equipe.

## 2. Correções que entram antes de tudo

Itens do plano de reparos que bloqueiam a meta ou são falhas de segurança.

| # | Itens do plano | O que muda para o usuário | Prioridade | Esforço |
| --- | --- | --- | :---: | :---: |
| C1 | B01, B02 | Só o Administrador cria usuários; Funcionário não consegue cotar, aprovar, mudar status nem alterar o catálogo pela API. | Must | M |
| C2 | F01, F02 | A tela Compras abre e registra a compra; o botão “Registrar Compra” do painel leva direto ao formulário. | Must | P |
| C3 | B03, F05, F06 | Lista única de status (alinhada ao RF27) com transições válidas; não é mais possível recotar item já comprado. | Must | M |
| C4 | F04 | Erros da API aparecem como mensagem; nada é “salvo” só na tela. | Must | M |
| C5 | B05, F12, B06 | A nova solicitação escolhe o material do catálogo; todo recebimento entra no estoque. | Must | G |
| C6 | B10 | Perfil de produção com banco persistente e backup diário (RNF10). | Must | M |
| C7 | B07, B08, F08 | Exclusão de material com movimentação bloqueada com mensagem; senha vazia recusada; painel sempre atualizado. | Should | P |
| C8 | Demais itens do plano (onda 3) | Acabamento, consistência e testes. | Could | — |

## 3. Requisitos funcionais

| # | Tela / entrega | Requisitos | Descrição | Perfis | Prioridade | Esforço |
| --- | --- | --- | --- | --- | :---: | :---: |
| T10 | Cotação integrada e aprovação | RF25, RF27 | Refazer a tela de cotação ligada à API: várias cotações por solicitação, fornecedor escolhido da lista de fornecedores ativos, valor, prazo, condição de pagamento e validade; tabela para comparar; “Aprovar” grava a cotação escolhida e muda o status para Aprovado (B04, F03). Sem solicitação escolhida, a tela lista as solicitações pendentes de cotação. | Comprador, Administrador | Must | G |
| T11 | Registro de compra vinculado | RF26, RF27 | Compra registrada a partir da cotação aprovada, com o fornecedor cadastrado (id), e status “Comprado / pendente de entrega” conforme o nome fixado em C3. | Comprador, Administrador | Must | M |
| T12 | Controle de acesso por grupo | RF02, RNF02 | Tela para o Administrador criar grupos e marcar, numa matriz itens do menu × grupos, o que cada grupo acessa (esboço “Controle de acesso” da Sprint 2). As permissões ficam no banco e valem para o menu e para a API (B16, F09, F10). | Administrador | Must | G |
| T13 | Baixa de material | RF33, RNF07 | Almoxarifado registra a saída de material do estoque informando material, quantidade, projeto/setor e observação. Não permite saldo negativo; grava a movimentação “Baixa” de forma transacional. | Almoxarifado, Administrador | Must | M |
| T14 | Sobras de matéria-prima | RF34, RF29 | Registrar sobra (material, quantidade, origem) que volta ao saldo disponível; a Consulta de Estoque passa a mostrar quanto do saldo é sobra e permite filtrar por sobras. | Almoxarifado, Comprador, Administrador | Should | M |
| T15 | Divergência e recebimento parcial | RF32 | No recebimento, informar o tipo de divergência (quantidade, item incorreto, avaria); quantidade menor que a pedida deixa o saldo restante pendente de entrega. | Almoxarifado, Administrador | Should | M |
| T16 | Histórico da solicitação | RF43, RF28, RNF04 | Registrar quem alterou o quê e quando em solicitações, cotações, compras, materiais e movimentações; mostrar a linha do tempo na janela “Ver” (esboço “Acompanhamento” da Sprint 1). | Todos (leitura) | Should | G |
| T17 | Alterar a própria senha | RF04 | “Meu perfil” abre a troca de senha (senha atual, nova e confirmação) usando a API existente, já com a validação de B08. | Todos | Should | P |
| T18 | Alerta de saldo e aviso de novas solicitações | RF30, RF23 | Ao cotar, o comprador vê se o material tem saldo ou sobra no estoque; o menu “Solicitações” mostra quantas solicitações novas aguardam cotação. | Comprador, Administrador | Could | M |
| T19 | Priorização da fila | RF24 | O comprador ordena a fila por prioridade e data de necessidade e pode ajustar a prioridade de uma solicitação. | Comprador, Administrador | Could | P |
| T20 | Rascunho recuperável | UC02 | O rascunho da nova solicitação é recarregado ao voltar à tela e pode ser descartado (F07). | Funcionário | Could | P |

## 4. Requisitos não funcionais e técnicos

| # | Requisito | Descrição | Prioridade |
| --- | --- | --- | :---: |
| N1 | RNF10 | Banco persistente no perfil de produção e rotina de backup diário com retenção de 30 dias (ver C6). | Must |
| N2 | RNF02 | Toda rota da API verificada por permissão (C1 e T12). | Must |
| N3 | RNF04 | Auditoria com usuário, data/hora e valores anterior e posterior (T16). | Should |
| N4 | RNF05 | Paginação no servidor para a lista de solicitações, com teste de 5.000 registros (B12). | Should |
| N5 | RNF13 | Moeda, datas e idioma em pt-BR em todas as telas (F13). | Should |
| N6 | Qualidade | Teste automatizado do fluxo completo e um teste para cada falha corrigida (B14). | Should |
| N7 | RNF14 | Mensagens de erro padronizadas e log dos erros internos (B13). | Could |

## 5. Entregas de documentação (21/10/2026)

| Entrega | O que atualizar |
| --- | --- |
| Documento de Interface de Usuário atualizado | Partir da versão 2.1 (`Sprint 2/Interface de usuário`) e acrescentar ou substituir as telas T10–T20, com captura da tela real, campos e comandos. |
| Diagrama de casos de uso implementados | Partir do diagrama da Sprint 2; incluir Aprovar cotação, Configurar acesso por grupo, Registrar baixa, Registrar sobra, Alterar senha e Consultar histórico; remover a marcação de “parcial” do que for corrigido. |
| Diagrama de classes implementadas | Partir dos dois diagramas da Sprint 2 (domínio e camadas); refletir `Cotacao` como entidade ligada a `Fornecedor`, `Solicitacao` ligada a `MaterialCatalogo`, a tabela de permissões, o histórico e a remoção de `EstoqueItem`. |
| Ata de reunião com a cliente | Validar com a Mariana a lista única de status, a regra de aprovação da cotação e quem pode alterar o catálogo. |
| Planejamento da Sprint 4 (28/10) | Ver seção 6. |
| Retrospectiva da Sprint 3 (28/10) | O que funcionou, o que travou e o que mudar. |

## 6. Fora da Sprint 3 (previsão)

| Sprint | Escopo previsto | Requisitos |
| --- | --- | --- |
| 4 (28/10 a 11/11) | Bloco 2: painel Kanban com as seis etapas, campos obrigatórios por etapa, registro de mudança de etapa, clientes, projetos e OS, lista de materiais por projeto, vínculo material–projeto, anexos; casos de uso descritivos. | RF05, RF09–RF14, RF18–RF20 |
| 5 (11/11 a 25/11) | Bloco 3 e fechamento: leads, orçamento comercial e desfecho, contrato de venda, apontamento e consolidação de horas, entrega ao cliente, garantia, indicadores e exportação. | RF06, RF15–RF17, RF35–RF42, RF44 |

## 7. Critérios de pronto da Sprint 3

- Ciclo completo pela interface, sem chamadas manuais à API: solicitação (material do catálogo) → cotação → aprovação → compra → recebimento → saldo atualizado → baixa.
- Nenhuma falha crítica ou alta do plano de reparos aberta.
- Permissões configuradas pela tela T12 valem no menu e na API.
- Dados mantidos depois de reiniciar a API no perfil de produção.
- Testes automatizados passando, incluindo o teste do fluxo completo.
- Documentação da seção 5 entregue em 21/10 e ata validada com a cliente.
