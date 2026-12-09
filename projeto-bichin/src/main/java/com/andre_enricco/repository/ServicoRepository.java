package com.andre_enricco.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.andre_enricco.model.*;
import com.andre_enricco.repository.mysql.Conexao;

public class ServicoRepository {
    public Servico buscarPorId(int id) {
        String sql = "SELECT id, descricao, valor, tipo, crmv, valor_terceirizado FROM servicos WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return lerServico(resultado);
                }
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao buscar servico", erro);
        }
        return null;
    }

    public ArrayList<Servico> listar() {
        ArrayList<Servico> objetos = new ArrayList<>();
        String sql = "SELECT id, descricao, valor, tipo, crmv, valor_terceirizado FROM servicos ORDER BY id";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                objetos.add(lerServico(resultado));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao listar servicos", erro);
        }
        return objetos;
    }

    public void adicionar(Servico objeto) {
        String sql = "INSERT INTO servicos (descricao, valor, tipo, crmv, valor_terceirizado) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, objeto.getDescricao());
            comando.setDouble(2, objeto.getValor());
            comando.setString(3, objeto instanceof ServicoInterno ? "INTERNO" : "EXTERNO");
            comando.setString(4, objeto instanceof ServicoInterno ? ((ServicoInterno) objeto).getCrmv() : null);
            comando.setDouble(5, objeto instanceof ServicoExterno ? ((ServicoExterno) objeto).getValorTerceirizado() : 0);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                objeto.setId(chaves.getInt(1));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao adicionar servico", erro);
        }
    }

    public void alterar(Servico objeto) {
        String sql = "UPDATE servicos SET descricao = ?, valor = ?, tipo = ?, crmv = ?, valor_terceirizado = ? WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, objeto.getDescricao());
            comando.setDouble(2, objeto.getValor());
            comando.setString(3, objeto instanceof ServicoInterno ? "INTERNO" : "EXTERNO");
            comando.setString(4, objeto instanceof ServicoInterno ? ((ServicoInterno) objeto).getCrmv() : null);
            comando.setDouble(5, objeto instanceof ServicoExterno ? ((ServicoExterno) objeto).getValorTerceirizado() : 0);
            comando.setInt(6, objeto.getId());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Servico nao encontrado.");
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao alterar servico", erro);
        }
    }

    public void remover(Servico objeto) {
        String sql = "DELETE FROM servicos WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, objeto.getId());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Servico nao encontrado.");
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao remover servico", erro);
        }
    }

    private Servico lerServico(ResultSet resultado) throws SQLException {
        if (resultado.getString("tipo").equals("INTERNO")) {
            return new ServicoInterno(resultado.getInt("id"), resultado.getString("descricao"),
                    resultado.getDouble("valor"), resultado.getString("crmv"));
        }
        return new ServicoExterno(resultado.getInt("id"), resultado.getString("descricao"),
                resultado.getDouble("valor"), resultado.getDouble("valor_terceirizado"));
    }
}
