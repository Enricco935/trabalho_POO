package com.andre_enricco.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.andre_enricco.model.*;
import com.andre_enricco.repository.mysql.Conexao;

public class PetRepository {
    public Pet buscarPorId(int id) {
        String sql = "SELECT p.id, p.nome, p.especie, p.raca, p.id_cliente, p.nascimento, c.nome AS nome_cliente, c.telefone FROM pets p JOIN clientes c ON c.id = p.id_cliente WHERE p.id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return lerPet(resultado);
                }
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao buscar pet", erro);
        }
        return null;
    }

    public ArrayList<Pet> listar() {
        ArrayList<Pet> objetos = new ArrayList<>();
        String sql = "SELECT p.id, p.nome, p.especie, p.raca, p.id_cliente, p.nascimento, c.nome AS nome_cliente, c.telefone FROM pets p JOIN clientes c ON c.id = p.id_cliente ORDER BY p.id";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                objetos.add(lerPet(resultado));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao listar pets", erro);
        }
        return objetos;
    }

    public void adicionar(Pet objeto) {
        validarPet(objeto);
        String sql = "INSERT INTO pets (nome, especie, raca, id_cliente, nascimento) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, objeto.getNome());
            comando.setString(2, objeto.getEspecie().name());
            comando.setString(3, objeto.getRaca());
            comando.setInt(4, objeto.getCliente().getId());
            comando.setDate(5, java.sql.Date.valueOf(objeto.getNascimento()));
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                objeto.setId(chaves.getInt(1));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao adicionar pet", erro);
        }
    }

    public void alterar(Pet objeto) {
        validarPet(objeto);
        String sql = "UPDATE pets SET nome = ?, especie = ?, raca = ?, id_cliente = ?, nascimento = ? WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, objeto.getNome());
            comando.setString(2, objeto.getEspecie().name());
            comando.setString(3, objeto.getRaca());
            comando.setInt(4, objeto.getCliente().getId());
            comando.setDate(5, java.sql.Date.valueOf(objeto.getNascimento()));
            comando.setInt(6, objeto.getId());
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Pet nao encontrado.");
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao alterar pet", erro);
        }
    }

    public void adicionarComCliente(Pet pet) {
        validarPet(pet);
        String sqlCliente = "INSERT INTO clientes (nome, telefone) VALUES (?, ?)";
        String sqlPet = "INSERT INTO pets (nome, especie, raca, id_cliente, nascimento) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getConexao()) {
            conexao.setAutoCommit(false);
            try (PreparedStatement cliente = conexao.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement animal = conexao.prepareStatement(sqlPet, Statement.RETURN_GENERATED_KEYS)) {
                cliente.setString(1, pet.getCliente().getNome());
                cliente.setString(2, pet.getCliente().getTelefone());
                cliente.executeUpdate();
                // O ID do cliente precisa ser conhecido antes de gravar o pet.
                try (ResultSet chaves = cliente.getGeneratedKeys()) {
                    chaves.next();
                    pet.getCliente().setId(chaves.getInt(1));
                }
                animal.setString(1, pet.getNome());
                animal.setString(2, pet.getEspecie().name());
                animal.setString(3, pet.getRaca());
                animal.setInt(4, pet.getCliente().getId());
                animal.setDate(5, java.sql.Date.valueOf(pet.getNascimento()));
                animal.executeUpdate();
                try (ResultSet chaves = animal.getGeneratedKeys()) {
                    chaves.next();
                    pet.setId(chaves.getInt(1));
                }
                conexao.commit();
            } catch (SQLException | RuntimeException erro) {
                try { conexao.rollback(); } catch (SQLException falha) { erro.addSuppressed(falha); }
                throw erro;
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao adicionar cliente e pet", erro);
        }
    }

    public void remover(Pet objeto) {
        // O MySQL remove as prestacoes por CASCADE. O dono so sai se nao tiver outro pet.
        try (Connection conexao = Conexao.getConexao()) {
            conexao.setAutoCommit(false);
            try (PreparedStatement busca = conexao.prepareStatement("SELECT id_cliente FROM pets WHERE id = ? FOR UPDATE");
                    PreparedStatement pet = conexao.prepareStatement("DELETE FROM pets WHERE id = ?");
                    PreparedStatement cliente = conexao.prepareStatement(
                            "DELETE FROM clientes WHERE id = ? AND NOT EXISTS (SELECT 1 FROM pets WHERE id_cliente = ?)")) {
                busca.setInt(1, objeto.getId());
                int idCliente;
                try (ResultSet resultado = busca.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException("Pet nao encontrado.");
                    }
                    idCliente = resultado.getInt("id_cliente");
                }
                pet.setInt(1, objeto.getId());
                pet.executeUpdate();
                cliente.setInt(1, idCliente);
                cliente.setInt(2, idCliente);
                cliente.executeUpdate();
                conexao.commit();
            } catch (SQLException | RuntimeException erro) {
                try { conexao.rollback(); } catch (SQLException falha) { erro.addSuppressed(falha); }
                throw erro;
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao remover pet e seus vinculos", erro);
        }
    }

    public Pet buscarPorClienteId(int idCliente) {
        String sql = "SELECT p.id, p.nome, p.especie, p.raca, p.id_cliente, p.nascimento, c.nome AS nome_cliente, c.telefone "
                + "FROM pets p JOIN clientes c ON c.id = p.id_cliente WHERE p.id_cliente = ? ORDER BY p.id LIMIT 1";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, idCliente);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) return lerPet(resultado);
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao buscar pet do cliente", erro);
        }
        return null;
    }

    private Pet lerPet(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(resultado.getInt("id_cliente"), resultado.getString("nome_cliente"),
                resultado.getString("telefone"));
        return new Pet(resultado.getInt("id"), resultado.getString("nome"),
                Especie.valueOf(resultado.getString("especie")), resultado.getString("raca"),
                cliente, resultado.getDate("nascimento").toLocalDate());
    }

    private void validarPet(Pet pet) {
        if (pet == null || pet.getCliente() == null || pet.getEspecie() == null || pet.getNascimento() == null) {
            throw new IllegalArgumentException("Informe cliente, especie e nascimento validos para o pet.");
        }
    }
}
