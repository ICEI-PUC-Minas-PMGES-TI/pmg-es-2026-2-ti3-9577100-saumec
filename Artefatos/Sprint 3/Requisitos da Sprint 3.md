# Planejamento da Sprint 3

**Projeto:** SAUMEC Flow — Sistema de Gestão de Projetos, Compras e Estoque
**Período:** 07/10/2026 a 28/10/2026 · **Entrega da documentação:** 21/10/2026 · **Entrega final:** 28/10/2026
**Cliente:** Mariana Satiro — Analista de Compras, SAUMEC
**Equipe:** André Fortini, Ana Luiza Cavalcante, Gabriel Martins, Gustavo Fitipaldi, Rafael Oliveira

Versão em PDF: [Planejamento da Sprint 3.pdf](<Planejamento da Sprint 3.pdf>).

## 1. Objetivo da Sprint

Com o ciclo de compras e estoque básico entregue na Sprint 2, a Sprint 3 inicia o **Bloco 2** do Documento de Visão: o
comercial cadastra o cliente e registra o orçamento; o projetista cadastra o projeto do cliente, as ordens de serviço (OS),
a lista de materiais e os prazos de cada setor; e o painel Kanban passa a mostrar os cards por etapa, impedindo o avanço sem
os campos obrigatórios. A solicitação de compra passa a ser vinculada a um Projeto/OS, o que liga as compras ao projeto.

A sprint também inclui os perfis **Comercial** e **Engenharia/Projetista** no controle de acesso, com o menu exibindo apenas
as telas permitidas a cada perfil.

**Etapas do Kanban (RF09):** Orçamento, Venda, Projeto, Produção, Entrega e Garantia.

## 2. Requisitos incluídos

| ID | Requisito (Documento de Visão) | Prior. | Tarefas |
| --- | --- | --- | --- |
| RF02 | O administrador define os perfis e as permissões de acesso por área de atuação. | Alta | T9 |
| RF05 | O comercial cadastra e mantém os clientes. | Alta | T1 |
| RF09 | O sistema apresenta o painel Kanban com as etapas Orçamento, Venda, Projeto, Produção, Entrega e Garantia. | Alta | T6 |
| RF10 | O usuário move o card do projeto para a etapa seguinte do fluxo. | Alta | T6 |
| RF11 | O sistema impede o avanço de etapa enquanto os campos obrigatórios da etapa atual não estiverem preenchidos. | Alta | T6 |
| RF15 | O comercial registra o orçamento com levantamento técnico, materiais previstos, prazo e preço estimado. | Alta | T2 |
| RF18 | O projetista cadastra o projeto do cliente e as ordens de serviço (OS) relacionadas. | Alta | T3 |
| RF19 | O projetista cadastra a lista de materiais necessários por projeto ou OS. | Alta | T4 |
| RF20 | O projetista define os prazos internos de cada setor envolvido no projeto. | Média | T5 |
| RF21 | O funcionário solicita a compra de material informando material, quantidade, projeto/OS e prazo desejado. | Alta | T7 |
| RF22 | O sistema valida os campos obrigatórios da solicitação, impedindo o registro de pedidos incompletos. | Alta | T7 |
| RF23 | O sistema notifica o responsável pelas compras sobre novas solicitações. | Média | T8 |
| RNF02 | O sistema deve exigir autenticação e aplicar controle de acesso por perfil em todas as telas e operações. | Alta | T9 |

## 3. Tarefas e responsáveis

| Tela | Perfil | Requisitos | Tipo | Descrição | Responsável |
| --- | --- | --- | --- | --- | --- |
| **T1.** Clientes | Comercial | RF05 | Novo | Lista e formulário de cadastro/edição de clientes, usados depois em orçamento e projeto. | Gustavo |
| **T2.** Orçamento | Comercial | RF15 | Novo | Formulário do orçamento com levantamento técnico, materiais previstos, prazo e preço estimado. Ao salvar, cria o card na etapa "Orçamento" do Kanban. | Rafael |
| **T3.** Projetos e OS | Engenharia / Projetista | RF18 | Novo | Cadastro do projeto do cliente e das ordens de serviço relacionadas. | Ana |
| **T4.** Lista de materiais | Engenharia / Projetista | RF19 | Novo | Define os materiais necessários por projeto ou OS, a partir do catálogo. Esse vínculo é a base para a rastreabilidade das compras. | Rafael |
| **T5.** Prazos internos | Engenharia / Projetista | RF20 | Novo | Define o prazo de cada setor envolvido no projeto. | André |
| **T6.** Painel Kanban | Todos (conforme perfil) | RF09, RF10, RF11 | Novo | Exibe os cards por etapa e permite movê-los para a etapa seguinte. O avanço é bloqueado enquanto os campos obrigatórios da etapa atual não estiverem preenchidos. | Gustavo |
| **T7.** Solicitação de compra | Funcionário | RF21, RF22 | Ajuste | Ajuste na tela da Sprint 1: seleção obrigatória de Projeto/OS e prazo desejado. Validação que impede pedidos incompletos. | André |
| **T8.** Notificações | Compras | RF23 | Novo | Notificação interna ao comprador quando chega uma nova solicitação. Só entra se as demais telas estiverem concluídas. | A definir |
| **T9.** Controle de acesso | Admin | RF02, RNF02 | Ajuste | Inclui os perfis Comercial e Engenharia/Projetista e ajusta o menu para exibir apenas as telas permitidas. | Gabriel |

