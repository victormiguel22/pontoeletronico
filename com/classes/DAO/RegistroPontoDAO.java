package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.RegistroPonto;
import com.classes.Conexao.Conexao;

public class RegistroPontoDAO {

    final String NOMEDATABELA = "registro_ponto";

    public boolean inserir(RegistroPonto registro) {

        String sql = "INSERT INTO " + NOMEDATABELA
                + " (id_registro_ponto, id_funcionario, data_trabalho, "
                + "eh_feriado, horario_entrada_previsto, "
                + "horario_saida_previsto, situacao_ponto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, registro.getIdRegistroPonto());
            ps.setString(2, registro.getIdFuncionario());
            ps.setDate(3, registro.getDataTrabalho());
            ps.setBoolean(4, registro.isEhFeriado());
            ps.setTime(5, registro.getHorarioEntradaPrevisto());
            ps.setTime(6, registro.getHorarioSaidaPrevisto());
            ps.setString(7, registro.getSituacaoPonto());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(RegistroPonto registro) {

        String sql = "UPDATE " + NOMEDATABELA
                + " SET id_funcionario = ?, data_trabalho = ?, "
                + "eh_feriado = ?, horario_entrada_previsto = ?, "
                + "horario_saida_previsto = ?, situacao_ponto = ? "
                + "WHERE id_registro_ponto = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, registro.getIdFuncionario());
            ps.setDate(2, registro.getDataTrabalho());
            ps.setBoolean(3, registro.isEhFeriado());
            ps.setTime(4, registro.getHorarioEntradaPrevisto());
            ps.setTime(5, registro.getHorarioSaidaPrevisto());
            ps.setString(6, registro.getSituacaoPonto());
            ps.setString(7, registro.getIdRegistroPonto());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(RegistroPonto registro) {

        try (Connection conn = Conexao.conectar()) {

            conn.setAutoCommit(false);

            try {

                String sqlMarcacoes = "DELETE FROM marcacao_ponto "
                        + "WHERE id_registro_ponto = ?;";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlMarcacoes)) {

                    ps.setString(1, registro.getIdRegistroPonto());
                    ps.executeUpdate();
                }

                String sqlAusencia = "DELETE FROM ausencia "
                        + "WHERE id_registro_ponto = ?;";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlAusencia)) {

                    ps.setString(1, registro.getIdRegistroPonto());
                    ps.executeUpdate();
                }

                String sqlRegistro = "DELETE FROM " + NOMEDATABELA
                        + " WHERE id_registro_ponto = ?;";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlRegistro)) {

                    ps.setString(1, registro.getIdRegistroPonto());

                    if (ps.executeUpdate() > 0) {
                        conn.commit();
                        return true;
                    }
                }

                conn.rollback();
                return false;

            } catch (Exception e) {

                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public RegistroPonto procurarPorCodigo(RegistroPonto registro) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_registro_ponto = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, registro.getIdRegistroPonto());

            try (ResultSet rs = ps.executeQuery()) {

                List<RegistroPonto> lista = montarLista(rs);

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

    public RegistroPonto procurarPorData(RegistroPonto registro) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_funcionario = ? "
                + "AND data_trabalho = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, registro.getIdFuncionario());
            ps.setDate(2, registro.getDataTrabalho());

            try (ResultSet rs = ps.executeQuery()) {

                List<RegistroPonto> lista = montarLista(rs);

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

    public List<RegistroPonto> pesquisarPorFuncionario(
            RegistroPonto registro) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_funcionario = ? "
                + "ORDER BY data_trabalho DESC;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, registro.getIdFuncionario());

            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(RegistroPonto registro) {

        return procurarPorCodigo(registro) != null;
    }

    public List<RegistroPonto> pesquisarTodos() {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " ORDER BY data_trabalho DESC, id_funcionario;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            return montarLista(rs);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<RegistroPonto> montarLista(ResultSet rs)
            throws SQLException {

        List<RegistroPonto> lista = new ArrayList<RegistroPonto>();

        while (rs.next()) {

            RegistroPonto obj = new RegistroPonto();

            obj.setIdRegistroPonto(rs.getString("id_registro_ponto"));
            obj.setIdFuncionario(rs.getString("id_funcionario"));
            obj.setDataTrabalho(rs.getDate("data_trabalho"));
            obj.setEhFeriado(rs.getBoolean("eh_feriado"));

            obj.setHorarioEntradaPrevisto(
                    rs.getTime("horario_entrada_previsto"));

            obj.setHorarioSaidaPrevisto(
                    rs.getTime("horario_saida_previsto"));

            obj.setSituacaoPonto(rs.getString("situacao_ponto"));

            lista.add(obj);
        }

        return lista;
    }
}