package model;

public class DadosLivroISBN {

	private final String isbn;
	private final String titulo;
	private final String autor;
	private final String categoria;
	private final int anoPublicacao;
	private final int numeroPaginas;
	private final String fonte;

	public DadosLivroISBN(String isbn, String titulo, String autor, String categoria,
			int anoPublicacao, int numeroPaginas, String fonte) {
		this.isbn = isbn;
		this.titulo = titulo;
		this.autor = autor;
		this.categoria = categoria;
		this.anoPublicacao = anoPublicacao;
		this.numeroPaginas = numeroPaginas;
		this.fonte = fonte;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getAutor() {
		return autor;
	}

	public String getCategoria() {
		return categoria;
	}

	public int getAnoPublicacao() {
		return anoPublicacao;
	}

	public int getNumeroPaginas() {
		return numeroPaginas;
	}

	public String getFonte() {
		return fonte;
	}
}
