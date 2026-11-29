package persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import exception.PersistenciaException;

public class ConexaoMySQL {

	private static final String URL = "jdbc:mysql://localhost:3306/biblioteca_bd?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	private static final String USUARIO = "root";
	private static final String SENHA = "root";

	public static Connection obterConexao() throws PersistenciaException {
		try {
			return DriverManager.getConnection(URL, USUARIO, SENHA);
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao conectar ao banco de dados MySQL: " + e.getMessage(), e);
		}
	}

	public static boolean testarConexao() throws PersistenciaException {
		try (Connection conn = obterConexao()) {
			return conn != null && !conn.isClosed();
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao testar conexão com o banco MySQL: " + e.getMessage(), e);
		}
	}

	public static void inicializarBanco() throws PersistenciaException {
		String sqlItens = "CREATE TABLE IF NOT EXISTS itens_acervo ("
				+ "codigo VARCHAR(50) PRIMARY KEY, "
				+ "tipo VARCHAR(20) NOT NULL, "
				+ "titulo VARCHAR(200) NOT NULL, "
				+ "autor VARCHAR(150) NOT NULL, "
				+ "categoria VARCHAR(100) NOT NULL, "
				+ "ano_publicacao INT NOT NULL, "
				+ "disponivel BOOLEAN NOT NULL DEFAULT TRUE, "
				+ "isbn VARCHAR(50), "
				+ "numero_paginas INT, "
				+ "edicao VARCHAR(50), "
				+ "mes INT, "
				+ "data_edicao VARCHAR(20), "
				+ "cidade VARCHAR(100), "
				+ "instituicao VARCHAR(150), "
				+ "orientador VARCHAR(150), "
				+ "grau VARCHAR(50)"
				+ ")";

		String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios ("
				+ "cpf VARCHAR(20) PRIMARY KEY, "
				+ "tipo VARCHAR(20) NOT NULL, "
				+ "nome VARCHAR(150) NOT NULL, "
				+ "email VARCHAR(150) NOT NULL, "
				+ "multas_pendentes DOUBLE NOT NULL DEFAULT 0.0, "
				+ "matricula VARCHAR(50), "
				+ "curso VARCHAR(100), "
				+ "registro_funcional VARCHAR(50), "
				+ "departamento VARCHAR(100), "
				+ "documento VARCHAR(50), "
				+ "telefone VARCHAR(30)"
				+ ")";

		String sqlReservas = "CREATE TABLE IF NOT EXISTS reservas ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "codigo_item VARCHAR(50) NOT NULL, "
				+ "cpf_usuario VARCHAR(20) NOT NULL, "
				+ "UNIQUE KEY uk_reserva_item_usuario (codigo_item, cpf_usuario), "
				+ "CONSTRAINT fk_reserva_item FOREIGN KEY (codigo_item) REFERENCES itens_acervo(codigo) ON DELETE CASCADE, "
				+ "CONSTRAINT fk_reserva_usuario FOREIGN KEY (cpf_usuario) REFERENCES usuarios(cpf) ON DELETE CASCADE"
				+ ")";

		String sqlEmprestimos = "CREATE TABLE IF NOT EXISTS emprestimos ("
				+ "codigo VARCHAR(50) PRIMARY KEY, "
				+ "cpf_usuario VARCHAR(20) NOT NULL, "
				+ "codigo_item VARCHAR(50) NOT NULL, "
				+ "data_emprestimo VARCHAR(20) NOT NULL, "
				+ "data_prevista_devolucao VARCHAR(20) NOT NULL, "
				+ "data_devolucao_real VARCHAR(20), "
				+ "renovacoes INT NOT NULL DEFAULT 0, "
				+ "status VARCHAR(20) NOT NULL, "
				+ "multa_gerada DOUBLE NOT NULL DEFAULT 0.0, "
				+ "CONSTRAINT fk_emp_usuario FOREIGN KEY (cpf_usuario) REFERENCES usuarios(cpf), "
				+ "CONSTRAINT fk_emp_item FOREIGN KEY (codigo_item) REFERENCES itens_acervo(codigo)"
				+ ")";

		try (Connection conn = obterConexao(); Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(sqlItens);
			stmt.executeUpdate(sqlUsuarios);
			stmt.executeUpdate(sqlReservas);
			stmt.executeUpdate(sqlEmprestimos);
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inicializar tabelas no banco MySQL: " + e.getMessage(), e);
		}
	}
}
