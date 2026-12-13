
public class Carro {
	
	private String marca;
	private int ano;
	private String modelo;
	
	Carro(){}
	
	Carro(String marca,String modelo,int ano){
		this.ano = ano;
		this.marca = marca;
		this.modelo = modelo;
	}
	
	public String getMarca() {
		return marca;
	}
	
	public String getModelo() {
		return modelo;
	}
	
	public int getAno() {
		return ano;
	}
	
	public void setMarca(String marca) {
		this.marca = marca;
	}
	
	public void setModelo(String modelo) {
		this.modelo = modelo;
	}
	
	public void setAno(int ano) {
		this.ano = ano;
	}
	
	public void exebirInfo() {
		
		System.out.println("Marca:" + getMarca());
		System.out.println("Modelo:" + getModelo());
		System.out.println("Ano:" + getAno());
	}
	
}
