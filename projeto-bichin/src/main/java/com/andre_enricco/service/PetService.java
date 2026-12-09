package com.andre_enricco.service;

import java.time.LocalDate;
import java.util.ArrayList;

import com.andre_enricco.model.Cliente;
import com.andre_enricco.model.Especie;
import com.andre_enricco.model.Pet;
import com.andre_enricco.model.ServicoPrestado;
import com.andre_enricco.repository.ClienteRepository;
import com.andre_enricco.repository.PetRepository;
import com.andre_enricco.repository.ServicoPrestadoRepository;

public class PetService {
    private final PetRepository petRepository;
    private final ClienteRepository clienteRepository;
    private final ServicoPrestadoRepository servicoPrestadoRepository;

    public PetService(PetRepository petRepository, ClienteRepository clienteRepository,
            ServicoPrestadoRepository servicoPrestadoRepository) {
        this.petRepository = petRepository;
        this.clienteRepository = clienteRepository;
        this.servicoPrestadoRepository = servicoPrestadoRepository;
    }

    public boolean remover(int id) {
        Pet pet = petRepository.buscarPorId(id);
        if (pet == null) {
            return false;
        }

        petRepository.remover(pet);
        return true;
    }

    public boolean temServicosPrestados(int idPet) {
        for (ServicoPrestado servico : servicoPrestadoRepository.listar()) {
            if (servico.getPet() != null && servico.getPet().getId() == idPet) {
                return true;
            }
        }
        return false;
    }

    public Pet adicionar(String nomePet, Especie especie, String raca, LocalDate dataNascimento,
            String nomeCliente, String telefoneCliente) {
        return adicionarComNovoCliente(nomePet, especie, raca, dataNascimento, nomeCliente, telefoneCliente);
    }

    public int adicionarAClienteExistente(String nomePet, Especie especie, String raca,
            LocalDate dataNascimento, int idCliente) {
        Cliente cliente = clienteRepository.buscarPorId(idCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado. Confira o ID informado.");
        }

        Pet pet = new Pet(0, nomePet, especie, raca, cliente, dataNascimento);
        petRepository.adicionar(pet);
        return pet.getId();
    }

    public Pet adicionarComNovoCliente(String nomePet, Especie especie, String raca,
            LocalDate dataNascimento, String nomeCliente, String telefoneCliente) {
        Cliente cliente = new Cliente(0, nomeCliente, telefoneCliente);
        Pet pet = new Pet(0, nomePet, especie, raca, cliente, dataNascimento);
        petRepository.adicionarComCliente(pet);
        return pet;
    }

    public Pet buscar(int id) {
        return petRepository.buscarPorId(id);
    }

    public void alterar(int id, String nome, Especie especie, String raca, LocalDate dataNascimento) {
        Pet pet = petRepository.buscarPorId(id);
        if (pet != null) {
            petRepository.alterar(new Pet(
                    pet.getId(), nome, especie, raca, pet.getCliente(), dataNascimento));
        }
    }

    public ArrayList<Pet> listar() {
        return petRepository.listar();
    }
}
