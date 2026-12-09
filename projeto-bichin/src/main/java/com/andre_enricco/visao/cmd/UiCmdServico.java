package com.andre_enricco.visao.cmd;

import com.andre_enricco.controller.ServicoController;
import com.andre_enricco.util.InputUtils;
import com.andre_enricco.repository.PersistenciaException;

public class UiCmdServico {
    private ServicoController controllerServico;

    public UiCmdServico(ServicoController controllerServico) {
        this.controllerServico = controllerServico;
    }

    private void listar() {
        System.out.println("Lista de servicos:");
        for (var servico : controllerServico.listar()) {
            System.out.println(servico.getId() + " - " + servico.getDescricao() + " - R$ " + servico.valorFinalDoServico());
        }
    }

    private void buscar() {
        int id = InputUtils.lerInteiro("Digite o ID do servico que deseja buscar: ");
        var servico = controllerServico.buscar(id);

        if (servico != null) {
            System.out.println("Servico encontrado: " + servico.getDescricao() + " - R$ " + servico.valorFinalDoServico());
        } else {
            System.out.println("Servico nao encontrado.");
        }
    }

    private void apagar() {
        int id = InputUtils.lerInteiro("Digite o ID do servico que deseja remover: ");

        if (controllerServico.buscar(id) == null) {
            System.out.println("Servico nao encontrado.");
        } else if (controllerServico.temServicosPrestados(id)) {
            System.out.println("Nao e possivel remover o servico: existem registros de servicos prestados associados a ele.");
        } else if (controllerServico.remover(id)) {
            System.out.println("Servico removido com sucesso.");
        } else {
            System.out.println("Servico nao encontrado.");
        }
    }

    private void adicionar() {
        int id = InputUtils.lerInteiro("Digite o ID do servico: ");
        String descricao = InputUtils.lerTexto("Digite a descricao do servico: ");
        double valor = InputUtils.lerDouble("Digite o valor do servico: ");

        int tipo = InputUtils.lerInteiro("Qual o tipo do serviço: 1) Interno ou 2) Externo? ");
        while (tipo != 1 && tipo != 2) {
            tipo = InputUtils.lerInteiro("Tipo invalido. Informe 1 para Interno ou 2 para Externo: ");
        }
        String responsavel = null;
        double valorTerceirizado = 0;
        if (tipo == 1) {
            responsavel = InputUtils.lerTexto("CRMV do responsável pelo serviço: ");
            while (responsavel.isBlank()) {
                responsavel = InputUtils.lerTexto("Informe o CRMV do responsavel: ");
            }
        } else {
            valorTerceirizado = InputUtils.lerDouble("Valor do serviço terceirizado: ");
        }

        if (tipo == 1) {
            controllerServico.adicionarInterno(id, descricao, valor, responsavel);
        } else if (tipo == 2) {
            controllerServico.adicionarExterno(id, descricao, valor, valorTerceirizado);
        } else {
            System.out.println("Tipo inválido. Serviço não cadastrado.");
            return;
        }
        System.out.println("Servico adicionado com sucesso.");
    }

    private void alterar() {
        int id = InputUtils.lerInteiro("Digite o ID do servico que deseja alterar: ");
        var servico = controllerServico.buscar(id);

        if (servico != null) {
            String descricao = InputUtils.lerTexto("Digite a nova descricao: ");
            double valor = InputUtils.lerDouble("Digite o novo valor: ");

            controllerServico.alterar(id, descricao, valor);
            System.out.println("Servico alterado com sucesso.");
        } else {
            System.out.println("Servico nao encontrado.");
        }
    }

    public void iniciar() {
        int opcao = 0;

        while (opcao != 6) {
            System.out.println();
            System.out.println("==============================");
            System.out.println("        MENU SERVICOS");
            System.out.println("==============================");
            System.out.println("1 - Listar servicos");
            System.out.println("2 - Buscar servico");
            System.out.println("3 - Adicionar servico");
            System.out.println("4 - Alterar servico");
            System.out.println("5 - Remover servico");
            System.out.println("6 - Voltar ao menu principal");
            opcao = InputUtils.lerInteiro("Escolha uma opcao: ");

            try {
                switch (opcao) {
                    case 1:
                        listar();
                        break;
                    case 2:
                        buscar();
                        break;
                    case 3:
                        adicionar();
                        break;
                    case 4:
                        alterar();
                        break;
                    case 5:
                        apagar();
                        break;
                    case 6:
                        System.out.println("Voltando ao menu principal.");
                        break;
                    default:
                        System.out.println("Opcao invalida. Digite um numero de 1 a 6.");
                }
            } catch (PersistenciaException | IllegalArgumentException erro) {
                System.out.println("Operacao nao realizada: " + erro.getMessage());
            }
        }
    }
}
