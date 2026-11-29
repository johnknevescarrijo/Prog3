package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import exception.ValidacaoException;
import model.Operador;
import service.ServicoAutenticacao;

public class TelaLogin extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private final ServicoAutenticacao servicoAuth;
	private Operador operadorAutenticado;

	private JTextField txtLogin;
	private JPasswordField txtSenha;
	private JButton btnEntrar;
	private JButton btnCancelar;

	public TelaLogin(Frame owner, ServicoAutenticacao servicoAuth) {
		super(owner, "Login - Sistema de Biblioteca", true);
		this.servicoAuth = servicoAuth;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);
		setLayout(new BorderLayout(8, 8));

		JPanel painelPrincipal = new JPanel(new BorderLayout(8, 8));
		painelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

		JPanel painelCampos = new JPanel(new GridLayout(2, 2, 8, 8));
		txtLogin = new JTextField(18);
		txtSenha = new JPasswordField(18);

		painelCampos.add(new JLabel("Login:"));
		painelCampos.add(txtLogin);
		painelCampos.add(new JLabel("Senha:"));
		painelCampos.add(txtSenha);

		JLabel lblDica = new JLabel("Padrão: admin/admin123 (Admin) | biblio/biblio123 (Bibliotecário)");
		lblDica.setFont(lblDica.getFont().deriveFont(11f));

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		btnEntrar = new JButton("Entrar");
		btnCancelar = new JButton("Cancelar");
		btnEntrar.addActionListener(this);
		btnCancelar.addActionListener(this);

		painelBotoes.add(btnEntrar);
		painelBotoes.add(btnCancelar);

		painelPrincipal.add(painelCampos, BorderLayout.NORTH);
		painelPrincipal.add(lblDica, BorderLayout.CENTER);
		painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

		add(painelPrincipal, BorderLayout.CENTER);
		getRootPane().setDefaultButton(btnEntrar);
		pack();
		setLocationRelativeTo(getOwner());
	}

	public Operador exibirDialogo() {
		setVisible(true);
		return operadorAutenticado;
	}

	private void tentarAutenticar() {
		String login = txtLogin.getText();
		String senha = new String(txtSenha.getPassword());
		try {
			operadorAutenticado = servicoAuth.autenticar(login, senha);
			dispose();
		} catch (ValidacaoException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha no Login", JOptionPane.ERROR_MESSAGE);
			txtSenha.setText("");
			txtSenha.requestFocusInWindow();
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnEntrar) {
			tentarAutenticar();
		} else if (e.getSource() == btnCancelar) {
			operadorAutenticado = null;
			dispose();
		}
	}
}
