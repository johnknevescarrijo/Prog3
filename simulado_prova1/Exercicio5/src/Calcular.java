
public class Calcular {
	
	
	public static int calcularRaiz(int numero) throws
	IllegalArgumentException {
		
		if(numero < 0) {
			throw new IllegalArgumentException("Não é possível calcular a raiz quadrada de um número negativo: " + numero);
		}
		
		return (int) Math.sqrt(numero);
	}
}
