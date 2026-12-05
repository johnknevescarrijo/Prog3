import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private JLabel labelBoasVindas;
	private JButton botaoFechar;

	public Main() {
		this.setTitle("Boas-vindas");
		this.setSize(320, 140);
		this.setLocation(150, 100);

		this.labelBoasVindas = new JLabel("Bem-vindo ao sistema!", JLabel.CENTER);
		this.botaoFechar = new JButton("Fechar");
		this.botaoFechar.addActionListener(this);

		this.getContentPane().setLayout(new FlowLayout(FlowLayout.CENTER, 20, 25));
		this.getContentPane().add(this.labelBoasVindas);
		this.getContentPane().add(this.botaoFechar);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.botaoFechar) {
			this.dispose();
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
