package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import exception.EmprestimoException;
import exception.PersistenciaException;
import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.Aluno;
import model.Emprestimo;
import model.ItemAcervo;
import model.Jornal;
import model.Livro;
import model.Professor;
import model.Revista;
import model.Tese;
import model.Usuario;
import model.Visitante;
import service.Biblioteca;

public class SeedDados {

	public static class ResultadoSeed {
		private final int itensAdicionados;
		private final int usuariosAdicionados;
		private final int emprestimosAdicionados;

		public ResultadoSeed(int itensAdicionados, int usuariosAdicionados, int emprestimosAdicionados) {
			this.itensAdicionados = itensAdicionados;
			this.usuariosAdicionados = usuariosAdicionados;
			this.emprestimosAdicionados = emprestimosAdicionados;
		}

		public int getItensAdicionados() {
			return itensAdicionados;
		}

		public int getUsuariosAdicionados() {
			return usuariosAdicionados;
		}

		public int getEmprestimosAdicionados() {
			return emprestimosAdicionados;
		}

		public int getTotalAdicionado() {
			return itensAdicionados + usuariosAdicionados + emprestimosAdicionados;
		}
	}

	private static class CenarioEmprestimo {
		final String codigo;
		final String cpfUsuario;
		final String codigoItem;
		final String dataEmprestimo;
		final String dataDevolucao;
		final boolean quitarMulta;
		final String dataAtrasoRef;
		final List<String> cpfsReserva;

		CenarioEmprestimo(String codigo, String cpfUsuario, String codigoItem, String dataEmprestimo,
				String dataDevolucao, boolean quitarMulta, String dataAtrasoRef, String... cpfsReserva) {
			this.codigo = codigo;
			this.cpfUsuario = cpfUsuario;
			this.codigoItem = codigoItem;
			this.dataEmprestimo = dataEmprestimo;
			this.dataDevolucao = dataDevolucao;
			this.quitarMulta = quitarMulta;
			this.dataAtrasoRef = dataAtrasoRef;
			this.cpfsReserva = Arrays.asList(cpfsReserva);
		}
	}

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

