

import java.util.ArrayList;
import java.util.Iterator;

public class GerenciadorAlunos {
	private static int TotalAlunos = 0;
	ArrayList<String> alunos;
	
	GerenciadorAlunos(){
		this.alunos = new ArrayList<>();
	}
	
	public void removerAluno(String nome) {
		Iterator<String> i = alunos.iterator();
		
		while(i.hasNext()) {
			
			String AlunoAtual = i.next();
			
			if(AlunoAtual.equals(nome)) {
				i.remove();
				TotalAlunos --;
				
				System.out.println("Aluno:" + nome + "Removido com sucesso");
				break;
			}
			
		}
	}
	
	public ArrayList<String> inserirAluno(String nome){		
		alunos.add(nome);
		TotalAlunos++;
		return alunos;
	}
	
	public void exebirTotal() {
		System.out.println("Total de Alunos:" + TotalAlunos);
	}
}
