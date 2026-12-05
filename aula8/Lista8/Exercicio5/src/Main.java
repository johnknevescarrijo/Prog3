import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private JLabel labelNome, labelEmail, labelTelefone;
	private JTextField campoNome, campoEmail, campoTelefone;
	private JButton botaoSalvar, botaoLimpar;
	private JPanel painelCampos, painelBotoes;

	public Main() {
		this.labelNome = new JLabel("Nome:");
		this.campoNome = new JTextField();
		this.labelEmail = new JLabel("E-mail:");
		this.campoEmail = new JTextField();
		this.labelTelefone = new JLabel("Telefone:");
		this.campoTelefone = new JTextField();

		this.painelCampos = new JPanel();
		this.painelCampos.setLayout(new GridLayout(3, 2, 5, 5));
		this.painelCampos.add(this.labelNome);
		this.painelCampos.add(this.campoNome);
		this.painelCampos.add(this.labelEmail);
		this.painelCampos.add(this.campoEmail);
		this.painelCampos.add(this.labelTelefone);
		this.painelCampos.add(this.campoTelefone);

		this.botaoSalvar = new JButton("Salvar");
		this.botaoLimpar = new JButton("Limpar");
		this.botaoSalvar.addActionListener(this);
		this.botaoLimpar.addActionListener(this);

		this.painelBotoes = new JPanel();
		this.painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
		this.painelBotoes.add(this.botaoSalvar);
		this.painelBotoes.add(this.botaoLimpar);

		this.setTitle("Formulário de Cadastro");
		this.setSize(360, 200);
		this.setLocation(150, 100);

		this.getContentPane().setLayout(new GridLayout(2, 1, 5, 5));
		this.getContentPane().add(this.painelCampos);
		this.getContentPane().add(this.painelBotoes);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.botaoSalvar) {
			String mensagem = "Nome: " + this.campoNome.getText()
					+ "\nE-mail: " + this.campoEmail.getText()
					+ "\nTelefone: " + this.campoTelefone.getText();
			JOptionPane.showMessageDialog(null, mensagem, "Dados Salvos",
					JOptionPane.INFORMATION_MESSAGE);
		} else if (e.getSource() == this.botaoLimpar) {
			this.campoNome.setText("");
			this.campoEmail.setText("");
			this.campoTelefone.setText("");
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
