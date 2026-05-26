DROP DATABASE IF EXISTS projeto_final_db;
CREATE DATABASE projeto_final_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE projeto_final_db;

CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    email VARCHAR(70) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(14),
    cpf VARCHAR(14) NOT NULL UNIQUE,
    data_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    acesso ENUM('cliente', 'funcionario', 'administrador') DEFAULT 'cliente',
    INDEX idx_usuario_email (email),
    INDEX idx_usuario_cpf (cpf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE endereco (
    id_endereco INT AUTO_INCREMENT PRIMARY KEY,
    cep VARCHAR(10),
    rua VARCHAR(100),
    cidade VARCHAR(100),
    estado VARCHAR(100),
    pais VARCHAR(100),
    bairro VARCHAR(100),
    complemento VARCHAR(100),
    numero INT,
    id_usuario INT,
    endereco_padrao BOOL DEFAULT FALSE,
    CONSTRAINT fk_endereco_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    INDEX idx_endereco_usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    status BOOL DEFAULT TRUE,
    INDEX idx_categoria_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto (
    id_produto INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    valor DECIMAL(10,2) NOT NULL,
    id_categoria INT NOT NULL,
    data_cadastro DATETIME DEFAULT CURRENT_TIMESTAMP,
    preco_custo DECIMAL(10,2) NOT NULL,
    quantidade_estoque INT NOT NULL,
    status VARCHAR(50) DEFAULT 'disponivel',
    CONSTRAINT fk_produto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria) ON DELETE CASCADE,
    INDEX idx_produto_categoria (id_categoria),
    INDEX idx_produto_nome (nome),
    INDEX idx_produto_status (status),
    INDEX idx_produto_data_cadastro (data_cadastro)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto_imagem (
    id_produto_imagem INT AUTO_INCREMENT PRIMARY KEY,
    id_produto INT,
    imagemPadrao BOOL DEFAULT FALSE,
    imagem LONGBLOB,
    CONSTRAINT fk_produto_imagem_produto FOREIGN KEY (id_produto) REFERENCES produto(id_produto) ON DELETE CASCADE,
    INDEX idx_produto_imagem_produto (id_produto, imagemPadrao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE forma_pagamento (
    id_forma_pagamento INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    descricao VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_forma_pagamento INT,
    id_cliente INT NOT NULL,
    frete DECIMAL(10,2),
    data_entrega DATETIME NOT NULL,
    data_pedido DATETIME DEFAULT CURRENT_TIMESTAMP,
    status ENUM('pendente', 'processando', 'enviado', 'entregue', 'cancelado') NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    id_endereco INT,
    CONSTRAINT fk_pedido_endereco FOREIGN KEY (id_endereco) REFERENCES endereco(id_endereco) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_pagamento FOREIGN KEY (id_forma_pagamento) REFERENCES forma_pagamento(id_forma_pagamento),
    INDEX idx_pedido_cliente (id_cliente),
    INDEX idx_pedido_status (status),
    INDEX idx_pedido_data_pedido (data_pedido),
    INDEX idx_pedido_pagamento (id_forma_pagamento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sabor (
    id_sabor INT AUTO_INCREMENT PRIMARY KEY,
    id_produto INT,
    nome VARCHAR(60),
    idPai INT DEFAULT NULL,
    descricao VARCHAR(255),
    valorAdicional DECIMAL(10,2),
    status VARCHAR(50) DEFAULT 'disponivel',
    CONSTRAINT fk_sabor_produto FOREIGN KEY (id_produto) REFERENCES produto(id_produto) ON DELETE CASCADE,
    INDEX idx_sabor_produto (id_produto),
    INDEX idx_sabor_pai (idPai)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto_carrinho (
    id_produto_carrinho INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_produto INT NOT NULL,
    valorAdicional DECIMAL(10,2) NOT NULL,
    quantidade DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_carrinho_produto FOREIGN KEY (id_produto) REFERENCES produto(id_produto) ON DELETE CASCADE,
    CONSTRAINT fk_carrinho_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    INDEX idx_carrinho_usuario (id_usuario),
    INDEX idx_carrinho_produto (id_produto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto_carrinho_sabores (
    id_produto_carrinho_sabores INT AUTO_INCREMENT PRIMARY KEY,
    id_produto_carrinho INT NOT NULL,
    id_sabor INT NOT NULL,
    CONSTRAINT fk_carrinho_sabor_carrinho FOREIGN KEY (id_produto_carrinho) REFERENCES produto_carrinho(id_produto_carrinho) ON DELETE CASCADE,
    CONSTRAINT fk_carrinho_sabor_sabor FOREIGN KEY (id_sabor) REFERENCES sabor(id_sabor) ON DELETE CASCADE,
    INDEX idx_carrinho_sabores_carrinho (id_produto_carrinho),
    INDEX idx_carrinho_sabores_sabor (id_sabor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto_pedido (
    id_produto_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_produto INT NOT NULL,
    valorAdicional DECIMAL(10,2) NOT NULL,
    quantidade DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_produto_pedido_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido) ON DELETE CASCADE,
    CONSTRAINT fk_produto_pedido_produto FOREIGN KEY (id_produto) REFERENCES produto(id_produto) ON DELETE CASCADE,
    INDEX idx_produto_pedido_pedido (id_pedido),
    INDEX idx_produto_pedido_produto (id_produto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produto_pedido_sabores (
    id_produto_pedido_sabores INT AUTO_INCREMENT PRIMARY KEY,
    id_produto_pedido INT NOT NULL,
    id_sabor INT NOT NULL,
    CONSTRAINT fk_pedido_sabor_produto_pedido FOREIGN KEY (id_produto_pedido) REFERENCES produto_pedido(id_produto_pedido) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_sabor_sabor FOREIGN KEY (id_sabor) REFERENCES sabor(id_sabor) ON DELETE CASCADE,
    INDEX idx_pedido_sabores_produto_pedido (id_produto_pedido),
    INDEX idx_pedido_sabores_sabor (id_sabor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE avisos (
    id_avisos INT AUTO_INCREMENT PRIMARY KEY,
    descricao TEXT,
    titulo VARCHAR(100),
    data_aviso DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE despesasEmpresa (
    id_despesas INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100),
    valor DECIMAL(10,2),
    data DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE wishlist_produto (
    id_wishlist_produto INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_produto INT NOT NULL,
    data_adicionado DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wishlist_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_produto FOREIGN KEY (id_produto) REFERENCES produto(id_produto) ON DELETE CASCADE,
    UNIQUE KEY uk_wishlist_usuario_produto (id_usuario, id_produto),
    INDEX idx_wishlist_produto (id_produto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE auditoria (
    id_auditoria INT AUTO_INCREMENT PRIMARY KEY,
    tabela_alterada VARCHAR(100),
    operacao VARCHAR(10),
    data_operacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    nome VARCHAR(255),
    INDEX idx_auditoria_data (data_operacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DELIMITER //
CREATE TRIGGER before_produto_insert
BEFORE INSERT ON produto
FOR EACH ROW
BEGIN
    INSERT INTO auditoria (tabela_alterada, operacao, data_operacao, nome)
    VALUES ('produto', 'INSERT', NOW(), NEW.nome);
END//

CREATE TRIGGER after_update_produto
AFTER UPDATE ON produto
FOR EACH ROW
BEGIN
    INSERT INTO auditoria (tabela_alterada, operacao, data_operacao, nome)
    VALUES ('produto', 'UPDATE', NOW(), NEW.nome);
END//

CREATE TRIGGER after_delete_produto
AFTER DELETE ON produto
FOR EACH ROW
BEGIN
    INSERT INTO auditoria (tabela_alterada, operacao, data_operacao, nome)
    VALUES ('produto', 'DELETE', NOW(), OLD.nome);
END//
DELIMITER ;
