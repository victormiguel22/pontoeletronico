package com.classes.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.classes.DTO.MarcacaoPonto;
import com.classes.DTO.RegistroPonto;

public class CalculadoraFrequencia {

    private CalculadoraFrequencia() {

    }

    public static long calcularMinutosTrabalhados(
            List<MarcacaoPonto> marcacoes) {

        List<MarcacaoPonto> lista = ordenarMarcacoes(marcacoes);

        Duration total = Duration.ZERO;

        for (int i = 0; i + 1 < lista.size(); i += 2) {

            LocalDateTime entrada =
                    lista.get(i).getDataHora().toLocalDateTime();

            LocalDateTime saida =
                    lista.get(i + 1).getDataHora().toLocalDateTime();

            total = total.plus(Duration.between(entrada, saida));
        }

        return total.toMinutes();
    }

    public static long calcularMinutosAtraso(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes) {

        List<MarcacaoPonto> lista = ordenarMarcacoes(marcacoes);

        if (lista.isEmpty()) {
            return 0;
        }

        LocalDateTime entradaPrevista = obterEntradaPrevista(registro);

        LocalDateTime entradaReal =
                lista.get(0).getDataHora().toLocalDateTime();

        long atraso = Duration.between(
                entradaPrevista, entradaReal).toMinutes();

        return Math.max(0, atraso);
    }

    public static long calcularMinutosSaidaAntecipada(
            RegistroPonto registro,
            List<MarcacaoPonto> marcacoes) {

        List<MarcacaoPonto> lista = ordenarMarcacoes(marcacoes);

        if (lista.isEmpty() || lista.size() % 2 != 0) {
            return 0;
        }

        LocalDateTime saidaPrevista = obterSaidaPrevista(registro);

        LocalDateTime saidaReal = lista.get(lista.size() - 1)
                .getDataHora().toLocalDateTime();

        long minutos = Duration.between(
                saidaReal, saidaPrevista).toMinutes();

        return Math.max(0, minutos);
    }

    public static long calcularMinutosPrevistos(
            RegistroPonto registro) {

        LocalDateTime entrada = obterEntradaPrevista(registro);
        LocalDateTime saida = obterSaidaPrevista(registro);

        return Duration.between(entrada, saida).toMinutes();
    }

    public static long calcularMinutosIntervalo(
            List<MarcacaoPonto> marcacoes) {

        List<MarcacaoPonto> lista = ordenarMarcacoes(marcacoes);

        Duration total = Duration.ZERO;

        for (int i = 1; i + 1 < lista.size(); i += 2) {

            LocalDateTime saida =
                    lista.get(i).getDataHora().toLocalDateTime();

            LocalDateTime retorno =
                    lista.get(i + 1).getDataHora().toLocalDateTime();

            total = total.plus(Duration.between(saida, retorno));
        }

        return total.toMinutes();
    }

    private static LocalDateTime obterEntradaPrevista(
            RegistroPonto registro) {

        return LocalDateTime.of(
                registro.getDataTrabalho().toLocalDate(),
                registro.getHorarioEntradaPrevisto().toLocalTime());
    }

    private static LocalDateTime obterSaidaPrevista(
            RegistroPonto registro) {

        LocalDateTime entrada = obterEntradaPrevista(registro);

        LocalDateTime saida = LocalDateTime.of(
                registro.getDataTrabalho().toLocalDate(),
                registro.getHorarioSaidaPrevisto().toLocalTime());

        if (saida.isBefore(entrada)) {
            saida = saida.plusDays(1);
        }

        if (saida.equals(entrada)) {
            throw new IllegalArgumentException(
                    "Os horarios previstos nao podem ser iguais.");
        }

        return saida;
    }

    private static List<MarcacaoPonto> ordenarMarcacoes(
            List<MarcacaoPonto> marcacoes) {

        if (marcacoes == null) {
            throw new IllegalArgumentException(
                    "Lista de marcacoes invalida.");
        }

        List<MarcacaoPonto> lista =
                new ArrayList<MarcacaoPonto>(marcacoes);

        for (MarcacaoPonto marcacao : lista) {

            if (marcacao == null || marcacao.getDataHora() == null) {
                throw new IllegalArgumentException(
                        "Marcacao invalida.");
            }
        }

        lista.sort(Comparator.comparing(
                MarcacaoPonto::getDataHora));

        for (int i = 0; i < lista.size(); i++) {

            String tipoEsperado;

            if (i % 2 == 0) {
                tipoEsperado = "ENTRADA";
            } else {
                tipoEsperado = "SAIDA";
            }

            if (!tipoEsperado.equals(lista.get(i).getTipoMarcacao())) {
                throw new IllegalArgumentException(
                        "Sequencia de marcacoes invalida.");
            }

            if (i > 0 && !lista.get(i).getDataHora()
                    .after(lista.get(i - 1).getDataHora())) {

                throw new IllegalArgumentException(
                        "Horarios de marcacao invalidos.");
            }
        }

        return lista;
    }
}