package com.andre_enricco.visao.gui.servico;

import java.awt.BorderLayout;

import com.andre_enricco.repository.PersistenciaException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.andre_enricco.controller.ServicoController;
import com.andre_enricco.visao.gui.modelos.ModeloFormulario;

public class AdicionarServicoExterno extends JPanel {

    private final ServicoController controller;
    private final ModeloFormulario formulario;

    public AdicionarServicoExterno(ServicoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        formulario = new ModeloFormulario(new String[] {
                "Descrição:",
                "Valor (use ponto para decimais):",
                "Valor terceirizado (use ponto para decimais):"
        }, "Cadastrar serviço externo");

        formulario.getBotao().addActionListener(e -> cadastrar());
        add(formulario, BorderLayout.NORTH);
    }

    private void cadastrar() {
        try {
            String descricao = formulario.getValor(0).trim();
            String valorTexto = formulario.getValor(1).trim();
            String valorTerceirizadoTexto = formulario.getValor(2).trim();

            if (descricao.isEmpty() || valorTexto.isEmpty() || valorTerceirizadoTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
                return;
            }

            try {
                double valor = Double.parseDouble(valorTexto);
                double valorTerceirizado = Double.parseDouble(valorTerceirizadoTexto);

                if (valorTerceirizado < 0) {
                    JOptionPane.showMessageDialog(this, "O valor terceirizado não pode ser negativo.");
                    return;
                }

                int id = controller.adicionarExterno(descricao, valor, valorTerceirizado);
                JOptionPane.showMessageDialog(this, "Serviço externo cadastrado com sucesso. ID: " + id);
                formulario.limparCampos();
            } catch (NumberFormatException erro) {
                JOptionPane.showMessageDialog(
                        this,
                        "Digite valores válidos usando ponto para decimais.");
            }
        } catch (PersistenciaException | IllegalArgumentException erro) {
            javax.swing.JOptionPane.showMessageDialog(this, "Operacao nao realizada: " + erro.getMessage());
        }
    }
}
