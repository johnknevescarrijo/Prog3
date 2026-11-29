package model;
import exception.ValidacaoException;
import util.Validador;


public class Visitante extends Usuario{
	
	private String  documento;
	private String telefone;
	
	public Visitante(String cpf,String nome,String email,String documento,String tel) throws ValidacaoException {
		super( cpf, nome, email);
		setDocumento(documento);
		setTelefone(tel);
	}
	
	
	//Geters
	
	public String getDocumento() {
		return documento;
	}
	
	public String getTelefone() {
		return telefone;
	}
	
	//Seters
	public void setDocumento(String doc) throws ValidacaoException {
		Validador.validarTextoObrigatorio(doc,"Documento");
		this.documento = doc.trim();
	}
	
	public void setTelefone(String tel) throws ValidacaoException {
		Validador.validarTextoObrigatorio(tel,"Telefone");
		this.telefone = tel.trim();
	}
	
	@Override
	public int getPrazoPadraoDias() {
		return 7;
		
	}
	
	@Override
	public int getLimiteEmprestimos() {
		return 1;
	}
	
	@Override
	public double getValorMultaDiaria() {
		return 3.00;
	}
	
	@Override
	public String getTipoUsuario() {
		return "Visitante";
	}
	
	@Override
	public boolean correspondePesquisa(String termo) {
		if(super.correspondePesquisa(termo)) {
			return true;
		}
		String t = termo.toLowerCase().trim();
		return (documento != null && documento.toLowerCase().contains(t)) ||
				(telefone != null && telefone.toLowerCase().contains(t));
		
	}
	
	@Override
	public String toString() {
		return super.toString() + " | Documento: "  + documento 
				+ " | Telefone: " + telefone;
	}
	
}
