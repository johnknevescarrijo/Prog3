package model;
import exception.ValidacaoException;

import util.Validador;

public class Professor extends Usuario{
	
	private String registroFuncional;
	private String departamento;
	
	
	public Professor(String cpf,String nome,String email,String rf,String dep) throws ValidacaoException {
		super(cpf,nome,email);
		setRegistroFuncional(rf);
		setDepartamento(dep);
	}
	
	//Geters
	
	public String getRegistroFuncional() {
		return registroFuncional;
	}
	
	public String getDepartamento() {
		return departamento;
	}
	
	//Seters
	
	public void setRegistroFuncional(String rf) throws ValidacaoException {
		Validador.validarTextoObrigatorio(rf,"Registro Funcional");
		this.registroFuncional = rf.trim();
	}
	
	public void setDepartamento(String dep)throws ValidacaoException {
		Validador.validarTextoObrigatorio(dep,"Departamento");
		this.departamento = dep.trim();
	}
	
	@Override
	public int getPrazoPadraoDias() {
		return 30;
		
	}
	
	@Override
	public int getLimiteEmprestimos() {
		return 5;
	}
	
	@Override
	public double getValorMultaDiaria() {
		return 1.00;
	}
	
	@Override
	public String getTipoUsuario() {
		return "Professor";
	}
	
	@Override
	public boolean correspondePesquisa(String termo) {
		if(super.correspondePesquisa(termo)) {
			return true;
		}
		String t = termo.toLowerCase().trim();
		return (registroFuncional != null && registroFuncional.toLowerCase().contains(t)) ||
				(departamento != null && departamento.toLowerCase().contains(t));
		
	}
	
	@Override
	public String toString() {
		return super.toString() + " | Registro Funcional: "  + registroFuncional 
				+ " | Departamento: " + departamento;
	}
	
}
