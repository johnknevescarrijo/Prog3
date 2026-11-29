package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import exception.BibliotecaException;
import model.Operador;
import model.PerfilOperador;
import service.ServicoAutenticacao;

public class DialogoOperadores extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private final ServicoAutenticacao servicoAuth;
	private final Operador operadorLogado;

	private JTextField txtLogin;
	private JTextField txtNome;
	private JPasswordField txtSenha;
	private JComboBox<PerfilOperador> cbPerfil;

	private JButton btnCadastrar;
	private JButton btnExcluir;
	private JButton btnFechar;

	private DefaultTableModel modeloTabela;
	private JTable tabela;

	public DialogoOperadores(Frame owner, ServicoAutenticacao servicoAuth, Operador operadorLogado) {
		super(owner, "Gerenciar Operadores", true);
		this.servicoAuth = servicoAuth;
		this.operadorLogado = operadorLogado;
		inicializarComponentes();
		atualizarTabela();
	}

	private void inicializarComponentes() {
		setSize(640, 420);
		setLocationRelativeTo(getOwner());
		setLayout(new BorderLayout(8, 8));

		JPanel painelForm = new JPanel(new BorderLayout(6, 6));
		painelForm.setBorder(BorderFactory.createTitledBorder("Novo Operador"));

		JPanel grid = new JPanel(new GridLayout(2, 4, 8, 6));
		txtLogin = new JTextField();
		txtNome = new JTextField();
		txtSenha = new JPasswordField();
		cbPerfil = new JComboBox<PerfilOperador>(PerfilOperador.values());

		grid.add(new JLabel("Login:"));
		grid.add(txtLogin);
		grid.add(new JLabel("Nome:"));
		grid.add(txtNome);
		grid.add(new JLabel("Senha:"));
		grid.add(txtSenha);
		grid.add(new JLabel("Perfil:"));
		grid.add(cbPerfil);

		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		btnCadastrar = new JButton("Cadastrar Operador");
		btnExcluir = new JButton("Excluir Selecionado");
		btnFechar = new JButton("Fechar");

		btnCadastrar.addActionListener(this);
		btnExcluir.addActionListener(this);
		btnFechar.addActionListener(this);

		botoes.add(btnCadastrar);
		botoes.add(btnExcluir);
		botoes.add(btnFechar);

		painelForm.add(grid, BorderLayout.CENTER);
		painelForm.add(botoes, BorderLayout.SOUTH);

		String[] colunas = { "Login", "Nome", "Perfil" };
		modeloTabela = new DefaultTableModel(colunas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabela = new JTable(modeloTabela);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		add(painelForm, BorderLayout.NORTH);
		add(new JScrollPane(tabela), BorderLayout.CENTER);
	}

	private void atualizarTabela() {
		modeloTabela.setRowCount(0);
		List<Operador> lista = servicoAuth.listarOperadores();
		for (Operador op : lista) {
			modeloTabela.addRow(new Object[] {
					op.getLogin(),
					op.getNome(),
					op.getPerfil().getRotulo()
			});
		}
	}

	private void cadastrar() {
		try {
			servicoAuth.cadastrarOperador(
					operadorLogado,
					txtLogin.getText(),
					txtNome.getText(),
					new String(txtSenha.getPassword()),
					(PerfilOperador) cbPerfil.getSelectedItem());
			txtLogin.setText("");
			txtNome.setText("");
			txtSenha.setText("");
			atualizarTabela();
			JOptionPane.showMessageDialog(this, "Operador cadastrado com sucesso!",
					"Sucesso", JOptionPane.INFORMATION_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void excluirSelecionado() {
		int row = tabela.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Selecione um operador na tabela.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String login = modeloTabela.getValueAt(row, 0).toString();
		try {
			servicoAuth.excluirOperador(operadorLogado, login);
			atualizarTabela();
			JOptionPane.showMessageDialog(this, "Operador excluído com sucesso!",
					"Sucesso", JOptionPane.INFORMATION_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origem = e.getSource();
		if (origem == btnCadastrar) {
			cadastrar();
		} else if (origem == btnExcluir) {
			excluirSelecionado();
		} else if (origem == btnFechar) {
			dispose();
		}
	}
}
