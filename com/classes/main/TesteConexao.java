package com.classes.main;

import java.sql.Connection;
import com.classes.Conexao.Conexao;

public class TesteConexao {

    public static void main(String[] args) {

        try (Connection conexao = Conexao.conectar()) {

            if (conexao != null) {
                System.out.println("Conexão realizada com sucesso!");
            } else {
                System.out.println("Falha na conexão!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            }
    }
}