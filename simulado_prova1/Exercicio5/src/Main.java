
public class Main {
	
	public static void main(String[] args) {
		
		try {
			
			int num = -4;
			int res = Calcular.calcularRaiz(num);
			System.out.println("A raiz quadrada de " + num + " é: " + res);
			
		} catch(IllegalArgumentException e) {
			System.out.println("Erro encontrado: " + e.getMessage());
		}
		
	}
}
