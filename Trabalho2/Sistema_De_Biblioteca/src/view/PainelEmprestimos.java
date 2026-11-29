package view;

import java.awt.BorderLayout;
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
import model.Emprestimo;
import model.ItemAcervo;
import model.Usuario;
import service.Biblioteca;

public class PainelEmprestimos extends JPanel implements ActionListener, ItemListener {

	private static final long serialVersionUID = 1L;

	private Biblioteca biblioteca;

	private JTextField txtCodigoEmprestimo;
	private JComboBox<OpcaoUsuario> cbUsuario;
	private JComboBox<OpcaoItem> cbItem;
	private JTextField txtData;
	private JLabel lblFilaReserva;

	private JButton btnRegistrarEmprestimo;
	private JButton btnRegistrarDevolucao;
	private JButton btnRenovarEmprestimo;
	private JButton btnReservarItem;
	private JButton btnCancelarReserva;
	private JButton btnAtualizarListas;

	private JTextField txtBusca;
	private JButton btnPesquisar;
	private JButton btnListarTodos;

	private DefaultTableModel modeloTabela;
	private JTable tabela;
	private TableRowSorter<DefaultTableModel> sorter;

	private static class OpcaoUsuario {
		private Usuario usuario;

		public OpcaoUsuario(Usuario usuario) {
			this.usuario = usuario;
		}

		public Usuario getUsuario() {
			return usuario;
		}

		@Override
		public String toString() {
			return usuario.getNome() + " (" + usuario.getCpf() + ")";
		}
	}

	private static class OpcaoItem {
		private ItemAcervo item;

		public OpcaoItem(ItemAcervo item) {
			this.item = item;
		}

		public ItemAcervo getItem() {
			return item;
		}

		@Override
		public String toString() {
			String status = item.getDisponivel() ? "Disponível" : "Emprestado";
			return "[" + item.getCodigo() + "] " + item.getTitulo() + " (" + status + ")";
		}
	}

