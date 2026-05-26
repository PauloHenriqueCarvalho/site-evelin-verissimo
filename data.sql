USE projeto_final_db;

INSERT INTO categoria (nome) VALUES
('Bolos'),
('Salgados'),
('Doces');

INSERT INTO usuario (nome, email, senha, telefone, cpf, acesso) VALUES
('Administrador Demo', 'admin@demo.local', 'pbkdf2_sha256$120000$lxp5E2vrabtH8CIpMlVXtw==$YaskFOJRte87LbgaAlDyBgEuWtWr0s8hfrsHOwexVh4=', '11999990000', '00000000000', 'administrador'),
('Cliente Demo', 'cliente@demo.local', 'pbkdf2_sha256$120000$7CZJQGIL/XxprqZdJBV9Ww==$xsAbHUQgJ6UnvAlmf1X82qvZgNGzeEJ0gVEBTfgXlVo=', '11988880000', '11111111111', 'cliente');

INSERT INTO forma_pagamento (nome, descricao) VALUES
('Pix', 'Pagamento realizado via Pix.'),
('Cartao de Credito', 'Pagamento realizado com cartao de credito.'),
('Cartao de Debito', 'Pagamento realizado com cartao de debito.');

INSERT INTO produto (nome, descricao, valor, id_categoria, preco_custo, quantidade_estoque) VALUES
('Brigadeiro', 'Doce de chocolate tradicional brasileiro', 5.99, 3, 2.50, 100),
('Bolo de Chocolate', 'Bolo caseiro de chocolate para demo', 49.90, 1, 22.00, 10),
('Coxinha', 'Salgado tradicional para encomendas', 7.50, 2, 3.20, 60);
