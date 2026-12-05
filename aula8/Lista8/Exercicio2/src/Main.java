import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private JLabel labelUsuario, labelSenha;
	private JTextField campoUsuario;
	private JPasswordField campoSenha;
	private JButton botaoEntrar;
	private JPanel painelVazio;

	public Main() {
		this.labelUsuario = new JLabel("Usuário:", JLabel.LEFT);
		this.campoUsuario = new JTextField();
		this.labelSenha = new JLabel("Senha:", JLabel.LEFT);
		this.campoSenha = new JPasswordField();
		this.campoSenha.setEchoChar('*');
		this.painelVazio = new JPanel();
		this.botaoEntrar = new JButton("Entrar");
		this.botaoEntrar.addActionListener(this);

		this.setTitle("Login");
		this.setSize(350, 140);
		this.setLocation(150, 100);

		this.getContentPane().setLayout(new GridLayout(3, 2, 5, 5));
		this.getContentPane().add(this.labelUsuario);
		this.getContentPane().add(this.campoUsuario);
		this.getContentPane().add(this.labelSenha);
		this.getContentPane().add(this.campoSenha);
		this.getContentPane().add(this.painelVazio);
		this.getContentPane().add(this.botaoEntrar);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.botaoEntrar) {
			String usuario = this.campoUsuario.getText().trim();
			if (usuario.isEmpty()) {
				JOptionPane.showMessageDialog(null, "Informe o nome de usuário.", "Aviso",
						JOptionPane.WARNING_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(null, "Bem-vindo, " + usuario + "!", "Boas-vindas",
						JOptionPane.INFORMATION_MESSAGE);
			}
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
