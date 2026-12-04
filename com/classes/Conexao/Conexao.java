package com.classes.Conexao;
import java.sql.Connection;
import java.sql.DriverManager;
public class Conexao {

    final static String NOME_DO_BANCO = "controle_frequencia";

    public static Connection conectar() {

        try {
        	Class.forName("com.mysql.cj.jdbc.Driver");
        	
            String url = "jdbc:mysql://localhost/" + NOME_DO_BANCO;

            return DriverManager.getConnection(url, "root", "1234");

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}