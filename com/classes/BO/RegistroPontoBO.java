package com.classes.BO;

import java.time.LocalDateTime;
import java.util.List;

import com.classes.DAO.FuncionarioDAO;
import com.classes.DAO.RegistroPontoDAO;
import com.classes.DAO.MarcacaoPontoDAO;
import com.classes.DAO.AusenciaDAO;

import com.classes.DTO.Funcionario;
import com.classes.DTO.RegistroPonto;
import com.classes.DTO.MarcacaoPonto;
import com.classes.DTO.Ausencia;
import com.classes.DTO.Sessao;

import com.classes.util.CalculadoraFrequencia;

public class RegistroPontoBO {

    public boolean inserir(RegistroPonto registro, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (!validarRegistro(registro)) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        Funcionario funcionario = funcionarioDAO.procurarPorCodigo(
                new Funcionario(registro.getIdFuncionario()));

        if (funcionario == null || !funcionario.isAtivo()) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        if (registroDAO.existe(registro)) {
            return false;
        }

        if (registroDAO.procurarPorData(registro) != null) {
            return false;
        }

        if (verificarSobreposicao(registro)) {
            return false;
        }

        registro.setSituacaoPonto("Em andamento");

        return registroDAO.inserir(registro);
    }

    public boolean alterar(RegistroPonto registro, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (!validarRegistro(registro)) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto original =
                registroDAO.procurarPorCodigo(registro);

        if (original == null) {
            return false;
        }

        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        Funcionario funcionario = funcionarioDAO.procurarPorCodigo(
                new Funcionario(registro.getIdFuncionario()));

        if (funcionario == null) {
            return false;
        }

        MarcacaoPonto marcacao = new MarcacaoPonto();
        marcacao.setIdRegistroPonto(original.getIdRegistroPonto());

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(marcacao);

        if (marcacoes == null) {
            return false;
        }

        Ausencia ausencia = new Ausencia();
        ausencia.setIdRegistroPonto(original.getIdRegistroPonto());

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia ausenciaExistente =
                ausenciaDAO.procurarPorRegistro(ausencia);

        boolean mudouFuncionario =
                !original.getIdFuncionario().equalsIgnoreCase(
                        registro.getIdFuncionario());

        boolean mudouData =
                !original.getDataTrabalho().equals(
                        registro.getDataTrabalho());

        if (mudouFuncionario || mudouData) {

            if (!marcacoes.isEmpty()
                    || ausenciaExistente != null
                    || !funcionario.isAtivo()) {

                return false;
            }
        }

        RegistroPonto duplicado =
                registroDAO.procurarPorData(registro);

        if (duplicado != null
                && !duplicado.getIdRegistroPonto().equalsIgnoreCase(
                        registro.getIdRegistroPonto())) {

            return false;
        }

        if (verificarSobreposicao(registro)) {
            return false;
        }

        registro.setSituacaoPonto(original.getSituacaoPonto());

        boolean mudouHorario =
                !original.getHorarioEntradaPrevisto().equals(
                        registro.getHorarioEntradaPrevisto())
                || !original.getHorarioSaidaPrevisto().equals(
                        registro.getHorarioSaidaPrevisto());

        if (mudouHorario
                && !"Em andamento".equals(original.getSituacaoPonto())
                && ausenciaExistente == null) {

            if (marcacoes.isEmpty() || marcacoes.size() % 2 != 0) {
                return false;
            }

            try {

                registro.setSituacaoPonto(
                        determinarSituacao(registro, marcacoes));

            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        return registroDAO.alterar(registro);
    }

    public boolean excluir(RegistroPonto registro, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (registro == null
                || registro.getIdRegistroPonto() == null) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        if (!registroDAO.existe(registro)) {
            return false;
        }

        return registroDAO.excluir(registro);
    }

    public RegistroPonto procurarPorCodigo(
            RegistroPonto registro, Sessao sessao) {

        if (sessao == null || registro == null
                || registro.getIdRegistroPonto() == null) {
            return null;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto obj =
                registroDAO.procurarPorCodigo(registro);

        if (!possuiPermissao(obj, sessao)) {
            return null;
        }

        return obj;
    }

    public RegistroPonto procurarPorData(
            RegistroPonto registro, Sessao sessao) {

        if (sessao == null || registro == null
                || registro.getIdFuncionario() == null
                || registro.getDataTrabalho() == null) {

            return null;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto obj =
                registroDAO.procurarPorData(registro);

        if (!possuiPermissao(obj, sessao)) {
            return null;
        }

        return obj;
    }

    public List<RegistroPonto> pesquisarPorFuncionario(
            RegistroPonto registro, Sessao sessao) {

        if (sessao == null || registro == null
                || registro.getIdFuncionario() == null) {

            return null;
        }

        if (!sessao.isAdministrador()
                && !registro.getIdFuncionario().equals(
                        sessao.getIdFuncionario())) {

            return null;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        return registroDAO.pesquisarPorFuncionario(registro);
    }

    public List<RegistroPonto> pesquisarPropriosRegistros(
            Sessao sessao) {

        if (sessao == null || sessao.isAdministrador()
                || sessao.getIdFuncionario() == null) {

            return null;
        }

        RegistroPonto registro = new RegistroPonto();

        registro.setIdFuncionario(sessao.getIdFuncionario());

        return pesquisarPorFuncionario(registro, sessao);
    }

    public boolean existe(RegistroPonto registro, Sessao sessao) {

        return procurarPorCodigo(registro, sessao) != null;
    }

    public List<RegistroPonto> pesquisarTodos(Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        return registroDAO.pesquisarTodos();
    }

    public boolean encerrarJornada(
            RegistroPonto registro, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        if (registro == null
                || registro.getIdRegistroPonto() == null) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto obj =
                registroDAO.procurarPorCodigo(registro);

        if (obj == null) {
            return false;
        }

        MarcacaoPonto marcacao = new MarcacaoPonto();
        marcacao.setIdRegistroPonto(obj.getIdRegistroPonto());

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(marcacao);

        if (marcacoes == null) {
            return false;
        }

        Ausencia ausencia = new Ausencia();
        ausencia.setIdRegistroPonto(obj.getIdRegistroPonto());

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Ausencia ausenciaExistente =
                ausenciaDAO.procurarPorRegistro(ausencia);

        if (ausenciaExistente != null) {

            if (!marcacoes.isEmpty()) {
                return false;
            }

            if (ausenciaExistente.isFaltaSemAviso()) {
                obj.setSituacaoPonto("Falta sem Aviso");
            } else {
                obj.setSituacaoPonto("Ausente");
            }

            return registroDAO.alterar(obj);
        }

        if (marcacoes.isEmpty() || marcacoes.size() % 2 != 0) {
            return false;
        }

        try {

            obj.setSituacaoPonto(
                    determinarSituacao(obj, marcacoes));

            return registroDAO.alterar(obj);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    private boolean validarRegistro(RegistroPonto registro) {

        if (registro == null) {
            return false;
        }

        if (registro.getIdRegistroPonto() == null
                || registro.getIdRegistroPonto().trim().isEmpty()
                || registro.getIdRegistroPonto().length() > 12) {

            return false;
        }

        if (registro.getIdFuncionario() == null
                || registro.getIdFuncionario().trim().isEmpty()
                || registro.getIdFuncionario().length() > 10) {

            return false;
        }

        if (registro.getDataTrabalho() == null
                || registro.getHorarioEntradaPrevisto() == null
                || registro.getHorarioSaidaPrevisto() == null) {

            return false;
        }

        if (registro.getHorarioEntradaPrevisto().equals(
                registro.getHorarioSaidaPrevisto())) {

            return false;
        }

        return true;
    }

    private boolean verificarSobreposicao(RegistroPonto registro) {

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        List<RegistroPonto> registros =
                registroDAO.pesquisarPorFuncionario(registro);

        if (registros == null) {
            return true;
        }

        LocalDateTime inicio = obterInicioPrevisto(registro);

        LocalDateTime fim = inicio.plusMinutes(
                CalculadoraFrequencia.calcularMinutosPrevistos(
                        registro));

        for (RegistroPonto outro : registros) {

            if (outro.getIdRegistroPonto().equalsIgnoreCase(
                    registro.getIdRegistroPonto())) {

                continue;
            }

            LocalDateTime inicioOutro = obterInicioPrevisto(outro);

            LocalDateTime fimOutro = inicioOutro.plusMinutes(
                    CalculadoraFrequencia.calcularMinutosPrevistos(
                            outro));

            if (inicio.isBefore(fimOutro)
                    && fim.isAfter(inicioOutro)) {

                return true;
            }
        }

        return false;
    }

    private String determinarSituacao(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes) {

        // Tambem valida a sequencia das marcacoes.
        CalculadoraFrequencia.calcularMinutosTrabalhados(marcacoes);

        long atraso =
                CalculadoraFrequencia.calcularMinutosAtraso(
                        registro, marcacoes);

        long saidaAntecipada =
                CalculadoraFrequencia.calcularMinutosSaidaAntecipada(
                        registro, marcacoes);

        if (saidaAntecipada > 0) {
            return "Jornada Parcial";
        }

        if (atraso > 0) {
            return "Atrasado";
        }

        return "Presente";
    }

    private boolean possuiPermissao(
            RegistroPonto registro, Sessao sessao) {

        if (registro == null || sessao == null) {
            return false;
        }

        if (sessao.isAdministrador()) {
            return true;
        }

        return registro.getIdFuncionario().equals(
                sessao.getIdFuncionario());
    }

    private LocalDateTime obterInicioPrevisto(
            RegistroPonto registro) {

        return LocalDateTime.of(
                registro.getDataTrabalho().toLocalDate(),
                registro.getHorarioEntradaPrevisto().toLocalTime());
    }
}