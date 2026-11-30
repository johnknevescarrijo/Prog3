package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import exception.EmprestimoException;
import exception.PersistenciaException;
import exception.RegistroNaoEncontradoException;
import exception.ValidacaoException;
import model.Emprestimo;
import model.ItemAcervo;
import model.StatusEmprestimo;
import model.Usuario;
import persistence.ConexaoMySQL;
import persistence.EmprestimoDAO;
import persistence.ItemAcervoDAO;
import persistence.SeedDados;
import persistence.UsuarioDAO;
import util.Validador;

public class Biblioteca {

	private List<ItemAcervo> acervo;
	private List<Usuario> usuarios;
	private List<Emprestimo> emprestimos;
	private Map<String, ItemAcervo> itensPorCodigo;
	private Map<String, Usuario> usuariosPorCpf;
	private Map<String, Emprestimo> emprestimosPorCodigo;
	private Map<String, Integer> contagemEmprestimosPorItem;
	private boolean usarPersistencia;
	private ItemAcervoDAO itemDAO;
	private UsuarioDAO usuarioDAO;
	private EmprestimoDAO emprestimoDAO;

	public Biblioteca() {
		inicializarEstruturas();
		this.usarPersistencia = false;
	}

	public Biblioteca(boolean usarPersistencia) throws PersistenciaException, ValidacaoException {
		inicializarEstruturas();
		this.usarPersistencia = usarPersistencia;
		if (usarPersistencia) {
			this.itemDAO = new ItemAcervoDAO();
			this.usuarioDAO = new UsuarioDAO();
			this.emprestimoDAO = new EmprestimoDAO();
			carregarDadosDoBanco();
		}
	}

	public boolean isUsarPersistencia() {
		return usarPersistencia;
	}

	private void inicializarEstruturas() {
		this.acervo = new ArrayList<ItemAcervo>();
		this.usuarios = new ArrayList<Usuario>();
		this.emprestimos = new ArrayList<Emprestimo>();
		this.itensPorCodigo = new HashMap<String, ItemAcervo>();
		this.usuariosPorCpf = new HashMap<String, Usuario>();
		this.emprestimosPorCodigo = new HashMap<String, Emprestimo>();
		this.contagemEmprestimosPorItem = new HashMap<String, Integer>();
	}

	private void carregarDadosDoBanco() throws PersistenciaException {
		ConexaoMySQL.inicializarBanco();
		try {
			SeedDados.popularSeVazio();
		} catch (ValidacaoException e) {
			throw new PersistenciaException("Erro ao popular dados iniciais no banco: " + e.getMessage(), e);
		} catch (EmprestimoException e) {
			throw new PersistenciaException("Erro ao popular dados iniciais no banco: " + e.getMessage(), e);
		} catch (RegistroNaoEncontradoException e) {
			throw new PersistenciaException("Erro ao popular dados iniciais no banco: " + e.getMessage(), e);
		}

		List<Usuario> usuariosBanco = this.usuarioDAO.listarTodos();
		for (Usuario u : usuariosBanco) {
			this.usuarios.add(u);
			this.usuariosPorCpf.put(Validador.limparCpf(u.getCpf()), u);
		}

		List<ItemAcervo> itensBanco = this.itemDAO.listarTodos();
		for (ItemAcervo item : itensBanco) {
			this.acervo.add(item);
			this.itensPorCodigo.put(normalizarChave(item.getCodigo()), item);
			this.contagemEmprestimosPorItem.put(item.getCodigo(), 0);
		}

		List<Emprestimo> emprestimosBanco = this.emprestimoDAO.listarTodos(this.usuariosPorCpf, this.itensPorCodigo);
		for (Emprestimo emp : emprestimosBanco) {
			this.emprestimos.add(emp);
			this.emprestimosPorCodigo.put(normalizarChave(emp.getCodigo()), emp);
			int contagemAtual = obterContagemItem(emp.getItem());
			this.contagemEmprestimosPorItem.put(emp.getItem().getCodigo(), contagemAtual + 1);
		}
	}

	private String normalizarChave(String chave) {
		if (chave == null) {
			return "";
		}
		return chave.trim().toLowerCase();
	}

