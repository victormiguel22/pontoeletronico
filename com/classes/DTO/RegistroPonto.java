package com.classes.DTO;

import java.sql.Date;
import java.sql.Time;

public class RegistroPonto {

    private String idRegistroPonto;
    private String idFuncionario;
    private Date dataTrabalho;
    private boolean ehFeriado;
    private Time horarioEntradaPrevisto;
    private Time horarioSaidaPrevisto;
    private String situacaoPonto;

    public RegistroPonto() {

    }

    public RegistroPonto(String idRegistroPonto) {
        setIdRegistroPonto(idRegistroPonto);
    }

    public RegistroPonto(String idRegistroPonto, String idFuncionario,
            Date dataTrabalho, boolean ehFeriado,
            Time horarioEntradaPrevisto, Time horarioSaidaPrevisto,
            String situacaoPonto) {

        setIdRegistroPonto(idRegistroPonto);
        setIdFuncionario(idFuncionario);
        setDataTrabalho(dataTrabalho);
        setEhFeriado(ehFeriado);
        setHorarioEntradaPrevisto(horarioEntradaPrevisto);
        setHorarioSaidaPrevisto(horarioSaidaPrevisto);
        setSituacaoPonto(situacaoPonto);
    }

    public String getIdRegistroPonto() {
        return idRegistroPonto;
    }

    public void setIdRegistroPonto(String idRegistroPonto) {
        this.idRegistroPonto = idRegistroPonto;
    }

    public String getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(String idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public Date getDataTrabalho() {
        return dataTrabalho;
    }

    public void setDataTrabalho(Date dataTrabalho) {
        this.dataTrabalho = dataTrabalho;
    }

    public boolean isEhFeriado() {
        return ehFeriado;
    }

    public void setEhFeriado(boolean ehFeriado) {
        this.ehFeriado = ehFeriado;
    }

    public Time getHorarioEntradaPrevisto() {
        return horarioEntradaPrevisto;
    }

    public void setHorarioEntradaPrevisto(Time horarioEntradaPrevisto) {
        this.horarioEntradaPrevisto = horarioEntradaPrevisto;
    }

    public Time getHorarioSaidaPrevisto() {
        return horarioSaidaPrevisto;
    }

    public void setHorarioSaidaPrevisto(Time horarioSaidaPrevisto) {
        this.horarioSaidaPrevisto = horarioSaidaPrevisto;
    }

    public String getSituacaoPonto() {
        return situacaoPonto;
    }

    public void setSituacaoPonto(String situacaoPonto) {
        this.situacaoPonto = situacaoPonto;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("RegistroPonto [idRegistroPonto=");
        builder.append(idRegistroPonto);
        builder.append(", idFuncionario=");
        builder.append(idFuncionario);
        builder.append(", dataTrabalho=");
        builder.append(dataTrabalho);
        builder.append(", ehFeriado=");
        builder.append(ehFeriado);
        builder.append(", horarioEntradaPrevisto=");
        builder.append(horarioEntradaPrevisto);
        builder.append(", horarioSaidaPrevisto=");
        builder.append(horarioSaidaPrevisto);
        builder.append(", situacaoPonto=");
        builder.append(situacaoPonto);
        builder.append("]");

        return builder.toString();
    }
}