package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Emprestimo;
import model.ItemAcervo;
import model.StatusEmprestimo;
import model.Usuario;

// RF08 - Persistência DAO/JDBC de empréstimos
public class EmprestimoDAO {

	public void inserir(Emprestimo emprestimo) throws PersistenciaException {
		if (emprestimo == null) {
			throw new PersistenciaException("Empréstimo não pode ser nulo para inserção.");
		}
		String sql = "INSERT INTO emprestimos (codigo, cpf_usuario, codigo_item, data_emprestimo, "
				+ "data_prevista_devolucao, data_devolucao_real, renovacoes, status, multa_gerada) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, emprestimo.getCodigo());
			stmt.setString(2, emprestimo.getUsuario().getCpf());
			stmt.setString(3, emprestimo.getItem().getCodigo());
			stmt.setString(4, emprestimo.getDataEmprestimo());
			stmt.setString(5, emprestimo.getDataPrevistaDevolucao());
			if (emprestimo.getDataDevolucaoReal() != null) {
				stmt.setString(6, emprestimo.getDataDevolucaoReal());
			} else {
				stmt.setNull(6, Types.VARCHAR);
			}
			stmt.setInt(7, emprestimo.getRenovacoes());
			stmt.setString(8, emprestimo.getStatus().name());
			stmt.setDouble(9, emprestimo.getMultaGerada());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inserir empréstimo no banco: " + e.getMessage(), e);
		}
	}

	public void atualizar(Emprestimo emprestimo) throws PersistenciaException {
		if (emprestimo == null) {
			throw new PersistenciaException("Empréstimo não pode ser nulo para atualização.");
		}
		String sql = "UPDATE emprestimos SET cpf_usuario = ?, codigo_item = ?, data_emprestimo = ?, "
				+ "data_prevista_devolucao = ?, data_devolucao_real = ?, renovacoes = ?, status = ?, "
				+ "multa_gerada = ? WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, emprestimo.getUsuario().getCpf());
			stmt.setString(2, emprestimo.getItem().getCodigo());
			stmt.setString(3, emprestimo.getDataEmprestimo());
			stmt.setString(4, emprestimo.getDataPrevistaDevolucao());
			if (emprestimo.getDataDevolucaoReal() != null) {
				stmt.setString(5, emprestimo.getDataDevolucaoReal());
			} else {
				stmt.setNull(5, Types.VARCHAR);
			}
			stmt.setInt(6, emprestimo.getRenovacoes());
			stmt.setString(7, emprestimo.getStatus().name());
			stmt.setDouble(8, emprestimo.getMultaGerada());
			stmt.setString(9, emprestimo.getCodigo());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao atualizar empréstimo no banco: " + e.getMessage(), e);
		}
	}

	public void excluir(String codigo) throws PersistenciaException {
		if (codigo == null || codigo.trim().isEmpty()) {
			throw new PersistenciaException("Código do empréstimo inválido para exclusão.");
		}
		String sql = "DELETE FROM emprestimos WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigo.trim());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao excluir empréstimo no banco: " + e.getMessage(), e);
		}
	}

	public Emprestimo buscarPorCodigo(String codigo, Map<String, Usuario> usuariosPorCpf,
			Map<String, ItemAcervo> itensPorCodigo) throws PersistenciaException {
		if (codigo == null || codigo.trim().isEmpty()) {
			return null;
		}
		String sql = "SELECT codigo, cpf_usuario, codigo_item, data_emprestimo, "
				+ "data_prevista_devolucao, data_devolucao_real, renovacoes, status, multa_gerada "
				+ "FROM emprestimos WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigo.trim());
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return construirEmprestimo(rs, usuariosPorCpf, itensPorCodigo);
				}
			}
			return null;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao buscar empréstimo por código no banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao reconstruir empréstimo do banco: " + e.getMessage(), e);
		}
	}

	public List<Emprestimo> listarTodos(Map<String, Usuario> usuariosPorCpf,
			Map<String, ItemAcervo> itensPorCodigo) throws PersistenciaException {
		List<Emprestimo> lista = new ArrayList<Emprestimo>();
		String sql = "SELECT codigo, cpf_usuario, codigo_item, data_emprestimo, "
				+ "data_prevista_devolucao, data_devolucao_real, renovacoes, status, multa_gerada "
				+ "FROM emprestimos ORDER BY codigo";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				lista.add(construirEmprestimo(rs, usuariosPorCpf, itensPorCodigo));
			}
			return lista;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao listar empréstimos do banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao listar empréstimos do banco: " + e.getMessage(), e);
		}
	}

	private Emprestimo construirEmprestimo(ResultSet rs, Map<String, Usuario> usuariosPorCpf,
			Map<String, ItemAcervo> itensPorCodigo)
			throws SQLException, ValidacaoException, PersistenciaException {
		String codigo = rs.getString("codigo");
		String cpfUsuario = rs.getString("cpf_usuario");
		String codigoItem = rs.getString("codigo_item");
		String dataEmprestimo = rs.getString("data_emprestimo");
		String dataPrevistaDevolucao = rs.getString("data_prevista_devolucao");
		String dataDevolucaoReal = rs.getString("data_devolucao_real");
		int renovacoes = rs.getInt("renovacoes");
		StatusEmprestimo status = StatusEmprestimo.valueOf(rs.getString("status"));
		double multaGerada = rs.getDouble("multa_gerada");

		Usuario usuario = (usuariosPorCpf != null) ? usuariosPorCpf.get(cpfUsuario) : null;
		if (usuario == null) {
			throw new PersistenciaException(
					"Usuário de CPF '" + cpfUsuario + "' não encontrado para o empréstimo '" + codigo + "'.");
		}

		ItemAcervo item = null;
		if (itensPorCodigo != null) {
			item = itensPorCodigo.get(codigoItem);
			if (item == null && codigoItem != null) {
				item = itensPorCodigo.get(codigoItem.trim().toLowerCase());
			}
		}
		if (item == null) {
			throw new PersistenciaException(
					"Item de código '" + codigoItem + "' não encontrado para o empréstimo '" + codigo + "'.");
		}

		return Emprestimo.restaurarDoBanco(codigo, usuario, item, dataEmprestimo,
				dataPrevistaDevolucao, dataDevolucaoReal, renovacoes, status, multaGerada);
	}
}
