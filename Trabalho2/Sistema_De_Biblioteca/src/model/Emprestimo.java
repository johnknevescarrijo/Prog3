package model;

import exception.EmprestimoException;
import exception.ValidacaoException;
import util.Validador;

public class Emprestimo implements Multavel, Pesquisavel {

	public static final int MAX_RENOVACOES = 2;

	private String codigo;
	private Usuario usuario;
	private ItemAcervo item;
	private String dataEmprestimo;
	private String dataPrevistaDevolucao;
	private String dataDevolucaoReal;
	private int renovacoes;
	private StatusEmprestimo status;
	private double multaGerada;

	private Emprestimo() {
	}

	public Emprestimo(String codigo, Usuario user, ItemAcervo item, String dataEmprestimo)
			throws ValidacaoException {
		Validador.validarTextoObrigatorio(codigo, "Código");
		if (user == null) {
			throw new ValidacaoException("O usuário do empréstimo é obrigatório.");
		}
		if (item == null) {
			throw new ValidacaoException("O item do empréstimo é obrigatório.");
		}
		Validador.validarData(dataEmprestimo);

		this.codigo = codigo.trim();
		this.usuario = user;
		this.item = item;
		this.dataEmprestimo = dataEmprestimo.trim();

		int prazoDias = item.calcularPrazoEmprestimo(user);
		this.dataPrevistaDevolucao = Validador.adicionarDias(this.dataEmprestimo, prazoDias);
		this.dataDevolucaoReal = null;
		this.renovacoes = 0;
		this.status = StatusEmprestimo.ATIVO;
		this.multaGerada = 0.0;
	}

	public static Emprestimo restaurarDoBanco(String codigo, Usuario user, ItemAcervo item,
			String dataEmprestimo, String dataPrevistaDevolucao, String dataDevolucaoReal,
			int renovacoes, StatusEmprestimo status, double multaGerada)
			throws ValidacaoException {
		Validador.validarTextoObrigatorio(codigo, "Código");
		if (user == null) {
			throw new ValidacaoException("O usuário do empréstimo é obrigatório.");
		}
		if (item == null) {
			throw new ValidacaoException("O item do empréstimo é obrigatório.");
		}
		Validador.validarData(dataEmprestimo);
		Validador.validarData(dataPrevistaDevolucao);
		if (dataDevolucaoReal != null && !dataDevolucaoReal.trim().isEmpty()) {
			Validador.validarData(dataDevolucaoReal);
		}
		if (renovacoes < 0) {
			throw new ValidacaoException("O número de renovações não pode ser negativo.");
		}
		if (status == null) {
			throw new ValidacaoException("O status do empréstimo é obrigatório.");
		}
		if (multaGerada < 0) {
			throw new ValidacaoException("A multa gerada não pode ser negativa.");
		}

		Emprestimo emp = new Emprestimo();
		emp.codigo = codigo.trim();
		emp.usuario = user;
		emp.item = item;
		emp.dataEmprestimo = dataEmprestimo.trim();
		emp.dataPrevistaDevolucao = dataPrevistaDevolucao.trim();
		emp.dataDevolucaoReal = (dataDevolucaoReal != null && !dataDevolucaoReal.trim().isEmpty())
				? dataDevolucaoReal.trim()
				: null;
		emp.renovacoes = renovacoes;
		emp.status = status;
		emp.multaGerada = multaGerada;
		return emp;
	}

	public int calcularDiasAtraso(String dataReferencia) throws ValidacaoException {
		int diferenca = Validador.calcularDiferencaDias(this.dataPrevistaDevolucao, dataReferencia);
		if (diferenca > 0) {
			return diferenca;
		}
		return 0;
	}

	@Override
	public double calcularMulta(int diasAtraso) {
		if (diasAtraso <= 0) {
			return 0.0;
		}
		return diasAtraso * this.usuario.getValorMultaDiaria();
	}

	public void atualizarStatus(String dataAtual) throws ValidacaoException {
		Validador.validarData(dataAtual);
		if (this.status == StatusEmprestimo.DEVOLVIDO) {
			return;
		}
		if (calcularDiasAtraso(dataAtual) > 0) {
			this.status = StatusEmprestimo.ATRASADO;
		} else {
			this.status = StatusEmprestimo.ATIVO;
		}
	}

