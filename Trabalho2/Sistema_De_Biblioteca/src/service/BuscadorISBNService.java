package service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.DadosLivroISBN;

public class BuscadorISBNService {

	private static final Duration TIMEOUT = Duration.ofSeconds(6);
	private static final List<String> ISBNS_EXEMPLO = Arrays.asList(
			"9780132350884", // Clean Code
			"9780134685991", // Effective Java
			"9780201633610", // Design Patterns
			"9780131103627"  // The C Programming Language
	);

	private static final Pattern PADRAO_ANO = Pattern.compile("(1[0-9]{3}|20[0-9]{2})");

	private final HttpClient httpClient;

	public BuscadorISBNService() {
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(TIMEOUT)
				.followRedirects(HttpClient.Redirect.NORMAL)
				.build();
	}

	public static String limparIsbn(String isbn) {
		if (isbn == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < isbn.length(); i++) {
			char c = Character.toUpperCase(isbn.charAt(i));
			if ((c >= '0' && c <= '9') || c == 'X') {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	public static boolean isIsbnValido(String isbn) {
		String limpo = limparIsbn(isbn);
		if (limpo.length() == 10) {
			return validarIsbn10(limpo);
		}
		if (limpo.length() == 13) {
			return validarIsbn13(limpo);
		}
		return false;
	}

	private static boolean validarIsbn10(String isbn10) {
		int soma = 0;
		for (int i = 0; i < 10; i++) {
			char c = isbn10.charAt(i);
			int valor;
			if (i == 9 && c == 'X') {
				valor = 10;
			} else if (c >= '0' && c <= '9') {
				valor = c - '0';
			} else {
				return false;
			}
			soma += valor * (10 - i);
		}
		return soma % 11 == 0;
	}

	private static boolean validarIsbn13(String isbn13) {
		int soma = 0;
		for (int i = 0; i < 13; i++) {
			char c = isbn13.charAt(i);
			if (c < '0' || c > '9') {
				return false;
			}
			int digito = c - '0';
			soma += (i % 2 == 0) ? digito : digito * 3;
		}
		return soma % 10 == 0;
	}

	public static List<String> listarIsbnsExemplo() {
		return ISBNS_EXEMPLO;
	}

	public static String simularLeituraCodigoBarras() {
		int indice = new Random().nextInt(ISBNS_EXEMPLO.size());
		return ISBNS_EXEMPLO.get(indice);
	}

	public DadosLivroISBN buscarPorIsbn(String isbn)
			throws ValidacaoException, RegistroNaoEncontradoException {
		String limpo = limparIsbn(isbn);
		if (!isIsbnValido(limpo)) {
			throw new ValidacaoException("ISBN inválido: '" + isbn + "'. Informe um ISBN-10 ou ISBN-13 válido.");
		}

		try {
			String urlOpenLibrary = "https://openlibrary.org/api/books?bibkeys=ISBN:" + limpo
					+ "&format=json&jscmd=data";
			String jsonOpen = executarGet(urlOpenLibrary);
			DadosLivroISBN dados = parseOpenLibraryJson(limpo, jsonOpen);
			if (dados != null) {
				return dados;
			}
		} catch (IOException | InterruptedException ex) {
			if (ex instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			// Continua para o fallback da Google Books API
		}

		try {
			String urlGoogle = "https://www.googleapis.com/books/v1/volumes?q=isbn:" + limpo;
			String jsonGoogle = executarGet(urlGoogle);
			DadosLivroISBN dados = parseGoogleBooksJson(limpo, jsonGoogle);
			if (dados != null) {
				return dados;
			}
		} catch (IOException | InterruptedException ex) {
			if (ex instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			throw new RegistroNaoEncontradoException(
					"Não foi possível consultar as APIs públicas (verifique a conexão): " + ex.getMessage());
		}

		throw new RegistroNaoEncontradoException("Nenhum livro encontrado nas APIs públicas para o ISBN: " + limpo);
	}

	private String executarGet(String url) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.timeout(TIMEOUT)
				.header("Accept", "application/json")
				.GET()
				.build();
		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() < 200 || response.statusCode() >= 300) {
			throw new IOException("HTTP " + response.statusCode());
		}
		return response.body();
	}

	public static DadosLivroISBN parseOpenLibraryJson(String isbn, String json) {
		if (json == null || json.trim().isEmpty() || "{}".equals(json.trim())) {
			return null;
		}
		String limpo = limparIsbn(isbn);
		String chave = "\"ISBN:" + limpo + "\"";
		if (!json.contains(chave)) {
			return null;
		}

		String titulo = extrairStringJson(json, "title");
		if (titulo == null || titulo.isEmpty()) {
			return null;
		}

		String autor = extrairPrimeiroNomeArrayObjeto(json, "authors");
		if (autor == null || autor.isEmpty()) {
			autor = "Autor não informado";
		}

		String categoria = extrairPrimeiroNomeArrayObjeto(json, "subjects");
		if (categoria == null || categoria.isEmpty()) {
			categoria = "Geral";
		}

		int ano = extrairAno(extrairStringJson(json, "publish_date"));
		int paginas = extrairInteiroJson(json, "number_of_pages");

		return new DadosLivroISBN(limpo, titulo, autor, categoria, ano, paginas, "Open Library");
	}

	public static DadosLivroISBN parseGoogleBooksJson(String isbn, String json) {
		if (json == null || json.trim().isEmpty() || !json.contains("\"items\"")) {
			return null;
		}
		String limpo = limparIsbn(isbn);
		String titulo = extrairStringJson(json, "title");
		if (titulo == null || titulo.isEmpty()) {
			return null;
		}

		String autor = extrairPrimeiroItemArrayString(json, "authors");
		if (autor == null || autor.isEmpty()) {
			autor = "Autor não informado";
		}

		String categoria = extrairPrimeiroItemArrayString(json, "categories");
		if (categoria == null || categoria.isEmpty()) {
			categoria = "Geral";
		}

		int ano = extrairAno(extrairStringJson(json, "publishedDate"));
		int paginas = extrairInteiroJson(json, "pageCount");

		return new DadosLivroISBN(limpo, titulo, autor, categoria, ano, paginas, "Google Books");
	}

	static String extrairStringJson(String json, String campo) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
		Matcher m = p.matcher(json);
		if (m.find()) {
			return decodificarJsonString(m.group(1));
		}
		return null;
	}

	static int extrairInteiroJson(String json, String campo) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*([0-9]+)");
		Matcher m = p.matcher(json);
		if (m.find()) {
			return Integer.parseInt(m.group(1));
		}
		return 0;
	}

	static String extrairPrimeiroItemArrayString(String json, String campo) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(campo) + "\"\\s*:\\s*\\[\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
		Matcher m = p.matcher(json);
		if (m.find()) {
			return decodificarJsonString(m.group(1));
		}
		return null;
	}

