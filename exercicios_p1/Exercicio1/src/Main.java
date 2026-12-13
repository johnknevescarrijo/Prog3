
public class Main {
	
	public static void main(String[] args) {
		int a = 0;
		int b = 1;
		
		int cont = 1;
		
		for(int i = cont; i < 30;i++) {
			System.out.println(a);
			int aux = a + b;
			a = b;
			b = aux;
		}
		
	}
}
