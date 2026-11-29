package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import exception.ValidacaoException;

class ModelRegrasTest {

	@Test
	void deveAplicarPolimorfismoDePrazoLimitesEMultaNosUsuarios() throws ValidacaoException {
		Usuario aluno = new Aluno("11144477735", "Ana", "ana@uni.br", "2024001", "Computação");
		Usuario professor = new Professor("12345678909", "Ricardo", "ric@uni.br", "RF-10", "Computação");
		Usuario visitante = new Visitante("98765432100", "Carla", "carla@mail.com", "MG-123", "99999-0000");

		assertEquals(14, aluno.getPrazoPadraoDias());
		assertEquals(3, aluno.getLimiteEmprestimos());
		assertEquals(1.50, aluno.getValorMultaDiaria(), 0.001);

		assertEquals(30, professor.getPrazoPadraoDias());
		assertEquals(5, professor.getLimiteEmprestimos());
		assertEquals(1.00, professor.getValorMultaDiaria(), 0.001);

		assertEquals(7, visitante.getPrazoPadraoDias());
		assertEquals(1, visitante.getLimiteEmprestimos());
		assertEquals(3.00, visitante.getValorMultaDiaria(), 0.001);
	}

	@Test
	void deveCalcularPrazoPolimorficoPorTipoDeItemAcervo() throws ValidacaoException {
		Usuario aluno = new Aluno("11144477735", "Ana", "ana@uni.br", "2024001", "Computação");
		Usuario professor = new Professor("12345678909", "Ricardo", "ric@uni.br", "RF-10", "Computação");

		ItemAcervo livro = new Livro("LIV-1", "Clean Code", "Robert Martin", "ES", 2008, "978-0132350884", 464);
		ItemAcervo revista = new Revista("REV-1", "Java Mag", "DevMedia", "Tech", 2025, "Ed. 210", 8);
		ItemAcervo jornal = new Jornal("JOR-1", "Folha", "Redação", "Notícias", 2026, "20/11/2026", "São Paulo");
		ItemAcervo teseMestrado = new Tese("TES-1", "IA", "João", "IA", 2024, "UFMG", "Prof. X", "Mestrado");
		ItemAcervo teseDoutorado = new Tese("TES-2", "OO", "Maria", "CC", 2024, "UFMG", "Prof. Y", "Doutorado");

		assertEquals(14, livro.calcularPrazoEmprestimo(aluno));
		assertEquals(7, revista.calcularPrazoEmprestimo(aluno));
		assertEquals(3, jornal.calcularPrazoEmprestimo(aluno));
		assertEquals(17, teseMestrado.calcularPrazoEmprestimo(aluno));
		assertEquals(37, teseDoutorado.calcularPrazoEmprestimo(professor));
	}

	@Test
	void deveCalcularMultaViaInterfaceMultavel() throws ValidacaoException {
		Usuario visitante = new Visitante("98765432100", "Carla", "carla@mail.com", "MG-123", "99999-0000");
		ItemAcervo livro = new Livro("LIV-1", "Clean Code", "Robert Martin", "ES", 2008, "978-0132350884", 464);
		Multavel emprestimo = new Emprestimo("EMP-1", visitante, livro, "01/11/2026");

		assertEquals(0.0, emprestimo.calcularMulta(0), 0.001);
		assertEquals(0.0, emprestimo.calcularMulta(-2), 0.001);
		assertEquals(15.0, emprestimo.calcularMulta(5), 0.001);
	}
}
