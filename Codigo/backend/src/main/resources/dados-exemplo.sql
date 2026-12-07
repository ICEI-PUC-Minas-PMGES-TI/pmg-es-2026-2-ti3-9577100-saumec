-- ============================================================
-- DADOS DE EXEMPLO PARA DEMONSTRAÇÃO
-- Roda depois do data.sql, toda vez que o backend sobe no perfil
-- padrão (banco H2 em memória). Os testes automatizados não carregam
-- este arquivo (ver src/test/resources/config/application.properties).
-- ============================================================

-- ============================================================
-- 1. MAIS PROJETOS E OS
-- ============================================================
INSERT INTO projeto_os
(id, codigo, nome, ativo, tipo, projeto_pai_id,
 cliente_id, cliente_nome, cliente_documento, descricao, data_inicio, prazo_entrega)
VALUES
(3, 'PROJ-003', 'Linha de envase', TRUE, 'PROJETO', NULL,
 2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44',
 'Montagem elétrica e hidráulica da nova linha de envase.', '2026-10-01', '2027-01-15'),
(4, 'OS-004', 'Instalação elétrica da linha de envase', TRUE, 'OS', 3,
 2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44',
 'Tomadas e proteção dos motores da linha.', '2026-10-10', '2026-12-10'),
(5, 'PROJ-005', 'Câmara fria', TRUE, 'PROJETO', NULL,
 3, 'Laticínios Bom Campo Ltda', '52.998.224/0001-72',
 'Construção da câmara fria e da antecâmara.', '2026-08-01', '2026-11-10'),
(6, 'PROJ-006', 'Adequação da casa de máquinas', TRUE, 'PROJETO', NULL,
 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55',
 'Adequação elétrica da casa de máquinas.', '2026-11-03', '2026-11-20');

ALTER TABLE projeto_os ALTER COLUMN id RESTART WITH 7;

-- ============================================================
-- 2. LISTA DE MATERIAIS PREVISTOS POR PROJETO/OS
-- ============================================================
INSERT INTO item_lista_materiais
(id, projeto_os_id, material_catalogo_id, quantidade_prevista, observacao)
VALUES
(1, 1, 5, 120, 'Circuitos de tomadas do galpão'),
(2, 1, 6, 6, 'Quadro de distribuição'),
(3, 1, 7, 20, 'Iluminação do galpão'),
(4, 1, 2, 15, 'Base do quadro elétrico'),
(5, 2, 4, 200, 'Fixação da esteira'),
(6, 2, 3, 10, NULL),
(7, 3, 1, 300, 'Alimentação da linha'),
(8, 3, 9, 80, 'Rede de água'),
(9, 3, 10, 6, 'Rede de água'),
(10, 4, 5, 150, NULL),
(11, 4, 6, 4, 'Proteção dos motores'),
(12, 5, 9, 40, 'Dreno da câmara'),
(13, 5, 8, 4, 'Pintura da antecâmara'),
(14, 5, 11, 20, 'Higienização final'),
(15, 6, 1, 50, NULL),
(16, 6, 6, 2, NULL);

ALTER TABLE item_lista_materiais ALTER COLUMN id RESTART WITH 17;

-- ============================================================
-- 3. SOLICITAÇÕES LIGADAS AOS PROJETOS
-- ============================================================
UPDATE solicitacao SET projeto_os_id = 1 WHERE id IN (19, 23, 24);

INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto, projeto_os_id,
 quantidade, unidade, prioridade, status, data_solicitacao, data_necessidade,
 justificativa, observacao, material_catalogo_id)
VALUES
(27, 'Cabo elétrico 2,5 mm²', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 6,
 'Reforma Galpão A', 1, 200, 'metros', 'Alta', 'Entregue', '2026-09-25', '2026-10-08',
 'Circuitos de tomadas do galpão.', '', 5),
(28, 'Cabo elétrico 10 mm²', 'Cabo elétrico flexível 10 mm²', 'Elétrica', 6,
 'Linha de envase', 3, 400, 'metros', 'Alta', 'Entregue', '2026-09-24', '2026-10-06',
 'Alimentação da linha de envase.', '', 1),
