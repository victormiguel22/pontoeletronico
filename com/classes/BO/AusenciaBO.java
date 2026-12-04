package com.classes.BO;

import java.util.List;

import com.classes.DAO.AusenciaDAO;
import com.classes.DAO.RegistroPontoDAO;
import com.classes.DAO.MarcacaoPontoDAO;

import com.classes.DTO.Ausencia;
import com.classes.DTO.Funcionario;
import com.classes.DTO.RegistroPonto;
import com.classes.DTO.MarcacaoPonto;
import com.classes.DTO.Sessao;

public class AusenciaBO {

    public boolean inserir(Ausencia ausencia, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || ausencia == null) {
            return false;
        }

        ausencia.setAusenciaJustificada(false);
        ausencia.setJustificativa(null);
        ausencia.setSituacaoJustificativa("NAO_APRESENTADA");

        if (!validarAusencia(ausencia)) {
            return false;
        }

        RegistroPonto registro = obterRegistro(ausencia);

        if (registro == null || !semMarcacoes(registro)) {
            return false;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        if (ausenciaDAO.procurarPorRegistro(ausencia) != null) {
            return false;
        }

        if (!ausenciaDAO.inserir(ausencia)) {
            return false;
        }

        return atualizarSituacao(registro, ausencia);
    }

    public boolean alterar(Ausencia ausencia, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || ausencia == null) {
            return false;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia original =
                ausenciaDAO.procurarPorCodigo(ausencia);

        if (original == null) {
            return false;
        }

        original.setTipoAusencia(ausencia.getTipoAusencia());
        original.setFaltaSemAviso(ausencia.isFaltaSemAviso());

        if (!validarAusencia(original)) {
            return false;
        }

        RegistroPonto registro = obterRegistro(original);

        if (registro == null || !semMarcacoes(registro)) {
            return false;
        }

        if (!ausenciaDAO.alterar(original)) {
            return false;
        }

        return atualizarSituacao(registro, original);
    }

    public boolean excluir(Ausencia ausencia, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || ausencia == null) {
            return false;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia original =
                ausenciaDAO.procurarPorCodigo(ausencia);

        if (original == null) {
            return false;
        }

        RegistroPonto registro = obterRegistro(original);

        if (registro == null || !semMarcacoes(registro)) {
            return false;
        }

        if (!ausenciaDAO.excluir(original)) {
            return false;
        }

        return atualizarSituacao(registro, null);
    }

