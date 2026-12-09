-- Para quem ja tinha o banco criado antes dos IDs automaticos. Execute uma unica vez.
-- Os registros existentes sao mantidos e a numeracao continua a partir do maior ID.
USE petshop_bichin;

-- O MySQL nao altera colunas usadas em chave estrangeira com a verificacao ligada.
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE clientes MODIFY id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE pets MODIFY id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE servicos MODIFY id INT NOT NULL AUTO_INCREMENT;
ALTER TABLE servicos_prestados MODIFY id INT NOT NULL AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;