(29, 'Parafuso sextavado zincado', 'Parafuso sextavado zincado', 'Ferramentas', 2,
 'Manutenção da esteira transportadora', 2, 520, 'unidades', 'Média', 'Entregue', '2026-09-28', '2026-10-09',
 'Fixação da esteira.', '', 4),
(30, 'Registro de esfera 3/4"', 'Registro de esfera em PVC', 'Hidráulica', 6,
 'Linha de envase', 3, 12, 'unidades', 'Média', 'Entregue', '2026-10-02', '2026-10-14',
 'Rede de água da linha.', '', 10),
(31, 'Tinta acrílica branca', 'Tinta acrílica branca, lata de 18 L', 'Construção', 2,
 'Câmara fria', 5, 6, 'latas', 'Baixa', 'Entregue', '2026-10-01', '2026-10-15',
 'Pintura da antecâmara.', '', 8),
(32, 'Tubo PVC 25 mm', 'Tubo de PVC soldável de 25 mm', 'Hidráulica', 6,
 'Câmara fria', 5, 1500, 'metros', 'Média', 'Entregue', '2026-08-28', '2026-09-10',
 'Estoque para as redes de água dos projetos.', '', 9),
(33, 'Óculos de segurança', 'Óculos de proteção com lente incolor', 'EPI', 2,
 'Instalação elétrica da linha de envase', 4, 20, 'unidades', 'Alta', 'Pendente', '2026-11-23', '2026-12-01',
 'EPI da equipe que vai instalar a linha.', '', 12);

ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 34;

-- ============================================================
-- 4. COMPRAS E RECEBIMENTOS
-- A compra 1 (cimento) continua aguardando recebimento.
-- ============================================================
INSERT INTO compra
(id, numero_pedido, data_pedido, confirmacao_fornecedor,
 valor_unitario_final, valor_total, previsao_entrega, observacao,
 justificativa_divergencia, solicitacao_id, fornecedor_id,
 quantidade_recebida, data_recebimento, status_recebimento, observacao_recebimento)
VALUES
(2, 'PC-2026-0002', '2026-08-27', 'Pedido confirmado por e-mail', 18.50, 462.50, '2026-08-31',
 '', NULL, 17, 1, 25, '2026-09-01', 'Entregue', 'Recebido sem divergência.'),
(3, 'PC-2026-0003', '2026-09-03', 'Pedido confirmado por telefone', 89.90, 899.00, '2026-09-09',
 '', NULL, 18, 1, 10, '2026-09-10', 'Entregue', 'Recebido sem divergência.'),
(4, 'PC-2026-0004', '2026-09-30', 'Pedido confirmado por e-mail', 3.20, 640.00, '2026-10-06',
 '', NULL, 27, 1, 200, '2026-10-07', 'Entregue', 'Recebido sem divergência.'),
(5, 'PC-2026-0005', '2026-09-28', 'Pedido confirmado por e-mail', 12.40, 4960.00, '2026-10-05',
 '', NULL, 28, 1, 400, '2026-10-05', 'Entregue', 'Recebido sem divergência.'),
(6, 'PC-2026-0006', '2026-10-01', 'Pedido confirmado por e-mail', 0.48, 249.60, '2026-10-07',
 '', NULL, 29, 2, 500, '2026-10-08', 'Entregue',
 'Fornecedor entregou 500 das 520 unidades; o restante será reposto.'),
(7, 'PC-2026-0007', '2026-10-06', 'Pedido confirmado por e-mail', 24.00, 288.00, '2026-10-12',
 '', NULL, 30, 2, 12, '2026-10-12', 'Entregue', 'Recebido sem divergência.'),
(8, 'PC-2026-0008', '2026-10-06', 'Pedido confirmado por telefone', 289.00, 1734.00, '2026-10-13',
 'Preço acima da cotação por reajuste do fornecedor.', 'Reajuste de tabela do fornecedor.',
 31, 2, 6, '2026-10-12', 'Entregue', 'Recebido sem divergência.'),