	private int obterContagemItem(ItemAcervo item) {
		if (item == null) {
			return 0;
		}
		Integer qtd = this.contagemEmprestimosPorItem.get(item.getCodigo());
		return (qtd != null) ? qtd.intValue() : 0;
	}

	// =========================================================================
	// RF01 - Gestão do Acervo
	// =========================================================================

	// RF01 - Cadastrar item do acervo
	public void cadastrarItem(ItemAcervo item) throws ValidacaoException, PersistenciaException {
		if (item == null) {
			throw new ValidacaoException("O item do acervo não pode ser nulo.");
		}
		Validador.validarTextoObrigatorio(item.getCodigo(), "Código");
		String chave = normalizarChave(item.getCodigo());
		if (this.itensPorCodigo.containsKey(chave)) {
			throw new ValidacaoException("Já existe um item cadastrado com o código: " + item.getCodigo());
		}

		if (this.usarPersistencia) {
			this.itemDAO.inserir(item);
		}
		this.acervo.add(item);
		this.itensPorCodigo.put(chave, item);
		this.contagemEmprestimosPorItem.put(item.getCodigo(), 0);
	}

	// RF01 - Buscar item por código
	public ItemAcervo buscarItemPorCodigo(String codigo)
			throws ValidacaoException, RegistroNaoEncontradoException {
		Validador.validarTextoObrigatorio(codigo, "Código");
		ItemAcervo item = this.itensPorCodigo.get(normalizarChave(codigo));
		if (item == null) {
			throw new RegistroNaoEncontradoException("Item não encontrado para o código: " + codigo.trim());
		}
		return item;
	}

	// RF01 - Editar item do acervo
	public void editarItem(ItemAcervo itemAtualizado)
			throws ValidacaoException, RegistroNaoEncontradoException, PersistenciaException {
		if (itemAtualizado == null) {
			throw new ValidacaoException("O item atualizado não pode ser nulo.");
		}
		Validador.validarTextoObrigatorio(itemAtualizado.getCodigo(), "Código");
		String chave = normalizarChave(itemAtualizado.getCodigo());
		ItemAcervo existente = this.itensPorCodigo.get(chave);
		if (existente == null) {
			throw new RegistroNaoEncontradoException(
					"Item não encontrado para o código: " + itemAtualizado.getCodigo());
		}

		if (this.usarPersistencia) {
			this.itemDAO.atualizar(itemAtualizado);
		}

		for (int i = 0; i < this.acervo.size(); i++) {
			if (this.acervo.get(i) == existente) {
				this.acervo.set(i, itemAtualizado);
				break;
			}
		}
		this.itensPorCodigo.put(chave, itemAtualizado);

		if (!existente.getCodigo().equals(itemAtualizado.getCodigo())) {
			int contagem = obterContagemItem(existente);
			this.contagemEmprestimosPorItem.remove(existente.getCodigo());
			this.contagemEmprestimosPorItem.put(itemAtualizado.getCodigo(), contagem);
		}
	}

	// RF01 - Editar dados básicos do item
	public void editarItemDadosBasicos(String codigo, String titulo, String autor,
			String categoria, int anoPublicacao)
			throws ValidacaoException, RegistroNaoEncontradoException, PersistenciaException {
		ItemAcervo item = buscarItemPorCodigo(codigo);

		Validador.validarTextoObrigatorio(titulo, "Título");
		Validador.validarTextoObrigatorio(autor, "Autor");
		Validador.validarTextoObrigatorio(categoria, "Categoria");
		Validador.validarAnoPublicacao(anoPublicacao);

		item.setTitulo(titulo);
		item.setAutor(autor);
		item.setCategoria(categoria);
		item.setAnoPublicacao(anoPublicacao);

		if (this.usarPersistencia) {
			this.itemDAO.atualizar(item);
		}
	}

	// RF01 - Listar itens do acervo
	public List<ItemAcervo> listarItens() {
		return new ArrayList<ItemAcervo>(this.acervo);
	}

