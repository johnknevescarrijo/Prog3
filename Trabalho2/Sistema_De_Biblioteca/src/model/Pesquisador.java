package model;

import exception.ValidacaoException;
import util.Validador;

public class Pesquisador extends Usuario {
	private String num_pesq;
	
	public Pesquisador(String cpf,String nome,String email,String matricula,String curso) throws ValidacaoException {
		super(cpf,nome,email);
		setPesquisadorNum(num_pesq);
		
	}
	
	@Override
	public int getPrazoPadraoDias() {
		return 14;
	}
	
	@Override
	public int getLimiteEmprestimos() {
		return 8;
	}
	
	@Override
	public double getValorMultaDiaria() {
		return 1.50;
	}
	
	@Override
	public String getTipoUsuario() {
		return "Aluno";
	}
	
	@Override
	public boolean correspondePesquisa(String termo) {
		if(super.correspondePesquisa(termo)) {
			return true;
		}
		String t = termo.toLowerCase().trim();
		
		return (num_pesq != null && num_pesq.toLowerCase().contains(t) );
		
	}
	
	public String getMatricula() {
		return num_pesq;
	}
	
	
	
	public void setPesquisadorNum(String matricula) throws ValidacaoException {
		Validador.validarTextoObrigatorio(matricula,"Matricula");
		this.num_pesq = matricula.trim();
	}
	
		
	@Override
	public String toString() {
		return super.toString() + " | Numero de Pesquisa: " + num_pesq ;
	}

}
