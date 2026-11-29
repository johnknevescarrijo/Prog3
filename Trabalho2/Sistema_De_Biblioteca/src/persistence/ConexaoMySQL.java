package persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import exception.PersistenciaException;

public class ConexaoMySQL {

	private static final String HOST = obterConfig("BIBLIOTECA_DB_HOST", "localhost");
	private static final String PORT = obterConfig("BIBLIOTECA_DB_PORT", "3306");
	private static final String SCHEMA = obterConfig("BIBLIOTECA_DB_NAME", "biblioteca_bd");
	private static final String USUARIO = obterConfig("BIBLIOTECA_DB_USER", "root");
	private static final String SENHA = obterConfig("BIBLIOTECA_DB_PASS", "root");
	private static final String PARAMS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	private static final String URL_SERVIDOR = "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS;
	private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + SCHEMA + PARAMS;

	private static String obterConfig(String env, String padrao) {
		String valor = System.getenv(env);
		if (valor == null || valor.trim().isEmpty()) {
			return padrao;
		}
		return valor.trim();
	}

	private static Connection obterConexaoServidor() throws PersistenciaException {
		try {
			return DriverManager.getConnection(URL_SERVIDOR, USUARIO, SENHA);
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao conectar ao servidor MySQL: " + e.getMessage(), e);
		}
	}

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
		if (!SCHEMA.matches("[a-zA-Z0-9_]+")) {
			throw new PersistenciaException("Nome de schema inválido: " + SCHEMA);
		}

		String sqlCreateDatabase = "CREATE DATABASE IF NOT EXISTS `" + SCHEMA
				+ "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";

		try (Connection connServidor = obterConexaoServidor();
				Statement stmtServidor = connServidor.createStatement()) {
			stmtServidor.executeUpdate(sqlCreateDatabase);
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao criar schema '" + SCHEMA + "' no MySQL: " + e.getMessage(), e);
		}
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

		String sqlOperadores = "CREATE TABLE IF NOT EXISTS operadores ("
				+ "login VARCHAR(50) PRIMARY KEY, "
				+ "nome VARCHAR(150) NOT NULL, "
				+ "senha_hash VARCHAR(64) NOT NULL, "
				+ "perfil VARCHAR(20) NOT NULL"
				+ ")";

		try (Connection conn = obterConexao(); Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(sqlItens);
			stmt.executeUpdate(sqlUsuarios);
			stmt.executeUpdate(sqlReservas);
			stmt.executeUpdate(sqlEmprestimos);
			stmt.executeUpdate(sqlOperadores);
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao inicializar tabelas no banco MySQL: " + e.getMessage(), e);
		}
	}
}