(9, 'PC-2026-0009', '2026-09-02', 'Pedido confirmado por e-mail', 7.90, 11850.00, '2026-09-09',
 '', NULL, 32, 2, 1500, '2026-09-10', 'Entregue', 'Recebido sem divergência.');

ALTER TABLE compra ALTER COLUMN id RESTART WITH 10;

INSERT INTO divergencia_recebimento
(id, compra_id, tipo, quantidade_pedida, quantidade_recebida, descricao, data_hora, responsavel_id)
VALUES
(1, 6, 'QUANTIDADE_INCORRETA', 520, 500,
 'Fornecedor entregou 500 das 520 unidades; o restante será reposto.', '2026-10-08 09:40:00', 4);

ALTER TABLE divergencia_recebimento ALTER COLUMN id RESTART WITH 2;

-- ============================================================
-- 5. MOVIMENTAÇÕES DO ESTOQUE (entradas, baixas por projeto e devolução)
-- ============================================================
INSERT INTO movimentacao_estoque
(id, material_id, projeto_os_id, tipo, quantidade, data_movimentacao, observacao)
VALUES
(19, 1, NULL, 'Entrada', 400, '2026-10-05', 'Recebimento do pedido PC-2026-0005'),
(20, 5, NULL, 'Entrada', 200, '2026-10-07', 'Recebimento do pedido PC-2026-0004'),
(21, 4, NULL, 'Entrada', 500, '2026-10-08', 'Recebimento do pedido PC-2026-0006'),
(22, 10, NULL, 'Entrada', 12, '2026-10-12', 'Recebimento do pedido PC-2026-0007'),
(23, 8, NULL, 'Entrada', 6, '2026-10-12', 'Recebimento do pedido PC-2026-0008'),
(24, 5, 1, 'Baixa', 110, '2026-10-08', 'Circuitos de tomadas do galpão'),
(25, 6, 1, 'Baixa', 7, '2026-10-09', 'Quadro de distribuição'),
(26, 7, 1, 'Baixa', 6, '2026-10-14', 'Iluminação do galpão'),
(27, 2, 1, 'Baixa', 10, '2026-10-02', 'Base do quadro elétrico'),
(28, 12, 1, 'Baixa', 4, '2026-10-02', 'EPI da equipe de obra'),
(29, 4, 2, 'Baixa', 230, '2026-10-10', 'Fixação da esteira'),
(30, 3, 2, 'Baixa', 8, '2026-10-10', 'EPI da manutenção'),
(31, 1, 3, 'Baixa', 180, '2026-10-20', 'Alimentação da linha de envase'),
(32, 9, 3, 'Baixa', 60, '2026-10-22', 'Rede de água da linha'),
(33, 10, 3, 'Baixa', 6, '2026-10-22', 'Rede de água da linha'),
(34, 5, 4, 'Baixa', 90, '2026-10-24', 'Tomadas da linha de envase'),
(35, 6, 4, 'Baixa', 2, '2026-10-24', 'Proteção dos motores'),
(36, 9, 5, 'Baixa', 40, '2026-09-05', 'Dreno da câmara fria'),
(37, 8, 5, 'Baixa', 4, '2026-09-20', 'Pintura da antecâmara'),
(38, 11, 5, 'Baixa', 22, '2026-10-30', 'Higienização final'),
(39, 1, 6, 'Baixa', 35, '2026-11-12', 'Casa de máquinas'),
(40, 5, NULL, 'Devolução', 10, '2026-10-16', 'Sobra do PROJ-001 devolvida ao estoque');

ALTER TABLE movimentacao_estoque ALTER COLUMN id RESTART WITH 41;

-- ============================================================
-- 6. SOBRAS DE MATERIAL
-- ============================================================
INSERT INTO sobra_material
(id, material_id, projeto_os_id, quantidade, observacao, data_registro,
 devolvida, data_devolucao, responsavel_id, versao)
