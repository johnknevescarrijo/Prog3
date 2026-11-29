package service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Operador;
import model.PerfilOperador;
import persistence.OperadorDAO;
import util.Validador;

public class ServicoAutenticacao {

	private final Map<String, Operador> operadoresPorLogin;
	private final boolean usarPersistencia;
	private final OperadorDAO operadorDAO;

	public ServicoAutenticacao() throws ValidacaoException {
		this.operadoresPorLogin = new LinkedHashMap<String, Operador>();
		this.usarPersistencia = false;
		this.operadorDAO = null;
		garantirOperadoresPadrao();
	}

	public ServicoAutenticacao(boolean usarPersistencia) throws PersistenciaException, ValidacaoException {
		this.operadoresPorLogin = new LinkedHashMap<String, Operador>();
		this.usarPersistencia = usarPersistencia;
		this.operadorDAO = usarPersistencia ? new OperadorDAO() : null;
		if (usarPersistencia) {
			for (Operador op : operadorDAO.listarTodos()) {
				operadoresPorLogin.put(op.getLogin(), op);
			}
		}
		garantirOperadoresPadrao();
	}

	private void garantirOperadoresPadrao() throws ValidacaoException {
		if (!operadoresPorLogin.containsKey("admin")) {
			Operador admin = new Operador("admin", "Administrador do Sistema", "admin123",
					PerfilOperador.ADMINISTRADOR);
			registrarInterno(admin);
		}
		if (!operadoresPorLogin.containsKey("biblio")) {
			Operador biblio = new Operador("biblio", "Bibliotecário Padrão", "biblio123",
					PerfilOperador.BIBLIOTECARIO);
			registrarInterno(biblio);
		}
	}

	private void registrarInterno(Operador operador) {
		if (usarPersistencia) {
			try {
				operadorDAO.inserir(operador);
			} catch (PersistenciaException e) {
				throw new IllegalStateException("Erro ao persistir operador padrão: " + e.getMessage(), e);
			}
		}
		operadoresPorLogin.put(operador.getLogin(), operador);
	}

	public Operador autenticar(String login, String senha) throws ValidacaoException {
		Validador.validarTextoObrigatorio(login, "Login");
		Validador.validarTextoObrigatorio(senha, "Senha");

		String chave = login.trim().toLowerCase();
		Operador operador = operadoresPorLogin.get(chave);
		if (operador == null || !operador.verificarSenha(senha)) {
			throw new ValidacaoException("Login ou senha inválidos.");
		}
		return operador;
	}

	public Operador cadastrarOperador(Operador operadorLogado, String login, String nome, String senha,
			PerfilOperador perfil) throws ValidacaoException, PersistenciaException {
		exigirAdministrador(operadorLogado);
		Validador.validarTextoObrigatorio(login, "Login");
		String chave = login.trim().toLowerCase();
		if (operadoresPorLogin.containsKey(chave)) {
			throw new ValidacaoException("Já existe um operador cadastrado com o login: " + chave);
		}

		Operador novo = new Operador(chave, nome, senha, perfil);
		if (usarPersistencia) {
			operadorDAO.inserir(novo);
		}
		operadoresPorLogin.put(novo.getLogin(), novo);
		return novo;
	}

	public void excluirOperador(Operador operadorLogado, String login)
			throws ValidacaoException, PersistenciaException {
		exigirAdministrador(operadorLogado);
		Validador.validarTextoObrigatorio(login, "Login");
		String chave = login.trim().toLowerCase();

		Operador alvo = operadoresPorLogin.get(chave);
		if (alvo == null) {
			throw new ValidacaoException("Operador não encontrado: " + chave);
		}
		if (operadorLogado.getLogin().equals(chave)) {
			throw new ValidacaoException("Não é permitido excluir o próprio operador logado.");
		}
		if (alvo.isAdministrador()) {
			long qtdAdmins = operadoresPorLogin.values().stream()
					.filter(Operador::isAdministrador)
					.count();
			if (qtdAdmins <= 1) {
				throw new ValidacaoException("Não é permitido excluir o último administrador do sistema.");
			}
		}

		if (usarPersistencia) {
			operadorDAO.excluir(chave);
		}
		operadoresPorLogin.remove(chave);
	}

	public List<Operador> listarOperadores() {
		return new ArrayList<Operador>(operadoresPorLogin.values());
	}

	private void exigirAdministrador(Operador operadorLogado) throws ValidacaoException {
		if (operadorLogado == null || !operadorLogado.isAdministrador()) {
			throw new ValidacaoException("Acesso negado: operação restrita ao perfil Administrador.");
		}
	}
}
