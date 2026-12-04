package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.Ausencia;
import com.classes.DTO.Funcionario;
import com.classes.Conexao.Conexao;

public class AusenciaDAO {

    final String NOMEDATABELA = "ausencia";

    public boolean inserir(Ausencia ausencia) {

        String sql = "INSERT INTO " + NOMEDATABELA
                + " (id_registro_ponto, tipo_ausencia, "
                + "ausencia_justificada, falta_sem_aviso, "
                + "justificativa, situacao_justificativa) "
                + "VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ausencia.getIdRegistroPonto());
            ps.setString(2, ausencia.getTipoAusencia());
            ps.setBoolean(3, ausencia.isAusenciaJustificada());
            ps.setBoolean(4, ausencia.isFaltaSemAviso());
            ps.setString(5, ausencia.getJustificativa());
            ps.setString(6, ausencia.getSituacaoJustificativa());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(Ausencia ausencia) {

        String sql = "UPDATE " + NOMEDATABELA
                + " SET tipo_ausencia = ?, ausencia_justificada = ?, "
                + "falta_sem_aviso = ?, justificativa = ?, "
                + "situacao_justificativa = ? "
                + "WHERE id_ausencia = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ausencia.getTipoAusencia());
            ps.setBoolean(2, ausencia.isAusenciaJustificada());
            ps.setBoolean(3, ausencia.isFaltaSemAviso());
            ps.setString(4, ausencia.getJustificativa());
            ps.setString(5, ausencia.getSituacaoJustificativa());
            ps.setInt(6, ausencia.getIdAusencia());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(Ausencia ausencia) {

        String sql = "DELETE FROM " + NOMEDATABELA
                + " WHERE id_ausencia = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ausencia.getIdAusencia());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Ausencia procurarPorCodigo(Ausencia ausencia) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_ausencia = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ausencia.getIdAusencia());

            try (ResultSet rs = ps.executeQuery()) {

                List<Ausencia> lista = montarLista(rs);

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

    public Ausencia procurarPorRegistro(Ausencia ausencia) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_registro_ponto = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ausencia.getIdRegistroPonto());

            try (ResultSet rs = ps.executeQuery()) {

                List<Ausencia> lista = montarLista(rs);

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

    public List<Ausencia> pesquisarPorFuncionario(
            Funcionario funcionario) {

        String sql = "SELECT a.* FROM " + NOMEDATABELA + " a "
                + "INNER JOIN registro_ponto r "
                + "ON a.id_registro_ponto = r.id_registro_ponto "
                + "WHERE r.id_funcionario = ? "
                + "ORDER BY r.data_trabalho DESC;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, funcionario.getIdFuncionario());

            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(Ausencia ausencia) {

        return procurarPorCodigo(ausencia) != null;
    }

    public List<Ausencia> pesquisarTodos() {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " ORDER BY id_ausencia;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            return montarLista(rs);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Ausencia> montarLista(ResultSet rs)
            throws SQLException {

        List<Ausencia> lista = new ArrayList<Ausencia>();

        while (rs.next()) {

            Ausencia obj = new Ausencia();

            obj.setIdAusencia(rs.getInt("id_ausencia"));

            obj.setIdRegistroPonto(
                    rs.getString("id_registro_ponto"));

            obj.setTipoAusencia(
                    rs.getString("tipo_ausencia"));

            obj.setAusenciaJustificada(
                    rs.getBoolean("ausencia_justificada"));

            obj.setFaltaSemAviso(
                    rs.getBoolean("falta_sem_aviso"));

            obj.setJustificativa(
                    rs.getString("justificativa"));

            obj.setSituacaoJustificativa(
                    rs.getString("situacao_justificativa"));

            lista.add(obj);
        }

        return lista;
    }
}