VALUES
(1, 5, 1, 10, 'Sobra dos circuitos de tomadas.', '2026-10-15', TRUE, '2026-10-16', 4, 0),
(2, 9, 5, 5, 'Sobra da rede do dreno.', '2026-11-06', FALSE, NULL, 4, 0),
(3, 1, 3, 20, 'Sobra da alimentação da linha.', '2026-11-18', FALSE, NULL, 4, 0);

ALTER TABLE sobra_material ALTER COLUMN id RESTART WITH 4;

-- ============================================================
-- 7. APONTAMENTO DE HORAS
-- ============================================================
INSERT INTO apontamento_horas (id, usuario_id, projeto_os_id, data, horas, atividade)
VALUES
(1, 6, 1, '2026-10-01', 8.00, 'Levantamento do quadro elétrico'),
(2, 2, 1, '2026-10-08', 7.50, 'Passagem de cabos'),
(3, 2, 1, '2026-10-09', 6.00, 'Montagem do quadro de distribuição'),
(4, 6, 1, '2026-10-14', 4.00, 'Revisão do projeto de iluminação'),
(5, 2, 2, '2026-10-10', 5.50, 'Troca dos rolos da esteira'),
(6, 6, 3, '2026-10-15', 8.00, 'Projeto elétrico da linha de envase'),
(7, 6, 3, '2026-10-16', 6.50, 'Detalhamento hidráulico'),
(8, 2, 3, '2026-10-20', 8.00, 'Instalação da alimentação'),
(9, 2, 4, '2026-10-24', 7.00, 'Instalação das tomadas'),
(10, 2, 5, '2026-09-05', 8.00, 'Montagem do dreno'),
(11, 2, 5, '2026-09-20', 6.00, 'Pintura da antecâmara'),
(12, 6, 5, '2026-10-30', 3.00, 'Comissionamento da câmara fria'),
(13, 6, 6, '2026-11-12', 4.50, 'Vistoria da casa de máquinas'),
(14, 7, 1, '2026-11-04', 2.00, 'Reunião de acompanhamento com o cliente'),
(15, 1, 3, '2026-11-19', 1.50, 'Conferência dos custos da linha de envase');

ALTER TABLE apontamento_horas ALTER COLUMN id RESTART WITH 16;

-- ============================================================
-- 8. PRAZOS INTERNOS DOS SETORES
-- ============================================================
INSERT INTO prazo_interno (id, projeto_os_id, setor, prazo)
VALUES
(1, 1, 'Engenharia', '2026-10-10'),
(2, 1, 'Elétrica', '2026-11-15'),
(3, 1, 'Montagem', '2026-11-28'),
(4, 5, 'Engenharia', '2026-08-20'),
(5, 5, 'Montagem', '2026-10-20'),
(6, 5, 'Comissionamento', '2026-11-05'),
(7, 3, 'Engenharia', '2026-11-05');

ALTER TABLE prazo_interno ALTER COLUMN id RESTART WITH 8;

-- ============================================================
-- 9. ORÇAMENTOS COMERCIAIS / CARDS DO KANBAN
-- ============================================================
INSERT INTO orcamento_comercial
(id, cliente_id, cliente_nome, cliente_documento, cliente_contato, levantamento_tecnico,
 prazo_estimado_dias, preco_estimado, etapa, criado_em, etapa_atualizada_em, desfecho,
 motivo_perda, numero_contrato, valor_venda, data_entrega_acordada, projeto_os_id, data_entrega_efetiva)
VALUES
(1, 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55', 'Joana Prado',
 'Reforma elétrica e estrutural do Galpão A, com novo quadro de distribuição.',
 90, 82000.00, 'Produção', '2026-08-10 09:00:00', '2026-10-12 14:00:00', 'GANHO',
 NULL, 'CT-2026-014', 85000.00, '2026-12-01', 1, NULL),
(2, 2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44', 'Marcos Dias',
 'Instalação elétrica e hidráulica da nova linha de envase.',
 100, 139000.00, 'Projeto', '2026-09-05 10:30:00', '2026-10-01 11:00:00', 'GANHO',
 NULL, 'CT-2026-021', 142000.00, '2027-01-15', 3, NULL),
