package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.DadosLivroISBN;

class BuscadorISBNServiceTest {

	@Test
	void deveLimparEValidarIsbn10EIsbn13() {
		assertEquals("9780132350884", BuscadorISBNService.limparIsbn("978-0-13-235088-4"));
		assertTrue(BuscadorISBNService.isIsbnValido("978-0-13-235088-4"));
		assertTrue(BuscadorISBNService.isIsbnValido("0-306-40615-2"));
		assertTrue(BuscadorISBNService.isIsbnValido("0-8044-2957-X"));

		assertFalse(BuscadorISBNService.isIsbnValido("9780132350885"));
		assertFalse(BuscadorISBNService.isIsbnValido("12345"));
	}

	@Test
	void deveSimularLeituraDeCodigoDeBarrasComIsbnValido() {
		String lido = BuscadorISBNService.simularLeituraCodigoBarras();
		assertNotNull(lido);
		assertTrue(BuscadorISBNService.isIsbnValido(lido));
		assertTrue(BuscadorISBNService.listarIsbnsExemplo().contains(lido));
	}

	@Test
	void deveFazerParsingDeJsonDaOpenLibrary() {
		String json = "{"
				+ "\"ISBN:9780132350884\": {"
				+ "  \"title\": \"Clean Code: A Handbook of Agile Software Craftsmanship\","
				+ "  \"authors\": [{\"name\": \"Robert C. Martin\"}],"
				+ "  \"subjects\": [{\"name\": \"Software engineering\"}],"
				+ "  \"publish_date\": \"Aug 01, 2008\","
				+ "  \"number_of_pages\": 464"
				+ "}"
				+ "}";

		DadosLivroISBN dados = BuscadorISBNService.parseOpenLibraryJson("978-0132350884", json);
		assertNotNull(dados);
		assertEquals("9780132350884", dados.getIsbn());
		assertEquals("Clean Code: A Handbook of Agile Software Craftsmanship", dados.getTitulo());
		assertEquals("Robert C. Martin", dados.getAutor());
		assertEquals("Software engineering", dados.getCategoria());
		assertEquals(2008, dados.getAnoPublicacao());
		assertEquals(464, dados.getNumeroPaginas());
		assertEquals("Open Library", dados.getFonte());

		assertNull(BuscadorISBNService.parseOpenLibraryJson("9780132350884", "{}"));
	}

	@Test
	void deveFazerParsingDeJsonDaGoogleBooksApiComEscapes() {
		String json = "{"
				+ "\"totalItems\": 1,"
				+ "\"items\": [{"
				+ "  \"volumeInfo\": {"
				+ "    \"title\": \"Programa\\u00e7\\u00e3o em \\\"Java\\\"\","
				+ "    \"authors\": [\"Joshua Bloch\"],"
				+ "    \"categories\": [\"Computers\"],"
				+ "    \"publishedDate\": \"2018-01-06\","
				+ "    \"pageCount\": 416"
				+ "  }"
				+ "}]"
				+ "}";

		DadosLivroISBN dados = BuscadorISBNService.parseGoogleBooksJson("9780134685991", json);
		assertNotNull(dados);
		assertEquals("9780134685991", dados.getIsbn());
		assertEquals("Programação em \"Java\"", dados.getTitulo());
		assertEquals("Joshua Bloch", dados.getAutor());
		assertEquals("Computers", dados.getCategoria());
		assertEquals(2018, dados.getAnoPublicacao());
		assertEquals(416, dados.getNumeroPaginas());
		assertEquals("Google Books", dados.getFonte());

		assertNull(BuscadorISBNService.parseGoogleBooksJson("9780134685991", "{\"totalItems\":0}"));
	}
}