	// RF01 - Pesquisar itens por título, autor, categoria ou código
	public List<ItemAcervo> pesquisarItens(String termo) {
		return this.acervo.stream()
				.filter(item -> item.correspondePesquisa(termo))
				.collect(Collectors.toList());
	}

	// RF01 - Excluir item do acervo
	public void excluirItem(String codigo)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		ItemAcervo item = buscarItemPorCodigo(codigo);

		boolean possuiEmprestimoAtivo = this.emprestimos.stream()
				.anyMatch(emp -> emp.isAtivo() && emp.getItem().equals(item));
		if (possuiEmprestimoAtivo) {
			throw new EmprestimoException(
					"Não é possível excluir o item '" + item.getCodigo()
							+ "' pois possui empréstimo ativo.");
		}

		if (this.usarPersistencia) {
			this.itemDAO.excluir(item.getCodigo());
		}

		Iterator<ItemAcervo> it = this.acervo.iterator();
		while (it.hasNext()) {
			if (it.next() == item) {
				it.remove();
				break;
			}
		}
		this.itensPorCodigo.remove(normalizarChave(item.getCodigo()));
		this.contagemEmprestimosPorItem.remove(item.getCodigo());
	}

	// =========================================================================
	// RF02 - Gestão de Usuários
	// =========================================================================

	// RF02 - Cadastrar usuário
	public void cadastrarUsuario(Usuario usuario) throws ValidacaoException, PersistenciaException {
		if (usuario == null) {
			throw new ValidacaoException("O usuário não pode ser nulo.");
		}
		String cpfLimpo = Validador.limparCpf(usuario.getCpf());
		Validador.validarCpf(cpfLimpo);
		if (this.usuariosPorCpf.containsKey(cpfLimpo)) {
			throw new ValidacaoException("Já existe um usuário cadastrado com o CPF: " + cpfLimpo);
		}

		if (this.usarPersistencia) {
			this.usuarioDAO.inserir(usuario);
		}
		this.usuarios.add(usuario);
		this.usuariosPorCpf.put(cpfLimpo, usuario);
	}

	public Usuario buscarUsuarioPorCpf(String cpf)
			throws ValidacaoException, RegistroNaoEncontradoException {
		String cpfLimpo = Validador.limparCpf(cpf);
		Validador.validarCpf(cpfLimpo);
		Usuario usuario = this.usuariosPorCpf.get(cpfLimpo);
		if (usuario == null) {
			throw new RegistroNaoEncontradoException("Usuário não encontrado para o CPF: " + cpfLimpo);
		}
		return usuario;
	}

	// RF02 - Editar usuário
	public void editarUsuario(Usuario usuarioAtualizado)
			throws ValidacaoException, RegistroNaoEncontradoException, PersistenciaException {
		if (usuarioAtualizado == null) {
			throw new ValidacaoException("O usuário atualizado não pode ser nulo.");
		}
		String cpfLimpo = Validador.limparCpf(usuarioAtualizado.getCpf());
		Validador.validarCpf(cpfLimpo);
		Usuario existente = this.usuariosPorCpf.get(cpfLimpo);
		if (existente == null) {
			throw new RegistroNaoEncontradoException("Usuário não encontrado para o CPF: " + cpfLimpo);
		}

		if (this.usarPersistencia) {
			this.usuarioDAO.atualizar(usuarioAtualizado);
		}

		for (int i = 0; i < this.usuarios.size(); i++) {
			if (this.usuarios.get(i) == existente) {
				this.usuarios.set(i, usuarioAtualizado);
				break;
			}
		}
		this.usuariosPorCpf.put(cpfLimpo, usuarioAtualizado);
	}

	// RF02 - Editar dados básicos do usuário
	public void editarUsuarioDadosBasicos(String cpf, String nome, String email)
			throws ValidacaoException, RegistroNaoEncontradoException, PersistenciaException {
		Usuario usuario = buscarUsuarioPorCpf(cpf);

		Validador.validarTextoObrigatorio(nome, "Nome");
		Validador.validarEmail(email);

		usuario.setNome(nome);
		usuario.setEmail(email);

		if (this.usarPersistencia) {
			this.usuarioDAO.atualizar(usuario);
		}
	}

	// RF02 - Listar usuários
	public List<Usuario> listarUsuarios() {
		return new ArrayList<Usuario>(this.usuarios);
	}

	public List<Usuario> pesquisarUsuarios(String termo) {
		return this.usuarios.stream()
				.filter(usuario -> usuario.correspondePesquisa(termo))
				.collect(Collectors.toList());
	}

	// RF02 - Excluir usuário
	public void excluirUsuario(String cpf)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Usuario usuario = buscarUsuarioPorCpf(cpf);

		if (contarEmprestimosAtivosDoUsuario(usuario.getCpf()) > 0) {
			throw new EmprestimoException(
					"Não é possível excluir o usuário pois possui empréstimo ativo.");
		}
		if (usuario.temMultaPendente()) {
			throw new EmprestimoException(
					"Não é possível excluir o usuário pois possui multa pendente.");
		}

		if (this.usarPersistencia) {
			this.usuarioDAO.excluir(usuario.getCpf());
		}

		Iterator<Usuario> it = this.usuarios.iterator();
		while (it.hasNext()) {
			if (it.next() == usuario) {
				it.remove();
				break;
			}
		}
		this.usuariosPorCpf.remove(usuario.getCpf());
	}

	public void pagarMultaUsuario(String cpf, double valor)
			throws ValidacaoException, RegistroNaoEncontradoException, PersistenciaException {
		Usuario usuario = buscarUsuarioPorCpf(cpf);
		usuario.pagarMulta(valor);
		if (this.usarPersistencia) {
			this.usuarioDAO.atualizar(usuario);
		}
	}

	public int contarEmprestimosAtivosDoUsuario(String cpf) {
		String cpfLimpo = Validador.limparCpf(cpf);
		return (int) this.emprestimos.stream()
				.filter(emp -> emp.isAtivo() && emp.getUsuario().getCpf().equals(cpfLimpo))
				.count();
	}

	// =========================================================================
	// RF03 - Registrar Empréstimo
	// =========================================================================

	// RF03 - Registrar empréstimo (disponibilidade, limite e multas)
	public Emprestimo registrarEmprestimo(String codigoEmprestimo, String cpfUsuario,
			String codigoItem, String dataEmprestimo)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Validador.validarTextoObrigatorio(codigoEmprestimo, "Código do empréstimo");
		String chaveEmp = normalizarChave(codigoEmprestimo);
		if (this.emprestimosPorCodigo.containsKey(chaveEmp)) {
			throw new ValidacaoException(
					"Já existe um empréstimo registrado com o código: " + codigoEmprestimo.trim());
		}

		Usuario usuario = buscarUsuarioPorCpf(cpfUsuario);
		ItemAcervo item = buscarItemPorCodigo(codigoItem);

		if (!item.getDisponivel()) {
			throw new EmprestimoException(
					"O item '" + item.getCodigo() + "' não está disponível para empréstimo.");
		}
		if (usuario.temMultaPendente()) {
			throw new EmprestimoException(
					"O usuário possui multas pendentes e não pode realizar novos empréstimos.");
		}
		if (contarEmprestimosAtivosDoUsuario(usuario.getCpf()) >= usuario.getLimiteEmprestimos()) {
			throw new EmprestimoException(
					"O usuário atingiu o limite máximo de empréstimos simultâneos ("
							+ usuario.getLimiteEmprestimos() + ").");
		}
		Validador.validarData(dataEmprestimo);

		boolean reservaConsumida = false;
		if (item.temReserva()) {
			Usuario primeiro = item.proximoDaFila();
			if (!primeiro.equals(usuario)) {
				List<Usuario> restante = new ArrayList<Usuario>();
				while (item.temReserva()) {
					restante.add(item.proximoDaFila());
				}
				item.adicionarReserva(primeiro);
				for (Usuario u : restante) {
					item.adicionarReserva(u);
				}
				throw new EmprestimoException(
						"O item está reservado para outro usuário na fila de espera.");
			}
			reservaConsumida = true;
		}

		Emprestimo emprestimo = new Emprestimo(codigoEmprestimo, usuario, item, dataEmprestimo);
		item.setDisponivel(false);
		if (this.usarPersistencia) {
			if (reservaConsumida) {
				this.itemDAO.removerReserva(item.getCodigo(), usuario.getCpf());
			}
			this.itemDAO.atualizar(item);
			this.emprestimoDAO.inserir(emprestimo);
		}
		this.emprestimos.add(emprestimo);
		this.emprestimosPorCodigo.put(chaveEmp, emprestimo);

		int contagemAtual = obterContagemItem(item);
		this.contagemEmprestimosPorItem.put(item.getCodigo(), contagemAtual + 1);

		return emprestimo;
	}

	// =========================================================================
	// RF04 - Registrar Devolução
	// =========================================================================

	// RF04 - Registrar devolução e calcular multa por atraso
	public double registrarDevolucao(String codigoEmprestimo, String dataDevolucao)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Emprestimo emprestimo = buscarEmprestimoPorCodigo(codigoEmprestimo);
		double multaGerada = emprestimo.registrarDevolucao(dataDevolucao);
		if (multaGerada > 0) {
			emprestimo.getUsuario().adicionarMulta(multaGerada);
		}
		emprestimo.getItem().setDisponivel(true);
		if (this.usarPersistencia) {
			this.emprestimoDAO.atualizar(emprestimo);
			this.itemDAO.atualizar(emprestimo.getItem());
			if (multaGerada > 0) {
				this.usuarioDAO.atualizar(emprestimo.getUsuario());
			}
		}
		return multaGerada;
	}

	// =========================================================================
	// RF05 - Renovar Empréstimo
	// =========================================================================

	// RF05 - Renovar empréstimo (até 2 vezes, sem reserva)
	public void renovarEmprestimo(String codigoEmprestimo, String dataAtual)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Emprestimo emprestimo = buscarEmprestimoPorCodigo(codigoEmprestimo);
		try {
			emprestimo.renovar(dataAtual);
			if (this.usarPersistencia) {
				this.emprestimoDAO.atualizar(emprestimo);
			}
		} catch (EmprestimoException e) {
			if (this.usarPersistencia && emprestimo.getStatus() == StatusEmprestimo.ATRASADO) {
				this.emprestimoDAO.atualizar(emprestimo);
			}
			throw e;
		}
	}

	// =========================================================================
	// RF06 - Gestão de Reservas
	// =========================================================================

	// RF06 - Reservar item emprestado em fila de espera
	public void reservarItem(String cpfUsuario, String codigoItem)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Usuario usuario = buscarUsuarioPorCpf(cpfUsuario);
		ItemAcervo item = buscarItemPorCodigo(codigoItem);

		if (item.getDisponivel()) {
			throw new EmprestimoException(
					"O item '" + item.getCodigo() + "' está disponível e não pode ser reservado.");
		}
		if (usuario.temMultaPendente()) {
			throw new EmprestimoException(
					"Usuário possui multas pendentes e não pode realizar reservas.");
		}

		for (Emprestimo emp : this.emprestimos) {
			if (emp.isAtivo() && emp.getUsuario().equals(usuario) && emp.getItem().equals(item)) {
				throw new EmprestimoException(
						"O usuário já está com este item emprestado atualmente.");
			}
		}

		if (!item.adicionarReserva(usuario)) {
			throw new EmprestimoException(
					"O usuário já está na fila de reserva deste item.");
		}
		if (this.usarPersistencia) {
			this.itemDAO.adicionarReserva(item.getCodigo(), usuario.getCpf());
		}
	}

	// RF06 - Cancelar reserva na fila de espera
	public void cancelarReserva(String cpfUsuario, String codigoItem)
			throws ValidacaoException, RegistroNaoEncontradoException, EmprestimoException, PersistenciaException {
		Usuario usuario = buscarUsuarioPorCpf(cpfUsuario);
		ItemAcervo item = buscarItemPorCodigo(codigoItem);

		if (!item.removerReserva(usuario)) {
			throw new EmprestimoException(
					"O usuário não possui reserva ativa para este item.");
		}
		if (this.usarPersistencia) {
			this.itemDAO.removerReserva(item.getCodigo(), usuario.getCpf());
		}
	}

	// =========================================================================
	// RF07 - Relatórios e Consultas
	// =========================================================================

	public List<Emprestimo> listarEmprestimos() {
		return new ArrayList<Emprestimo>(this.emprestimos);
	}

	public Emprestimo buscarEmprestimoPorCodigo(String codigo)
			throws ValidacaoException, RegistroNaoEncontradoException {
		Validador.validarTextoObrigatorio(codigo, "Código do empréstimo");
		Emprestimo emprestimo = this.emprestimosPorCodigo.get(normalizarChave(codigo));
		if (emprestimo == null) {
			throw new RegistroNaoEncontradoException(
					"Empréstimo não encontrado para o código: " + codigo.trim());
		}
		return emprestimo;
	}

	public List<Emprestimo> pesquisarEmprestimos(String termo) {
		return this.emprestimos.stream()
				.filter(emp -> emp.correspondePesquisa(termo))
				.collect(Collectors.toList());
	}

	// RF07 - Relatório de itens emprestados
	public List<Emprestimo> relatorioItensEmprestados() {
		return this.emprestimos.stream()
				.filter(Emprestimo::isAtivo)
				.collect(Collectors.toList());
	}

	// RF07 - Relatório de empréstimos em atraso
	public List<Emprestimo> relatorioEmprestimosEmAtraso(String dataReferencia)
			throws ValidacaoException, PersistenciaException {
		Validador.validarData(dataReferencia);
		List<Emprestimo> atrasados = new ArrayList<Emprestimo>();
		for (Emprestimo emp : this.emprestimos) {
			StatusEmprestimo statusAnterior = emp.getStatus();
			emp.atualizarStatus(dataReferencia);
			if (this.usarPersistencia && emp.getStatus() != statusAnterior) {
				this.emprestimoDAO.atualizar(emp);
			}
			if (emp.getStatus() == StatusEmprestimo.ATRASADO) {
				atrasados.add(emp);
			}
		}
		return atrasados;
	}

	// RF07 - Relatório de histórico por usuário
	public List<Emprestimo> relatorioHistoricoUsuario(String cpf)
			throws ValidacaoException, RegistroNaoEncontradoException {
		Usuario usuario = buscarUsuarioPorCpf(cpf);
		return this.emprestimos.stream()
				.filter(emp -> emp.getUsuario().equals(usuario))
				.collect(Collectors.toList());
	}

	public Map<String, Integer> obterContagemEmprestimosPorItem() {
		return new HashMap<String, Integer>(this.contagemEmprestimosPorItem);
	}

	// RF07 - Relatório de itens mais emprestados
	public List<ItemAcervo> relatorioItensMaisEmprestados() {
		return this.acervo.stream()
				.sorted(Comparator.comparingInt(this::obterContagemItem).reversed())
				.collect(Collectors.toList());
	}

	public Map<String, Long> estatisticaEmprestimosPorMes() {
		Map<String, Long> agrupado = this.emprestimos.stream()
				.filter(emp -> emp.getDataEmprestimo() != null && emp.getDataEmprestimo().length() == 10)
				.collect(Collectors.groupingBy(
						emp -> emp.getDataEmprestimo().substring(3),
						Collectors.counting()));

		return agrupado.entrySet().stream()
				.sorted(Comparator.comparingInt(entry -> chaveMesParaOrdenacao(entry.getKey())))
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> a,
						LinkedHashMap::new));
	}

	private int chaveMesParaOrdenacao(String mesAno) {
		int mes = Integer.parseInt(mesAno.substring(0, 2));
		int ano = Integer.parseInt(mesAno.substring(3, 7));
		return ano * 100 + mes;
	}

	public Map<String, Long> estatisticaCategoriasMaisProcuradas() {
		Map<String, Long> agrupado = this.emprestimos.stream()
				.filter(emp -> emp.getItem() != null && emp.getItem().getCategoria() != null)
				.collect(Collectors.groupingBy(
						emp -> emp.getItem().getCategoria(),
						Collectors.counting()));

		return agrupado.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
						.thenComparing(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER)))
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> a,
						LinkedHashMap::new));
	}
}
