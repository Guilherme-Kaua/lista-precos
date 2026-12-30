-- V2: Seed de desenvolvimento do catálogo (aplicada apenas com profile "dev")
-- Regras: sem tabaco, sem dados reais de clientes, disponibilidade manual,
-- apenas preços base por modalidade em NUMERIC(10, 2).

INSERT INTO categoria (codigo, nome, subtitulo, ordem_exibicao, ativa) VALUES
    ('cervejas-lata', 'Cervejas Lata', 'Latas 350ml', 1, TRUE),
    ('cervejas-long', 'Cervejas Long Neck', 'Garrafas 330ml e packs com 6', 2, TRUE),
    ('refrigerantes', 'Refrigerantes', 'Garrafas e latas', 3, TRUE),
    ('sucos', 'Sucos', 'Prontos para beber', 4, TRUE),
    ('energeticos', 'Energéticos', 'Latas e garrafas', 5, TRUE),
    ('aguas', 'Águas & Isotônicos', 'Com e sem gás', 6, TRUE);

INSERT INTO produto (categoria_id, nome, descricao, disponibilidade, restricao_regulamentar, ativo) VALUES
    ((SELECT id FROM categoria WHERE codigo = 'cervejas-lata'), 'Heineken 350ml', 'Cerveja pilsen lata 350ml', 'DISPONIVEL', 'ALCOOL', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'cervejas-lata'), 'Brahma Chopp 350ml', 'Cerveja pilsen lata 350ml', 'DISPONIVEL', 'ALCOOL', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'cervejas-long'), 'Corona Long Neck 330ml', 'Cerveja pilsen garrafa 330ml', 'INDISPONIVEL', 'ALCOOL', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'refrigerantes'), 'Coca-Cola 2L', 'Refrigerante garrafa 2 litros', 'DISPONIVEL', 'NENHUMA', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'sucos'), 'Citrus 1L', 'Bebida mista sabor citrus 1 litro', 'DISPONIVEL', 'NENHUMA', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'energeticos'), 'Red Bull 250ml', 'Bebida energética lata 250ml', 'INDISPONIVEL', 'NENHUMA', TRUE),
    ((SELECT id FROM categoria WHERE codigo = 'aguas'), 'Água sem Gás 500ml', 'Água mineral natural 500ml', 'DISPONIVEL', 'NENHUMA', TRUE);

INSERT INTO apresentacao (produto_id, codigo, tipo, rotulo, fator_conversao, ativa) VALUES
    ((SELECT id FROM produto WHERE nome = 'Heineken 350ml'), 'HEINEKEN-350-UN', 'UNIDADE', 'Unidade 350ml', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Heineken 350ml'), 'HEINEKEN-350-CX12', 'CAIXA', 'Caixa com 12 latas', 12, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Brahma Chopp 350ml'), 'BRAHMA-350-UN', 'UNIDADE', 'Unidade 350ml', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Brahma Chopp 350ml'), 'BRAHMA-350-CX12', 'CAIXA', 'Caixa com 12 latas', 12, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Corona Long Neck 330ml'), 'CORONA-330-UN', 'UNIDADE', 'Unidade 330ml', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Corona Long Neck 330ml'), 'CORONA-330-PK6', 'PACOTE', 'Pack com 6 garrafas', 6, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Coca-Cola 2L'), 'COCA-2L-UN', 'UNIDADE', 'Garrafa 2L', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Coca-Cola 2L'), 'COCA-2L-PK6', 'PACOTE', 'Fardo com 6 garrafas', 6, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Citrus 1L'), 'CITRUS-1L-UN', 'UNIDADE', 'Garrafa 1L', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Red Bull 250ml'), 'REDBULL-250-UN', 'UNIDADE', 'Lata 250ml', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Red Bull 250ml'), 'REDBULL-250-PK4', 'PACOTE', 'Pack com 4 latas', 4, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Água sem Gás 500ml'), 'AGUA-500-UN', 'UNIDADE', 'Garrafa 500ml', 1, TRUE),
    ((SELECT id FROM produto WHERE nome = 'Água sem Gás 500ml'), 'AGUA-500-PK12', 'PACOTE', 'Fardo com 12 garrafas', 12, TRUE);

INSERT INTO preco (apresentacao_id, modalidade_pagamento, valor) VALUES
    -- Heineken 350ml (unidade e caixa)
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-UN'), 'DINHEIRO', 6.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-UN'), 'PIX', 6.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-UN'), 'DEBITO', 6.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-UN'), 'CREDITO', 6.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-CX12'), 'DINHEIRO', 62.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-CX12'), 'PIX', 62.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-CX12'), 'DEBITO', 64.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'HEINEKEN-350-CX12'), 'CREDITO', 64.00),

    -- Brahma Chopp 350ml (unidade e caixa)
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-UN'), 'DINHEIRO', 4.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-UN'), 'PIX', 4.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-UN'), 'DEBITO', 4.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-UN'), 'CREDITO', 4.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-CX12'), 'DINHEIRO', 42.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-CX12'), 'PIX', 42.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-CX12'), 'DEBITO', 43.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'BRAHMA-350-CX12'), 'CREDITO', 43.00),

    -- Corona Long Neck 330ml (indisponível)
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-UN'), 'DINHEIRO', 7.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-UN'), 'PIX', 7.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-UN'), 'DEBITO', 7.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-UN'), 'CREDITO', 7.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-PK6'), 'DINHEIRO', 42.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-PK6'), 'PIX', 42.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-PK6'), 'DEBITO', 43.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CORONA-330-PK6'), 'CREDITO', 43.00),

    -- Coca-Cola 2L
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-UN'), 'DINHEIRO', 12.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-UN'), 'PIX', 12.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-UN'), 'DEBITO', 12.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-UN'), 'CREDITO', 12.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-PK6'), 'DINHEIRO', 68.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-PK6'), 'PIX', 68.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-PK6'), 'DEBITO', 70.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'COCA-2L-PK6'), 'CREDITO', 70.00),

    -- Citrus 1L
    ((SELECT id FROM apresentacao WHERE codigo = 'CITRUS-1L-UN'), 'DINHEIRO', 8.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CITRUS-1L-UN'), 'PIX', 8.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'CITRUS-1L-UN'), 'DEBITO', 8.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'CITRUS-1L-UN'), 'CREDITO', 8.50),

    -- Red Bull 250ml (indisponível)
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-UN'), 'DINHEIRO', 10.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-UN'), 'PIX', 10.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-UN'), 'DEBITO', 10.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-UN'), 'CREDITO', 10.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-PK4'), 'DINHEIRO', 38.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-PK4'), 'PIX', 38.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-PK4'), 'DEBITO', 39.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'REDBULL-250-PK4'), 'CREDITO', 39.00),

    -- Água sem Gás 500ml
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-UN'), 'DINHEIRO', 2.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-UN'), 'PIX', 2.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-UN'), 'DEBITO', 2.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-UN'), 'CREDITO', 2.50),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-PK12'), 'DINHEIRO', 20.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-PK12'), 'PIX', 20.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-PK12'), 'DEBITO', 21.00),
    ((SELECT id FROM apresentacao WHERE codigo = 'AGUA-500-PK12'), 'CREDITO', 21.00);
