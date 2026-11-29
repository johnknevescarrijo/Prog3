package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import exception.EmprestimoException;
import exception.PersistenciaException;
import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.ItemAcervo;
import model.Livro;
import model.Usuario;
import service.Biblioteca;
import service.BuscadorISBNService;
import util.Validador;

class SeedDadosTest {

	@Test
	void deveValidarTodosOsItensEUsuariosDeExemploEIdempotencia()
			throws ValidacaoException, PersistenciaException, RegistroNaoEncontradoException, EmprestimoException {
		Biblioteca bib = new Biblioteca();
		SeedDados.ResultadoSeed primeiraCarga = SeedDados.carregarExemplosFaltantes(bib);

		long totalLivros = bib.listarItens().stream().filter(i -> i instanceof Livro).count();
		assertTrue(totalLivros >= 15, "Deve haver pelo menos 15 livros no seed");
		assertTrue(bib.listarItens().size() >= 22);
		assertTrue(bib.listarUsuarios().size() >= 8);
		assertTrue(bib.listarEmprestimos().size() >= 12);

		for (ItemAcervo item : bib.listarItens()) {
			if (item instanceof Livro) {
				Livro l = (Livro) item;
				assertTrue(BuscadorISBNService.isIsbnValido(l.getIsbn()),
						"ISBN inválido no seed: " + l.getIsbn());
			}
		}

		for (Usuario u : bib.listarUsuarios()) {
			assertTrue(Validador.isCpfValido(u.getCpf()), "CPF inválido no seed: " + u.getCpf());
			assertTrue(Validador.isEmailValido(u.getEmail()), "E-mail inválido no seed: " + u.getEmail());
		}

		Map<String, Long> porMes = bib.estatisticaEmprestimosPorMes();
		assertTrue(porMes.size() >= 4, "Deve haver empréstimos distribuídos em >= 4 meses");

		Map<String, Long> porCategoria = bib.estatisticaCategoriasMaisProcuradas();
		assertTrue(porCategoria.size() >= 4, "Deve haver empréstimos em >= 4 categorias");

		SeedDados.ResultadoSeed segundaCarga = SeedDados.carregarExemplosFaltantes(bib);
		assertEquals(0, segundaCarga.getItensAdicionados());
		assertEquals(0, segundaCarga.getUsuariosAdicionados());
		assertEquals(0, segundaCarga.getEmprestimosAdicionados());
		assertEquals(primeiraCarga.getItensAdicionados(), bib.listarItens().size());
	}
}
