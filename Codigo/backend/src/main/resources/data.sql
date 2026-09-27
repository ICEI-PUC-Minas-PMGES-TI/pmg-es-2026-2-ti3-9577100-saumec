
INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao)
VALUES
(17, 'Lâmpada LED', 'Lâmpada LED 20W', 'Elétrica', 'Fernanda Alves', 'Manutenção Predial', 25, 'unidades', 'Média', 'Finalizado', '2026-09-01', ''),
(18, 'Disjuntor 40A', 'Disjuntor bipolar 40 amperes', 'Elétrica', 'Paulo Dias', 'Subestação', 10, 'unidades', 'Baixa', 'Recebido', '2026-09-02', ''),
(19, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'João Silva', 'Reforma Galpão A', 30, 'sacos', 'Média', 'Compra realizada', '2026-09-05', ''),
(20, 'Luvas de proteção', 'Luvas de proteção para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 50, 'pares', 'Alta', 'Aguardando aprovação', '2026-09-08', ''),
(21, 'Parafuso sextavado', 'Parafuso sextavado zincado', 'Ferramentas', 'Carlos Lima', 'Linha de Montagem', 500, 'unidades', 'Baixa', 'Cotado', '2026-09-10', 'Verificar medidas antes da compra.'),
(22, 'Tinta acrílica', 'Tinta acrílica branca para parede', 'Construção', 'Maria Souza', 'Setor Manutenção', 20, 'latas', 'Média', 'Em análise', '2026-09-11', 'Utilizar tinta de boa resistência.'),
(23, 'Cabo elétrico', 'Cabo elétrico flexível 2,5 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Pendente', '2026-09-12', 'Material necessário para a reforma.');

INSERT INTO solicitacao
(id, material, descricao, categoria, solicitante, setor_projeto, quantidade, unidade, prioridade, status, data_solicitacao, observacao, fornecedor, valor, prazo_entrega, condicao_pagamento, data_aprovacao)
VALUES
(24, 'Cabo elétrico', 'Cabo elétrico flexível 10 mm²', 'Elétrica', 'João Silva', 'Reforma Galpão A', 100, 'metros', 'Alta', 'Aprovado', '2026-09-20', '', 'Fornecedor A', 8.50, 5, '30 dias', '2026-09-26'),
(25, 'Luvas de proteção', 'Luvas nitrílicas para manutenção', 'EPI', 'Ana Reis', 'Almoxarifado', 40, 'pares', 'Média', 'Aprovado', '2026-09-18', '', 'Fornecedor D', 7.80, 3, 'À vista', '2026-09-25'),
(26, 'Cimento CP-II', 'Cimento Portland CP-II', 'Construção', 'Carlos Lima', 'Linha de Montagem', 40, 'sacos', 'Média', 'Aprovado', '2026-09-15', '', 'Fornecedor B', 31.00, 7, '28 dias', '2026-09-24');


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

ALTER TABLE solicitacao ALTER COLUMN id RESTART WITH 27;

ALTER TABLE grupo ALTER COLUMN id RESTART WITH 5;