	public static List<ItemAcervo> criarItensExemplo() throws ValidacaoException {
		List<ItemAcervo> itens = new ArrayList<ItemAcervo>();

		// 16 Livros com ISBN-13 reais e válidos
		itens.add(new Livro("LIV-001", "Clean Code", "Robert C. Martin",
				"Engenharia de Software", 2008, "9780132350884", 464));
		itens.add(new Livro("LIV-002", "Java: Como Programar", "Paul Deitel",
				"Programação", 2016, "9788543004792", 968));
		itens.add(new Livro("LIV-003", "Effective Java", "Joshua Bloch",
				"Programação", 2018, "9780134685991", 416));
		itens.add(new Livro("LIV-004", "Design Patterns", "Erich Gamma",
				"Engenharia de Software", 1994, "9780201633610", 395));
		itens.add(new Livro("LIV-005", "The C Programming Language", "Brian W. Kernighan",
				"Programação", 1988, "9780131103627", 272));
		itens.add(new Livro("LIV-006", "Introduction to Algorithms", "Thomas H. Cormen",
				"Algoritmos", 2009, "9780262033848", 1312));
		itens.add(new Livro("LIV-007", "Refactoring", "Martin Fowler",
				"Engenharia de Software", 2018, "9780134757599", 448));
		itens.add(new Livro("LIV-008", "Domain-Driven Design", "Eric Evans",
				"Engenharia de Software", 2003, "9780321125217", 560));
		itens.add(new Livro("LIV-009", "Sistemas de Banco de Dados", "Abraham Silberschatz",
				"Banco de Dados", 2019, "9780078022159", 1376));
		itens.add(new Livro("LIV-010", "Redes de Computadores", "Andrew S. Tanenbaum",
				"Redes", 2010, "9780132126953", 960));
		itens.add(new Livro("LIV-011", "Artificial Intelligence: A Modern Approach", "Stuart Russell",
				"Inteligência Artificial", 2020, "9780134610993", 1136));
		itens.add(new Livro("LIV-012", "Deep Learning", "Ian Goodfellow",
				"Inteligência Artificial", 2016, "9780262035613", 800));
		itens.add(new Livro("LIV-013", "The Pragmatic Programmer", "David Thomas",
				"Programação", 2019, "9780135957059", 352));
		itens.add(new Livro("LIV-014", "Computer Networks: A Top-Down Approach", "James F. Kurose",
				"Redes", 2020, "9780136681557", 864));
		itens.add(new Livro("LIV-015", "Database Internals", "Alex Petrov",
				"Banco de Dados", 2019, "9781492040347", 376));
		itens.add(new Livro("LIV-016", "Dune", "Frank Herbert",
				"Ficção Científica", 1965, "9780441172719", 688));

		// 3 Revistas
		itens.add(new Revista("REV-001", "Java Magazine", "DevMedia",
				"Programação", 2025, "Edição 210", 8));
		itens.add(new Revista("REV-002", "IEEE Software", "IEEE Computer Society",
				"Engenharia de Software", 2026, "Vol. 43", 3));
		itens.add(new Revista("REV-003", "Communications of the ACM", "ACM",
				"Algoritmos", 2026, "Vol. 69", 10));

		// 2 Jornais
		itens.add(new Jornal("JOR-001", "Folha de S.Paulo", "Redação Folha",
				"Notícias", 2026, "20/11/2026", "São Paulo"));
		itens.add(new Jornal("JOR-002", "O Estado de S. Paulo", "Redação Estadão",
				"Notícias", 2026, "25/11/2026", "São Paulo"));

		// 3 Teses
		itens.add(new Tese("TES-001", "Arquiteturas Orientadas a Objetos", "Mariana Costa",
				"Engenharia de Software", 2024, "UFMG", "Prof. Carlos Almeida", "Doutorado"));
		itens.add(new Tese("TES-002", "Otimização de Consultas em Bancos Distribuídos", "Lucas Ferreira",
				"Banco de Dados", 2025, "USP", "Prof. Helena Martins", "Mestrado"));
		itens.add(new Tese("TES-003", "Redes Neurais para Visão Computacional", "Rafael Lima",
				"Inteligência Artificial", 2025, "UNICAMP", "Prof. Marcos Souza", "Doutorado"));

		return itens;
	}

	public static List<Usuario> criarUsuariosExemplo() throws ValidacaoException {
		List<Usuario> usuarios = new ArrayList<Usuario>();
		usuarios.add(new Aluno("11144477735", "Ana Clara Silva",
				"ana.silva@universidade.edu.br", "2024001", "Ciência da Computação"));
		usuarios.add(new Aluno("52998224725", "Bruno Henrique Souza",
				"bruno.souza@universidade.edu.br", "2024002", "Sistemas de Informação"));
		usuarios.add(new Aluno("39053344705", "Camila Rodrigues",
				"camila.rodrigues@universidade.edu.br", "2024003", "Engenharia de Software"));
		usuarios.add(new Aluno("25891437880", "Diego Alves Pereira",
				"diego.alves@universidade.edu.br", "2024004", "Ciência da Computação"));
		usuarios.add(new Professor("12345678909", "Prof. Ricardo Mendes",
				"ricardo.mendes@universidade.edu.br", "RF-1042", "Departamento de Computação"));
		usuarios.add(new Professor("73591028479", "Profª. Juliana Nogueira",
				"juliana.nogueira@universidade.edu.br", "RF-2087", "Departamento de Engenharia"));
		usuarios.add(new Visitante("98765432100", "Carla Oliveira",
				"carla.oliveira@email.com", "MG-12.345.678", "(31) 99876-5432"));
		usuarios.add(new Visitante("45317828791", "Eduardo Santos",
				"eduardo.santos@email.com", "SP-44.210.998", "(11) 99123-4567"));
		return usuarios;
	}