(3, 3, 'Laticínios Bom Campo Ltda', '52.998.224/0001-72', 'Clara Matos',
 'Construção da câmara fria e da antecâmara.',
 100, 38500.00, 'Garantia', '2026-07-15 08:30:00', '2026-11-09 16:00:00', 'GANHO',
 NULL, 'CT-2026-009', 38500.00, '2026-11-10', 5, '2026-11-08'),
(4, 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55', 'Joana Prado',
 'Adequação elétrica da casa de máquinas.',
 20, 9800.00, 'Venda', '2026-10-20 09:15:00', '2026-10-28 16:00:00', 'GANHO',
 NULL, 'CT-2026-030', 9500.00, '2026-11-20', 6, NULL),
(5, 2, 'Bebidas Vale Verde S.A.', '67.890.123/0001-44', 'Marcos Dias',
 'Ampliação do sistema de limpeza (CIP) da linha de envase.',
 45, 27000.00, 'Orçamento', '2026-11-10 15:00:00', NULL, 'EM_NEGOCIACAO',
 NULL, NULL, NULL, NULL, NULL, NULL),
(6, 3, 'Laticínios Bom Campo Ltda', '52.998.224/0001-72', 'Clara Matos',
 'Nova rede de água gelada para a área de produção.',
 60, 54000.00, 'Orçamento', '2026-09-20 10:00:00', NULL, 'PERDIDO',
 'Cliente optou por um fornecedor com prazo menor.', NULL, NULL, NULL, NULL, NULL),
(7, 1, 'Cervejaria Serra Azul Ltda', '45.123.987/0001-55', 'Joana Prado',
 'Iluminação LED do pátio de carga.',
 20, 14800.00, 'Orçamento', '2026-11-18 11:20:00', NULL, 'EM_NEGOCIACAO',
 NULL, NULL, NULL, NULL, NULL, NULL);

ALTER TABLE orcamento_comercial ALTER COLUMN id RESTART WITH 8;

INSERT INTO material_orcamento_previsto (id, orcamento_comercial_id, material_catalogo_id, quantidade)
VALUES
(1, 1, 5, 120),
(2, 1, 6, 6),
(3, 2, 1, 300),
(4, 2, 9, 80),
(5, 3, 9, 40),
(6, 3, 8, 4),
(7, 4, 1, 50),
(8, 5, 5, 80),
(9, 5, 7, 30),
(10, 6, 9, 100),
(11, 7, 7, 40);

ALTER TABLE material_orcamento_previsto ALTER COLUMN id RESTART WITH 12;

INSERT INTO mudanca_etapa
(id, orcamento_comercial_id, etapa_anterior, etapa_nova, responsavel_id, responsavel_nome, data_hora)
VALUES
(1, 3, 'Orçamento', 'Venda', 5, 'Ana Costa', '2026-07-25 10:00:00'),
(2, 3, 'Venda', 'Projeto', 6, 'Pedro Alves', '2026-08-01 09:00:00'),
(3, 3, 'Projeto', 'Produção', 6, 'Pedro Alves', '2026-08-20 15:30:00'),
(4, 1, 'Orçamento', 'Venda', 5, 'Ana Costa', '2026-08-25 11:00:00'),
(5, 1, 'Venda', 'Projeto', 6, 'Pedro Alves', '2026-09-01 08:30:00'),
(6, 2, 'Orçamento', 'Venda', 5, 'Ana Costa', '2026-09-25 14:00:00'),
(7, 2, 'Venda', 'Projeto', 6, 'Pedro Alves', '2026-10-01 11:00:00'),
(8, 1, 'Projeto', 'Produção', 6, 'Pedro Alves', '2026-10-12 14:00:00'),
(9, 4, 'Orçamento', 'Venda', 5, 'Ana Costa', '2026-10-28 16:00:00'),
(10, 3, 'Produção', 'Entrega', 6, 'Pedro Alves', '2026-11-08 17:00:00'),
(11, 3, 'Entrega', 'Garantia', 5, 'Ana Costa', '2026-11-09 16:00:00');

