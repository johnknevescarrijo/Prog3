
public class ContaCorrente extends ContaBancaria {
	
	ContaCorrente(String nome_prop,int id_conta,double qtd){
		super(nome_prop,id_conta,qtd);
	}
	

	ContaCorrente(String nome_prop,int id_conta){
		super(nome_prop,id_conta);
	}
	
	@Override
	public void depositar(double valor) {
		this.qtd_dinheiro = qtd_dinheiro + valor;
	}
	
	@Override
	public boolean sacar(double valor) {
			
		if(valor > 0 && qtd_dinheiro - 1 >= valor) {
			this.qtd_dinheiro =  qtd_dinheiro - valor - 1;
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
