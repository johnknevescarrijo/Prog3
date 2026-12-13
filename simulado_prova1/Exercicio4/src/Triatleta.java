
public class Triatleta extends Atleta implements corredor,Nadador,Ciclista {
	
	
	private String tipo_esporte;
	
	Triatleta(String nome,int idade,String esp){
		super(nome,idade);
		this.tipo_esporte = esp;
	}
	
	@Override
	public void correr() {
		System.out.println("Atleta:" + this.getNome() + "esta Correndo");
	}
	
	@Override
	public void nadar() {
		System.out.println("Atleta:" + this. getNome() +  "esta Nadando");
	}
	
	@Override
	public void pedalar() {
		System.out.println("Atleta:" + this.getNome() + "esta pedalando");
	}
	
}
