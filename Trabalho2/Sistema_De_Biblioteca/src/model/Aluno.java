package model;
import exception.ValidacaoException;
import util.Validador;

public class Aluno extends Usuario {
	
	private String matricula;
	private String curso;
	
	public Aluno(String cpf,String nome,String email,String matricula,String curso) throws ValidacaoException {
		super(cpf,nome,email);
		setMatricula(matricula);
		setCurso(curso);
	}
	
	@Override
	public int getPrazoPadraoDias() {
		return 14;
	}
	
	@Override
	public int getLimiteEmprestimos() {
		return 3;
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
		
		return (matricula != null && matricula.toLowerCase().contains(t) ) ||
				(curso != null && curso.toLowerCase().contains(t));
		
	}
	
	public String getMatricula() {
		return matricula;
	}
	
	public String getCurso() {
		return curso;
	}
	
	public void setMatricula(String matricula) throws ValidacaoException {
		Validador.validarTextoObrigatorio(matricula,"Matricula");
		this.matricula = matricula.trim();
	}
	
	public void setCurso(String curso) throws ValidacaoException{
		Validador.validarTextoObrigatorio(curso, "Curso");
		this.curso = curso.trim();
	}
	
	@Override
	public String toString() {
		return super.toString() + " | Matricula: " + matricula + "| Curso: " + curso;
	}
	
}
