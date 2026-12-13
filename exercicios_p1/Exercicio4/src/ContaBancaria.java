
public abstract class ContaBancaria {
	
	private String nome;
	private int id;
	protected  double qtd_dinheiro;
	ContaBancaria(String nome_prop,int id_conta,double qtd){
		this.nome = nome_prop;
		this.id = id_conta;
		this.qtd_dinheiro = qtd;
	} 
	
	ContaBancaria(String nome_prop,int id_conta){
		this.nome = nome_prop;
		this.id = id_conta;
		this.qtd_dinheiro = 0;
	} 
	
	public abstract boolean sacar(double valor);
	public abstract void depositar(double valor);
	public abstract void info_conta();
	
	
	
}
