package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import exception.BibliotecaException;
import model.Aluno;
import model.Operador;
import model.Professor;
import model.Usuario;
import model.Visitante;
import service.Biblioteca;

public class PainelUsuarios extends JPanel implements ActionListener, ItemListener {

	private static final long serialVersionUID = 1L;

	private static final String TIPO_ALUNO = "Aluno";
	private static final String TIPO_PROFESSOR = "Professor";
	private static final String TIPO_VISITANTE = "Visitante";
	private static final String TIPO_PESQUISADOR = "Pesquisador";

	private Biblioteca biblioteca;
	private Operador operadorLogado;

	private JComboBox<String> cbTipo;
	private JTextField txtCpf;
	private JTextField txtNome;
	private JTextField txtEmail;

	private CardLayout cardEspecificos;
	private JPanel painelEspecificos;

	private JTextField txtMatricula;
	private JTextField txtCurso;

	private JTextField txtRegistroFuncional;
	private JTextField txtDepartamento;

	private JTextField txtDocumento;
	private JTextField txtTelefone;
	
	private JTextField txtNumeroPesquisa;

	private JButton btnCadastrar;
	private JButton btnEditar;
	private JButton btnExcluir;
	private JButton btnPagarMulta;
	private JButton btnLimpar;

	private JTextField txtBusca;
	private JButton btnPesquisar;
	private JButton btnListarTodos;

	private DefaultTableModel modeloTabela;
	private JTable tabela;
	private TableRowSorter<DefaultTableModel> sorter;