    public Ausencia procurarPorCodigo(
            Ausencia ausencia, Sessao sessao) {

        if (sessao == null || ausencia == null) {
            return null;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia obj =
                ausenciaDAO.procurarPorCodigo(ausencia);

        if (!possuiPermissao(obj, sessao)) {
            return null;
        }

        return obj;
    }

    public Ausencia procurarPorRegistro(
            Ausencia ausencia, Sessao sessao) {

        if (sessao == null || ausencia == null
                || ausencia.getIdRegistroPonto() == null) {
            return null;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia obj =
                ausenciaDAO.procurarPorRegistro(ausencia);

        if (!possuiPermissao(obj, sessao)) {
            return null;
        }

        return obj;
    }

    public boolean existe(Ausencia ausencia, Sessao sessao) {

        return procurarPorCodigo(ausencia, sessao) != null;
    }

    public List<Ausencia> pesquisarTodos(Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        return ausenciaDAO.pesquisarTodos();
    }

    public List<Ausencia> pesquisarPorFuncionario(
            Funcionario funcionario, Sessao sessao) {

        if (sessao == null || funcionario == null
                || funcionario.getIdFuncionario() == null) {
            return null;
        }

        if (!sessao.isAdministrador()
                && !funcionario.getIdFuncionario().equals(
                        sessao.getIdFuncionario())) {
            return null;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        return ausenciaDAO.pesquisarPorFuncionario(funcionario);
    }

    public List<Ausencia> pesquisarPorFuncionario(Sessao sessao) {

        if (sessao == null || sessao.isAdministrador()
                || sessao.getIdFuncionario() == null) {
            return null;
        }

        Funcionario funcionario =
                new Funcionario(sessao.getIdFuncionario());

        return pesquisarPorFuncionario(funcionario, sessao);
    }

    public boolean apresentarJustificativa(
            Ausencia ausencia, Sessao sessao) {

        if (sessao == null || sessao.isAdministrador()
                || ausencia == null) {
            return false;
        }

        if (ausencia.getJustificativa() == null
                || ausencia.getJustificativa().trim().isEmpty()) {
            return false;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia original =
                ausenciaDAO.procurarPorCodigo(ausencia);

        if (!possuiPermissao(original, sessao)) {
            return false;
        }

        if (!"NAO_APRESENTADA".equals(
                original.getSituacaoJustificativa())) {
            return false;
        }

        original.setJustificativa(
                ausencia.getJustificativa().trim());

        original.setAusenciaJustificada(false);
        original.setSituacaoJustificativa("PENDENTE");

        return ausenciaDAO.alterar(original);
    }

    public boolean analisarJustificativa(
            Ausencia ausencia, boolean aceita, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || ausencia == null) {
            return false;
        }

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia original =
                ausenciaDAO.procurarPorCodigo(ausencia);

        if (original == null) {
            return false;
        }

        if (!"PENDENTE".equals(
                original.getSituacaoJustificativa())) {
            return false;
        }

        if (original.getJustificativa() == null
                || original.getJustificativa().trim().isEmpty()) {
            return false;
        }

        if (aceita) {

            original.setAusenciaJustificada(true);
            original.setSituacaoJustificativa("ACEITA");

        } else {

            original.setAusenciaJustificada(false);
            original.setSituacaoJustificativa("REJEITADA");
        }

        return ausenciaDAO.alterar(original);
    }

    private boolean validarAusencia(Ausencia ausencia) {

        if (ausencia == null) {
            return false;
        }

        if (ausencia.getIdRegistroPonto() == null
                || ausencia.getIdRegistroPonto().trim().isEmpty()
                || ausencia.getIdRegistroPonto().length() > 12) {
            return false;
        }

        if (ausencia.getTipoAusencia() == null
                || ausencia.getTipoAusencia().trim().isEmpty()
                || ausencia.getTipoAusencia().length() > 50) {
            return false;
        }

        String situacao = ausencia.getSituacaoJustificativa();

        if (!"NAO_APRESENTADA".equals(situacao)
                && !"PENDENTE".equals(situacao)
                && !"ACEITA".equals(situacao)
                && !"REJEITADA".equals(situacao)) {
            return false;
        }

        if (ausencia.isAusenciaJustificada()
                != "ACEITA".equals(situacao)) {
            return false;
        }

        return true;
    }

    private boolean possuiPermissao(
            Ausencia ausencia, Sessao sessao) {

        if (ausencia == null || sessao == null) {
            return false;
        }

        RegistroPonto registro = obterRegistro(ausencia);

        if (registro == null) {
            return false;
        }

        if (sessao.isAdministrador()) {
            return true;
        }

        return registro.getIdFuncionario().equals(
                sessao.getIdFuncionario());
    }

    private RegistroPonto obterRegistro(Ausencia ausencia) {

        if (ausencia == null
                || ausencia.getIdRegistroPonto() == null) {
            return null;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        return registroDAO.procurarPorCodigo(
                new RegistroPonto(
                        ausencia.getIdRegistroPonto()));
    }

    private boolean semMarcacoes(RegistroPonto registro) {

        MarcacaoPonto marcacao = new MarcacaoPonto();

        marcacao.setIdRegistroPonto(
                registro.getIdRegistroPonto());

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(marcacao);

        return marcacoes != null && marcacoes.isEmpty();
    }

    private boolean atualizarSituacao(
            RegistroPonto registro, Ausencia ausencia) {

        String situacao;

        if (ausencia == null) {

            situacao = "Em andamento";

        } else if (ausencia.isFaltaSemAviso()) {

            situacao = "Falta sem Aviso";

        } else {

            situacao = "Ausente";
        }

        if (situacao.equals(registro.getSituacaoPonto())) {
            return true;
        }

        registro.setSituacaoPonto(situacao);

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        return registroDAO.alterar(registro);
    }
}