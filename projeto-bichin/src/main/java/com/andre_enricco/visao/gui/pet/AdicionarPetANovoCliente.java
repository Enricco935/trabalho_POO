package com.andre_enricco.visao.gui.pet;

import java.awt.BorderLayout;
import java.time.format.DateTimeParseException;

import com.andre_enricco.repository.PersistenciaException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.andre_enricco.controller.PetController;
import com.andre_enricco.util.FormatoUtils;
import com.andre_enricco.visao.gui.modelos.ModeloFormulario;

public class AdicionarPetANovoCliente extends JPanel {

    private final PetController controller;
    private final ModeloFormulario formulario;

    public AdicionarPetANovoCliente(PetController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        formulario = new ModeloFormulario(new String[] {
            "Nome do pet:",
            "Espécie:",
            "Raça:",
            "Nascimento (dd/MM/aaaa):",
            "Nome do cliente:",
            "Telefone do cliente:"
        }, "Cadastrar pet e cliente");

        formulario.getBotao().addActionListener(e -> cadastrar());
        add(formulario, BorderLayout.NORTH);
    }

    private void cadastrar() {
        try {
            String nomePet = formulario.getValor(0).trim();
            String especie = formulario.getValor(1).trim();
            String raca = formulario.getValor(2).trim();
            String nascimentoTexto = formulario.getValor(3).trim();
            String nomeCliente = formulario.getValor(4).trim();
            String telefoneCliente = formulario.getValor(5).trim();

            if (nomePet.isEmpty() || especie.isEmpty() || raca.isEmpty()
                    || nascimentoTexto.isEmpty() || nomeCliente.isEmpty() || telefoneCliente.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
                return;
            }

            if (!FormatoUtils.telefoneValido(telefoneCliente)) {
                JOptionPane.showMessageDialog(this, "Use o telefone no formato (dd) ddddd-dddd.");
                return;
            }

            try {
                var pet = controller.adicionarComNovoCliente(
                        nomePet, FormatoUtils.parseEspecie(especie), raca,
                        FormatoUtils.converterData(nascimentoTexto), nomeCliente, telefoneCliente);

                JOptionPane.showMessageDialog(this, "Pet e novo cliente cadastrados com sucesso. ID do pet: "
                        + pet.getId() + " - ID do cliente: " + pet.getDonoId());
                formulario.limparCampos();
            } catch (DateTimeParseException erro) {
                JOptionPane.showMessageDialog(this, "Use a data no formato dd/MM/aaaa.");
            }
        } catch (PersistenciaException | IllegalArgumentException erro) {
            javax.swing.JOptionPane.showMessageDialog(this, "Operacao nao realizada: " + erro.getMessage());
        }
    }
}