	private static List<CenarioEmprestimo> criarCenariosEmprestimo() {
		List<CenarioEmprestimo> cenarios = new ArrayList<CenarioEmprestimo>();
		// Agosto/2026 - Devolvidos
		cenarios.add(new CenarioEmprestimo("EMP-001", "11144477735", "LIV-003", "05/08/2026", "15/08/2026", true, null));
		cenarios.add(new CenarioEmprestimo("EMP-002", "12345678909", "LIV-009", "12/08/2026", "28/08/2026", true, null));
		// Setembro/2026 - Devolvidos
		cenarios.add(new CenarioEmprestimo("EMP-003", "52998224725", "LIV-006", "03/09/2026", "14/09/2026", true, null));
		cenarios.add(new CenarioEmprestimo("EMP-004", "73591028479", "LIV-011", "10/09/2026", "30/09/2026", true, null));
		cenarios.add(new CenarioEmprestimo("EMP-005", "39053344705", "LIV-010", "18/09/2026", "29/09/2026", true, null));
		// Outubro/2026 - Devolvidos
		cenarios.add(new CenarioEmprestimo("EMP-006", "11144477735", "LIV-007", "04/10/2026", "15/10/2026", true, null));
		cenarios.add(new CenarioEmprestimo("EMP-007", "25891437880", "LIV-012", "11/10/2026", "21/10/2026", true, null));
		cenarios.add(new CenarioEmprestimo("EMP-008", "12345678909", "LIV-002", "19/10/2026", "05/11/2026", true, null));
		// Novembro/2026 - Mix de ATIVO, ATRASADO e reservas
		cenarios.add(new CenarioEmprestimo("EMP-009", "11144477735", "LIV-001", "20/11/2026", null, false, null, "52998224725"));
		cenarios.add(new CenarioEmprestimo("EMP-010", "98765432100", "REV-001", "01/11/2026", null, false, "26/11/2026"));
		cenarios.add(new CenarioEmprestimo("EMP-011", "39053344705", "LIV-016", "22/11/2026", null, false, null, "25891437880"));
		// Dezembro/2026 - ATIVO com devolução prevista em 01/2027 (virada de ano)
		cenarios.add(new CenarioEmprestimo("EMP-012", "73591028479", "TES-003", "28/12/2026", null, false, null));
		return cenarios;
	}

	public static void popularSeVazio() throws PersistenciaException, ValidacaoException,
			EmprestimoException, RegistroNaoEncontradoException {
		if (!bancoVazio()) {
			return;
		}

		ItemAcervoDAO itemDAO = new ItemAcervoDAO();
		UsuarioDAO usuarioDAO = new UsuarioDAO();
		EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

		List<ItemAcervo> itens = criarItensExemplo();
		for (ItemAcervo item : itens) {
			itemDAO.inserir(item);
		}

		List<Usuario> usuarios = criarUsuariosExemplo();
		for (Usuario usuario : usuarios) {
			usuarioDAO.inserir(usuario);
		}

		java.util.Map<String, ItemAcervo> itensPorCod = new java.util.HashMap<String, ItemAcervo>();
		for (ItemAcervo item : itens) {
			itensPorCod.put(item.getCodigo(), item);
		}
		java.util.Map<String, Usuario> usuariosPorCpf = new java.util.HashMap<String, Usuario>();
		for (Usuario u : usuarios) {
			usuariosPorCpf.put(u.getCpf(), u);
		}

		for (CenarioEmprestimo c : criarCenariosEmprestimo()) {
			Usuario user = usuariosPorCpf.get(c.cpfUsuario);
			ItemAcervo item = itensPorCod.get(c.codigoItem);
			Emprestimo emp = new Emprestimo(c.codigo, user, item, c.dataEmprestimo);
			if (c.dataDevolucao != null) {
				emp.registrarDevolucao(c.dataDevolucao);
			} else {
				if (c.dataAtrasoRef != null) {
					emp.atualizarStatus(c.dataAtrasoRef);
				}
				item.setDisponivel(false);
				itemDAO.atualizar(item);
			}
			emprestimoDAO.inserir(emp);
			for (String cpfRes : c.cpfsReserva) {
				itemDAO.adicionarReserva(item.getCodigo(), cpfRes);
			}
		}
	}

