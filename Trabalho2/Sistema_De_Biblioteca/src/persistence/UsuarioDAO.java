package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Aluno;
import model.Professor;
import model.Usuario;
import model.Visitante;
import util.Validador;

// RF08 - Persistência DAO/JDBC de usuários
public class UsuarioDAO {

	public void inserir(Usuario usuario) throws PersistenciaException {
		if (usuario == null) {
			throw new PersistenciaException("Usuário não pode ser nulo para inserção.");
		}
		String sql = "INSERT INTO usuarios (cpf, tipo, nome, email, multas_pendentes, "
				+ "matricula, curso, registro_funcional, departamento, documento, telefone) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, usuario.getCpf());
			stmt.setString(2, usuario.getTipoUsuario());
			stmt.setString(3, usuario.getNome());
			stmt.setString(4, usuario.getEmail());
			stmt.setDouble(5, usuario.getMultasPendentes());
			preencherCamposEspecificos(stmt, usuario, 6);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inserir usuário no banco: " + e.getMessage(), e);
		}
	}

	public void atualizar(Usuario usuario) throws PersistenciaException {
		if (usuario == null) {
			throw new PersistenciaException("Usuário não pode ser nulo para atualização.");
		}
		String sql = "UPDATE usuarios SET tipo = ?, nome = ?, email = ?, multas_pendentes = ?, "
				+ "matricula = ?, curso = ?, registro_funcional = ?, departamento = ?, "
				+ "documento = ?, telefone = ? WHERE cpf = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, usuario.getTipoUsuario());
			stmt.setString(2, usuario.getNome());
			stmt.setString(3, usuario.getEmail());
			stmt.setDouble(4, usuario.getMultasPendentes());
			preencherCamposEspecificos(stmt, usuario, 5);
			stmt.setString(11, usuario.getCpf());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao atualizar usuário no banco: " + e.getMessage(), e);
		}
	}

	public void excluir(String cpf) throws PersistenciaException {
		String cpfLimpo = Validador.limparCpf(cpf);
		String sql = "DELETE FROM usuarios WHERE cpf = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, cpfLimpo);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao excluir usuário no banco: " + e.getMessage(), e);
		}
	}

	public Usuario buscarPorCpf(String cpf) throws PersistenciaException {
		String cpfLimpo = Validador.limparCpf(cpf);
		String sql = "SELECT cpf, tipo, nome, email, multas_pendentes, matricula, curso, "
				+ "registro_funcional, departamento, documento, telefone FROM usuarios WHERE cpf = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, cpfLimpo);
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return construirUsuario(rs);
				}
			}
			return null;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao buscar usuário por CPF no banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao reconstruir usuário do banco: " + e.getMessage(), e);
		}
	}

	public List<Usuario> listarTodos() throws PersistenciaException {
		List<Usuario> lista = new ArrayList<Usuario>();
		String sql = "SELECT cpf, tipo, nome, email, multas_pendentes, matricula, curso, "
				+ "registro_funcional, departamento, documento, telefone FROM usuarios ORDER BY nome";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				lista.add(construirUsuario(rs));
			}
			return lista;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao listar usuários do banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao listar usuários do banco: " + e.getMessage(), e);
		}
	}

	private void preencherCamposEspecificos(PreparedStatement stmt, Usuario usuario, int indiceInicial)
			throws SQLException {
		for (int i = 0; i < 6; i++) {
			stmt.setNull(indiceInicial + i, Types.VARCHAR);
		}

		if (usuario instanceof Aluno) {
			Aluno aluno = (Aluno) usuario;
			stmt.setString(indiceInicial, aluno.getMatricula());
			stmt.setString(indiceInicial + 1, aluno.getCurso());
		} else if (usuario instanceof Professor) {
			Professor prof = (Professor) usuario;
			stmt.setString(indiceInicial + 2, prof.getRegistroFuncional());
			stmt.setString(indiceInicial + 3, prof.getDepartamento());
		} else if (usuario instanceof Visitante) {
			Visitante vis = (Visitante) usuario;
			stmt.setString(indiceInicial + 4, vis.getDocumento());
			stmt.setString(indiceInicial + 5, vis.getTelefone());
		}
	}

	static Usuario construirUsuario(ResultSet rs) throws SQLException, ValidacaoException, PersistenciaException {
		String cpf = rs.getString("cpf");
		String tipo = rs.getString("tipo");
		String nome = rs.getString("nome");
		String email = rs.getString("email");
		double multasPendentes = rs.getDouble("multas_pendentes");

		Usuario usuario;
		if ("Aluno".equalsIgnoreCase(tipo)) {
			usuario = new Aluno(cpf, nome, email, rs.getString("matricula"), rs.getString("curso"));
		} else if ("Professor".equalsIgnoreCase(tipo)) {
			usuario = new Professor(cpf, nome, email, rs.getString("registro_funcional"),
					rs.getString("departamento"));
		} else if ("Visitante".equalsIgnoreCase(tipo)) {
			usuario = new Visitante(cpf, nome, email, rs.getString("documento"), rs.getString("telefone"));
		} else {
			throw new PersistenciaException("Tipo de usuário desconhecido no banco: " + tipo);
		}

		if (multasPendentes > 0.0) {
			usuario.adicionarMulta(multasPendentes);
		}
		return usuario;
	}
}
