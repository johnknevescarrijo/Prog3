import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private JMenuBar menuBar;
	private JMenu menuArquivo, menuAbrir, menuAjuda;
	private JMenuItem miNovo, miAbrirArquivo, miAbrirProjeto, miSair, miSobre;
	private JTextField campoTexto;

	public Main() {
		this.setBounds(150, 100, 450, 250);
		this.setTitle("Menu de Aplicação");
		this.getContentPane().setLayout(new FlowLayout(FlowLayout.CENTER));

		this.campoTexto = new JTextField(30);
		this.campoTexto.setEditable(false);
		this.getContentPane().add(this.campoTexto);

		this.menuBar = new JMenuBar();
		this.setJMenuBar(this.menuBar);

		this.menuArquivo = new JMenu("Arquivo");
		this.menuAbrir = new JMenu("Abrir");
		this.menuAjuda = new JMenu("Ajuda");

		this.miNovo = new JMenuItem("Novo");
		this.miAbrirArquivo = new JMenuItem("Arquivo de Texto");
		this.miAbrirProjeto = new JMenuItem("Projeto");
		this.miSair = new JMenuItem("Sair");
		this.miSobre = new JMenuItem("Sobre");

		this.menuAbrir.add(this.miAbrirArquivo);
		this.menuAbrir.add(this.miAbrirProjeto);

		this.menuArquivo.add(this.miNovo);
		this.menuArquivo.add(this.menuAbrir);
		this.menuArquivo.add(this.miSair);

		this.menuAjuda.add(this.miSobre);

		this.menuBar.add(this.menuArquivo);
		this.menuBar.add(this.menuAjuda);

		this.miNovo.addActionListener(this);
		this.miAbrirArquivo.addActionListener(this);
		this.miAbrirProjeto.addActionListener(this);
		this.miSair.addActionListener(this);
		this.miSobre.addActionListener(this);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.miNovo) {
			this.campoTexto.setText("Escolhido o item: Novo");
		} else if (e.getSource() == this.miAbrirArquivo) {
			this.campoTexto.setText("Escolhido o item: Abrir -> Arquivo de Texto");
		} else if (e.getSource() == this.miAbrirProjeto) {
			this.campoTexto.setText("Escolhido o item: Abrir -> Projeto");
		} else if (e.getSource() == this.miSobre) {
			this.campoTexto.setText("Escolhido o item: Sobre");
		} else if (e.getSource() == this.miSair) {
			int resp = JOptionPane.showConfirmDialog(null, "Deseja realmente sair?", "Confirmação",
					JOptionPane.YES_NO_OPTION);
			if (resp == JOptionPane.YES_OPTION) {
				System.exit(0);
			}
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
