package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
import model.StatusEmprestimo;
import model.Visitante;

class BibliotecaRegrasTest {

	private Biblioteca biblioteca;
	private Aluno aluno1;
	private Aluno aluno2;
	private Visitante visitante;
	private Livro livro1;
	private Livro livro2;
	private Revista revista1;

	@BeforeEach
	void setUp() throws ValidacaoException, PersistenciaException {
		biblioteca = new Biblioteca();
		aluno1 = new Aluno("11144477735", "Ana Clara", "ana@uni.br", "2024001", "Computação");
		aluno2 = new Aluno("52998224725", "Bruno Souza", "bruno@uni.br", "2024002", "Sistemas");
		visitante = new Visitante("98765432100", "Carla Dias", "carla@mail.com", "MG-123", "99999-1111");

		livro1 = new Livro("LIV-001", "Clean Code", "Robert Martin", "Engenharia", 2008, "978-0132350884", 464);
		livro2 = new Livro("LIV-002", "Java Efetivo", "Joshua Bloch", "Programação", 2018, "978-0134685991", 416);
		revista1 = new Revista("REV-001", "Java Magazine", "DevMedia", "Tecnologia", 2025, "Ed. 210", 8);

		biblioteca.cadastrarUsuario(aluno1);
		biblioteca.cadastrarUsuario(aluno2);
		biblioteca.cadastrarUsuario(visitante);
		biblioteca.cadastrarItem(livro1);
		biblioteca.cadastrarItem(livro2);
		biblioteca.cadastrarItem(revista1);
	}

	@Test
	void deveImpedirCadastroDeCodigoOuCpfDuplicado() throws ValidacaoException {
		Livro duplicado = new Livro("liv-001", "Outro", "Autor", "Cat", 2020, "123", 100);
		assertThrows(ValidacaoException.class, () -> biblioteca.cadastrarItem(duplicado));

		Professor cpfDuplicado = new Professor("111.444.777-35", "Outro", "outro@uni.br", "RF-1", "CC");
		assertThrows(ValidacaoException.class, () -> biblioteca.cadastrarUsuario(cpfDuplicado));
	}

	@Test
	void deveRegistrarEmprestimoEMarcarItemIndisponivel()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Emprestimo emp = biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-001", "20/11/2026");

