
public class ContaBancaria {
	
	private int numero;
	private String titular;
	
	ContaBancaria(){
		this.numero = 0;
		this.titular = "Sem Nome";
	}
	
	ContaBancaria(int numero,String titular){
		this.numero = numero;
		this.titular = titular;
	}
	
	public String getTitular() {
		return titular;
	}
	
	public int getNumero() {
		return numero;
	}
	
	public void setTitular(String titular) {
		this.titular = titular;
	}
	
	public void setNumero(int numero) {
		this.numero = numero;
	}
	
	@Override
	public String toString() {
		return "Conta:" + getNumero() + "titular:" + getTitular();
	}
	
	@Override
	public boolean equals(Object obj) {
		
		    if (obj == null) {
		        return false;
		    } else if (obj.getClass() != this.getClass()) {
		        return false;
		    } else if (((ContaBancaria) obj).getNumero() != this.getNumero()) {
		        return false;
		    } else {
		        return true;
		    }
		
	}
}
