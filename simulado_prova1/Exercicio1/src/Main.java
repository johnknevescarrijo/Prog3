
public class Main {
	
	public static void main(String[] args) {
		
		GerenciadorAlunos gerenciador = new GerenciadorAlunos();
				
		gerenciador.inserirAluno("Joao");
		gerenciador.inserirAluno("Maria");
		gerenciador.inserirAluno("Pedro");
		gerenciador.inserirAluno("Rafael");
		gerenciador.inserirAluno("Vitoria");
		
		gerenciador.exebirTotal();
		
		gerenciador.removerAluno("Pedro");
		gerenciador.exebirTotal();



		
	}
}