		assertFalse(livro1.getDisponivel());
		assertEquals(StatusEmprestimo.ATIVO, emp.getStatus());
		assertEquals("04/12/2026", emp.getDataPrevistaDevolucao());
	}

	@Test
	void deveBloquearEmprestimoQuandoAtingirLimiteSimultaneo()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", visitante.getCpf(), "LIV-001", "20/11/2026");

		assertThrows(EmprestimoException.class,
				() -> biblioteca.registrarEmprestimo("EMP-002", visitante.getCpf(), "LIV-002", "20/11/2026"));
	}

	@Test
	void deveBloquearEmprestimoComMultaPendenteELiberarAposPagamento()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", visitante.getCpf(), "LIV-001", "01/11/2026");
		double multa = biblioteca.registrarDevolucao("EMP-001", "11/11/2026");

		assertEquals(9.0, multa, 0.001); // prazo visitante 7 dias -> vence 08/11 -> 3 dias * R$3,00
		assertTrue(visitante.temMultaPendente());

		assertThrows(EmprestimoException.class,
				() -> biblioteca.registrarEmprestimo("EMP-002", visitante.getCpf(), "LIV-002", "12/11/2026"));

		biblioteca.pagarMultaUsuario(visitante.getCpf(), 9.0);
		assertFalse(visitante.temMultaPendente());

		Emprestimo novo = biblioteca.registrarEmprestimo("EMP-002", visitante.getCpf(), "LIV-002", "12/11/2026");
		assertEquals("EMP-002", novo.getCodigo());
	}

	@Test
	void deveRespeitarOrdemFifoNaFilaDeEsperaEReserva()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-001", "10/11/2026");
		biblioteca.reservarItem(aluno2.getCpf(), "LIV-001");
		biblioteca.reservarItem(visitante.getCpf(), "LIV-001");

		biblioteca.registrarDevolucao("EMP-001", "15/11/2026");
		assertTrue(livro1.getDisponivel());

		// Visitante tenta furar a fila -> bloqueado
		assertThrows(EmprestimoException.class,
				() -> biblioteca.registrarEmprestimo("EMP-002", visitante.getCpf(), "LIV-001", "16/11/2026"));

		// Primeiro da fila (aluno2) consegue emprestar
		Emprestimo empFila = biblioteca.registrarEmprestimo("EMP-002", aluno2.getCpf(), "LIV-001", "16/11/2026");
		assertEquals(aluno2, empFila.getUsuario());
		assertEquals(1, livro1.getFilaDeEspera().size());
	}

	@Test
	void deveCalcularDevolucaoNoPrazoSemMultaEEmAtrasoComMulta()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-001", "01/11/2026");
		double multaZero = biblioteca.registrarDevolucao("EMP-001", "15/11/2026");
		assertEquals(0.0, multaZero, 0.001);
		assertFalse(aluno1.temMultaPendente());

		biblioteca.registrarEmprestimo("EMP-002", aluno1.getCpf(), "REV-001", "01/11/2026");
		double multaAtraso = biblioteca.registrarDevolucao("EMP-002", "10/11/2026"); // prazo revista aluno = 7 dias -> 08/11 -> 2 dias * 1,50
		assertEquals(3.0, multaAtraso, 0.001);
		assertEquals(3.0, aluno1.getMultasPendentes(), 0.001);
	}

	@Test
	void devePermitirAteDuasRenovacoesEBloquearTerceiraOuComReserva()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-001", "01/11/2026");
		biblioteca.renovarEmprestimo("EMP-001", "10/11/2026");
		biblioteca.renovarEmprestimo("EMP-001", "15/11/2026");

		Emprestimo emp = biblioteca.buscarEmprestimoPorCodigo("EMP-001");
		assertEquals(2, emp.getRenovacoes());

		assertThrows(EmprestimoException.class, () -> biblioteca.renovarEmprestimo("EMP-001", "20/11/2026"));

		biblioteca.registrarEmprestimo("EMP-002", aluno2.getCpf(), "LIV-002", "01/11/2026");
		biblioteca.reservarItem(visitante.getCpf(), "LIV-002");
		assertThrows(EmprestimoException.class, () -> biblioteca.renovarEmprestimo("EMP-002", "05/11/2026"));
	}

	@Test
	void deveImpedirExclusaoDeItemEmprestado()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-001", "20/11/2026");
		assertThrows(EmprestimoException.class, () -> biblioteca.excluirItem("LIV-001"));
	}

	@Test
	void deveExecutarPesquisasERelatoriosComStreamsCorretamente()
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		biblioteca.cadastrarItem(new Jornal("JOR-001", "Estadão", "Redação", "Notícias", 2026, "20/11/2026", "SP"));

		List<ItemAcervo> buscaItens = biblioteca.pesquisarItens("Clean");
		assertEquals(1, buscaItens.size());
		assertEquals("LIV-001", buscaItens.get(0).getCodigo());

		assertEquals(1, biblioteca.pesquisarUsuarios("Bruno").size());

		biblioteca.registrarEmprestimo("EMP-001", aluno1.getCpf(), "LIV-002", "01/11/2026");
		biblioteca.registrarDevolucao("EMP-001", "05/11/2026");
		biblioteca.registrarEmprestimo("EMP-002", aluno2.getCpf(), "LIV-002", "06/11/2026");
		biblioteca.registrarEmprestimo("EMP-003", aluno1.getCpf(), "LIV-001", "10/11/2026");

		List<Emprestimo> ativos = biblioteca.relatorioItensEmprestados();
		assertEquals(2, ativos.size());

		List<Emprestimo> historicoAna = biblioteca.relatorioHistoricoUsuario(aluno1.getCpf());
		assertEquals(2, historicoAna.size());

		List<ItemAcervo> maisEmprestados = biblioteca.relatorioItensMaisEmprestados();
		assertEquals("LIV-002", maisEmprestados.get(0).getCodigo());
		assertEquals(2, biblioteca.obterContagemEmprestimosPorItem().get("LIV-002"));
	}
}