	public PainelEmprestimos(Biblioteca biblioteca) {
		this.biblioteca = biblioteca;
		inicializarComponentes();
		atualizarDados();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel painelSuperior = new JPanel(new BorderLayout(8, 8));
		painelSuperior.setBorder(BorderFactory.createTitledBorder("Operações de Empréstimos e Reservas"));

		JPanel painelCampos = new JPanel(new GridLayout(3, 4, 8, 6));
		txtCodigoEmprestimo = new JTextField();
		cbUsuario = new JComboBox<OpcaoUsuario>();
		cbItem = new JComboBox<OpcaoItem>();
		cbItem.addItemListener(this);
		txtData = new JTextField("26/11/2026");

		painelCampos.add(new JLabel("Código Empréstimo:"));
		painelCampos.add(txtCodigoEmprestimo);
		painelCampos.add(new JLabel("Data (dd/MM/aaaa):"));
		painelCampos.add(txtData);

		painelCampos.add(new JLabel("Usuário:"));
		painelCampos.add(cbUsuario);
		painelCampos.add(new JLabel("Item:"));
		painelCampos.add(cbItem);

		lblFilaReserva = new JLabel("Fila de espera do item selecionado: -");
		painelCampos.add(new JLabel("Reservas do Item:"));
		painelCampos.add(lblFilaReserva);
		painelCampos.add(new JLabel(""));
		painelCampos.add(new JLabel(""));

		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		btnRegistrarEmprestimo = new JButton("Registrar Empréstimo");
		btnRegistrarDevolucao = new JButton("Registrar Devolução");
		btnRenovarEmprestimo = new JButton("Renovar Empréstimo");
		btnReservarItem = new JButton("Reservar Item");
		btnCancelarReserva = new JButton("Cancelar Reserva");
		btnAtualizarListas = new JButton("Atualizar Listas");

		btnRegistrarEmprestimo.addActionListener(this);
		btnRegistrarDevolucao.addActionListener(this);
		btnRenovarEmprestimo.addActionListener(this);
		btnReservarItem.addActionListener(this);
		btnCancelarReserva.addActionListener(this);
		btnAtualizarListas.addActionListener(this);

		painelBotoes.add(btnRegistrarEmprestimo);
		painelBotoes.add(btnRegistrarDevolucao);
		painelBotoes.add(btnRenovarEmprestimo);
		painelBotoes.add(btnReservarItem);
		painelBotoes.add(btnCancelarReserva);
		painelBotoes.add(btnAtualizarListas);

		painelSuperior.add(painelCampos, BorderLayout.CENTER);
		painelSuperior.add(painelBotoes, BorderLayout.SOUTH);

		JPanel painelCentral = new JPanel(new BorderLayout(6, 6));

		JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		painelBusca.add(new JLabel("Buscar (código, usuário, item, status):"));
		txtBusca = new JTextField(25);
		btnPesquisar = new JButton("Pesquisar");
		btnListarTodos = new JButton("Listar Todos");

		btnPesquisar.addActionListener(this);
		btnListarTodos.addActionListener(this);

		painelBusca.add(txtBusca);
		painelBusca.add(btnPesquisar);
		painelBusca.add(btnListarTodos);

		String[] colunas = {
				"Código", "Usuário", "Item", "Data Emp.", "Previsão",
				"Devolução Real", "Renovações", "Status", "Multa"
		};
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
					int viewRow = tabela.getSelectedRow();
					if (viewRow >= 0) {
						int modelRow = tabela.convertRowIndexToModel(viewRow);
						Object cod = modeloTabela.getValueAt(modelRow, 0);
						if (cod != null) {
							txtCodigoEmprestimo.setText(cod.toString());
						}
					}
				}
			}
		});

		painelCentral.add(painelBusca, BorderLayout.NORTH);
		painelCentral.add(new JScrollPane(tabela), BorderLayout.CENTER);

		add(painelSuperior, BorderLayout.NORTH);
		add(painelCentral, BorderLayout.CENTER);
	}

	public void atualizarDados() {
		carregarCombos();
		carregarTabela(biblioteca.listarEmprestimos());
		atualizarLabelFilaReserva();
	}

	private void carregarCombos() {
		String cpfSelecionado = null;
		OpcaoUsuario opUsuarioAtual = (OpcaoUsuario) cbUsuario.getSelectedItem();
		if (opUsuarioAtual != null) {
			cpfSelecionado = opUsuarioAtual.getUsuario().getCpf();
		}

		String codItemSelecionado = null;
		OpcaoItem opItemAtual = (OpcaoItem) cbItem.getSelectedItem();
		if (opItemAtual != null) {
			codItemSelecionado = opItemAtual.getItem().getCodigo();
		}

		cbUsuario.removeAllItems();
		List<Usuario> usuarios = biblioteca.listarUsuarios();
		for (int i = 0; i < usuarios.size(); i++) {
			Usuario u = usuarios.get(i);
			OpcaoUsuario op = new OpcaoUsuario(u);
			cbUsuario.addItem(op);
			if (cpfSelecionado != null && cpfSelecionado.equals(u.getCpf())) {
				cbUsuario.setSelectedIndex(i);
			}
		}

		cbItem.removeAllItems();
		List<ItemAcervo> itens = biblioteca.listarItens();
		for (int i = 0; i < itens.size(); i++) {
			ItemAcervo item = itens.get(i);
			OpcaoItem op = new OpcaoItem(item);
			cbItem.addItem(op);
			if (codItemSelecionado != null && codItemSelecionado.equalsIgnoreCase(item.getCodigo())) {
				cbItem.setSelectedIndex(i);
			}
		}
	}

	private void atualizarLabelFilaReserva() {
		OpcaoItem selecionado = (OpcaoItem) cbItem.getSelectedItem();
		if (selecionado == null) {
			lblFilaReserva.setText("Nenhum item selecionado.");
			return;
		}
		ItemAcervo item = selecionado.getItem();
		List<Usuario> fila = item.getFilaDeEspera();
		if (fila.isEmpty()) {
			lblFilaReserva.setText("Sem reservas na fila.");
			return;
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < fila.size(); i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append((i + 1) + ". " + fila.get(i).getNome());
		}
		lblFilaReserva.setText(sb.toString());
	}

	private void carregarTabela(List<Emprestimo> emprestimos) {
		modeloTabela.setRowCount(0);
		for (Emprestimo emp : emprestimos) {
			String devReal = (emp.getDataDevolucaoReal() != null) ? emp.getDataDevolucaoReal() : "-";
			Object[] linha = new Object[] {
					emp.getCodigo(),
					emp.getUsuario().getNome() + " (" + emp.getUsuario().getCpf() + ")",
					"[" + emp.getItem().getCodigo() + "] " + emp.getItem().getTitulo(),
					emp.getDataEmprestimo(),
					emp.getDataPrevistaDevolucao(),
					devReal,
					emp.getRenovacoes() + "/" + Emprestimo.MAX_RENOVACOES,
					emp.getStatus().name(),
					String.format("R$ %.2f", emp.getMultaGerada())
			};
			modeloTabela.addRow(linha);
		}
	}

	private void registrarEmprestimo() {
		OpcaoUsuario opUsuario = (OpcaoUsuario) cbUsuario.getSelectedItem();
		OpcaoItem opItem = (OpcaoItem) cbItem.getSelectedItem();
		if (opUsuario == null || opItem == null) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário e um item para realizar o empréstimo.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			Emprestimo emp = biblioteca.registrarEmprestimo(
					txtCodigoEmprestimo.getText(),
					opUsuario.getUsuario().getCpf(),
					opItem.getItem().getCodigo(),
					txtData.getText());
			JOptionPane.showMessageDialog(this,
					"Empréstimo registrado! Previsão de devolução: " + emp.getDataPrevistaDevolucao(),
					"Sucesso", JOptionPane.INFORMATION_MESSAGE);
			txtCodigoEmprestimo.setText("");
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private String obterCodigoEmprestimoSelecionado() {
		int viewRow = tabela.getSelectedRow();
		if (viewRow >= 0) {
			int modelRow = tabela.convertRowIndexToModel(viewRow);
			Object cod = modeloTabela.getValueAt(modelRow, 0);
			if (cod != null) {
				return cod.toString();
			}
		}
		return txtCodigoEmprestimo.getText();
	}

	private void registrarDevolucao() {
		String codigoEmp = obterCodigoEmprestimoSelecionado();
		if (codigoEmp == null || codigoEmp.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um empréstimo na tabela ou informe o código.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			double multa = biblioteca.registrarDevolucao(codigoEmp, txtData.getText());
			String msg = "Devolução registrada com sucesso!";
			if (multa > 0) {
				msg = msg + "\nMulta gerada por atraso: " + String.format("R$ %.2f", multa);
			}
			JOptionPane.showMessageDialog(this, msg, "Devolução", JOptionPane.INFORMATION_MESSAGE);
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void renovarEmprestimo() {
		String codigoEmp = obterCodigoEmprestimoSelecionado();
		if (codigoEmp == null || codigoEmp.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um empréstimo na tabela ou informe o código.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			biblioteca.renovarEmprestimo(codigoEmp, txtData.getText());
			Emprestimo emp = biblioteca.buscarEmprestimoPorCodigo(codigoEmp);
			JOptionPane.showMessageDialog(this,
					"Empréstimo renovado! Nova previsão: " + emp.getDataPrevistaDevolucao(),
					"Renovação", JOptionPane.INFORMATION_MESSAGE);
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			atualizarDados();
		}
	}

	private void reservarItem() {
		OpcaoUsuario opUsuario = (OpcaoUsuario) cbUsuario.getSelectedItem();
		OpcaoItem opItem = (OpcaoItem) cbItem.getSelectedItem();
		if (opUsuario == null || opItem == null) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário e um item para reservar.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			biblioteca.reservarItem(opUsuario.getUsuario().getCpf(), opItem.getItem().getCodigo());
			JOptionPane.showMessageDialog(this, "Reserva registrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void cancelarReserva() {
		OpcaoUsuario opUsuario = (OpcaoUsuario) cbUsuario.getSelectedItem();
		OpcaoItem opItem = (OpcaoItem) cbItem.getSelectedItem();
		if (opUsuario == null || opItem == null) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário e um item para cancelar a reserva.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			biblioteca.cancelarReserva(opUsuario.getUsuario().getCpf(), opItem.getItem().getCodigo());
			JOptionPane.showMessageDialog(this, "Reserva cancelada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void pesquisar() {
		carregarTabela(biblioteca.pesquisarEmprestimos(txtBusca.getText()));
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origem = e.getSource();
		if (origem == btnRegistrarEmprestimo) {
			registrarEmprestimo();
		} else if (origem == btnRegistrarDevolucao) {
			registrarDevolucao();
		} else if (origem == btnRenovarEmprestimo) {
			renovarEmprestimo();
		} else if (origem == btnReservarItem) {
			reservarItem();
		} else if (origem == btnCancelarReserva) {
			cancelarReserva();
		} else if (origem == btnAtualizarListas) {
			atualizarDados();
		} else if (origem == btnPesquisar) {
			pesquisar();
		} else if (origem == btnListarTodos) {
			txtBusca.setText("");
			atualizarDados();
		}
	}

	@Override
	public void itemStateChanged(ItemEvent e) {
		if (e.getSource() == cbItem && e.getStateChange() == ItemEvent.SELECTED) {
			atualizarLabelFilaReserva();
		}
	}
}
