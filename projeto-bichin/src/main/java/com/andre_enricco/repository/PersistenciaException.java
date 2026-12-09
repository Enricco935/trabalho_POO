package com.andre_enricco.repository;

import java.sql.SQLException;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public PersistenciaException(String operacao, SQLException causa) {
        super(operacao + ": " + detalhe(causa) + " (SQL " + causa.getErrorCode()
                + ", estado " + causa.getSQLState() + ").", causa);
    }

    private static String detalhe(SQLException erro) {
        return switch (erro.getErrorCode()) {
            case 1062 -> "ja existe um registro com esse ID";
            case 1451 -> "existem registros associados; a remocao nao foi realizada";
            case 1452 -> "o cliente, pet ou servico associado nao existe";
            case 1045 -> "usuario ou senha do MySQL incorretos";
            case 1049, 1146 -> "banco ou tabela nao encontrado; execute sql/criar_banco.sql";
            case 1048, 1265, 1292, 1406, 3819 -> "dados invalidos ou maiores que o permitido";
            default -> "falha no MySQL; verifique a conexao e a configuracao do banco";
        };
    }
}
