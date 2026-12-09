package com.andre_enricco.model;

import java.time.LocalDate;
import java.time.Period;

public class Pet {
    private int id;
    private String nome;
    private Especie especie;
    private String raca;
    private Cliente cliente;
    private LocalDate nascimento;

    public Pet() {

    }
    public Pet(int id, String nome, Especie especie, String raca, Cliente cliente, LocalDate nascimento) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.cliente = cliente;
        this.nascimento = nascimento;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public Especie getEspecie() {
        return especie;
    }
    public String getEspecieDescricao() {
        return especie.getDescricao();
    }
    
    public void setEspecie(Especie especie) {
        this.especie = especie;
    }
    public String getRaca() {
        return raca;
    }
    public void setRaca(String raca) {
        this.raca = raca;
    }
    public Cliente getCliente() {
        return cliente;
    }
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    public LocalDate getNascimento() {
        return nascimento;
    }
    public void setNascimento(LocalDate nascimento) {
        this.nascimento = nascimento;
    }
    // Idade do pet em anos completos, calculada a partir da data de nascimento
    public int getIdade() {
        return Period.between(nascimento, LocalDate.now()).getYears();
    }

    public int getDonoId(){
        return cliente.getId();
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + ((nome == null) ? 0 : nome.hashCode());
        result = prime * result + ((especie == null) ? 0 : especie.hashCode());
        result = prime * result + ((raca == null) ? 0 : raca.hashCode());
        result = prime * result + ((cliente == null) ? 0 : cliente.hashCode());
        result = prime * result + ((nascimento == null) ? 0 : nascimento.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Pet other = (Pet) obj;
        if (id != other.id)
            return false;
        if (nome == null) {
            if (other.nome != null)
                return false;
        } else if (!nome.equals(other.nome))
            return false;
        if (especie == null) {
            if (other.especie != null)
                return false;
        } else if (!especie.equals(other.especie))
            return false;
        if (raca == null) {
            if (other.raca != null)
                return false;
        } else if (!raca.equals(other.raca))
            return false;
        if (cliente == null) {
            if (other.cliente != null)
                return false;
        } else if (!cliente.equals(other.cliente))
            return false;
        if (nascimento == null) {
            if (other.nascimento != null)
                return false;
        } else if (!nascimento.equals(other.nascimento))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Pet [id=" + id + ", nome=" + nome + ", especie=" + especie + ", raca=" + raca + ", cliente=" + cliente
                + ", nascimento=" + nascimento + "]";
    }




}
