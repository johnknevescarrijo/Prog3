
public class Main {
	
	public static void main(String[] args) {
		

		String num = "8";
		
		try {
			int valor = Integer.parseInt(num);
			System.out.println("Conversão bem sucedida");
		}
		catch(NumberFormatException e) {
	        System.out.println("Erro: a entrada não é um número inteiro válido.");

		}
		finally {
			System.out.println("Encerrando programa...");
		}
		
	}
	
	
}
