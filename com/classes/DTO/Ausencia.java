package com.classes.DTO;

public class Ausencia {

    private int idAusencia;
    private String idRegistroPonto;
    private String tipoAusencia;
    private boolean ausenciaJustificada;
    private boolean faltaSemAviso;
    private String justificativa;
    private String situacaoJustificativa = "NAO_APRESENTADA";

    public Ausencia() {

    }

    public Ausencia(int idAusencia) {
        setIdAusencia(idAusencia);
    }

    public Ausencia(int idAusencia, String idRegistroPonto,
            String tipoAusencia, boolean ausenciaJustificada,
            boolean faltaSemAviso, String justificativa,
            String situacaoJustificativa) {

        setIdAusencia(idAusencia);
        setIdRegistroPonto(idRegistroPonto);
        setTipoAusencia(tipoAusencia);
        setAusenciaJustificada(ausenciaJustificada);
        setFaltaSemAviso(faltaSemAviso);
        setJustificativa(justificativa);
        setSituacaoJustificativa(situacaoJustificativa);
    }

    public int getIdAusencia() {
        return idAusencia;
    }

    public void setIdAusencia(int idAusencia) {
        this.idAusencia = idAusencia;
    }

    public String getIdRegistroPonto() {
        return idRegistroPonto;
    }

    public void setIdRegistroPonto(String idRegistroPonto) {
        this.idRegistroPonto = idRegistroPonto;
    }

    public String getTipoAusencia() {
        return tipoAusencia;
    }

    public void setTipoAusencia(String tipoAusencia) {
        this.tipoAusencia = tipoAusencia;
    }

    public boolean isAusenciaJustificada() {
        return ausenciaJustificada;
    }

    public void setAusenciaJustificada(boolean ausenciaJustificada) {
        this.ausenciaJustificada = ausenciaJustificada;
    }

    public boolean isFaltaSemAviso() {
        return faltaSemAviso;
    }

    public void setFaltaSemAviso(boolean faltaSemAviso) {
        this.faltaSemAviso = faltaSemAviso;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public String getSituacaoJustificativa() {
        return situacaoJustificativa;
    }

    public void setSituacaoJustificativa(String situacaoJustificativa) {
        this.situacaoJustificativa = situacaoJustificativa;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("Ausencia [idAusencia=");
        builder.append(idAusencia);
        builder.append(", idRegistroPonto=");
        builder.append(idRegistroPonto);
        builder.append(", tipoAusencia=");
        builder.append(tipoAusencia);
        builder.append(", ausenciaJustificada=");
        builder.append(ausenciaJustificada);
        builder.append(", faltaSemAviso=");
        builder.append(faltaSemAviso);
        builder.append(", justificativa=");
        builder.append(justificativa);
        builder.append(", situacaoJustificativa=");
        builder.append(situacaoJustificativa);
        builder.append("]");

        return builder.toString();
    }
}