	public static ResultadoSeed carregarExemplosFaltantes(Biblioteca biblioteca)
			throws ValidacaoException, PersistenciaException, RegistroNaoEncontradoException, EmprestimoException {
		int itensAdicionados = 0;
		for (ItemAcervo item : criarItensExemplo()) {
			if (!itemExiste(biblioteca, item.getCodigo())) {
				biblioteca.cadastrarItem(item);
				itensAdicionados++;
			}
		}

		int usuariosAdicionados = 0;
		for (Usuario usuario : criarUsuariosExemplo()) {
			if (!usuarioExiste(biblioteca, usuario.getCpf())) {
				biblioteca.cadastrarUsuario(usuario);
				usuariosAdicionados++;
			}
		}

		int emprestimosAdicionados = 0;
		for (CenarioEmprestimo c : criarCenariosEmprestimo()) {
			if (emprestimoExiste(biblioteca, c.codigo)) {
				continue;
			}
			ItemAcervo item = biblioteca.buscarItemPorCodigo(c.codigoItem);
			if (!item.getDisponivel()) {
				continue;
			}
			biblioteca.registrarEmprestimo(c.codigo, c.cpfUsuario, c.codigoItem, c.dataEmprestimo);
			emprestimosAdicionados++;

			if (c.dataDevolucao != null) {
				double multa = biblioteca.registrarDevolucao(c.codigo, c.dataDevolucao);
				if (c.quitarMulta && multa > 0) {
					biblioteca.pagarMultaUsuario(c.cpfUsuario, multa);
				}
			} else if (c.dataAtrasoRef != null) {
				biblioteca.relatorioEmprestimosEmAtraso(c.dataAtrasoRef);
			}

			for (String cpfRes : c.cpfsReserva) {
				try {
					biblioteca.reservarItem(cpfRes, c.codigoItem);
				} catch (EmprestimoException ignored) {
					// Reserva já existente ou item disponível
				}
			}
		}

		return new ResultadoSeed(itensAdicionados, usuariosAdicionados, emprestimosAdicionados);
	}

	public static ResultadoSeed inserirExemplosFaltantes()
			throws PersistenciaException, ValidacaoException, RegistroNaoEncontradoException, EmprestimoException {
		Biblioteca biblioteca = new Biblioteca(true);
		return carregarExemplosFaltantes(biblioteca);
	}

	private static boolean itemExiste(Biblioteca biblioteca, String codigo) throws ValidacaoException {
		try {
			biblioteca.buscarItemPorCodigo(codigo);
			return true;
		} catch (RegistroNaoEncontradoException e) {
			return false;
		}
	}

	private static boolean usuarioExiste(Biblioteca biblioteca, String cpf) throws ValidacaoException {
		try {
			biblioteca.buscarUsuarioPorCpf(cpf);
			return true;
		} catch (RegistroNaoEncontradoException e) {
			return false;
		}
	}

	private static boolean emprestimoExiste(Biblioteca biblioteca, String codigo) throws ValidacaoException {
		try {
			biblioteca.buscarEmprestimoPorCodigo(codigo);
			return true;
		} catch (RegistroNaoEncontradoException e) {
			return false;
		}
	}

	public static void main(String[] args) {
		try {
			ConexaoMySQL.inicializarBanco();
			ResultadoSeed res = inserirExemplosFaltantes();
			System.out.println("SeedDados concluído em 'biblioteca_bd': "
					+ res.getItensAdicionados() + " itens, "
					+ res.getUsuariosAdicionados() + " usuários e "
					+ res.getEmprestimosAdicionados() + " empréstimos novos adicionados.");
		} catch (Exception e) {
			System.err.println("Erro ao executar SeedDados: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
