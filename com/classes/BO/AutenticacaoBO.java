package com.classes.BO;

import com.classes.DAO.FuncionarioDAO;
import com.classes.DTO.Funcionario;
import com.classes.DTO.Sessao;

public class AutenticacaoBO {

    private static final String LOGIN_ADMIN = "admin";
    private static final String SENHA_ADMIN = "123";

    public Sessao autenticar(String login, String senha) {

        if (login == null || senha == null) {
            return null;
        }

        login = login.trim();
        senha = senha.trim();

        if (login.isEmpty() || senha.isEmpty()) {
            return null;
        }

        if (LOGIN_ADMIN.equals(login)) {

            if (SENHA_ADMIN.equals(senha)) {
                return new Sessao(true, null);
            }

            return null;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        Funcionario funcionario =
                funcionarioDAO.autenticar(login, senha);

        if (funcionario != null) {
            return new Sessao(false, funcionario);
        }

        return null;
    }
}