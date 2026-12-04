package com.classes.BO;

import java.util.List;

import com.classes.DAO.FuncionarioDAO;
import com.classes.DAO.RegistroPontoDAO;
import com.classes.DTO.Funcionario;
import com.classes.DTO.RegistroPonto;
import com.classes.DTO.Sessao;

public class FuncionarioBO {

    public boolean inserir(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (!validarFuncionario(funcionario)) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        if (funcionarioDAO.existe(funcionario)) {
            return false;
        }

        return funcionarioDAO.inserir(funcionario);
    }

    public boolean alterar(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (!validarFuncionario(funcionario)) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        if (!funcionarioDAO.existe(funcionario)) {
            return false;
        }

        return funcionarioDAO.alterar(funcionario);
    }

    /*public boolean excluir(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        if (!funcionarioDAO.existe(funcionario)) {
            return false;
        }

        RegistroPonto registro = new RegistroPonto();

        registro.setIdFuncionario(funcionario.getIdFuncionario());

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        List<RegistroPonto> registros =
                registroDAO.pesquisarPorFuncionario(registro);

        if (registros == null || !registros.isEmpty()) {
            return false;
        }

        return funcionarioDAO.excluir(funcionario);
    }
    */
    
    public boolean excluir(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        if (!funcionarioDAO.existe(funcionario)) {
            return false;
        }

        return funcionarioDAO.excluir(funcionario);
    }

    public boolean desativar(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        Funcionario obj =
                funcionarioDAO.procurarPorCodigo(funcionario);

        if (obj == null) {
            return false;
        }

        obj.setAtivo(false);

        return funcionarioDAO.alterar(obj);
    }

    public Funcionario procurarPorCodigo(
            Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        if (funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return null;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        return funcionarioDAO.procurarPorCodigo(funcionario);
    }

    public List<Funcionario> procurarPorNome(
            Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        if (funcionario == null
                || funcionario.getNomeFuncionario() == null
                || funcionario.getNomeFuncionario().trim().isEmpty()) {
            return null;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        return funcionarioDAO.procurarPorNome(funcionario);
    }

    public boolean existe(Funcionario funcionario, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        return funcionarioDAO.existe(funcionario);
    }

    public List<Funcionario> pesquisarTodos(Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        return funcionarioDAO.pesquisarTodos();
    }

    private boolean validarFuncionario(Funcionario funcionario) {

        if (funcionario == null) {
            return false;
        }

        if (funcionario.getIdFuncionario() == null
                || funcionario.getIdFuncionario().trim().isEmpty()
                || funcionario.getIdFuncionario().length() > 10) {
            return false;
        }

        if (funcionario.getNomeFuncionario() == null
                || funcionario.getNomeFuncionario().trim().isEmpty()
                || funcionario.getNomeFuncionario().length() > 150
                || funcionario.getNomeFuncionario().trim()
                        .equalsIgnoreCase("admin")) {
            return false;
        }

        if (funcionario.getDepartamento() == null
                || funcionario.getDepartamento().trim().isEmpty()
                || funcionario.getDepartamento().length() > 100) {
            return false;
        }

        if (funcionario.getEquipe() == null
                || funcionario.getEquipe().trim().isEmpty()
                || funcionario.getEquipe().length() > 100) {
            return false;
        }

        if (funcionario.getLocalTrabalho() == null
                || funcionario.getLocalTrabalho().trim().isEmpty()
                || funcionario.getLocalTrabalho().length() > 100) {
            return false;
        }

        if (funcionario.getCargo() == null
                || funcionario.getCargo().trim().isEmpty()
                || funcionario.getCargo().length() > 100) {
            return false;
        }

        if (funcionario.getDataAdmissao() == null) {
            return false;
        }

        return true;
    }
}