ALTER TABLE mudanca_etapa ALTER COLUMN id RESTART WITH 12;

-- ============================================================
-- 10. CHAMADOS DE GARANTIA
-- ============================================================
INSERT INTO chamado_garantia
(id, projeto_os_id, descricao, situacao, aberto_por_id, aberto_por_nome, aberto_em,
 responsavel_id, responsavel_nome, solucao, encerrado_em)
VALUES
(1, 5, 'Porta da antecâmara sem vedação completa.', 'ENCERRADO', 5, 'Ana Costa',
 '2026-11-10 09:00:00', 6, 'Pedro Alves', 'Borracha de vedação substituída.', '2026-11-12 15:00:00'),
(2, 5, 'Ruído no compressor da câmara fria após a entrega.', 'ABERTO', 5, 'Ana Costa',
 '2026-11-18 10:30:00', NULL, NULL, NULL, NULL);

ALTER TABLE chamado_garantia ALTER COLUMN id RESTART WITH 3;

-- ============================================================
-- 11. HISTÓRICO DE ALTERAÇÕES
-- ============================================================
INSERT INTO historico_alteracao
(id, data_hora, tipo_entidade, entidade_id, registro, acao, descricao, responsavel_id)
VALUES
(1, '2026-08-28 09:10:00', 'SOLICITACAO', 32, '#032 — Tubo PVC 25 mm', 'CRIACAO',
 'Solicitação criada com status Pendente', 6),
(2, '2026-09-02 10:00:00', 'COMPRA', 9, 'PC-2026-0009 — Tubo PVC 25 mm', 'CRIACAO',
 'Pedido registrado: 1500 metros', 3),
(3, '2026-09-10 08:45:00', 'COMPRA', 9, '#009 — Tubo PVC 25 mm', 'EDICAO',
 'Recebimento confirmado: 1500 de 1500', 4),
(4, '2026-09-24 14:20:00', 'SOLICITACAO', 28, '#028 — Cabo elétrico 10 mm²', 'CRIACAO',
 'Solicitação criada com status Pendente', 6),
(5, '2026-09-28 11:00:00', 'COMPRA', 5, 'PC-2026-0005 — Cabo elétrico 10 mm²', 'CRIACAO',
 'Pedido registrado: 400 metros', 3),
(6, '2026-10-01 09:00:00', 'COMPRA', 6, 'PC-2026-0006 — Parafuso sextavado zincado', 'CRIACAO',
 'Pedido registrado: 520 unidades', 3),
(7, '2026-10-08 09:40:00', 'COMPRA', 6, '#006 — Parafuso sextavado zincado', 'EDICAO',
 'Recebimento confirmado: 500 de 520', 4),
(8, '2026-10-12 14:00:00', 'ETAPA_KANBAN', 1, '#001 — Cervejaria Serra Azul Ltda', 'MUDANCA_ETAPA',
 'Etapa: Projeto → Produção', 6),
(9, '2026-10-28 16:00:00', 'ETAPA_KANBAN', 4, '#004 — Cervejaria Serra Azul Ltda', 'MUDANCA_ETAPA',
 'Etapa: Orçamento → Venda', 5),
(10, '2026-11-08 17:00:00', 'ETAPA_KANBAN', 3, '#003 — Laticínios Bom Campo Ltda', 'MUDANCA_ETAPA',
 'Etapa: Produção → Entrega', 6),
(11, '2026-11-09 16:00:00', 'ETAPA_KANBAN', 3, '#003 — Laticínios Bom Campo Ltda', 'MUDANCA_ETAPA',
 'Etapa: Entrega → Garantia', 5),
(12, '2026-11-23 08:30:00', 'SOLICITACAO', 33, '#033 — Óculos de segurança', 'CRIACAO',
 'Solicitação criada com status Pendente', 2);

ALTER TABLE historico_alteracao ALTER COLUMN id RESTART WITH 13;
