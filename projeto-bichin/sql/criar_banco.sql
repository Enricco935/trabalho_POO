CREATE DATABASE IF NOT EXISTS petshop_bichin
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE petshop_bichin;

CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    CONSTRAINT chk_cliente_nome CHECK (CHAR_LENGTH(TRIM(nome)) > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    especie VARCHAR(10) NOT NULL,
    raca VARCHAR(100) NOT NULL,
    id_cliente INT NOT NULL,
    nascimento DATE NOT NULL,
    CONSTRAINT chk_pet_nome CHECK (CHAR_LENGTH(TRIM(nome)) > 0),
    CONSTRAINT chk_pet_especie CHECK (especie IN ('CAO', 'GATO', 'PASSARO', 'PEIXE')),
    CONSTRAINT fk_pet_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servicos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    descricao VARCHAR(150) NOT NULL,
    valor DOUBLE NOT NULL,
    tipo VARCHAR(7) NOT NULL,
    crmv VARCHAR(50),
    valor_terceirizado DOUBLE NOT NULL DEFAULT 0,
    CONSTRAINT chk_servico_descricao CHECK (CHAR_LENGTH(TRIM(descricao)) > 0),
    CONSTRAINT chk_servico_tipo CHECK (
        (tipo = 'INTERNO' AND crmv IS NOT NULL AND CHAR_LENGTH(TRIM(crmv)) > 0 AND valor_terceirizado = 0)
        OR (tipo = 'EXTERNO' AND crmv IS NULL)
    )
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servicos_prestados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_servico INT NOT NULL,
    data DATE NOT NULL,
    valor_cobrado DOUBLE NOT NULL,
    id_pet INT NOT NULL,
    CONSTRAINT chk_valor_cobrado CHECK (valor_cobrado >= 0),
    CONSTRAINT fk_prestacao_servico FOREIGN KEY (id_servico) REFERENCES servicos(id),
    CONSTRAINT fk_prestacao_pet FOREIGN KEY (id_pet) REFERENCES pets(id) ON DELETE CASCADE
) ENGINE=InnoDB;