	static String extrairPrimeiroNomeArrayObjeto(String json, String campo) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(campo)
				+ "\"\\s*:\\s*\\[\\s*\\{[^\\}]*?\"name\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
		Matcher m = p.matcher(json);
		if (m.find()) {
			return decodificarJsonString(m.group(1));
		}
		return null;
	}

	static int extrairAno(String dataTexto) {
		if (dataTexto == null) {
			return 0;
		}
		Matcher m = PADRAO_ANO.matcher(dataTexto);
		if (m.find()) {
			return Integer.parseInt(m.group(1));
		}
		return 0;
	}

	static String decodificarJsonString(String raw) {
		if (raw == null) {
			return null;
		}
		StringBuilder sb = new StringBuilder(raw.length());
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (c == '\\' && i + 1 < raw.length()) {
				char prox = raw.charAt(i + 1);
				if (prox == '"' || prox == '\\' || prox == '/') {
					sb.append(prox);
					i++;
				} else if (prox == 'n') {
					sb.append('\n');
					i++;
				} else if (prox == 'r') {
					sb.append('\r');
					i++;
				} else if (prox == 't') {
					sb.append('\t');
					i++;
				} else if (prox == 'u' && i + 5 < raw.length()) {
					String hex = raw.substring(i + 2, i + 6);
					try {
						sb.append((char) Integer.parseInt(hex, 16));
						i += 5;
					} catch (NumberFormatException e) {
						sb.append(c);
					}
				} else {
					sb.append(c);
				}
			} else {
				sb.append(c);
			}
		}
		return sb.toString().trim();
	}
}
