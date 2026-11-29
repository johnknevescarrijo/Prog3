package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import exception.EmprestimoException;
import exception.PersistenciaException;
import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.Aluno;
import model.Livro;
import model.Professor;

class EstatisticasBibliotecaTest {

	@Test
	void deveRetornarMapasVaziosQuandoBibliotecaNaoPossuirEmprestimos() {
		Biblioteca bib = new Biblioteca();
		assertTrue(bib.estatisticaEmprestimosPorMes().isEmpty());
		assertTrue(bib.estatisticaCategoriasMaisProcuradas().isEmpty());
	}

	@Test
	void deveAgruparEmprestimosPorMesEmOrdemCronologicaIncluindoViradaDeAno()
			throws ValidacaoException, PersistenciaException, RegistroNaoEncontradoException, EmprestimoException {
		Biblioteca bib = new Biblioteca();
		Aluno a1 = new Aluno("11144477735", "Ana", "ana@uni.br", "2024001", "CC");
		Professor p1 = new Professor("12345678909", "Prof", "prof@uni.br", "RF1", "CC");
		Livro l1 = new Livro("L1", "Java", "Autor", "Programação", 2020, "111", 200);
		Livro l2 = new Livro("L2", "BD", "Autor", "Banco de Dados", 2021, "222", 250);
		Livro l3 = new Livro("L3", "ES", "Autor", "Engenharia", 2022, "333", 300);

		bib.cadastrarUsuario(a1);
		bib.cadastrarUsuario(p1);
		bib.cadastrarItem(l1);
		bib.cadastrarItem(l2);
		bib.cadastrarItem(l3);

		bib.registrarEmprestimo("E1", a1.getCpf(), "L1", "10/01/2027");
		bib.registrarEmprestimo("E2", a1.getCpf(), "L2", "15/12/2026");
		bib.registrarEmprestimo("E3", p1.getCpf(), "L3", "20/12/2026");

		Map<String, Long> porMes = bib.estatisticaEmprestimosPorMes();
		List<String> chaves = new ArrayList<String>(porMes.keySet());
		assertEquals(2, chaves.size());
		assertEquals("12/2026", chaves.get(0));
		assertEquals("01/2027", chaves.get(1));
		assertEquals(2L, porMes.get("12/2026"));
		assertEquals(1L, porMes.get("01/2027"));
	}

	@Test
	void deveAgruparCategoriasEmOrdemDecrescenteDeProcura()
			throws ValidacaoException, PersistenciaException, RegistroNaoEncontradoException, EmprestimoException {
		Biblioteca bib = new Biblioteca();
		Aluno a1 = new Aluno("11144477735", "Ana", "ana@uni.br", "2024001", "CC");
		Professor p1 = new Professor("12345678909", "Prof", "prof@uni.br", "RF1", "CC");
		Livro l1 = new Livro("L1", "Java 1", "Autor", "Programação", 2020, "111", 200);
		Livro l2 = new Livro("L2", "Java 2", "Autor", "Programação", 2021, "222", 250);
		Livro l3 = new Livro("L3", "Redes", "Autor", "Redes", 2022, "333", 300);

		bib.cadastrarUsuario(a1);
		bib.cadastrarUsuario(p1);
		bib.cadastrarItem(l1);
		bib.cadastrarItem(l2);
		bib.cadastrarItem(l3);

		bib.registrarEmprestimo("E1", a1.getCpf(), "L1", "01/11/2026");
		bib.registrarEmprestimo("E2", a1.getCpf(), "L2", "02/11/2026");
		bib.registrarEmprestimo("E3", p1.getCpf(), "L3", "03/11/2026");

		Map<String, Long> categorias = bib.estatisticaCategoriasMaisProcuradas();
		List<String> chaves = new ArrayList<String>(categorias.keySet());
		assertEquals("Programação", chaves.get(0));
		assertEquals(2L, categorias.get("Programação"));
		assertEquals("Redes", chaves.get(1));
		assertEquals(1L, categorias.get("Redes"));
	}
}
