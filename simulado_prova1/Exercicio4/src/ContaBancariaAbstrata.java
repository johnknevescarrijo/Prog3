
public abstract class  ContaBancariaAbstrata {

	private enum NivelAcesso { BASICO, INTERMEDIARIO, ADMIN };
	
	public abstract boolean sacar(double valor);
	
	public abstract void depositar(double valor);
		
}