	public PainelUsuarios(Biblioteca biblioteca) {
		this.biblioteca = biblioteca;
		inicializarComponentes();
		atualizarDados();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel painelSuperior = new JPanel(new BorderLayout(8, 8));
		painelSuperior.setBorder(BorderFactory.createTitledBorder("Cadastro e Edição de Usuários"));

		JPanel painelComum = new JPanel(new GridLayout(2, 4, 8, 6));
		cbTipo = new JComboBox<String>(new String[] { TIPO_ALUNO, TIPO_PROFESSOR, TIPO_VISITANTE,TIPO_PESQUISADOR });
		cbTipo.addItemListener(this);

		txtCpf = new JTextField();
		txtNome = new JTextField();
		txtEmail = new JTextField();

		painelComum.add(new JLabel("Tipo:"));
		painelComum.add(cbTipo);
		painelComum.add(new JLabel("CPF:"));
		painelComum.add(txtCpf);

		painelComum.add(new JLabel("Nome:"));
		painelComum.add(txtNome);
		painelComum.add(new JLabel("E-mail:"));
		painelComum.add(txtEmail);

		cardEspecificos = new CardLayout();
		painelEspecificos = new JPanel(cardEspecificos);

		JPanel cardAluno = new JPanel(new GridLayout(1, 4, 8, 6));
		txtMatricula = new JTextField();
		txtCurso = new JTextField();
		cardAluno.add(new JLabel("Matrícula:"));
		cardAluno.add(txtMatricula);
		cardAluno.add(new JLabel("Curso:"));
		cardAluno.add(txtCurso);

		JPanel cardProfessor = new JPanel(new GridLayout(1, 4, 8, 6));
		txtRegistroFuncional = new JTextField();
		txtDepartamento = new JTextField();
		cardProfessor.add(new JLabel("Registro Funcional:"));
		cardProfessor.add(txtRegistroFuncional);
		cardProfessor.add(new JLabel("Departamento:"));
		cardProfessor.add(txtDepartamento);

		JPanel cardVisitante = new JPanel(new GridLayout(1, 4, 8, 6));
		txtDocumento = new JTextField();
		txtTelefone = new JTextField();
		cardVisitante.add(new JLabel("Documento:"));
		cardVisitante.add(txtDocumento);
		cardVisitante.add(new JLabel("Telefone:"));
		cardVisitante.add(txtTelefone);
		
		JPanel cardPesquisador = new JPanel(new GridLayout(1,4,8,6));
		txtNumeroPesquisa = new JTextField();
		cardPesquisador.add(new JLabel("Numero Pesquisador:"));
		cardPesquisador.add(txtNumeroPesquisa);
		
		
		painelEspecificos.add(cardAluno, TIPO_ALUNO);
		painelEspecificos.add(cardProfessor, TIPO_PROFESSOR);
		painelEspecificos.add(cardVisitante, TIPO_VISITANTE);
		painelEspecificos.add(cardPesquisador,TIPO_PESQUISADOR);

		JPanel painelBotoesForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		btnCadastrar = new JButton("Cadastrar");
		btnEditar = new JButton("Editar Selecionado");
		btnExcluir = new JButton("Excluir Selecionado");
		btnPagarMulta = new JButton("Pagar Multa");
		btnLimpar = new JButton("Limpar");

		btnCadastrar.addActionListener(this);
		btnEditar.addActionListener(this);
		btnExcluir.addActionListener(this);
		btnPagarMulta.addActionListener(this);
		btnLimpar.addActionListener(this);

		painelBotoesForm.add(btnCadastrar);
		painelBotoesForm.add(btnEditar);
		painelBotoesForm.add(btnExcluir);
		painelBotoesForm.add(btnPagarMulta);
		painelBotoesForm.add(btnLimpar);

		painelSuperior.add(painelComum, BorderLayout.NORTH);
		painelSuperior.add(painelEspecificos, BorderLayout.CENTER);
		painelSuperior.add(painelBotoesForm, BorderLayout.SOUTH);

		JPanel painelCentral = new JPanel(new BorderLayout(6, 6));

		JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		painelBusca.add(new JLabel("Buscar (CPF, nome, e-mail, matrícula/registro/documento):"));
		txtBusca = new JTextField(25);
		btnPesquisar = new JButton("Pesquisar");
		btnListarTodos = new JButton("Listar Todos");

		btnPesquisar.addActionListener(this);
		btnListarTodos.addActionListener(this);

		painelBusca.add(txtBusca);
		painelBusca.add(btnPesquisar);
		painelBusca.add(btnListarTodos);

		String[] colunas = { "CPF", "Tipo", "Nome", "E-mail", "Detalhes", "Multa Pendente", "Empréstimos Ativos" };
		modeloTabela = new DefaultTableModel(colunas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modeloTabela);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		sorter = new TableRowSorter<DefaultTableModel>(modeloTabela);
		tabela.setRowSorter(sorter);

		tabela.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					carregarUsuarioSelecionadoNoFormulario();
				}
			}
		});

		painelCentral.add(painelBusca, BorderLayout.NORTH);
		painelCentral.add(new JScrollPane(tabela), BorderLayout.CENTER);

		add(painelSuperior, BorderLayout.NORTH);
		add(painelCentral, BorderLayout.CENTER);
	}

	public void setOperadorLogado(Operador operadorLogado) {
		this.operadorLogado = operadorLogado;
		atualizarPermissoes();
	}

	private boolean podeExcluir() {
		return operadorLogado == null || operadorLogado.isAdministrador();
	}

	private void atualizarPermissoes() {
		btnExcluir.setEnabled(podeExcluir());
	}

	public void atualizarDados() {
		carregarTabela(biblioteca.listarUsuarios());
	}

	private void carregarTabela(List<Usuario> usuarios) {
		modeloTabela.setRowCount(0);
		for (Usuario u : usuarios) {
			Object[] linha = new Object[] {
					u.getCpf(),
					u.getTipoUsuario(),
					u.getNome(),
					u.getEmail(),
					obterDetalhesUsuario(u),
					String.format("R$ %.2f", u.getMultasPendentes()),
					Integer.valueOf(biblioteca.contarEmprestimosAtivosDoUsuario(u.getCpf()))
			};
			modeloTabela.addRow(linha);
		}
	}

	private String obterDetalhesUsuario(Usuario u) {
		if (u instanceof Aluno) {
			Aluno a = (Aluno) u;
			return "Matrícula: " + a.getMatricula() + " | Curso: " + a.getCurso();
		}
		if (u instanceof Professor) {
			Professor p = (Professor) u;
			return "Registro: " + p.getRegistroFuncional() + " | Depto: " + p.getDepartamento();
		}
		if (u instanceof Visitante) {
			Visitante v = (Visitante) u;
			return "Doc: " + v.getDocumento() + " | Tel: " + v.getTelefone();
		}
		return "";
	}

	private Usuario construirUsuarioDoFormulario() throws BibliotecaException {
		String tipo = (String) cbTipo.getSelectedItem();
		String cpf = txtCpf.getText();
		String nome = txtNome.getText();
		String email = txtEmail.getText();

		if (TIPO_ALUNO.equals(tipo)) {
			return new Aluno(cpf, nome, email, txtMatricula.getText(), txtCurso.getText());
		}
		if (TIPO_PROFESSOR.equals(tipo)) {
			return new Professor(cpf, nome, email, txtRegistroFuncional.getText(), txtDepartamento.getText());
		}
		return new Visitante(cpf, nome, email, txtDocumento.getText(), txtTelefone.getText());
	}

	private void cadastrar() {
		try {
			Usuario usuario = construirUsuarioDoFormulario();
			biblioteca.cadastrarUsuario(usuario);
			JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void editarSelecionado() {
		try {
			String cpf = txtCpf.getText();
			Usuario existente = biblioteca.buscarUsuarioPorCpf(cpf);
			Usuario atualizado = construirUsuarioDoFormulario();

			if (existente.getMultasPendentes() > 0.0) {
				atualizado.adicionarMulta(existente.getMultasPendentes());
			}

			biblioteca.editarUsuario(atualizado);
			JOptionPane.showMessageDialog(this, "Usuário atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void excluirSelecionado() {
		if (!podeExcluir()) {
			JOptionPane.showMessageDialog(this,
					"Acesso negado: apenas Administradores podem excluir usuários.",
					"Permissão Insuficiente", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String cpf = obterCpfSelecionadoOuCampo();
		if (cpf == null || cpf.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela ou informe o CPF.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int confirmacao = JOptionPane.showConfirmDialog(
				this,
				"Deseja realmente excluir o usuário de CPF '" + cpf.trim() + "'?",
				"Confirmar Exclusão",
				JOptionPane.YES_NO_OPTION);
		if (confirmacao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			biblioteca.excluirUsuario(cpf);
			JOptionPane.showMessageDialog(this, "Usuário excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void pagarMulta() {
		String cpf = obterCpfSelecionadoOuCampo();
		if (cpf == null || cpf.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela ou informe o CPF.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			Usuario usuario = biblioteca.buscarUsuarioPorCpf(cpf);
			if (!usuario.temMultaPendente()) {
				JOptionPane.showMessageDialog(this, "Este usuário não possui multas pendentes.",
						"Informação", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			String valorStr = JOptionPane.showInputDialog(
					this,
					"Multa pendente de " + usuario.getNome() + ": "
							+ String.format("R$ %.2f", usuario.getMultasPendentes())
							+ "\nInforme o valor a pagar:",
					String.valueOf(usuario.getMultasPendentes()));
			if (valorStr == null) {
				return;
			}
			String normalizado = valorStr.trim().replace(',', '.');
			double valor = Double.parseDouble(normalizado);
			biblioteca.pagarMultaUsuario(usuario.getCpf(), valor);
			JOptionPane.showMessageDialog(this, "Pagamento registrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			atualizarDados();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Informe um valor numérico válido.",
					"Erro de Validação", JOptionPane.ERROR_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private String obterCpfSelecionadoOuCampo() {
		int viewRow = tabela.getSelectedRow();
		if (viewRow >= 0) {
			int modelRow = tabela.convertRowIndexToModel(viewRow);
			Object valor = modeloTabela.getValueAt(modelRow, 0);
			if (valor != null) {
				return valor.toString();
			}
		}
		return txtCpf.getText();
	}

	private void carregarUsuarioSelecionadoNoFormulario() {
		int viewRow = tabela.getSelectedRow();
		if (viewRow < 0) {
			return;
		}
		int modelRow = tabela.convertRowIndexToModel(viewRow);
		Object valorCpf = modeloTabela.getValueAt(modelRow, 0);
		if (valorCpf == null) {
			return;
		}
		try {
			Usuario usuario = biblioteca.buscarUsuarioPorCpf(valorCpf.toString());
			txtCpf.setText(usuario.getCpf());
			txtCpf.setEditable(false);
			btnCadastrar.setEnabled(false);
			txtNome.setText(usuario.getNome());
			txtEmail.setText(usuario.getEmail());

			if (usuario instanceof Aluno) {
				cbTipo.setSelectedItem(TIPO_ALUNO);
				Aluno a = (Aluno) usuario;
				txtMatricula.setText(a.getMatricula());
				txtCurso.setText(a.getCurso());
			} else if (usuario instanceof Professor) {
				cbTipo.setSelectedItem(TIPO_PROFESSOR);
				Professor p = (Professor) usuario;
				txtRegistroFuncional.setText(p.getRegistroFuncional());
				txtDepartamento.setText(p.getDepartamento());
			} else if (usuario instanceof Visitante) {
				cbTipo.setSelectedItem(TIPO_VISITANTE);
				Visitante v = (Visitante) usuario;
				txtDocumento.setText(v.getDocumento());
				txtTelefone.setText(v.getTelefone());
			}
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void limparFormulario() {
		txtCpf.setText("");
		txtCpf.setEditable(true);
		btnCadastrar.setEnabled(true);
		txtNome.setText("");
		txtEmail.setText("");
		txtMatricula.setText("");
		txtCurso.setText("");
		txtRegistroFuncional.setText("");
		txtDepartamento.setText("");
		txtDocumento.setText("");
		txtTelefone.setText("");
		tabela.clearSelection();
	}

	private void pesquisar() {
		String termo = txtBusca.getText();
		carregarTabela(biblioteca.pesquisarUsuarios(termo));
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origem = e.getSource();
		if (origem == btnCadastrar) {
			cadastrar();
		} else if (origem == btnEditar) {
			editarSelecionado();
		} else if (origem == btnExcluir) {
			excluirSelecionado();
		} else if (origem == btnPagarMulta) {
			pagarMulta();
		} else if (origem == btnLimpar) {
			limparFormulario();
		} else if (origem == btnPesquisar) {
			pesquisar();
		} else if (origem == btnListarTodos) {
			txtBusca.setText("");
			atualizarDados();
		}
	}

	@Override
	public void itemStateChanged(ItemEvent e) {
		if (e.getSource() == cbTipo && e.getStateChange() == ItemEvent.SELECTED) {
			String tipo = (String) cbTipo.getSelectedItem();
			cardEspecificos.show(painelEspecificos, tipo);
		}
	}
}
