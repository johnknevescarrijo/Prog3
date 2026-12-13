
public class ContaPoupanca extends ContaBancaria{
	

	ContaPoupanca(String nome_prop,int id_conta,double qtd){
		super(nome_prop,id_conta,qtd);
	}
	

	ContaPoupanca(String nome_prop,int id_conta){
		super(nome_prop,id_conta);
	}
	
	@Override
	public void depositar(double valor) {
		this.qtd_dinheiro = qtd_dinheiro + valor;
	}
	
	@Override
	public boolean sacar(double valor) {
			
		if(valor > 0 && qtd_dinheiro >= valor) {
			this.qtd_dinheiro =  qtd_dinheiro - valor;
			return true;
		}
		else {
			return false;
		}
	}
	
	@Override
	public void info_conta() {
		System.out.println("Qtd valor:" + this.qtd_dinheiro);
	}
}
