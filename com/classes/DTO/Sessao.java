package com.classes.DTO;

public class Sessao {

    private final boolean administrador;
    private final Funcionario funcionario;
    private final String idFuncionario;

    public Sessao(boolean administrador, Funcionario funcionario) {

        this.administrador = administrador;
        this.funcionario = funcionario;

        if (funcionario != null) {
            this.idFuncionario = funcionario.getIdFuncionario();
        } else {
            this.idFuncionario = null;
        }
    }

    public boolean isAdministrador() {
        return administrador;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public String getIdFuncionario() {
        return idFuncionario;
    }
}