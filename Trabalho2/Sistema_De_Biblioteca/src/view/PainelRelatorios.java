package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import exception.BibliotecaException;
import model.Emprestimo;
import model.ItemAcervo;
import model.Usuario;
import service.Biblioteca;
import util.ExportadorCSV;

public class PainelRelatorios extends JPanel implements ActionListener, ItemListener {

	private static final long serialVersionUID = 1L;

	private static final String REL_EMPRESTADOS = "Itens Emprestados";
	private static final String REL_ATRASO = "Empréstimos em Atraso";
	private static final String REL_HISTORICO = "Histórico por Usuário";
	private static final String REL_MAIS_EMPRESTADOS = "Itens Mais Emprestados";

	private Biblioteca biblioteca;

	private JComboBox<String> cbTipoRelatorio;
	private JLabel lblDataRef;
	private JTextField txtDataRef;
	private JLabel lblUsuario;
	private JComboBox<OpcaoUsuario> cbUsuario;
	private JButton btnGerar;

	private JTextField txtFiltro;
	private JButton btnFiltrar;
	private JButton btnLimparFiltro;
	private JButton btnExportarCsv;

	private DefaultTableModel modeloTabela;
	private JTable tabela;
	private TableRowSorter<DefaultTableModel> sorter;

	private PainelGraficoBarras graficoEmprestimosPorMes;
	private PainelGraficoBarras graficoCategorias;
	private JButton btnAtualizarGraficos;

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

	public PainelRelatorios(Biblioteca biblioteca) {
		this.biblioteca = biblioteca;
		inicializarComponentes();
		atualizarDados();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel painelSuperior = new JPanel(new BorderLayout(6, 6));
		painelSuperior.setBorder(BorderFactory.createTitledBorder("Relatórios e Consultas"));

		JPanel painelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		cbTipoRelatorio = new JComboBox<String>(new String[] {
				REL_EMPRESTADOS, REL_ATRASO, REL_HISTORICO, REL_MAIS_EMPRESTADOS
		});
		cbTipoRelatorio.addItemListener(this);

		lblDataRef = new JLabel("Data Referência (dd/MM/aaaa):");
		txtDataRef = new JTextField("26/11/2026", 10);

		lblUsuario = new JLabel("Usuário:");
		cbUsuario = new JComboBox<OpcaoUsuario>();

		btnGerar = new JButton("Gerar Relatório");
		btnGerar.addActionListener(this);

		painelControles.add(new JLabel("Relatório:"));
		painelControles.add(cbTipoRelatorio);
		painelControles.add(lblDataRef);
		painelControles.add(txtDataRef);
		painelControles.add(lblUsuario);
		painelControles.add(cbUsuario);
		painelControles.add(btnGerar);

		JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		painelFiltro.add(new JLabel("Filtro rápido na tabela:"));
		txtFiltro = new JTextField(22);
		btnFiltrar = new JButton("Filtrar");
		btnLimparFiltro = new JButton("Limpar Filtro");
		btnExportarCsv = new JButton("Exportar CSV");

		btnFiltrar.addActionListener(this);
		btnLimparFiltro.addActionListener(this);
		btnExportarCsv.addActionListener(this);

		painelFiltro.add(txtFiltro);
		painelFiltro.add(btnFiltrar);
		painelFiltro.add(btnLimparFiltro);
		painelFiltro.add(btnExportarCsv);

		painelSuperior.add(painelControles, BorderLayout.NORTH);
		painelSuperior.add(painelFiltro, BorderLayout.SOUTH);

		modeloTabela = new DefaultTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modeloTabela);
		sorter = new TableRowSorter<DefaultTableModel>(modeloTabela);
		tabela.setRowSorter(sorter);

		JPanel abaTabela = new JPanel(new BorderLayout(8, 8));
		abaTabela.add(painelSuperior, BorderLayout.NORTH);
		abaTabela.add(new JScrollPane(tabela), BorderLayout.CENTER);

		JPanel abaGraficos = new JPanel(new BorderLayout(8, 8));
		JPanel painelTopoGraficos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		btnAtualizarGraficos = new JButton("Atualizar Gráficos");
		btnAtualizarGraficos.addActionListener(this);
		painelTopoGraficos.add(btnAtualizarGraficos);

		JPanel painelGradeGraficos = new JPanel(new GridLayout(1, 2, 12, 12));
		graficoEmprestimosPorMes = new PainelGraficoBarras("Empréstimos por Mês");
		graficoCategorias = new PainelGraficoBarras("Categorias Mais Procuradas");
		painelGradeGraficos.add(graficoEmprestimosPorMes);
		painelGradeGraficos.add(graficoCategorias);

		abaGraficos.add(painelTopoGraficos, BorderLayout.NORTH);
		abaGraficos.add(painelGradeGraficos, BorderLayout.CENTER);