### Distribuição por responsável

| Responsável | Tarefas de código |
| --- | --- |
| André | T5, T7 |
| Ana | T3 |
| Gabriel | T9 |
| Gustavo | T1, T6 |
| Rafael | T2, T4 |
| A definir | T8 (se houver tempo) |

A documentação da sprint (seção 4) fica a cargo da equipe.

### Dependências e ordem sugerida de implementação

| Etapa | Tarefas | Motivo |
| --- | --- | --- |
| 1. Base | T1, T3, T9 | Clientes e Projetos/OS alimentam as demais telas; os perfis Comercial e Engenharia/Projetista liberam o acesso a elas. |
| 2. Intermediária | T2, T4, T5, T7 | T2 usa o cliente (T1) e o catálogo; T4, T5 e T7 dependem do Projeto/OS cadastrado em T3. |
| 3. Fechamento | T6, T8 | T6 exibe os cards criados pelo orçamento (T2) e as etapas seguintes; T8 só entra se as demais telas estiverem concluídas. |

## 4. Entregas

| Entrega | Descrição | Data |
| --- | --- | --- |
| Documento de Interface de Usuário (atualizado) | Telas novas e ajustadas da Sprint 3, com captura da tela, campos, comandos e perfil de usuário. | 21/10/2026 |
| Diagrama de Casos de Uso implementados | Atores Comercial e Engenharia/Projetista e os casos de uso da Sprint 3, em notação UML. | 21/10/2026 |
| Diagrama de Classes implementadas | Classes de domínio e camadas do backend como estão no código, incluindo cliente, orçamento, projeto/OS, lista de materiais e prazos. | 21/10/2026 |
| Ata(s) de reunião com o cliente | Registro da reunião de validação com Mariana Satiro (SAUMEC). | 21/10/2026 |
| Release do software | Requisitos da Sprint 3 executáveis de ponta a ponta: clientes, orçamento, projetos e OS, lista de materiais, prazos internos, Kanban, solicitação vinculada ao Projeto/OS e controle de acesso. | 28/10/2026 |
| Planejamento da Sprint 4 | Escopo, cronograma, entregas e divisão de tarefas e responsabilidades. | 28/10/2026 |
| Reunião de Retrospectiva | O que funcionou, o que travou e o que mudar na próxima sprint. | 28/10/2026 |

## 5. Cronograma

### Semana 1 — 07/10 a 13/10: detalhamento e base

| Atividade | Responsável |
| --- | --- |
| Detalhar cada tarefa (T1 a T9): quem usa, o que aparece na tela e o que acontece após a ação. | Equipe |
| Implementar a base: Clientes (T1), Projetos e OS (T3) e os novos perfis (T9). | Gustavo / Ana / Gabriel |
| Agendar a reunião com a cliente (Mariana) para validação. | Equipe |

### Semana 2 — 14/10 a 20/10: implementação e documentação

| Atividade | Responsável |
| --- | --- |
| Implementar Orçamento (T2), Lista de materiais (T4), Prazos internos (T5) e o ajuste da Solicitação de compra (T7). | Rafael / André |
| Iniciar o Painel Kanban (T6). | Gustavo |
| Atualizar o Documento de Interface de Usuário, o Diagrama de Casos de Uso e o Diagrama de Classes implementadas. | Equipe |
| Realizar a reunião com a cliente e registrar a ata. | Equipe |
| **21/10 — Entrega:** Documento de Interface + Casos de Uso + Diagrama de Classes + Ata(s). | Equipe |

### Semana 3 — 21/10 a 28/10: fechamento

| Atividade | Responsável |
| --- | --- |
| Concluir o Painel Kanban (T6) e, se houver tempo, as Notificações (T8). | Gustavo / a definir |
| Finalizar a codificação e os testes das tarefas T1 a T9. | Conforme tarefa |
| Preparar o release, os slides e o roteiro da apresentação. | Equipe |
| Realizar a reunião de retrospectiva e o planejamento da Sprint 4. | Equipe |
| **28/10 — Entrega:** Release + Planejamento da Sprint 4 + Retrospectiva. | Equipe |

## 6. Critérios de pronto

- **Documento de Interface de Usuário atualizado:** todas as telas novas e ajustadas da Sprint 3 com captura e descrição funcional.
- **Diagramas de Casos de Uso e de Classes implementadas:** refletem o que está no código da release, em notação UML.
- **Ata(s) de reunião com o cliente:** registradas, revisadas pelo grupo e validadas com a cliente.
- **Release:** cliente → orçamento (card em "Orçamento" no Kanban) → projeto e OS → lista de materiais e prazos internos →
  solicitação de compra vinculada ao Projeto/OS, executáveis de ponta a ponta pela interface, com cada perfil vendo apenas
  as telas permitidas.
