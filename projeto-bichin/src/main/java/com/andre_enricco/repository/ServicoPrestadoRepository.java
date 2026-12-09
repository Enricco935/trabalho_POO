package com.andre_enricco.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

import com.andre_enricco.model.*;
import com.andre_enricco.repository.mysql.Conexao;

public class ServicoPrestadoRepository {
    public ServicoPrestado buscarPorId(int id) {
        String sql = "SELECT id, id_servico, data, valor_cobrado, id_pet FROM servicos_prestados WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) return lerServicoPrestado(resultado);
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao buscar servico prestado", erro);
        }
        return null;
    }

    public ArrayList<ServicoPrestado> listar() {
        ArrayList<ServicoPrestado> servicos = new ArrayList<>();
        String sql = "SELECT id, id_servico, data, valor_cobrado, id_pet FROM servicos_prestados ORDER BY id";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) servicos.add(lerServicoPrestado(resultado));
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao listar servicos prestados", erro);
        }
        return servicos;
    }

    public void adicionar(ServicoPrestado servico) {
        String sql = "INSERT INTO servicos_prestados (id_servico, data, valor_cobrado, id_pet) VALUES (?, ?, ?, ?)";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, servico.getServico().getId());
            comando.setDate(2, java.sql.Date.valueOf(servico.getData()));
            comando.setDouble(3, servico.getValorCobrado());
            comando.setInt(4, servico.getPet().getId());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                chaves.next();
                servico.setId(chaves.getInt(1));
            }
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao adicionar servico prestado", erro);
        }
    }

    public void remover(ServicoPrestado servico) {
        String sql = "DELETE FROM servicos_prestados WHERE id = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, servico.getId());
            if (comando.executeUpdate() == 0) throw new IllegalArgumentException("Servico prestado nao encontrado.");
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao remover servico prestado", erro);
        }
    }

    public void removerPorPetId(int idPet) {
        String sql = "DELETE FROM servicos_prestados WHERE id_pet = ?";
        try (Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, idPet);
            comando.executeUpdate();
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao remover prestacoes do pet", erro);
        }
    }

    private ServicoPrestado lerServicoPrestado(ResultSet resultado) throws SQLException {
        Servico servico = new ServicoRepository().buscarPorId(resultado.getInt("id_servico"));
        Pet pet = new PetRepository().buscarPorId(resultado.getInt("id_pet"));
        return new ServicoPrestado(resultado.getInt("id"), servico,
                resultado.getDate("data").toLocalDate(), resultado.getDouble("valor_cobrado"), pet);
    }

    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        ArrayList<ServicoPrestado> servicosNoPeriodo = new ArrayList<>();
        for (ServicoPrestado servicoPrestado : listar()) {
            if (!servicoPrestado.getData().isBefore(dataInicio) && !servicoPrestado.getData().isAfter(dataFim)) {
                servicosNoPeriodo.add(servicoPrestado);
            }
        }
        return servicosNoPeriodo;
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        ArrayList<Pet> bichosDoDono = new ArrayList<>();
        for (ServicoPrestado servicoPrestado : listar()) {
            if (servicoPrestado.getNomeDonoDoPet().equalsIgnoreCase(nomeDono)) {
                bichosDoDono.add(servicoPrestado.getPet());
            }
        }
        return bichosDoDono;
    }

    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> servicosDoCliente = new ArrayList<>();
        for (ServicoPrestado servicoPrestado : listar()) {
            if (servicoPrestado.getDonoDoPet().equals(cliente)) {
                servicosDoCliente.add(servicoPrestado);
            }
        }
        return servicosDoCliente;
    }

    public double maiorValorPorCliente(Cliente cliente) {
        double maiorValor = 0.0;
        for (ServicoPrestado servicoPrestado : listar()) {
            if (servicoPrestado.getDonoDoPet().equals(cliente)) {
                if (servicoPrestado.getValorCobrado() > maiorValor) {
                    maiorValor = servicoPrestado.getValorCobrado();
                }
            }
        }
        return maiorValor;
    }

}