	public void renovar(String dataAtual) throws ValidacaoException, EmprestimoException {
		Validador.validarData(dataAtual);
		if (this.status == StatusEmprestimo.DEVOLVIDO) {
			throw new EmprestimoException("Não é possível renovar um empréstimo já devolvido.");
		}
		if (Validador.calcularDiferencaDias(this.dataEmprestimo, dataAtual) < 0) {
			throw new EmprestimoException("A data de renovação não pode ser anterior à data do empréstimo.");
		}
		if (calcularDiasAtraso(dataAtual) > 0) {
			this.status = StatusEmprestimo.ATRASADO;
			throw new EmprestimoException("Não é possível renovar um empréstimo em atraso.");
		}
		if (this.renovacoes >= MAX_RENOVACOES) {
			throw new EmprestimoException(
					"Limite máximo de renovações (" + MAX_RENOVACOES + ") atingido.");
		}
		if (this.usuario.temMultaPendente()) {
			throw new EmprestimoException("Usuário possui multas pendentes e não pode renovar.");
		}
		if (this.item.temReserva()) {
			throw new EmprestimoException(
					"O item possui reservas na fila de espera e não pode ser renovado.");
		}

		int prazoDias = this.item.calcularPrazoEmprestimo(this.usuario);
		this.dataPrevistaDevolucao = Validador.adicionarDias(this.dataPrevistaDevolucao, prazoDias);
		this.renovacoes++;
		this.status = StatusEmprestimo.ATIVO;
	}

	public double registrarDevolucao(String dataDevolucao)
			throws ValidacaoException, EmprestimoException {
		Validador.validarData(dataDevolucao);
		if (this.status == StatusEmprestimo.DEVOLVIDO) {
			throw new EmprestimoException("Este empréstimo já foi devolvido.");
		}
		if (Validador.calcularDiferencaDias(this.dataEmprestimo, dataDevolucao) < 0) {
			throw new EmprestimoException("A data de devolução não pode ser anterior à data do empréstimo.");
		}

		int diasAtraso = calcularDiasAtraso(dataDevolucao);
		this.multaGerada = calcularMulta(diasAtraso);
		this.dataDevolucaoReal = dataDevolucao.trim();
		this.status = StatusEmprestimo.DEVOLVIDO;
		return this.multaGerada;
	}

	@Override
	public boolean correspondePesquisa(String termo) {
		if (termo == null || termo.trim().isEmpty()) {
			return true;
		}
		String t = termo.toLowerCase().trim();
		return (codigo != null && codigo.toLowerCase().contains(t))
				|| (usuario != null && usuario.correspondePesquisa(t))
				|| (item != null && item.correspondePesquisa(t))
				|| (status != null && status.name().toLowerCase().contains(t));
	}

	public String getCodigo() {
		return codigo;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public ItemAcervo getItem() {
		return item;
	}

	public String getDataEmprestimo() {
		return dataEmprestimo;
	}

	public String getDataPrevistaDevolucao() {
		return dataPrevistaDevolucao;
	}

	public String getDataDevolucaoReal() {
		return dataDevolucaoReal;
	}

	public int getRenovacoes() {
		return renovacoes;
	}

	public StatusEmprestimo getStatus() {
		return status;
	}

	public double getMultaGerada() {
		return multaGerada;
	}

	public boolean isAtivo() {
		return this.status != StatusEmprestimo.DEVOLVIDO;
	}

	@Override
	public String toString() {
		String devReal = (dataDevolucaoReal != null) ? dataDevolucaoReal : "-";
		return "Empréstimo [" + codigo + "] Status: " + status
				+ " | Usuário: " + (usuario != null ? usuario.getNome() + " (" + usuario.getCpf() + ")" : "-")
				+ " | Item: " + (item != null ? item.getTitulo() + " (" + item.getCodigo() + ")" : "-")
				+ " | Data: " + dataEmprestimo
				+ " | Previsão: " + dataPrevistaDevolucao
				+ " | Devolução: " + devReal
				+ " | Renovações: " + renovacoes + "/" + MAX_RENOVACOES
				+ " | Multa: R$" + multaGerada;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Emprestimo)) {
			return false;
		}
		Emprestimo outro = (Emprestimo) o;
		if (this.codigo == null || outro.codigo == null) {
			return false;
		}
		return this.codigo.equalsIgnoreCase(outro.codigo);
	}
}
