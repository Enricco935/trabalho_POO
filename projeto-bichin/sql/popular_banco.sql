-- Dados iniciais do Petshop Bichin. Execute depois do criar_banco.sql.
-- A ordem respeita as chaves estrangeiras. Se algum ID ja existir, nada e gravado.
SET NAMES utf8mb4;
USE petshop_bichin;
START TRANSACTION;

INSERT INTO clientes (id, nome, telefone) VALUES
    (1, 'Enricco', '(37) 99841-3009'),
    (2, 'Marina Costa', '(11) 98812-3401'),
    (3, 'Rafael Mendes', '(21) 97723-4502'),
    (4, 'Beatriz Lima', '(31) 96634-5603'),
    (5, 'João Ferreira', '(41) 95545-6704'),
    (6, 'Camila Rocha', '(51) 94456-7805');

INSERT INTO pets (id, nome, especie, raca, id_cliente, nascimento) VALUES
    (1, 'Lua', 'CAO', 'Pinscher', 1, '2026-10-10'),
    (2, 'Nina', 'GATO', 'Siamês', 2, '2021-03-14'),
    (3, 'Thor', 'CAO', 'Labrador', 3, '2019-08-22'),
    (4, 'Pipoca', 'PASSARO', 'Calopsita', 4, '2023-01-09'),
    (5, 'Bento', 'CAO', 'Shih Tzu', 5, '2022-11-30'),
    (6, 'Mimi', 'GATO', 'SRD', 6, '2020-06-05');

INSERT INTO servicos (id, descricao, valor, tipo, crmv, valor_terceirizado) VALUES
    (1, 'Banho', 45, 'EXTERNO', NULL, 0),
    (2, 'Tosa', 65, 'EXTERNO', NULL, 0),
    (3, 'Consulta veterinária', 120, 'INTERNO', 'CRMV-MG 12345', 0),
    (4, 'Corte de unhas', 25, 'EXTERNO', NULL, 0),
    (5, 'Hidratação', 55, 'EXTERNO', NULL, 0),
    (6, 'Acupuntura', 80, 'EXTERNO', NULL, 50);

INSERT INTO servicos_prestados (id, id_servico, data, valor_cobrado, id_pet) VALUES
    (1, 1, '2026-10-20', 45, 1),
    (2, 4, '2026-10-20', 25, 1),
    (3, 3, '2026-10-22', 120, 2),
    (4, 1, '2026-10-25', 45, 3),
    (5, 2, '2026-10-25', 65, 3),
    (6, 4, '2026-10-28', 25, 4),
    (7, 1, '2026-11-01', 45, 5),
    (8, 5, '2026-11-01', 55, 5),
    (9, 3, '2026-11-05', 120, 6),
    (10, 1, '2026-11-08', 45, 2),
    (11, 2, '2026-11-10', 65, 5),
    (12, 4, '2026-11-12', 25, 6),
    (13, 6, '2026-11-19', 130, 1);

COMMIT;
