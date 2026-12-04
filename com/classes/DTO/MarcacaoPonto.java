package com.classes.DTO;

import java.sql.Timestamp;

public class MarcacaoPonto {

    private int idMarcacao;
    private String idRegistroPonto;
    private Timestamp dataHora;
    private String tipoMarcacao;

    public MarcacaoPonto() {

    }

    public MarcacaoPonto(int idMarcacao) {
        setIdMarcacao(idMarcacao);
    }

    public MarcacaoPonto(int idMarcacao, String idRegistroPonto,
            Timestamp dataHora, String tipoMarcacao) {

        setIdMarcacao(idMarcacao);
        setIdRegistroPonto(idRegistroPonto);
        setDataHora(dataHora);
        setTipoMarcacao(tipoMarcacao);
    }

    public int getIdMarcacao() {
        return idMarcacao;
    }

    public void setIdMarcacao(int idMarcacao) {
        this.idMarcacao = idMarcacao;
    }

    public String getIdRegistroPonto() {
        return idRegistroPonto;
    }

    public void setIdRegistroPonto(String idRegistroPonto) {
        this.idRegistroPonto = idRegistroPonto;
    }

    public Timestamp getDataHora() {
        return dataHora;
    }

    public void setDataHora(Timestamp dataHora) {
        this.dataHora = dataHora;
    }

    public String getTipoMarcacao() {
        return tipoMarcacao;
    }

    public void setTipoMarcacao(String tipoMarcacao) {
        this.tipoMarcacao = tipoMarcacao;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("MarcacaoPonto [idMarcacao=");
        builder.append(idMarcacao);
        builder.append(", idRegistroPonto=");
        builder.append(idRegistroPonto);
        builder.append(", dataHora=");
        builder.append(dataHora);
        builder.append(", tipoMarcacao=");
        builder.append(tipoMarcacao);
        builder.append("]");

        return builder.toString();
    }
}