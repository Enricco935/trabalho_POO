package com.andre_enricco.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.andre_enricco.model.*;
import com.andre_enricco.repository.mysql.Conexao;

public class ClienteRepository {
    public Cliente buscarPorId(int id) {
        String sql = "SELECT id, nome, telefone FROM clientes WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return lerCliente(resultado);
                }
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao buscar cliente", erro);
        }
        return null;
    }

    public ArrayList<Cliente> listar() {
        ArrayList<Cliente> objetos = new ArrayList<>();
        String sql = "SELECT id, nome, telefone FROM clientes ORDER BY id";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                objetos.add(lerCliente(resultado));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao listar clientes", erro);
        }
        return objetos;
    }

    public void adicionar(Cliente objeto) {
        String sql = "INSERT INTO clientes (nome, telefone) VALUES (?, ?)";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, objeto.getNome());
            comando.setString(2, objeto.getTelefone());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                objeto.setId(chaves.getInt(1));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao adicionar cliente", erro);
        }
    }

    public void alterar(Cliente objeto) {
        String sql = "UPDATE clientes SET nome = ?, telefone = ? WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, objeto.getNome());
            comando.setString(2, objeto.getTelefone());
            comando.setInt(3, objeto.getId());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Cliente nao encontrado.");
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao alterar cliente", erro);
        }
    }

    public void remover(Cliente objeto) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, objeto.getId());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Cliente nao encontrado.");
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao remover cliente", erro);
        }
    }

    private Cliente lerCliente(ResultSet resultado) throws SQLException {
        return new Cliente(resultado.getInt("id"), resultado.getString("nome"), resultado.getString("telefone"));
    }
}
