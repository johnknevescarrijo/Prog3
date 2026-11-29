package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Operador;
import model.PerfilOperador;

class ServicoAutenticacaoTest {

	private ServicoAutenticacao servico;
	private Operador admin;
	private Operador biblio;

	@BeforeEach
	void setUp() throws ValidacaoException {
		servico = new ServicoAutenticacao();
		admin = servico.autenticar("admin", "admin123");
		biblio = servico.autenticar("biblio", "biblio123");
	}

	@Test
	void deveAutenticarAdminEBiblioComSenhaHashSha256() {
		assertTrue(admin.isAdministrador());
		assertEquals(PerfilOperador.ADMINISTRADOR, admin.getPerfil());
		assertNotEquals("admin123", admin.getSenhaHash());
		assertEquals(64, admin.getSenhaHash().length());

		assertFalse(biblio.isAdministrador());
		assertEquals(PerfilOperador.BIBLIOTECARIO, biblio.getPerfil());
	}

	@Test
	void deveRejeitarSenhaIncorretaOuLoginInexistente() {
		assertThrows(ValidacaoException.class, () -> servico.autenticar("admin", "errada"));
		assertThrows(ValidacaoException.class, () -> servico.autenticar("naoexiste", "123"));
		assertThrows(ValidacaoException.class, () -> servico.autenticar("", "admin123"));
	}

	@Test
	void devePermitirAdministradorCadastrarEExcluirOutroOperador() throws ValidacaoException, PersistenciaException {
		Operador novo = servico.cadastrarOperador(admin, "maria", "Maria Silva", "senha123",
				PerfilOperador.BIBLIOTECARIO);
		assertEquals("maria", novo.getLogin());

		Operador autenticado = servico.autenticar("maria", "senha123");
		assertEquals("Maria Silva", autenticado.getNome());

		servico.excluirOperador(admin, "maria");
		assertThrows(ValidacaoException.class, () -> servico.autenticar("maria", "senha123"));
	}

	@Test
	void deveBloquearBibliotecarioDeGerenciarOperadores() {
		assertThrows(ValidacaoException.class,
				() -> servico.cadastrarOperador(biblio, "joao", "João", "123", PerfilOperador.BIBLIOTECARIO));
		assertThrows(ValidacaoException.class, () -> servico.excluirOperador(biblio, "admin"));
	}

	@Test
	void deveImpedirExclusaoDoProprioOperadorOuUltimoAdministrador()
			throws ValidacaoException, PersistenciaException {
		assertThrows(ValidacaoException.class, () -> servico.excluirOperador(admin, "admin"));

		Operador segundoAdmin = servico.cadastrarOperador(admin, "admin2", "Admin 2", "1234",
				PerfilOperador.ADMINISTRADOR);
		servico.excluirOperador(segundoAdmin, "admin");
		assertThrows(ValidacaoException.class, () -> servico.excluirOperador(segundoAdmin, "admin2"));
	}
}
