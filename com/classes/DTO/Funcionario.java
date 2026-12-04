package com.classes.DTO;

import java.sql.Date;

public class Funcionario {

    private String idFuncionario;
    private String nomeFuncionario;
    private String departamento;
    private String equipe;
    private String localTrabalho;
    private String cargo;
    private Date dataAdmissao;
    private boolean ativo = true;

    public Funcionario() {

    }

    public Funcionario(String idFuncionario) {
        setIdFuncionario(idFuncionario);
    }

    public Funcionario(String idFuncionario, String nomeFuncionario,
            String departamento, String equipe, String localTrabalho,
            String cargo, Date dataAdmissao, boolean ativo) {

        setIdFuncionario(idFuncionario);
        setNomeFuncionario(nomeFuncionario);
        setDepartamento(departamento);
        setEquipe(equipe);
        setLocalTrabalho(localTrabalho);
        setCargo(cargo);
        setDataAdmissao(dataAdmissao);
        setAtivo(ativo);
    }

    public String getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(String idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public String getNomeFuncionario() {
        return nomeFuncionario;
    }

    public void setNomeFuncionario(String nomeFuncionario) {
        this.nomeFuncionario = nomeFuncionario;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getEquipe() {
        return equipe;
    }

    public void setEquipe(String equipe) {
        this.equipe = equipe;
    }

    public String getLocalTrabalho() {
        return localTrabalho;
    }

    public void setLocalTrabalho(String localTrabalho) {
        this.localTrabalho = localTrabalho;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Date getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(Date dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("Funcionario [idFuncionario=");
        builder.append(idFuncionario);
        builder.append(", nomeFuncionario=");
        builder.append(nomeFuncionario);
        builder.append(", departamento=");
        builder.append(departamento);
        builder.append(", equipe=");
        builder.append(equipe);
        builder.append(", localTrabalho=");
        builder.append(localTrabalho);
        builder.append(", cargo=");
        builder.append(cargo);
        builder.append(", dataAdmissao=");
        builder.append(dataAdmissao);
        builder.append(", ativo=");
        builder.append(ativo);
        builder.append("]");

        return builder.toString();
    }
}