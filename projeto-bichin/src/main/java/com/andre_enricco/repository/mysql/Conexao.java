package com.andre_enricco.repository.mysql;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import com.andre_enricco.repository.PersistenciaException;

public class Conexao {
    private Conexao() {
    }

    public static Connection getConexao() {
        Properties dados = new Properties();
        Path arquivo = Path.of("banco.properties");
        if (Files.exists(arquivo)) {
            try (Reader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                dados.load(leitor);
            } catch (IOException erro) {
                throw new PersistenciaException("Nao foi possivel ler banco.properties.", erro);
            }
        }

        String url = configuracao("BICHIN_DB_URL", dados.getProperty("db.url",
                "jdbc:mysql://localhost:3306/petshop_bichin?connectTimeout=5000&socketTimeout=10000"));
        String usuario = configuracao("BICHIN_DB_USUARIO", dados.getProperty("db.usuario", "root"));
        String senha = configuracao("BICHIN_DB_SENHA", dados.getProperty("db.senha", ""));
        try {
            // Cada operacao fecha a propria conexao com try-with-resources.
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException erro) {
            throw new PersistenciaException("Nao foi possivel conectar ao MySQL", erro);
        }
    }

    private static String configuracao(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor != null ? valor : padrao;
    }
}
