package com.andre_enricco.visao.gui.pet;

import java.awt.BorderLayout;
import java.time.format.DateTimeParseException;

import com.andre_enricco.repository.PersistenciaException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.andre_enricco.controller.PetController;
import com.andre_enricco.util.FormatoUtils;
import com.andre_enricco.visao.gui.modelos.ModeloFormulario;

public class AdicionarPetAClienteExistente extends JPanel {

    private final PetController controller;
    private final ModeloFormulario formulario;

    public AdicionarPetAClienteExistente(PetController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        formulario = new ModeloFormulario(new String[] {
            "Nome do pet:",
            "Espécie:",
            "Raça:",
            "Nascimento (dd/MM/aaaa):",
            "ID do cliente existente:"
        }, "Cadastrar pet");

        formulario.getBotao().addActionListener(e -> cadastrar());
        add(formulario, BorderLayout.NORTH);
    }

    private void cadastrar() {
        try {
            String nomePet = formulario.getValor(0).trim();
            String especie = formulario.getValor(1).trim();
            String raca = formulario.getValor(2).trim();
            String nascimentoTexto = formulario.getValor(3).trim();
            String idClienteTexto = formulario.getValor(4).trim();

            if (nomePet.isEmpty() || especie.isEmpty() || raca.isEmpty()
                    || nascimentoTexto.isEmpty() || idClienteTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
                return;
            }

            try {
                int id = controller.adicionarAClienteExistente(
                        nomePet, FormatoUtils.parseEspecie(especie), raca,
                        FormatoUtils.converterData(nascimentoTexto), Integer.parseInt(idClienteTexto));

                JOptionPane.showMessageDialog(this, "Pet associado ao cliente cadastrado com sucesso. ID do pet: " + id);
                formulario.limparCampos();
            } catch (NumberFormatException erro) {
                JOptionPane.showMessageDialog(this, "O ID do cliente precisa ser um número.");
            } catch (DateTimeParseException erro) {
                JOptionPane.showMessageDialog(this, "Use a data no formato dd/MM/aaaa.");
            }
        } catch (PersistenciaException | IllegalArgumentException erro) {
            javax.swing.JOptionPane.showMessageDialog(this, "Operacao nao realizada: " + erro.getMessage());
        }
    }
}
