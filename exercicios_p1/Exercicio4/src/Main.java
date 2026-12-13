
public class Main {
	
	public static void main(String[] args) {
		ContaCorrente CC1 = new ContaCorrente("Joao",1,8000);
		ContaPoupanca CP1 = new ContaPoupanca("Irieneu",2,12000);
		
		CC1.info_conta();
		CP1.info_conta();
		
		CP1.sacar(1000);
		CC1.sacar(1000);
		
		System.out.println("Depois de Sacar 1000 reais");
		
		CC1.info_conta();
		CP1.info_conta();
	}
}
