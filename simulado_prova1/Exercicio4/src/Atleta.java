
public class Atleta {
	
	private String nome;
	private int idade;
	
	Atleta(){
		this.nome = "Nenhum";
		this.idade = 0;
	}
	
	Atleta(String nome,int idade){
		this.nome = nome;
		this.idade = idade;
	}
	
	public String getNome() {
		return nome;
	}
	
	public int getIdade() {
		return idade;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public void setIdade(int idade) {
		this.idade = idade;
	}
}