		JTabbedPane abas = new JTabbedPane();
		abas.addTab("Tabela de Relatórios", abaTabela);
		abas.addTab("Gráficos Estatísticos", abaGraficos);

		add(abas, BorderLayout.CENTER);

		atualizarVisibilidadeParametros();
	}

	public void atualizarDados() {
		carregarComboUsuarios();
		gerarRelatorioAtual();
		atualizarGraficos();
	}

	private void atualizarGraficos() {
		graficoEmprestimosPorMes.setDados(biblioteca.estatisticaEmprestimosPorMes());
		graficoCategorias.setDados(biblioteca.estatisticaCategoriasMaisProcuradas());
	}

	private void carregarComboUsuarios() {
		String cpfSelecionado = null;
		OpcaoUsuario atual = (OpcaoUsuario) cbUsuario.getSelectedItem();
		if (atual != null) {
			cpfSelecionado = atual.getUsuario().getCpf();
		}

		cbUsuario.removeAllItems();
		List<Usuario> usuarios = biblioteca.listarUsuarios();
		for (int i = 0; i < usuarios.size(); i++) {
			Usuario u = usuarios.get(i);
			cbUsuario.addItem(new OpcaoUsuario(u));
			if (cpfSelecionado != null && cpfSelecionado.equals(u.getCpf())) {
				cbUsuario.setSelectedIndex(i);
			}
		}
	}

	private void atualizarVisibilidadeParametros() {
		String tipo = (String) cbTipoRelatorio.getSelectedItem();
		boolean mostrarData = REL_ATRASO.equals(tipo);
		boolean mostrarUsuario = REL_HISTORICO.equals(tipo);

		lblDataRef.setVisible(mostrarData);
		txtDataRef.setVisible(mostrarData);
		lblUsuario.setVisible(mostrarUsuario);
		cbUsuario.setVisible(mostrarUsuario);
		revalidate();
		repaint();
	}

	private void gerarRelatorioAtual() {
		String tipo = (String) cbTipoRelatorio.getSelectedItem();
		sorter.setRowFilter(null);
		txtFiltro.setText("");

		if (REL_EMPRESTADOS.equals(tipo)) {
			exibirRelatorioItensEmprestados();
		} else if (REL_ATRASO.equals(tipo)) {
			exibirRelatorioEmAtraso();
		} else if (REL_HISTORICO.equals(tipo)) {
			exibirRelatorioHistoricoUsuario();
		} else if (REL_MAIS_EMPRESTADOS.equals(tipo)) {
			exibirRelatorioItensMaisEmprestados();
		}
	}

	private void exibirRelatorioItensEmprestados() {
		String[] colunas = { "Código", "Usuário", "Item", "Data Emp.", "Previsão", "Renovações", "Status" };
		modeloTabela.setDataVector(new Object[0][0], colunas);
		List<Emprestimo> lista = biblioteca.relatorioItensEmprestados();
		for (Emprestimo emp : lista) {
			modeloTabela.addRow(new Object[] {
					emp.getCodigo(),
					emp.getUsuario().getNome() + " (" + emp.getUsuario().getCpf() + ")",
					"[" + emp.getItem().getCodigo() + "] " + emp.getItem().getTitulo(),
					emp.getDataEmprestimo(),
					emp.getDataPrevistaDevolucao(),
					Integer.valueOf(emp.getRenovacoes()),
					emp.getStatus().name()
			});
		}
	}

	private void exibirRelatorioEmAtraso() {
		String[] colunas = { "Código", "Usuário", "Item", "Data Emp.", "Previsão", "Dias Atraso", "Multa Estimada" };
		modeloTabela.setDataVector(new Object[0][0], colunas);
		String dataRef = txtDataRef.getText();
		try {
			List<Emprestimo> lista = biblioteca.relatorioEmprestimosEmAtraso(dataRef);
			for (Emprestimo emp : lista) {
				int diasAtraso = emp.calcularDiasAtraso(dataRef);
				double multaEstimada = emp.calcularMulta(diasAtraso);
				modeloTabela.addRow(new Object[] {
						emp.getCodigo(),
						emp.getUsuario().getNome() + " (" + emp.getUsuario().getCpf() + ")",
						"[" + emp.getItem().getCodigo() + "] " + emp.getItem().getTitulo(),
						emp.getDataEmprestimo(),
						emp.getDataPrevistaDevolucao(),
						Integer.valueOf(diasAtraso),
						String.format("R$ %.2f", multaEstimada)
				});
			}
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void exibirRelatorioHistoricoUsuario() {
		String[] colunas = { "Código", "Item", "Data Emp.", "Previsão", "Devolução Real", "Renovações", "Status", "Multa" };
		modeloTabela.setDataVector(new Object[0][0], colunas);
		OpcaoUsuario opUsuario = (OpcaoUsuario) cbUsuario.getSelectedItem();
		if (opUsuario == null) {
			return;
		}
		try {
			List<Emprestimo> lista = biblioteca.relatorioHistoricoUsuario(opUsuario.getUsuario().getCpf());
			for (Emprestimo emp : lista) {
				String devReal = (emp.getDataDevolucaoReal() != null) ? emp.getDataDevolucaoReal() : "-";
				modeloTabela.addRow(new Object[] {
						emp.getCodigo(),
						"[" + emp.getItem().getCodigo() + "] " + emp.getItem().getTitulo(),
						emp.getDataEmprestimo(),
						emp.getDataPrevistaDevolucao(),
						devReal,
						Integer.valueOf(emp.getRenovacoes()),
						emp.getStatus().name(),
						String.format("R$ %.2f", emp.getMultaGerada())
				});
			}
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void exibirRelatorioItensMaisEmprestados() {
		String[] colunas = { "Posição", "Código", "Tipo", "Título", "Autor", "Categoria", "Qtd. Empréstimos", "Disponível" };
		modeloTabela.setDataVector(new Object[0][0], colunas);
		List<ItemAcervo> lista = biblioteca.relatorioItensMaisEmprestados();
		Map<String, Integer> contagens = biblioteca.obterContagemEmprestimosPorItem();
		for (int i = 0; i < lista.size(); i++) {
			ItemAcervo item = lista.get(i);
			Integer qtd = contagens.get(item.getCodigo());
			int total = (qtd != null) ? qtd.intValue() : 0;
			modeloTabela.addRow(new Object[] {
					Integer.valueOf(i + 1),
					item.getCodigo(),
					item.getTipo(),
					item.getTitulo(),
					item.getAutor(),
					item.getCategoria(),
					Integer.valueOf(total),
					item.getDisponivel() ? "Sim" : "Não"
			});
		}
	}

	private void aplicarFiltroRapido() {
		String texto = txtFiltro.getText();
		if (texto == null || texto.trim().isEmpty()) {
			sorter.setRowFilter(null);
			return;
		}
		final String termo = texto.trim().toLowerCase();
		sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
			@Override
			public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
				int colunas = entry.getValueCount();
				for (int i = 0; i < colunas; i++) {
					String val = entry.getStringValue(i);
					if (val != null && val.toLowerCase().contains(termo)) {
						return true;
					}
				}
				return false;
			}
		});
	}

	private void exportarCsv() {
		if (modeloTabela.getColumnCount() == 0) {
			JOptionPane.showMessageDialog(this, "Não há relatório gerado para exportar.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Exportar Relatório em CSV");
		chooser.setFileFilter(new FileNameExtensionFilter("Arquivos CSV (*.csv)", "csv"));
		chooser.setSelectedFile(new File("relatorio_biblioteca.csv"));

		if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File arquivo = chooser.getSelectedFile();
		if (!arquivo.getName().toLowerCase().endsWith(".csv")) {
			arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".csv");
		}

		List<String> cabecalhos = new ArrayList<String>();
		for (int c = 0; c < modeloTabela.getColumnCount(); c++) {
			cabecalhos.add(modeloTabela.getColumnName(c));
		}

		List<List<String>> linhas = new ArrayList<List<String>>();
		for (int viewRow = 0; viewRow < tabela.getRowCount(); viewRow++) {
			int modelRow = tabela.convertRowIndexToModel(viewRow);
			List<String> linha = new ArrayList<String>();
			for (int c = 0; c < modeloTabela.getColumnCount(); c++) {
				Object val = modeloTabela.getValueAt(modelRow, c);
				linha.add(val != null ? val.toString() : "");
			}
			linhas.add(linha);
		}

		try {
			ExportadorCSV.exportar(arquivo, cabecalhos, linhas);
			JOptionPane.showMessageDialog(this,
					"Relatório exportado com sucesso para:\n" + arquivo.getAbsolutePath(),
					"Exportação CSV", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this,
					"Erro ao exportar arquivo CSV: " + ex.getMessage(),
					"Erro de E/S", JOptionPane.ERROR_MESSAGE);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origem = e.getSource();
		if (origem == btnGerar) {
			gerarRelatorioAtual();
		} else if (origem == btnFiltrar) {
			aplicarFiltroRapido();
		} else if (origem == btnLimparFiltro) {
			txtFiltro.setText("");
			sorter.setRowFilter(null);
		} else if (origem == btnExportarCsv) {
			exportarCsv();
		} else if (origem == btnAtualizarGraficos) {
			atualizarGraficos();
		}
	}

	@Override
	public void itemStateChanged(ItemEvent e) {
		if (e.getSource() == cbTipoRelatorio && e.getStateChange() == ItemEvent.SELECTED) {
			atualizarVisibilidadeParametros();
			gerarRelatorioAtual();
		}
	}
}
