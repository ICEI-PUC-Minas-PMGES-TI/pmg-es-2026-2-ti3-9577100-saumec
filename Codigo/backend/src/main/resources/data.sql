
INSERT INTO grupo (id, nome) VALUES
(1, 'Funcionário'),
(2, 'Comprador'),
(3, 'Administrador'),
(4, 'Almoxarifado');

-- O valor abaixo corresponde à hash BCrypt da senha "123123"
INSERT INTO usuario (nome, email, senha, ativo, grupo_id)
VALUES
('Administrador', 'admin@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 3),
('João Silva', 'joao@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 1),
('Maria Souza', 'maria@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 2),
('Carlos Lima', 'carlos@empresa.com', '$2a$10$JLj2izR0ARquq4dFBqHpu.HZDMQx2cI1Otw5rcaZXO421Sx8Od7ci', TRUE, 4);



-- INSERT INTO solicitacao
-- (id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao)
-- VALUES
-- (17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 'Fernanda Alves', 'Manutenção Predial', 25, 'unidades', 'Média', 'Finalizado', '2026-09-01', ''),
-- (18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 'Paulo Dias', 'Subestação', 10, 'unidades', 'Baixa', 'Recebido', '2026-09-02', ''),
-- (19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'João Silva', 'Reforma Galpão A', 30, 'sacos', 'Média', 'Compra realizada', '2026-09-05', ''),
-- (20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 50, 'pares', 'Alta', 'Aguardando aprovação', '2026-09-08', ''),
-- (21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 'Carlos Lima', 'Linha de Montagem', 500, 'unidades', 'Baixa', 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
-- (22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 'Maria Souza', 'Setor Manutenção', 20, 'latas', 'Média', 'Em análise', '2026-09-11', 'Utilizar tinta de boa resistência.'),
-- (23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Pendente', '2026-09-12', 'Material necessário para a reforma.');

-- INSERT INTO solicitacao
-- (id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao, fornecedor, valor, prazo_entrega, condicao_pagamento, data_aprovacao)
-- VALUES
-- (24, 'Cabo elétrico', 'Cabo elétrico flexível 10 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Aprovado', '2026-09-20', '', 'Fornecedor A', 8.50, 5, '30 dias', '2026-09-26'),
-- (25, 'Luvas de proteção', 'Luvas nitrílicas para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 40, 'pares', 'Média', 'Aprovado', '2026-09-18', '', 'Fornecedor D', 7.80, 3, 'À vista', '2026-09-25'),
-- (26, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'Carlos Lima', 'Linha de Montagem', 40, 'sacos', 'Média', 'Aprovado', '2026-09-15', '', 'Fornecedor B', 31.00, 7, '28 dias', '2026-09-24');


INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto,
 quantidade, unidade, prioridade, status, data_solicitacao, observacao)
VALUES
(17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 2,
 'Manutenção Predial', 25, 'unidades', 'Média',
 'Finalizado', '2026-09-01', ''),

(18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 3,
 'Subestação', 10, 'unidades', 'Baixa',
 'Recebido', '2026-09-02', ''),

(19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 4,
 'Reforma Galpão A', 30, 'sacos', 'Média',
 'Compra realizada', '2026-09-05', ''),

(20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 2,
 'Almoxarifado', 50, 'pares', 'Alta',
 'Aguardando aprovação', '2026-09-08', ''),

(21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 4,
 'Linha de Montagem', 500, 'unidades', 'Baixa',
 'Cotado', '2026-09-10',
 'Verificar medidas antes da compra.'),

(22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 2,
 'Setor Manutenção', 20, 'latas', 'Média',
 'Em análise', '2026-09-11',
 'Utilizar tinta de boa resistência.'),

(23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 2,
 'Reforma Galpão A', 100, 'metros', 'Alta',
 'Pendente', '2026-09-12',
 'Material necessário para a reforma.');

INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante_id, setor_projeto,
 quantidade, unidade, prioridade, status, data_solicitacao, observacao,
 fornecedor, valor, prazo_entrega, condicao_pagamento, data_aprovacao)
VALUES
(24, 'Item de teste', 'Solicitação aprovada para testar o registro de compra.',
 'Geral', 2, 'Teste', 1, 'unidade', 'Média',
 'Aprovado', '2026-09-20', '', 'Fornecedor de teste', 10.00, 5,
 'À vista', '2026-09-26');


INSERT INTO fornecedor
(id, nome, cnpj, telefone, email, categoria, ativo, observacao)
VALUES
(1, 'Eletro Sul Materiais', '12.345.678/0001-90', '(31) 3333-1000', 'compras@eletrosul.com', 'Elétrica', TRUE, 'Fornecedor recorrente de cabos e disjuntores.'),
(2, 'Construminas Atacado', '23.456.789/0001-01', '(31) 3333-2000', 'vendas@construminas.com', 'Construção', TRUE, 'Prazo médio de entrega de 7 dias.'),
(3, 'Protec EPI', '34.567.890/0001-12', '(31) 3333-3000', 'atendimento@protecepi.com', 'EPI', FALSE, 'Manter inativo até nova avaliação comercial.');

INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(1, 'Cabo elétrico 10 mm²', 'Cabo elétrico flexível para instalações industriais.', 'metros', 'Elétrica', TRUE, 'Usado em reformas e manutenção predial.'),
(2, 'Cimento CP-II', 'Cimento Portland CP-II para obras e reparos.', 'sacos', 'Construção', TRUE, 'Saco de 50 kg.'),
(3, 'Luvas nitrílicas', 'Luvas de proteção nitrílicas para manutenção.', 'pares', 'EPI', TRUE, 'Priorizar tamanhos M e G.'),
(4, 'Parafuso sextavado zincado', 'Parafuso sextavado zincado para montagem e fixação.', 'unidades', 'Ferramentas', TRUE, 'Conferir medida antes da compra.');

INSERT INTO compra
(id, numero_pedido, data_pedido, confirmacao_fornecedor, valor_unitario_final, valor_total, previsao_entrega, observacao, justificativa_divergencia, solicitacao_id)
VALUES
(1, 'PC-2026-0001', '2026-09-26', 'Pedido confirmado por e-mail', 31.00, 930.00, '2026-10-03', 'Compra criada para teste de recebimento.', NULL, 19);


ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 27;

ALTER TABLE grupo ALTER COLUMN id RESTART WITH 5;

ALTER TABLE fornecedor ALTER COLUMN id RESTART WITH 4;

ALTER TABLE material_catalogo ALTER COLUMN id RESTART WITH 5;

ALTER TABLE compra ALTER COLUMN id RESTART WITH 2;

-- =====================================================================
-- EXEMPLO T6 (Consulta de estoque) - dados de exemplo, podem ser apagados.
-- Para remover: apague daqui ate o fim do arquivo.
-- Materiais 5 a 13 e todas as movimentacoes marcadas com 'Exemplo T6'.
-- Os materiais 1, 4 e 13 ficam sem movimentacao (saldo 0).
-- =====================================================================
INSERT INTO material_catalogo
(id, nome, descricao, unidade_medida, categoria, ativo, observacao)
VALUES
(5, 'Cabo elétrico 2,5 mm²', 'Cabo elétrico flexível 2,5 mm² para circuitos de tomadas.', 'metros', 'Elétrica', TRUE, 'Exemplo T6'),
(6, 'Disjuntor 40A', 'Disjuntor bipolar de 40 amperes.', 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(7, 'Lâmpada LED 20W', 'Lâmpada LED tubular de 20W.', 'unidades', 'Elétrica', TRUE, 'Exemplo T6'),
(8, 'Tinta acrílica branca', 'Tinta acrílica branca para parede, lata de 18 L.', 'latas', 'Construção', TRUE, 'Exemplo T6'),
(9, 'Tubo PVC 25 mm', 'Tubo de PVC soldável de 25 mm.', 'metros', 'Hidráulica', TRUE, 'Exemplo T6'),
(10, 'Registro de esfera 3/4"', 'Registro de esfera em PVC de 3/4 de polegada.', 'unidades', 'Hidráulica', TRUE, 'Exemplo T6'),
(11, 'Detergente industrial', 'Detergente neutro para limpeza industrial.', 'litros', 'Limpeza', TRUE, 'Exemplo T6'),
(12, 'Óculos de segurança', 'Óculos de proteção com lente incolor.', 'unidades', 'EPI', TRUE, 'Exemplo T6'),
(13, 'Chave combinada 13 mm', 'Chave combinada de 13 mm em aço cromo-vanádio.', 'unidades', 'Ferramentas', TRUE, 'Exemplo T6');

INSERT INTO movimentacao_estoque
(id, material_id, tipo, quantidade, data_movimentacao, observacao)
VALUES
(1, 2, 'Entrada', 20, '2026-09-20', 'Exemplo T6'),
(2, 2, 'Baixa', 8, '2026-09-25', 'Exemplo T6'),
(3, 3, 'Entrada', 30, '2026-09-15', 'Exemplo T6'),
(4, 3, 'Baixa', 12, '2026-09-22', 'Exemplo T6'),
(5, 5, 'Entrada', 150, '2026-09-12', 'Exemplo T6'),
(6, 5, 'Baixa', 30, '2026-10-03', 'Exemplo T6'),
(7, 6, 'Entrada', 10, '2026-09-10', 'Exemplo T6'),
(8, 7, 'Entrada', 25, '2026-09-01', 'Exemplo T6'),
(9, 7, 'Baixa', 17, '2026-09-05', 'Exemplo T6'),
(10, 8, 'Entrada', 10, '2026-09-08', 'Exemplo T6'),
(11, 8, 'Baixa', 6, '2026-09-15', 'Exemplo T6'),
(12, 9, 'Entrada', 1500, '2026-09-10', 'Exemplo T6'),
(13, 9, 'Baixa', 250, '2026-09-30', 'Exemplo T6'),
(14, 10, 'Entrada', 5, '2026-09-18', 'Exemplo T6'),
(15, 10, 'Baixa', 5, '2026-09-28', 'Exemplo T6'),
(16, 11, 'Entrada', 40, '2026-09-20', 'Exemplo T6'),
(17, 12, 'Entrada', 24, '2026-09-14', 'Exemplo T6'),
(18, 12, 'Baixa', 4, '2026-09-29', 'Exemplo T6');

ALTER TABLE material_catalogo ALTER COLUMN id RESTART WITH 14;

ALTER TABLE movimentacao_estoque ALTER COLUMN id RESTART WITH 19;
