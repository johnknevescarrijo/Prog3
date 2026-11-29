package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import exception.EmprestimoException;
import exception.PersistenciaException;
import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.Aluno;
import model.Emprestimo;
import model.Jornal;
import model.Livro;
import model.Professor;
import model.Revista;
import model.Tese;
import model.Visitante;

public class SeedDados {

	private SeedDados() {
	}

	public static boolean bancoVazio() throws PersistenciaException {
		try (Connection conn = ConexaoMySQL.obterConexao()) {
			int itens = contarRegistros(conn, "itens_acervo");
			int usuarios = contarRegistros(conn, "usuarios");
			int emprestimos = contarRegistros(conn, "emprestimos");
			return itens == 0 && usuarios == 0 && emprestimos == 0;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao verificar se o banco está vazio: " + e.getMessage(), e);
		}
	}

	private static int contarRegistros(Connection conn, String tabela) throws SQLException {
		String sql = "SELECT COUNT(*) FROM " + tabela;
		try (PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			if (rs.next()) {
				return rs.getInt(1);
			}
			return 0;
		}
	}

	public static void popularSeVazio() throws PersistenciaException, ValidacaoException,
			EmprestimoException, RegistroNaoEncontradoException {
		if (!bancoVazio()) {
			return;
		}

		ItemAcervoDAO itemDAO = new ItemAcervoDAO();
		UsuarioDAO usuarioDAO = new UsuarioDAO();
		EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

		Livro liv1 = new Livro("LIV-001", "Clean Code", "Robert C. Martin",
				"Engenharia de Software", 2008, "978-0132350884", 464);
		Livro liv2 = new Livro("LIV-002", "Java: Como Programar", "Paul Deitel",
				"Programação", 2016, "978-8543004792", 968);
		Revista rev1 = new Revista("REV-001", "Java Magazine", "DevMedia",
				"Tecnologia", 2025, "Edição 210", 8);
		Revista rev2 = new Revista("REV-002", "IEEE Software", "IEEE Computer Society",
				"Engenharia de Software", 2026, "Vol. 43", 3);
		Jornal jor1 = new Jornal("JOR-001", "Folha de S.Paulo", "Redação Folha",
				"Notícias", 2026, "20/11/2026", "São Paulo");
		Tese tes1 = new Tese("TES-001", "Arquiteturas Orientadas a Objetos", "Mariana Costa",
				"Ciência da Computação", 2024, "UFMG", "Prof. Carlos Almeida", "Doutorado");

		itemDAO.inserir(liv1);
		itemDAO.inserir(liv2);
		itemDAO.inserir(rev1);
		itemDAO.inserir(rev2);
		itemDAO.inserir(jor1);
		itemDAO.inserir(tes1);

		Aluno aluno1 = new Aluno("11144477735", "Ana Clara Silva",
				"ana.silva@universidade.edu.br", "2024001", "Ciência da Computação");
		Aluno aluno2 = new Aluno("52998224725", "Bruno Henrique Souza",
				"bruno.souza@universidade.edu.br", "2024002", "Sistemas de Informação");
		Professor prof1 = new Professor("12345678909", "Prof. Ricardo Mendes",
				"ricardo.mendes@universidade.edu.br", "RF-1042", "Departamento de Computação");
		Visitante vis1 = new Visitante("98765432100", "Carla Oliveira",
				"carla.oliveira@email.com", "MG-12.345.678", "(31) 99876-5432");

		usuarioDAO.inserir(aluno1);
		usuarioDAO.inserir(aluno2);
		usuarioDAO.inserir(prof1);
		usuarioDAO.inserir(vis1);

		// Empréstimo 1: ATIVO (no prazo) + reserva na fila de espera
		Emprestimo emp1 = new Emprestimo("EMP-001", aluno1, liv1, "20/11/2026");
		liv1.setDisponivel(false);
		itemDAO.atualizar(liv1);
		emprestimoDAO.inserir(emp1);
		itemDAO.adicionarReserva(liv1.getCodigo(), aluno2.getCpf());

		// Empréstimo 2: ATRASADO
		Emprestimo emp2 = new Emprestimo("EMP-002", vis1, rev1, "01/11/2026");
		emp2.atualizarStatus("26/11/2026");
		rev1.setDisponivel(false);
		itemDAO.atualizar(rev1);
		emprestimoDAO.inserir(emp2);

		// Empréstimo 3: DEVOLVIDO
		Emprestimo emp3 = new Emprestimo("EMP-003", prof1, liv2, "01/11/2026");
		emp3.registrarDevolucao("10/11/2026");
		emprestimoDAO.inserir(emp3);
	}

	public static void main(String[] args) {
		try {
			ConexaoMySQL.inicializarBanco();
			if (bancoVazio()) {
				popularSeVazio();
				System.out.println("Banco 'biblioteca_bd' populado com dados de exemplo com sucesso.");
			} else {
				System.out.println("Banco 'biblioteca_bd' já possui registros. Nenhuma alteração realizada.");
			}
		} catch (Exception e) {
			System.err.println("Erro ao executar SeedDados: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
