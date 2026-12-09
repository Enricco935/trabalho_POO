package com.andre_enricco.application;

import javax.swing.SwingUtilities;
import com.andre_enricco.visao.gui.Ui_Gui;
import java.sql.Connection;
import java.sql.SQLException;

import com.andre_enricco.repository.mysql.Conexao;
import com.andre_enricco.controller.*;
import com.andre_enricco.repository.*;
import com.andre_enricco.service.ClienteService;
import com.andre_enricco.service.PetService;
import com.andre_enricco.service.ServicoService;
import com.andre_enricco.service.ServicoPrestadoService;
import com.andre_enricco.visao.cmd.*;

public class Application {

    //centralizamos a montagem do sistema em uma unica classe, para facilitar a manutencao e a extensao do sistema
    public void iniciar(boolean usarTerminal) {

        /*
        * ========================================
        * AQUI DEVEMOS CRIAR OS OBJETOS DAS CLASSES DA CAMADA REPOSITORIES
        *Lembre-se, essa camada representa a persistência dos dados.
        *As classes desse nível serão injetadas na camada de service quando ela existir
        * ========================================
        */
        ClienteRepository clienteRepository = new ClienteRepository();
        PetRepository petRepository = new PetRepository();
        ServicoRepository servicoRepository = new ServicoRepository();
        ServicoPrestadoRepository servicoPrestadoRepository = new ServicoPrestadoRepository();

        // Os arquivos antigos sao preservados, mas agora os dados sao lidos do MySQL.
        try (Connection conexao = Conexao.getConexao()) {
            System.out.println("Conectado ao MySQL!");
        } catch (PersistenciaException | SQLException erro) {
            System.out.println("Nao foi possivel iniciar: " + erro.getMessage());
            System.out.println("Confira banco.properties e execute sql/criar_banco.sql no Workbench.");
            return;
        }

        /*
        * ========================================
        * AQUI DEVEMOS CRIAR OS OBJETOS DAS CLASSES DA CAMADA CONTROLLERS
        *Lembre-se, essa camada representa o objeto que vai intermediar a comunicação entre visão e repository.
        *Os construtores das classes, dessa camada, recebem o objeto que salva os dados, Arraylist, BD, arquivos.
        *Logo abaixo, as classes dessa camada serão injetadas nas classes da camada de visão.
        * ========================================
        */
        ClienteService clienteService = new ClienteService(clienteRepository, petRepository);
        ClienteController clienteController = new ClienteController(clienteService);
        PetService petService = new PetService(petRepository, clienteRepository, servicoPrestadoRepository);
        PetController petController = new PetController(petService);
        ServicoService servicoService = new ServicoService(servicoRepository, servicoPrestadoRepository);
        ServicoController servicoController = new ServicoController(servicoService);
        ServicoPrestadoService servicoPrestadoService = new ServicoPrestadoService(
                petRepository, servicoRepository, servicoPrestadoRepository);
        ServicoPrestadoController servicoPrestadoController =
                new ServicoPrestadoController(servicoPrestadoService);


        /*
        * ========================================
        * Cria cada classe da interface do usuário informando a classe de controller que ela deve manipular (MENUS)
        * Exemplo: UiCmdCliente uiCmdCliente = new UiCmdCliente( clienteController );
        * ========================================
        */
        if (!usarTerminal) {
            SwingUtilities.invokeLater(() -> new Ui_Gui(clienteController, petController,
                    servicoController, servicoPrestadoController));
            return;
        }

        UiCmdCliente uiCmdCliente = new UiCmdCliente(clienteController, servicoPrestadoController);
        UiCmdPet uiCmdPet = new UiCmdPet(clienteController, petController);
        UiCmdServico uiCmdServico = new UiCmdServico(servicoController);
        UiCmdServicoPrestado uiCmdServicoPrestado = new UiCmdServicoPrestado(clienteController, servicoPrestadoController);

        UI_Cmd UICmd =
            new UI_Cmd(
                uiCmdCliente,
                uiCmdPet,
                uiCmdServico,
                uiCmdServicoPrestado
            );

        UICmd.iniciar();

    }

    

}
