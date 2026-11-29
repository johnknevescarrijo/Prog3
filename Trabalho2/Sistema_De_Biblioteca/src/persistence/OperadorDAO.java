package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Operador;
import model.PerfilOperador;

public class OperadorDAO {

	public void inserir(Operador operador) throws PersistenciaException {
		if (operador == null) {
			throw new PersistenciaException("Operador não pode ser nulo para inserção.");
		}
		String sql = "INSERT INTO operadores (login, nome, senha_hash, perfil) VALUES (?, ?, ?, ?)";
		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, operador.getLogin());
			stmt.setString(2, operador.getNome());
			stmt.setString(3, operador.getSenhaHash());
			stmt.setString(4, operador.getPerfil().name());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inserir operador no banco: " + e.getMessage(), e);
		}
	}

	public Operador buscarPorLogin(String login) throws PersistenciaException {
		if (login == null || login.trim().isEmpty()) {
			return null;
		}
		String sql = "SELECT login, nome, senha_hash, perfil FROM operadores WHERE login = ?";
		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, login.trim().toLowerCase());
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return construirOperador(rs);
				}
			}
			return null;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao buscar operador por login: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao reconstruir operador: " + e.getMessage(), e);
		}
	}

	public List<Operador> listarTodos() throws PersistenciaException {
		List<Operador> lista = new ArrayList<Operador>();
		String sql = "SELECT login, nome, senha_hash, perfil FROM operadores ORDER BY login";
		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				lista.add(construirOperador(rs));
			}
			return lista;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao listar operadores do banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao listar operadores: " + e.getMessage(), e);
		}
	}

	public void excluir(String login) throws PersistenciaException {
		if (login == null || login.trim().isEmpty()) {
			throw new PersistenciaException("Login inválido para exclusão.");
		}
		String sql = "DELETE FROM operadores WHERE login = ?";
		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, login.trim().toLowerCase());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao excluir operador do banco: " + e.getMessage(), e);
		}
	}

	public int contar() throws PersistenciaException {
		String sql = "SELECT COUNT(*) FROM operadores";
		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			if (rs.next()) {
				return rs.getInt(1);
			}
			return 0;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao contar operadores no banco: " + e.getMessage(), e);
		}
	}

	private static Operador construirOperador(ResultSet rs) throws SQLException, ValidacaoException {
		String login = rs.getString("login");
		String nome = rs.getString("nome");
		String senhaHash = rs.getString("senha_hash");
		PerfilOperador perfil = PerfilOperador.valueOf(rs.getString("perfil"));
		return Operador.restaurarComHash(login, nome, senhaHash, perfil);
	}
}
