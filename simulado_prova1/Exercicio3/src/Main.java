
public class Main {
	
	public static void main(String[] args) {
		Animal[] vetor = new Animal[3];
		
		vetor[0] = new Gato();
		vetor[1] = new Cachorro();
		vetor[2] = new Gato();
		
		
		for(int i = 0; i < vetor.length; i ++) {
			vetor[i].emitirSom();
		}
	}
}
