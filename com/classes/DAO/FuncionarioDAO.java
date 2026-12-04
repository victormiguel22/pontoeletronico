package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.Funcionario;
import com.classes.Conexao.Conexao;

public class FuncionarioDAO {

    final String NOMEDATABELA = "funcionario";

    public boolean inserir(Funcionario funcionario) {

        String sql = "INSERT INTO " + NOMEDATABELA
                + " (id_funcionario, nome_funcionario, departamento, "
                + "equipe, local_trabalho, cargo, data_admissao, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, funcionario.getIdFuncionario());
            ps.setString(2, funcionario.getNomeFuncionario());
            ps.setString(3, funcionario.getDepartamento());
            ps.setString(4, funcionario.getEquipe());
            ps.setString(5, funcionario.getLocalTrabalho());
            ps.setString(6, funcionario.getCargo());
            ps.setDate(7, funcionario.getDataAdmissao());
            ps.setBoolean(8, funcionario.isAtivo());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(Funcionario funcionario) {

        String sql = "UPDATE " + NOMEDATABELA
                + " SET nome_funcionario = ?, departamento = ?, "
                + "equipe = ?, local_trabalho = ?, cargo = ?, "
                + "data_admissao = ?, ativo = ? "
                + "WHERE id_funcionario = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, funcionario.getNomeFuncionario());
            ps.setString(2, funcionario.getDepartamento());
            ps.setString(3, funcionario.getEquipe());
            ps.setString(4, funcionario.getLocalTrabalho());
            ps.setString(5, funcionario.getCargo());
            ps.setDate(6, funcionario.getDataAdmissao());
            ps.setBoolean(7, funcionario.isAtivo());
            ps.setString(8, funcionario.getIdFuncionario());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

   /* public boolean excluir(Funcionario funcionario) {

        String sql = "DELETE FROM " + NOMEDATABELA
                + " WHERE id_funcionario = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, funcionario.getIdFuncionario());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
*/
    
    public boolean excluir(Funcionario funcionario) {

        String sqlMarcacoes = "DELETE m FROM marcacao_ponto m "
                + "INNER JOIN registro_ponto r "
                + "ON m.id_registro_ponto = r.id_registro_ponto "
                + "WHERE r.id_funcionario = ?;";

        String sqlAusencias = "DELETE a FROM ausencia a "
                + "INNER JOIN registro_ponto r "
                + "ON a.id_registro_ponto = r.id_registro_ponto "
                + "WHERE r.id_funcionario = ?;";

        String sqlRegistros = "DELETE FROM registro_ponto "
                + "WHERE id_funcionario = ?;";

        String sqlFuncionario = "DELETE FROM " + NOMEDATABELA
                + " WHERE id_funcionario = ?;";

        try (Connection conn = Conexao.conectar()) {

            conn.setAutoCommit(false);

            try (PreparedStatement psMarcacoes =
                        conn.prepareStatement(sqlMarcacoes);

                 PreparedStatement psAusencias =
                        conn.prepareStatement(sqlAusencias);

                 PreparedStatement psRegistros =
                        conn.prepareStatement(sqlRegistros);

                 PreparedStatement psFuncionario =
                        conn.prepareStatement(sqlFuncionario)) {

                String id = funcionario.getIdFuncionario();

                psMarcacoes.setString(1, id);
                psMarcacoes.executeUpdate();

                psAusencias.setString(1, id);
                psAusencias.executeUpdate();

                psRegistros.setString(1, id);
                psRegistros.executeUpdate();

                psFuncionario.setString(1, id);

                if (psFuncionario.executeUpdate() > 0) {

                    conn.commit();
                    return true;

                } else {

                    conn.rollback();
                    return false;
                }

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
    
    public Funcionario procurarPorCodigo(Funcionario funcionario) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE id_funcionario = ?;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, funcionario.getIdFuncionario());

            try (ResultSet rs = ps.executeQuery()) {

                List<Funcionario> lista = montarLista(rs);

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

    public List<Funcionario> procurarPorNome(Funcionario funcionario) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE nome_funcionario LIKE ? "
                + "ORDER BY nome_funcionario;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + funcionario.getNomeFuncionario() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(Funcionario funcionario) {

        return procurarPorCodigo(funcionario) != null;
    }

    public List<Funcionario> pesquisarTodos() {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " ORDER BY id_funcionario;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            return montarLista(rs);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Funcionario> montarLista(ResultSet rs)
            throws SQLException {

        List<Funcionario> lista = new ArrayList<Funcionario>();

        while (rs.next()) {

            Funcionario obj = new Funcionario();

            obj.setIdFuncionario(rs.getString("id_funcionario"));
            obj.setNomeFuncionario(rs.getString("nome_funcionario"));
            obj.setDepartamento(rs.getString("departamento"));
            obj.setEquipe(rs.getString("equipe"));
            obj.setLocalTrabalho(rs.getString("local_trabalho"));
            obj.setCargo(rs.getString("cargo"));
            obj.setDataAdmissao(rs.getDate("data_admissao"));
            obj.setAtivo(rs.getBoolean("ativo"));

            lista.add(obj);
        }

        return lista;
    }

    public Funcionario autenticar(String login, String senha) {

        String sql = "SELECT * FROM " + NOMEDATABELA
                + " WHERE nome_funcionario = ? "
                + "AND id_funcionario = ? "
                + "AND ativo = TRUE;";

        try (Connection conn = Conexao.conectar();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, senha);

            try (ResultSet rs = ps.executeQuery()) {

                List<Funcionario> lista = montarLista(rs);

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
}