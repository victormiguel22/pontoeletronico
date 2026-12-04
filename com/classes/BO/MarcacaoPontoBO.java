package com.classes.BO;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import com.classes.DAO.MarcacaoPontoDAO;
import com.classes.DAO.RegistroPontoDAO;
import com.classes.DAO.AusenciaDAO;

import com.classes.DTO.MarcacaoPonto;
import com.classes.DTO.RegistroPonto;
import com.classes.DTO.Ausencia;
import com.classes.DTO.Funcionario;
import com.classes.DTO.Sessao;

import com.classes.util.CalculadoraFrequencia;

public class MarcacaoPontoBO {

    public boolean inserir(MarcacaoPonto marcacao, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return false;
        }

        return salvarNovaMarcacao(marcacao, sessao);
    }

    public boolean alterar(MarcacaoPonto marcacao, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || marcacao == null) {
            return false;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        MarcacaoPonto original =
                marcacaoDAO.procurarPorCodigo(marcacao);

        if (original == null) {
            return false;
        }

        if (marcacao.getIdRegistroPonto() != null
                && !original.getIdRegistroPonto().equalsIgnoreCase(
                        marcacao.getIdRegistroPonto())) {
            return false;
        }

        marcacao.setIdRegistroPonto(
                original.getIdRegistroPonto());

        if (!validarMarcacao(marcacao)) {
            return false;
        }

        marcacao.setDataHora(Timestamp.valueOf(
                marcacao.getDataHora().toLocalDateTime().withNano(0)));

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto registro = registroDAO.procurarPorCodigo(
                new RegistroPonto(marcacao.getIdRegistroPonto()));

        if (registro == null || !semAusencia(registro)) {
            return false;
        }

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(marcacao);

        if (marcacoes == null) {
            return false;
        }

        marcacoes.removeIf(m ->
                m.getIdMarcacao() == marcacao.getIdMarcacao());

        marcacoes.add(marcacao);

        if (!validarConjunto(registro, marcacoes)) {
            return false;
        }

        if (!marcacaoDAO.alterar(marcacao)) {
            return false;
        }

        return atualizarSituacao(registro, marcacoes, sessao);
    }

    public boolean excluir(MarcacaoPonto marcacao, Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()
                || marcacao == null) {
            return false;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        MarcacaoPonto original =
                marcacaoDAO.procurarPorCodigo(marcacao);

        if (original == null) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto registro = registroDAO.procurarPorCodigo(
                new RegistroPonto(original.getIdRegistroPonto()));

        if (registro == null) {
            return false;
        }

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(original);

        if (marcacoes == null) {
            return false;
        }

        marcacoes.removeIf(m ->
                m.getIdMarcacao() == original.getIdMarcacao());

        if (!validarConjunto(registro, marcacoes)) {
            return false;
        }

        if (!marcacaoDAO.excluir(original)) {
            return false;
        }

        return atualizarSituacao(registro, marcacoes, sessao);
    }

    public MarcacaoPonto procurarPorCodigo(
            MarcacaoPonto marcacao, Sessao sessao) {

        if (sessao == null || marcacao == null) {
            return null;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        MarcacaoPonto obj =
                marcacaoDAO.procurarPorCodigo(marcacao);

        if (!possuiPermissao(obj, sessao)) {
            return null;
        }

        return obj;
    }

    public List<MarcacaoPonto> pesquisarPorRegistro(
            MarcacaoPonto marcacao, Sessao sessao) {

        if (!possuiPermissao(marcacao, sessao)) {
            return null;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        return marcacaoDAO.pesquisarPorRegistro(marcacao);
    }

    public boolean existe(MarcacaoPonto marcacao, Sessao sessao) {

        return procurarPorCodigo(marcacao, sessao) != null;
    }

    public List<MarcacaoPonto> pesquisarTodos(Sessao sessao) {

        if (sessao == null || !sessao.isAdministrador()) {
            return null;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        return marcacaoDAO.pesquisarTodos();
    }

    public boolean registrarProprioPonto(
            String idRegistroPonto, String tipoMarcacao,
            Sessao sessao) {

        if (sessao == null || sessao.isAdministrador()
                || sessao.getIdFuncionario() == null) {
            return false;
        }

        MarcacaoPonto marcacao = new MarcacaoPonto();

        marcacao.setIdRegistroPonto(idRegistroPonto);
        marcacao.setTipoMarcacao(tipoMarcacao);

        marcacao.setDataHora(Timestamp.valueOf(
                LocalDateTime.now().withNano(0)));

        return salvarNovaMarcacao(marcacao, sessao);
    }

    public boolean validarSequencia(
            List<MarcacaoPonto> marcacoes,
            boolean jornadaEncerrada) {

        if (marcacoes == null) {
            return false;
        }

        if (jornadaEncerrada
                && (marcacoes.isEmpty()
                || marcacoes.size() % 2 != 0)) {
            return false;
        }

        try {

            CalculadoraFrequencia.calcularMinutosTrabalhados(
                    marcacoes);

            return true;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean salvarNovaMarcacao(
            MarcacaoPonto marcacao, Sessao sessao) {

        if (!validarMarcacao(marcacao)
                || !possuiPermissao(marcacao, sessao)) {
            return false;
        }

        marcacao.setDataHora(Timestamp.valueOf(
                marcacao.getDataHora().toLocalDateTime().withNano(0)));

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto registro = registroDAO.procurarPorCodigo(
                new RegistroPonto(marcacao.getIdRegistroPonto()));

        if (registro == null || !semAusencia(registro)) {
            return false;
        }

        if (!sessao.isAdministrador()
                && !"Em andamento".equals(
                        registro.getSituacaoPonto())) {
            return false;
        }

        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        List<MarcacaoPonto> marcacoes =
                marcacaoDAO.pesquisarPorRegistro(marcacao);

        if (marcacoes == null) {
            return false;
        }

        marcacoes.add(marcacao);

        if (!validarConjunto(registro, marcacoes)) {
            return false;
        }

        if (!marcacaoDAO.inserir(marcacao)) {
            return false;
        }

        return atualizarSituacao(registro, marcacoes, sessao);
    }

    private boolean validarMarcacao(MarcacaoPonto marcacao) {

        if (marcacao == null
                || marcacao.getIdRegistroPonto() == null
                || marcacao.getIdRegistroPonto().trim().isEmpty()
                || marcacao.getDataHora() == null) {
            return false;
        }

        if (!"ENTRADA".equals(marcacao.getTipoMarcacao())
                && !"SAIDA".equals(marcacao.getTipoMarcacao())) {
            return false;
        }

        if (marcacao.getDataHora().toLocalDateTime()
                .isAfter(LocalDateTime.now())) {
            return false;
        }

        return true;
    }

    private boolean possuiPermissao(
            MarcacaoPonto marcacao, Sessao sessao) {

        if (sessao == null || marcacao == null
                || marcacao.getIdRegistroPonto() == null) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();

        RegistroPonto registro = registroDAO.procurarPorCodigo(
                new RegistroPonto(marcacao.getIdRegistroPonto()));

        if (registro == null) {
            return false;
        }

        if (sessao.isAdministrador()) {
            return true;
        }

        return registro.getIdFuncionario().equals(
                sessao.getIdFuncionario());
    }

    private boolean semAusencia(RegistroPonto registro) {

        AusenciaDAO ausenciaDAO = new AusenciaDAO();

        Funcionario funcionario =
                new Funcionario(registro.getIdFuncionario());

        List<Ausencia> ausencias =
                ausenciaDAO.pesquisarPorFuncionario(funcionario);

        if (ausencias == null) {
            return false;
        }

        for (Ausencia ausencia : ausencias) {

            if (registro.getIdRegistroPonto().equalsIgnoreCase(
                    ausencia.getIdRegistroPonto())) {
                return false;
            }
        }

        return true;
    }

    private boolean validarConjunto(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes) {

        if (!validarSequencia(marcacoes, false)) {
            return false;
        }

        LocalDate dataTrabalho =
                registro.getDataTrabalho().toLocalDate();

        boolean jornadaNoturna =
                registro.getHorarioSaidaPrevisto().before(
                        registro.getHorarioEntradaPrevisto());

        LocalDate dataLimite = dataTrabalho;

        if (jornadaNoturna) {
            dataLimite = dataLimite.plusDays(1);
        }

        for (MarcacaoPonto marcacao : marcacoes) {

            LocalDate dataMarcacao =
                    marcacao.getDataHora().toLocalDateTime()
                            .toLocalDate();

            if (dataMarcacao.isBefore(dataTrabalho)
                    || dataMarcacao.isAfter(dataLimite)) {
                return false;
            }
        }

        marcacoes.sort(Comparator.comparing(
                MarcacaoPonto::getDataHora));

        return !verificarSobreposicao(registro, marcacoes);
    }

    private boolean verificarSobreposicao(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes) {

        if (marcacoes.isEmpty()) {
            return false;
        }

        RegistroPontoDAO registroDAO = new RegistroPontoDAO();
        MarcacaoPontoDAO marcacaoDAO = new MarcacaoPontoDAO();

        List<RegistroPonto> registros =
                registroDAO.pesquisarPorFuncionario(registro);

        if (registros == null) {
            return true;
        }

        for (RegistroPonto outro : registros) {

            if (outro.getIdRegistroPonto().equalsIgnoreCase(
                    registro.getIdRegistroPonto())) {
                continue;
            }

            long diferenca = Math.abs(ChronoUnit.DAYS.between(
                    registro.getDataTrabalho().toLocalDate(),
                    outro.getDataTrabalho().toLocalDate()));

            if (diferenca > 1) {
                continue;
            }

            MarcacaoPonto consulta = new MarcacaoPonto();

            consulta.setIdRegistroPonto(
                    outro.getIdRegistroPonto());

            List<MarcacaoPonto> outrasMarcacoes =
                    marcacaoDAO.pesquisarPorRegistro(consulta);

            if (!validarSequencia(outrasMarcacoes, false)) {
                return true;
            }

            for (int i = 0; i < marcacoes.size(); i += 2) {

                LocalDateTime inicioA = marcacoes.get(i)
                        .getDataHora().toLocalDateTime();

                LocalDateTime fimA = null;

                if (i + 1 < marcacoes.size()) {
                    fimA = marcacoes.get(i + 1)
                            .getDataHora().toLocalDateTime();
                }

                for (int j = 0; j < outrasMarcacoes.size(); j += 2) {

                    LocalDateTime inicioB = outrasMarcacoes.get(j)
                            .getDataHora().toLocalDateTime();

                    LocalDateTime fimB = null;

                    if (j + 1 < outrasMarcacoes.size()) {
                        fimB = outrasMarcacoes.get(j + 1)
                                .getDataHora().toLocalDateTime();
                    }

                    if (periodosSobrepostos(
                            inicioA, fimA, inicioB, fimB)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean periodosSobrepostos(
            LocalDateTime inicioA, LocalDateTime fimA,
            LocalDateTime inicioB, LocalDateTime fimB) {

        if (fimA == null && fimB == null) {
            return true;
        }

        if (fimA == null) {
            return !inicioA.isBefore(inicioB)
                    && inicioA.isBefore(fimB);
        }

        if (fimB == null) {
            return !inicioB.isBefore(inicioA)
                    && inicioB.isBefore(fimA);
        }

        return inicioA.isBefore(fimB)
                && fimA.isAfter(inicioB);
    }

    private boolean atualizarSituacao(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes,
            Sessao sessao) {

        if ("Em andamento".equals(registro.getSituacaoPonto())) {
            return true;
        }

        if (marcacoes.isEmpty() || marcacoes.size() % 2 != 0) {

            registro.setSituacaoPonto("Em andamento");

            RegistroPontoDAO registroDAO = new RegistroPontoDAO();

            return registroDAO.alterar(registro);
        }

        RegistroPontoBO registroBO = new RegistroPontoBO();

        return registroBO.encerrarJornada(registro, sessao);
    }
}