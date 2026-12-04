package com.classes.main;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import com.classes.BO.FuncionarioBO;
import com.classes.DTO.Funcionario;
import com.classes.DTO.Sessao;

public class MainFuncionario {

    public static void exibirMenu(Scanner entrada, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            System.out.println("Acesso negado!");
            return;
        }

        String opcao;

        do {

            System.out.println("\n================================");
            System.out.println("     GERENCIAR FUNCIONARIOS");
            System.out.println("================================");
            System.out.println("1 - Cadastrar funcionario");
            System.out.println("2 - Alterar funcionario");
            System.out.println("3 - Excluir funcionario");
            System.out.println("4 - Desativar funcionario");
            System.out.println("5 - Consultar por ID");
            System.out.println("6 - Pesquisar por nome");
            System.out.println("7 - Listar todos");
            System.out.println("0 - Voltar");

            System.out.print("\nEscolha uma opcao: ");
            opcao = entrada.nextLine();

            try {

                switch (opcao) {

                case "1":
                    cadastrar(entrada, sessao);
                    break;

                case "2":
                    alterar(entrada, sessao);
                    break;

                case "3":
                    excluir(entrada, sessao);
                    break;

                case "4":
                    desativar(entrada, sessao);
                    break;

                case "5":
                    consultar(entrada, sessao);
                    break;

                case "6":
                    pesquisarPorNome(entrada, sessao);
                    break;

                case "7":
                    listar(sessao);
                    break;

                case "0":
                    break;

                default:
                    System.out.println("Opcao invalida!");
                    break;
                }

            } catch (Exception e) {

                System.out.println("Dados invalidos ou erro na operacao.");
            }

        } while (!opcao.equals("0"));
    }

    private static void cadastrar(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- CADASTRAR FUNCIONARIO ---");

        Funcionario funcionario = new Funcionario();
        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");
        funcionario.setIdFuncionario(entrada.nextLine().trim());

        if (funcionarioBO.existe(funcionario, sessao)) {

            System.out.println("Esse ID ja esta cadastrado!");
            return;
        }

        preencherDados(entrada, funcionario);

        funcionario.setAtivo(true);

        if (funcionarioBO.inserir(funcionario, sessao)) {

            System.out.println("Funcionario cadastrado com sucesso!");

        } else {

            System.out.println("Nao foi possivel cadastrar o funcionario.");
        }
    }

    private static void alterar(Scanner entrada, Sessao sessao) {

        System.out.println("\n--- ALTERAR FUNCIONARIO ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");

        Funcionario funcionario =
                new Funcionario(entrada.nextLine().trim());

        funcionario = funcionarioBO.procurarPorCodigo(
                funcionario, sessao);

        if (funcionario == null) {

            System.out.println("Funcionario nao encontrado!");
            return;
        }

        String opcao;

        do {

            System.out.println("\n--- ALTERAR DADOS ---");
            System.out.println("ID: " + funcionario.getIdFuncionario());

            System.out.println("1 - Nome completo: "
                    + funcionario.getNomeFuncionario());

            System.out.println("2 - Departamento: "
                    + funcionario.getDepartamento());

            System.out.println("3 - Equipe: "
                    + funcionario.getEquipe());

            System.out.println("4 - Local de trabalho: "
                    + funcionario.getLocalTrabalho());

            System.out.println("5 - Cargo: "
                    + funcionario.getCargo());

            System.out.println("6 - Data de admissao: "
                    + funcionario.getDataAdmissao());

            System.out.println("7 - Situacao: "
                    + (funcionario.isAtivo() ? "Ativo" : "Inativo"));

            System.out.println("0 - Voltar");

            System.out.print("\nQual campo deseja alterar? ");
            opcao = entrada.nextLine().trim();

            if (opcao.equals("0")) {
                break;
            }

            switch (opcao) {

            case "1":
                System.out.print("Novo nome completo: ");
                funcionario.setNomeFuncionario(
                        entrada.nextLine().trim());
                break;

            case "2":
                System.out.print("Novo departamento: ");
                funcionario.setDepartamento(
                        entrada.nextLine().trim());
                break;

            case "3":
                System.out.print("Nova equipe: ");
                funcionario.setEquipe(
                        entrada.nextLine().trim());
                break;

            case "4":
                System.out.print("Novo local de trabalho: ");
                funcionario.setLocalTrabalho(
                        entrada.nextLine().trim());
                break;

            case "5":
                System.out.print("Novo cargo: ");
                funcionario.setCargo(
                        entrada.nextLine().trim());
                break;

            case "6":
                System.out.print("Nova data de admissao (AAAA-MM-DD): ");

                LocalDate data = LocalDate.parse(
                        entrada.nextLine().trim());

                funcionario.setDataAdmissao(Date.valueOf(data));
                break;

            case "7":
                System.out.print("Funcionario ativo? (S/N): ");

                String resposta = entrada.nextLine().trim();

                if (resposta.equalsIgnoreCase("S")) {

                    funcionario.setAtivo(true);

                } else if (resposta.equalsIgnoreCase("N")) {

                    funcionario.setAtivo(false);

                } else {

                    System.out.println("Opcao invalida!");
                    continue;
                }

                break;

            default:
                System.out.println("Opcao invalida!");
                continue;
            }

            if (funcionarioBO.alterar(funcionario, sessao)) {

                System.out.println("Funcionario alterado com sucesso!");

            } else {

                System.out.println("Nao foi possivel alterar o funcionario.");
            }

            // Recarrega os dados efetivamente armazenados no banco.

            funcionario = funcionarioBO.procurarPorCodigo(
                    funcionario, sessao);

            if (funcionario == null) {

                System.out.println("Erro ao consultar funcionario.");
                return;
            }

        } while (!opcao.equals("0"));
    }

   /* private static void excluir(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- EXCLUIR FUNCIONARIO ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");

        Funcionario funcionario =
                new Funcionario(entrada.nextLine().trim());

        funcionario = funcionarioBO.procurarPorCodigo(
                funcionario, sessao);

        if (funcionario == null) {

            System.out.println("Funcionario nao encontrado!");
            return;
        }

        System.out.println(funcionario);

        System.out.print("Confirma a exclusao? (S/N): ");

        if (!entrada.nextLine().trim().equalsIgnoreCase("S")) {

            System.out.println("Exclusao cancelada.");
            return;
        }

        if (funcionarioBO.excluir(funcionario, sessao)) {

            System.out.println("Funcionario excluido com sucesso!");

        } else {

            System.out.println("Nao foi possivel excluir o funcionario.");
            System.out.println("Caso possua historico de ponto, "
                    + "utilize a opcao de desativacao.");
        }
    } */
    
    private static void excluir(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- EXCLUIR FUNCIONARIO ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");

        Funcionario funcionario =
                new Funcionario(entrada.nextLine().trim());

        funcionario = funcionarioBO.procurarPorCodigo(
                funcionario, sessao);

        if (funcionario == null) {

            System.out.println("Funcionario nao encontrado!");
            return;
        }

        System.out.println(funcionario);

        System.out.println("\nATENCAO!");
        System.out.println("Todas as jornadas, marcacoes e ausencias");
        System.out.println("deste funcionario serao excluidas.");
        System.out.println("Essa operacao nao pode ser desfeita.");
        System.out.println("Para preservar o historico, desative o funcionario.");

        System.out.print("\nConfirma a exclusao? (S/N): ");

        if (!entrada.nextLine().trim().equalsIgnoreCase("S")) {

            System.out.println("Exclusao cancelada.");
            return;
        }

        if (funcionarioBO.excluir(funcionario, sessao)) {

            System.out.println("Funcionario e todos os seus registros "
                    + "excluidos com sucesso!");

        } else {

            System.out.println("Nao foi possivel excluir o funcionario.");
        }
    }

    private static void desativar(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- DESATIVAR FUNCIONARIO ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");

        Funcionario funcionario =
                new Funcionario(entrada.nextLine().trim());

        funcionario = funcionarioBO.procurarPorCodigo(
                funcionario, sessao);

        if (funcionario == null) {

            System.out.println("Funcionario nao encontrado!");
            return;
        }

        if (!funcionario.isAtivo()) {

            System.out.println("Funcionario ja esta desativado!");
            return;
        }

        System.out.println(funcionario);

        System.out.print("Confirma a desativacao? (S/N): ");

        if (!entrada.nextLine().trim().equalsIgnoreCase("S")) {

            System.out.println("Desativacao cancelada.");
            return;
        }

        if (funcionarioBO.desativar(funcionario, sessao)) {

            System.out.println("Funcionario desativado com sucesso!");

        } else {

            System.out.println("Nao foi possivel desativar.");
        }
    }

    private static void consultar(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- CONSULTAR FUNCIONARIO ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        System.out.print("ID do funcionario: ");

        Funcionario funcionario =
                new Funcionario(entrada.nextLine().trim());

        funcionario = funcionarioBO.procurarPorCodigo(
                funcionario, sessao);

        if (funcionario != null) {

            System.out.println(funcionario);

        } else {

            System.out.println("Funcionario nao encontrado!");
        }
    }

    private static void pesquisarPorNome(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- PESQUISAR POR NOME ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        Funcionario funcionario = new Funcionario();

        System.out.print("Nome do funcionario: ");

        funcionario.setNomeFuncionario(
                entrada.nextLine().trim());

        List<Funcionario> funcionarios =
                funcionarioBO.procurarPorNome(funcionario, sessao);

        exibirLista(funcionarios);
    }

    private static void listar(Sessao sessao) {

        System.out.println("\n--- LISTA DE FUNCIONARIOS ---");

        FuncionarioBO funcionarioBO = new FuncionarioBO();

        List<Funcionario> funcionarios =
                funcionarioBO.pesquisarTodos(sessao);

        exibirLista(funcionarios);
    }

    private static void preencherDados(
            Scanner entrada, Funcionario funcionario) {

        System.out.print("Nome completo: ");
        funcionario.setNomeFuncionario(entrada.nextLine().trim());

        System.out.print("Departamento: ");
        funcionario.setDepartamento(entrada.nextLine().trim());

        System.out.print("Equipe: ");
        funcionario.setEquipe(entrada.nextLine().trim());

        System.out.print("Local de trabalho: ");
        funcionario.setLocalTrabalho(entrada.nextLine().trim());

        System.out.print("Cargo: ");
        funcionario.setCargo(entrada.nextLine().trim());

        System.out.print("Data de admissao (AAAA-MM-DD): ");

        LocalDate data = LocalDate.parse(
                entrada.nextLine().trim());

        funcionario.setDataAdmissao(Date.valueOf(data));
    }

    private static void exibirLista(
            List<Funcionario> funcionarios) {

        if (funcionarios == null) {

            System.out.println("Erro ao consultar funcionarios.");
            return;
        }

        if (funcionarios.isEmpty()) {

            System.out.println("Nenhum funcionario encontrado!");
            return;
        }

        for (Funcionario funcionario : funcionarios) {

            System.out.println(funcionario);
        }

        System.out.println("\nTotal de funcionarios: "
                + funcionarios.size());
    }
}