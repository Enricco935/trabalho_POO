package com.andre_enricco.visao.gui.servico;

import java.awt.BorderLayout;

import com.andre_enricco.repository.PersistenciaException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.andre_enricco.controller.ServicoController;
import com.andre_enricco.visao.gui.modelos.ModeloFormulario;

public class AdicionarServicoInterno extends JPanel {

    private final ServicoController controller;
    private final ModeloFormulario formulario;

    public AdicionarServicoInterno(ServicoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        formulario = new ModeloFormulario(new String[] {
                "Descrição:",
                "Valor (use ponto para decimais):",
                "CRMV do responsável:"
        }, "Cadastrar serviço interno");

        formulario.getBotao().addActionListener(e -> cadastrar());
        add(formulario, BorderLayout.NORTH);
    }

    private void cadastrar() {
        try {
            String descricao = formulario.getValor(0).trim();
            String valorTexto = formulario.getValor(1).trim();
            String crmv = formulario.getValor(2).trim();

            if (descricao.isEmpty() || valorTexto.isEmpty() || crmv.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
                return;
            }

            try {
                double valor = Double.parseDouble(valorTexto);

                int id = controller.adicionarInterno(descricao, valor, crmv);
                JOptionPane.showMessageDialog(this, "Serviço interno cadastrado com sucesso. ID: " + id);
                formulario.limparCampos();
            } catch (NumberFormatException erro) {
                JOptionPane.showMessageDialog(
                        this,
                        "Digite um valor válido usando ponto para decimais.");
            }
        } catch (PersistenciaException | IllegalArgumentException erro) {
            javax.swing.JOptionPane.showMessageDialog(this, "Operacao nao realizada: " + erro.getMessage());
        }
    }
}
