package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.MarcacaoPonto;
import com.classes.Conexao.Conexao;

public class MarcacaoPontoDAO {

    final String NOMEDATABELA = "marcacao_ponto";

    public boolean inserir(MarcacaoPonto marcacao) {

        String sql = "INSERT INTO " + NOMEDATABELA
                + " (id_registro_ponto, data_hora, tipo_marcacao) "
                + "VALUES (?, ?, ?);";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, marcacao.getIdRegistroPonto());
            ps.setTimestamp(2, marcacao.getDataHora());
            ps.setString(3, marcacao.getTipoMarcacao());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(MarcacaoPonto marcacao) {

        String sql = "UPDATE " + NOMEDATABELA
                + " SET data_hora = ?, tipo_marcacao = ? "
                + "WHERE id_marcacao = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, marcacao.getDataHora());
            ps.setString(2, marcacao.getTipoMarcacao());
            ps.setInt(3, marcacao.getIdMarcacao());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(MarcacaoPonto marcacao) {

        String sql = "DELETE FROM " + NOMEDATABELA
                + " WHERE id_marcacao = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, marcacao.getIdMarcacao());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public MarcacaoPonto procurarPorCodigo(MarcacaoPonto marcacao) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_marcacao = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, marcacao.getIdMarcacao());

            try (ResultSet rs = ps.executeQuery()) {

                List<MarcacaoPonto> lista = montarLista(rs);

                if (!lista.isEmpty()) {
                    return lista.get(0);
                }

                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<MarcacaoPonto> pesquisarPorRegistro(
            MarcacaoPonto marcacao) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_registro_ponto = ? "
                + "ORDER BY data_hora ASC;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, marcacao.getIdRegistroPonto());

            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(MarcacaoPonto marcacao) {

        return procurarPorCodigo(marcacao) != null;
    }

    public List<MarcacaoPonto> pesquisarTodos() {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " ORDER BY id_registro_ponto, data_hora ASC;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            return montarLista(rs);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<MarcacaoPonto> montarLista(ResultSet rs)
            throws SQLException {

        List<MarcacaoPonto> lista = new ArrayList<MarcacaoPonto>();

        while (rs.next()) {

            MarcacaoPonto obj = new MarcacaoPonto();

            obj.setIdMarcacao(rs.getInt("id_marcacao"));

            obj.setIdRegistroPonto(
                    rs.getString("id_registro_ponto"));

            obj.setDataHora(rs.getTimestamp("data_hora"));

            obj.setTipoMarcacao(rs.getString("tipo_marcacao"));

            lista.add(obj);
        }

        return lista;
    }
}