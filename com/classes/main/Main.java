package com.classes.main;

import java.util.Scanner;

import com.classes.BO.AutenticacaoBO;
import com.classes.DTO.Sessao;

public class Main {

    public static void main(String[] args) {

        Scanner entrada = new Scanner(System.in);

        AutenticacaoBO autenticacaoBO = new AutenticacaoBO();

        boolean executando = true;

        while (executando) {

            System.out.println("\n================================");
            System.out.println("   SISTEMA DE CONTROLE DE PONTO");
            System.out.println("================================");
            System.out.println("Digite 0 no login para sair.");

            System.out.print("Login: ");
            String login = entrada.nextLine();

            if (login.equals("0")) {
                executando = false;
                continue;
            }

            System.out.print("Senha: ");
            String senha = entrada.nextLine();

            Sessao sessao = autenticacaoBO.autenticar(login, senha);

            if (sessao == null) {

                System.out.println("\nLogin ou senha incorretos!");
                System.out.println("Tente novamente.");

            } else {

                System.out.println("\nLogin realizado com sucesso!");

                if (sessao.isAdministrador()) {

                    menuAdministrador(entrada, sessao);

                } else {

                    System.out.println("Bem-vindo(a), "
                            + sessao.getFuncionario()
                                    .getNomeFuncionario());

                    MainFrequencia.exibirMenu(entrada, sessao);
                }
            }
        }

        entrada.close();

        System.out.println("\nSistema encerrado.");
    }

    private static void menuAdministrador(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n================================");
            System.out.println("       MENU ADMINISTRATIVO");
            System.out.println("================================");
            System.out.println("1 - Gerenciar funcionarios");
            System.out.println("2 - Gerenciar frequencia");
            System.out.println("0 - Logout");

            System.out.print("\nEscolha uma opcao: ");
            opcao = entrada.nextLine();

            switch (opcao) {

            case "1":
                MainFuncionario.exibirMenu(entrada, sessao);
                break;

            case "2":
                MainFrequencia.exibirMenu(entrada, sessao);
                break;

            case "0":
                System.out.println("Logout realizado!");
                break;

            default:
                System.out.println("Opcao invalida!");
                break;
            }

        } while (!opcao.equals("0"));
    }
}