package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.ItemAcervo;
import model.Jornal;
import model.Livro;
import model.Revista;
import model.Tese;
import model.Usuario;
import util.Validador;

// RF08 - Persistência DAO/JDBC de itens do acervo e reservas
public class ItemAcervoDAO {

	public void inserir(ItemAcervo item) throws PersistenciaException {
		if (item == null) {
			throw new PersistenciaException("Item do acervo não pode ser nulo para inserção.");
		}
		String sql = "INSERT INTO itens_acervo (codigo, tipo, titulo, autor, categoria, ano_publicacao, disponivel, "
				+ "isbn, numero_paginas, edicao, mes, data_edicao, cidade, instituicao, orientador, grau) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, item.getCodigo());
			stmt.setString(2, item.getTipo());
			stmt.setString(3, item.getTitulo());
			stmt.setString(4, item.getAutor());
			stmt.setString(5, item.getCategoria());
			stmt.setInt(6, item.getAnoPublicacao());
			stmt.setBoolean(7, item.getDisponivel());
			preencherCamposEspecificos(stmt, item, 8);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inserir item no banco: " + e.getMessage(), e);
		}
	}

	public void atualizar(ItemAcervo item) throws PersistenciaException {
		if (item == null) {
			throw new PersistenciaException("Item do acervo não pode ser nulo para atualização.");
		}
		String sql = "UPDATE itens_acervo SET tipo = ?, titulo = ?, autor = ?, categoria = ?, "
				+ "ano_publicacao = ?, disponivel = ?, isbn = ?, numero_paginas = ?, edicao = ?, "
				+ "mes = ?, data_edicao = ?, cidade = ?, instituicao = ?, orientador = ?, grau = ? "
				+ "WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, item.getTipo());
			stmt.setString(2, item.getTitulo());
			stmt.setString(3, item.getAutor());
			stmt.setString(4, item.getCategoria());
			stmt.setInt(5, item.getAnoPublicacao());
			stmt.setBoolean(6, item.getDisponivel());
			preencherCamposEspecificos(stmt, item, 7);
			stmt.setString(16, item.getCodigo());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao atualizar item no banco: " + e.getMessage(), e);
		}
	}

	public void excluir(String codigo) throws PersistenciaException {
		if (codigo == null || codigo.trim().isEmpty()) {
			throw new PersistenciaException("Código do item inválido para exclusão.");
		}
		String sql = "DELETE FROM itens_acervo WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigo.trim());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao excluir item no banco: " + e.getMessage(), e);
		}
	}

	public ItemAcervo buscarPorCodigo(String codigo) throws PersistenciaException {
		if (codigo == null || codigo.trim().isEmpty()) {
			return null;
		}
		String sql = "SELECT codigo, tipo, titulo, autor, categoria, ano_publicacao, disponivel, "
				+ "isbn, numero_paginas, edicao, mes, data_edicao, cidade, instituicao, orientador, grau "
				+ "FROM itens_acervo WHERE codigo = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigo.trim());
			ItemAcervo item = null;
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					item = construirItem(rs);
				}
			}
			if (item != null) {
				carregarFilaDeEspera(conn, item);
			}
			return item;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao buscar item por código no banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao reconstruir item do banco: " + e.getMessage(), e);
		}
	}

	public List<ItemAcervo> listarTodos() throws PersistenciaException {
		List<ItemAcervo> lista = new ArrayList<ItemAcervo>();
		String sql = "SELECT codigo, tipo, titulo, autor, categoria, ano_publicacao, disponivel, "
				+ "isbn, numero_paginas, edicao, mes, data_edicao, cidade, instituicao, orientador, grau "
				+ "FROM itens_acervo ORDER BY codigo";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				lista.add(construirItem(rs));
			}
			if (!lista.isEmpty()) {
				carregarFilasDeEspera(conn, lista);
			}
			return lista;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao listar itens do banco: " + e.getMessage(), e);
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Dados inválidos ao listar itens do banco: " + e.getMessage(), e);
		}
	}

	public void adicionarReserva(String codigoItem, String cpfUsuario) throws PersistenciaException {
		if (codigoItem == null || codigoItem.trim().isEmpty()) {
			throw new PersistenciaException("Código do item é obrigatório para registrar reserva.");
		}
		String cpfLimpo = Validador.limparCpf(cpfUsuario);
		String sql = "INSERT INTO reservas (codigo_item, cpf_usuario) VALUES (?, ?)";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigoItem.trim());
			stmt.setString(2, cpfLimpo);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao registrar reserva no banco: " + e.getMessage(), e);
		}
	}

	public void removerReserva(String codigoItem, String cpfUsuario) throws PersistenciaException {
		if (codigoItem == null || codigoItem.trim().isEmpty()) {
			throw new PersistenciaException("Código do item é obrigatório para remover reserva.");
		}
		String cpfLimpo = Validador.limparCpf(cpfUsuario);
		String sql = "DELETE FROM reservas WHERE codigo_item = ? AND cpf_usuario = ?";

		try (Connection conn = ConexaoMySQL.obterConexao();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, codigoItem.trim());
			stmt.setString(2, cpfLimpo);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao remover reserva no banco: " + e.getMessage(), e);
		}
	}

	private void carregarFilaDeEspera(Connection conn, ItemAcervo item)
			throws SQLException, ValidacaoException, PersistenciaException {
		String sql = "SELECT u.cpf, u.tipo, u.nome, u.email, u.multas_pendentes, u.matricula, u.curso, "
				+ "u.registro_funcional, u.departamento, u.documento, u.telefone "
				+ "FROM reservas r "
				+ "INNER JOIN usuarios u ON r.cpf_usuario = u.cpf "
				+ "WHERE r.codigo_item = ? ORDER BY r.id ASC";
		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, item.getCodigo());
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					item.adicionarReserva(UsuarioDAO.construirUsuario(rs));
				}
			}
		}
	}

	private void carregarFilasDeEspera(Connection conn, List<ItemAcervo> itens)
			throws SQLException, ValidacaoException, PersistenciaException {
		Map<String, ItemAcervo> itensPorCodigo = new HashMap<String, ItemAcervo>();
		for (ItemAcervo item : itens) {
			itensPorCodigo.put(item.getCodigo(), item);
		}

		String sql = "SELECT r.codigo_item, u.cpf, u.tipo, u.nome, u.email, u.multas_pendentes, "
				+ "u.matricula, u.curso, u.registro_funcional, u.departamento, u.documento, u.telefone "
				+ "FROM reservas r "
				+ "INNER JOIN usuarios u ON r.cpf_usuario = u.cpf "
				+ "ORDER BY r.id ASC";
		try (PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				String codigoItem = rs.getString("codigo_item");
				ItemAcervo item = itensPorCodigo.get(codigoItem);
				if (item != null) {
					item.adicionarReserva(UsuarioDAO.construirUsuario(rs));
				}
			}
		}
	}

	private void preencherCamposEspecificos(PreparedStatement stmt, ItemAcervo item, int indiceInicial)
			throws SQLException {
		stmt.setNull(indiceInicial, Types.VARCHAR);     // isbn
		stmt.setNull(indiceInicial + 1, Types.INTEGER); // numero_paginas
		stmt.setNull(indiceInicial + 2, Types.VARCHAR); // edicao
		stmt.setNull(indiceInicial + 3, Types.INTEGER); // mes
		stmt.setNull(indiceInicial + 4, Types.VARCHAR); // data_edicao
		stmt.setNull(indiceInicial + 5, Types.VARCHAR); // cidade
		stmt.setNull(indiceInicial + 6, Types.VARCHAR); // instituicao
		stmt.setNull(indiceInicial + 7, Types.VARCHAR); // orientador
		stmt.setNull(indiceInicial + 8, Types.VARCHAR); // grau

		if (item instanceof Livro) {
			Livro livro = (Livro) item;
			stmt.setString(indiceInicial, livro.getIsbn());
			stmt.setInt(indiceInicial + 1, livro.getNumeroPaginas());
		} else if (item instanceof Revista) {
			Revista revista = (Revista) item;
			stmt.setString(indiceInicial + 2, revista.getEdicao());
			stmt.setInt(indiceInicial + 3, revista.getMes());
		} else if (item instanceof Jornal) {
			Jornal jornal = (Jornal) item;
			stmt.setString(indiceInicial + 4, jornal.getDataEdicao());
			stmt.setString(indiceInicial + 5, jornal.getCidade());
		} else if (item instanceof Tese) {
			Tese tese = (Tese) item;
			stmt.setString(indiceInicial + 6, tese.getInstituicao());
			stmt.setString(indiceInicial + 7, tese.getOrientador());
			stmt.setString(indiceInicial + 8, tese.getGrau());
		}
	}

	private ItemAcervo construirItem(ResultSet rs) throws SQLException, ValidacaoException, PersistenciaException {
		String codigo = rs.getString("codigo");
		String tipo = rs.getString("tipo");
		String titulo = rs.getString("titulo");
		String autor = rs.getString("autor");
		String categoria = rs.getString("categoria");
		int anoPublicacao = rs.getInt("ano_publicacao");
		boolean disponivel = rs.getBoolean("disponivel");

		ItemAcervo item;
		if ("Livro".equalsIgnoreCase(tipo)) {
			item = new Livro(codigo, titulo, autor, categoria, anoPublicacao,
					rs.getString("isbn"), rs.getInt("numero_paginas"));
		} else if ("Revista".equalsIgnoreCase(tipo)) {
			item = new Revista(codigo, titulo, autor, categoria, anoPublicacao,
					rs.getString("edicao"), rs.getInt("mes"));
		} else if ("Jornal".equalsIgnoreCase(tipo)) {
			item = new Jornal(codigo, titulo, autor, categoria, anoPublicacao,
					rs.getString("data_edicao"), rs.getString("cidade"));
		} else if ("Tese".equalsIgnoreCase(tipo)) {
			item = new Tese(codigo, titulo, autor, categoria, anoPublicacao,
					rs.getString("instituicao"), rs.getString("orientador"), rs.getString("grau"));
		} else {
			throw new PersistenciaException("Tipo de item desconhecido no banco: " + tipo);
		}

		item.setDisponivel(disponivel);
		return item;
	}
}
