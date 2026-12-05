import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private int valor = 0;
	private JLabel labelValor;
	private JButton botaoMais, botaoMenos, botaoZerar;
	private JPanel painelBotoes;

	public Main() {
		this.labelValor = new JLabel("Valor: 0", JLabel.CENTER);
		this.labelValor.setFont(new Font("Arial", Font.BOLD, 18));

		this.botaoMais = new JButton("+1");
		this.botaoMenos = new JButton("-1");
		this.botaoZerar = new JButton("Zerar");

		this.botaoMenos.setEnabled(false);

		this.botaoMais.addActionListener(this);
		this.botaoMenos.addActionListener(this);
		this.botaoZerar.addActionListener(this);

		this.painelBotoes = new JPanel();
		this.painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
		this.painelBotoes.add(this.botaoMais);
		this.painelBotoes.add(this.botaoMenos);
		this.painelBotoes.add(this.botaoZerar);

		this.setTitle("Contador");
		this.setSize(300, 140);
		this.setLocation(150, 100);

		this.getContentPane().setLayout(new GridLayout(2, 1));
		this.getContentPane().add(this.labelValor);
		this.getContentPane().add(this.painelBotoes);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.botaoMais) {
			this.valor++;
		} else if (e.getSource() == this.botaoMenos) {
			if (this.valor > 0) {
				this.valor--;
			}
		} else if (e.getSource() == this.botaoZerar) {
			this.valor = 0;
		}

		this.labelValor.setText("Valor: " + this.valor);
		if (this.valor == 0) {
			this.botaoMenos.setEnabled(false);
		} else {
			this.botaoMenos.setEnabled(true);
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
