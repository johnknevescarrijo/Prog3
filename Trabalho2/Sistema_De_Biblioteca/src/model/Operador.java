package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import exception.ValidacaoException;
import util.Validador;

public class Operador {

	private String login;
	private String nome;
	private String senhaHash;
	private PerfilOperador perfil;

	private Operador() {
	}

	public Operador(String login, String nome, String senhaPura, PerfilOperador perfil) throws ValidacaoException {
		setLogin(login);
		setNome(nome);
		Validador.validarTextoObrigatorio(senhaPura, "Senha");
		this.senhaHash = gerarHashSha256(senhaPura);
		setPerfil(perfil);
	}

	public static Operador restaurarComHash(String login, String nome, String senhaHash, PerfilOperador perfil)
			throws ValidacaoException {
		Operador op = new Operador();
		op.setLogin(login);
		op.setNome(nome);
		Validador.validarTextoObrigatorio(senhaHash, "Hash da senha");
		op.senhaHash = senhaHash.trim();
		op.setPerfil(perfil);
		return op;
	}

	public static String gerarHashSha256(String texto) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(bytes.length * 2);
			for (byte b : bytes) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("Algoritmo SHA-256 indisponível na JVM.", e);
		}
	}

	public boolean verificarSenha(String senhaPura) {
		if (senhaPura == null || this.senhaHash == null) {
			return false;
		}
		return this.senhaHash.equalsIgnoreCase(gerarHashSha256(senhaPura));
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) throws ValidacaoException {
		Validador.validarTextoObrigatorio(login, "Login");
		this.login = login.trim().toLowerCase();
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) throws ValidacaoException {
		Validador.validarTextoObrigatorio(nome, "Nome");
		this.nome = nome.trim();
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public PerfilOperador getPerfil() {
		return perfil;
	}

	public void setPerfil(PerfilOperador perfil) throws ValidacaoException {
		if (perfil == null) {
			throw new ValidacaoException("O perfil do operador é obrigatório.");
		}
		this.perfil = perfil;
	}

	public boolean isAdministrador() {
		return this.perfil == PerfilOperador.ADMINISTRADOR;
	}
}
