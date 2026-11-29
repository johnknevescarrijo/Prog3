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
import javax.swing.SwingWorker;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import exception.BibliotecaException;
import model.DadosLivroISBN;
import model.ItemAcervo;
import model.Jornal;
import model.Livro;
import model.Operador;
import model.Revista;
import model.Tese;
import model.Usuario;
import service.Biblioteca;
import service.BuscadorISBNService;

public class PainelAcervo extends JPanel implements ActionListener, ItemListener {

	private static final long serialVersionUID = 1L;

	private static final String TIPO_LIVRO = "Livro";
	private static final String TIPO_REVISTA = "Revista";
	private static final String TIPO_JORNAL = "Jornal";
	private static final String TIPO_TESE = "Tese";

	private Biblioteca biblioteca;
	private Operador operadorLogado;

	private JComboBox<String> cbTipo;
	private JTextField txtCodigo;
	private JTextField txtTitulo;
	private JTextField txtAutor;
	private JTextField txtCategoria;
	private JTextField txtAno;

	private CardLayout cardEspecificos;
	private JPanel painelEspecificos;

	private JTextField txtIsbn;
	private JTextField txtPaginas;
	private JButton btnSimularScanner;
	private JButton btnBuscarIsbnApi;
	private final BuscadorISBNService buscadorIsbnService = new BuscadorISBNService();

	private JTextField txtEdicao;
	private JTextField txtMes;

	private JTextField txtDataEdicao;
	private JTextField txtCidade;

	private JTextField txtInstituicao;
	private JTextField txtOrientador;
	private JTextField txtGrau;

	private JButton btnCadastrar;
	private JButton btnEditar;
	private JButton btnExcluir;
	private JButton btnLimpar;

	private JTextField txtBusca;
	private JButton btnPesquisar;
	private JButton btnListarTodos;

	private DefaultTableModel modeloTabela;
	private JTable tabela;
	private TableRowSorter<DefaultTableModel> sorter;

	public PainelAcervo(Biblioteca biblioteca) {
		this.biblioteca = biblioteca;
		inicializarComponentes();
		atualizarDados();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel painelSuperior = new JPanel(new BorderLayout(8, 8));
		painelSuperior.setBorder(BorderFactory.createTitledBorder("Cadastro e Edição de Itens do Acervo"));

		JPanel painelComum = new JPanel(new GridLayout(3, 4, 8, 6));
		cbTipo = new JComboBox<String>(new String[] { TIPO_LIVRO, TIPO_REVISTA, TIPO_JORNAL, TIPO_TESE });
		cbTipo.addItemListener(this);

		txtCodigo = new JTextField();
		txtTitulo = new JTextField();
		txtAutor = new JTextField();
		txtCategoria = new JTextField();
		txtAno = new JTextField();

		painelComum.add(new JLabel("Tipo:"));
		painelComum.add(cbTipo);
		painelComum.add(new JLabel("Código:"));
		painelComum.add(txtCodigo);

		painelComum.add(new JLabel("Título:"));
		painelComum.add(txtTitulo);
		painelComum.add(new JLabel("Autor:"));
		painelComum.add(txtAutor);

		painelComum.add(new JLabel("Categoria:"));
		painelComum.add(txtCategoria);
		painelComum.add(new JLabel("Ano Publicação:"));
		painelComum.add(txtAno);

		cardEspecificos = new CardLayout();
		painelEspecificos = new JPanel(cardEspecificos);

		JPanel cardLivro = new JPanel(new GridLayout(1, 4, 8, 6));
		txtIsbn = new JTextField();
		txtPaginas = new JTextField();
		btnSimularScanner = new JButton("Simular Scanner");
		btnBuscarIsbnApi = new JButton("Buscar ISBN (API)");
		btnSimularScanner.addActionListener(this);
		btnBuscarIsbnApi.addActionListener(this);

		JPanel painelIsbn = new JPanel(new BorderLayout(4, 0));
		JPanel painelBotoesIsbn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
		painelBotoesIsbn.add(btnSimularScanner);
		painelBotoesIsbn.add(btnBuscarIsbnApi);
		painelIsbn.add(txtIsbn, BorderLayout.CENTER);
		painelIsbn.add(painelBotoesIsbn, BorderLayout.EAST);

		cardLivro.add(new JLabel("ISBN:"));
		cardLivro.add(painelIsbn);
		cardLivro.add(new JLabel("Nº Páginas:"));
		cardLivro.add(txtPaginas);

		JPanel cardRevista = new JPanel(new GridLayout(1, 4, 8, 6));
		txtEdicao = new JTextField();
		txtMes = new JTextField();
		cardRevista.add(new JLabel("Edição:"));
		cardRevista.add(txtEdicao);
		cardRevista.add(new JLabel("Mês (1-12):"));
		cardRevista.add(txtMes);

		JPanel cardJornal = new JPanel(new GridLayout(1, 4, 8, 6));
		txtDataEdicao = new JTextField();
		txtCidade = new JTextField();
		cardJornal.add(new JLabel("Data Edição (dd/MM/aaaa):"));
		cardJornal.add(txtDataEdicao);
		cardJornal.add(new JLabel("Cidade:"));
		cardJornal.add(txtCidade);

		JPanel cardTese = new JPanel(new GridLayout(1, 6, 8, 6));
		txtInstituicao = new JTextField();
		txtOrientador = new JTextField();
		txtGrau = new JTextField();
		cardTese.add(new JLabel("Instituição:"));
		cardTese.add(txtInstituicao);
		cardTese.add(new JLabel("Orientador:"));
		cardTese.add(txtOrientador);
		cardTese.add(new JLabel("Grau:"));
		cardTese.add(txtGrau);

		painelEspecificos.add(cardLivro, TIPO_LIVRO);
		painelEspecificos.add(cardRevista, TIPO_REVISTA);
		painelEspecificos.add(cardJornal, TIPO_JORNAL);
		painelEspecificos.add(cardTese, TIPO_TESE);

		JPanel painelBotoesForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		btnCadastrar = new JButton("Cadastrar");
		btnEditar = new JButton("Editar Selecionado");
		btnExcluir = new JButton("Excluir Selecionado");
		btnLimpar = new JButton("Limpar");

		btnCadastrar.addActionListener(this);
		btnEditar.addActionListener(this);
		btnExcluir.addActionListener(this);
		btnLimpar.addActionListener(this);

		painelBotoesForm.add(btnCadastrar);
		painelBotoesForm.add(btnEditar);
		painelBotoesForm.add(btnExcluir);
		painelBotoesForm.add(btnLimpar);

		painelSuperior.add(painelComum, BorderLayout.NORTH);
		painelSuperior.add(painelEspecificos, BorderLayout.CENTER);
		painelSuperior.add(painelBotoesForm, BorderLayout.SOUTH);

		JPanel painelCentral = new JPanel(new BorderLayout(6, 6));

		JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		painelBusca.add(new JLabel("Buscar (código, título, autor, categoria, ISBN):"));
		txtBusca = new JTextField(25);
		btnPesquisar = new JButton("Pesquisar");
		btnListarTodos = new JButton("Listar Todos");

		btnPesquisar.addActionListener(this);
		btnListarTodos.addActionListener(this);

		painelBusca.add(txtBusca);
		painelBusca.add(btnPesquisar);
		painelBusca.add(btnListarTodos);

		String[] colunas = { "Código", "Tipo", "Título", "Autor", "Categoria", "Ano", "Detalhes", "Disponível", "Reservas" };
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
					carregarItemSelecionadoNoFormulario();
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
		carregarTabela(biblioteca.listarItens());
	}

	private void carregarTabela(List<ItemAcervo> itens) {
		modeloTabela.setRowCount(0);
		for (ItemAcervo item : itens) {
			Object[] linha = new Object[] {
					item.getCodigo(),
					item.getTipo(),
					item.getTitulo(),
					item.getAutor(),
					item.getCategoria(),
					Integer.valueOf(item.getAnoPublicacao()),
					obterDetalhesItem(item),
					item.getDisponivel() ? "Sim" : "Não",
					Integer.valueOf(item.getFilaDeEspera().size())
			};
			modeloTabela.addRow(linha);
		}
	}

	private String obterDetalhesItem(ItemAcervo item) {
		if (item instanceof Livro) {
			Livro l = (Livro) item;
			return "ISBN: " + l.getIsbn() + " | Páginas: " + l.getNumeroPaginas();
		}
		if (item instanceof Revista) {
			Revista r = (Revista) item;
			return "Edição: " + r.getEdicao() + " | Mês: " + r.getMes();
		}
		if (item instanceof Jornal) {
			Jornal j = (Jornal) item;
			return "Data: " + j.getDataEdicao() + " | Cidade: " + j.getCidade();
		}
		if (item instanceof Tese) {
			Tese t = (Tese) item;
			return "Instituição: " + t.getInstituicao() + " | Orientador: " + t.getOrientador() + " | Grau: " + t.getGrau();
		}
		return "";
	}

	private int lerInteiro(String texto, String nomeCampo) throws NumberFormatException {
		String t = (texto == null) ? "" : texto.trim();
		if (t.isEmpty()) {
			throw new NumberFormatException("O campo '" + nomeCampo + "' deve ser um número inteiro.");
		}
		return Integer.parseInt(t);
	}

	private ItemAcervo construirItemDoFormulario() throws BibliotecaException {
		String tipo = (String) cbTipo.getSelectedItem();
		String codigo = txtCodigo.getText();
		String titulo = txtTitulo.getText();
		String autor = txtAutor.getText();
		String categoria = txtCategoria.getText();
		int ano = lerInteiro(txtAno.getText(), "Ano Publicação");

		if (TIPO_LIVRO.equals(tipo)) {
			int paginas = lerInteiro(txtPaginas.getText(), "Nº Páginas");
			return new Livro(codigo, titulo, autor, categoria, ano, txtIsbn.getText(), paginas);
		}
		if (TIPO_REVISTA.equals(tipo)) {
			int mes = lerInteiro(txtMes.getText(), "Mês");
			return new Revista(codigo, titulo, autor, categoria, ano, txtEdicao.getText(), mes);
		}
		if (TIPO_JORNAL.equals(tipo)) {
			return new Jornal(codigo, titulo, autor, categoria, ano, txtDataEdicao.getText(), txtCidade.getText());
		}
		return new Tese(codigo, titulo, autor, categoria, ano,
				txtInstituicao.getText(), txtOrientador.getText(), txtGrau.getText());
	}

	private void cadastrar() {
		try {
			ItemAcervo item = construirItemDoFormulario();
			biblioteca.cadastrarItem(item);
			JOptionPane.showMessageDialog(this, "Item cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Informe números válidos para campos numéricos (" + ex.getMessage() + ").",
					"Erro de Validação", JOptionPane.ERROR_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void editarSelecionado() {
		try {
			String codigo = txtCodigo.getText();
			ItemAcervo existente = biblioteca.buscarItemPorCodigo(codigo);
			ItemAcervo atualizado = construirItemDoFormulario();

			atualizado.setDisponivel(existente.getDisponivel());
			for (Usuario u : existente.getFilaDeEspera()) {
				atualizado.adicionarReserva(u);
			}

			biblioteca.editarItem(atualizado);
			JOptionPane.showMessageDialog(this, "Item atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Informe números válidos para campos numéricos (" + ex.getMessage() + ").",
					"Erro de Validação", JOptionPane.ERROR_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void excluirSelecionado() {
		if (!podeExcluir()) {
			JOptionPane.showMessageDialog(this,
					"Acesso negado: apenas Administradores podem excluir itens do acervo.",
					"Permissão Insuficiente", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String codigo = obterCodigoSelecionadoOuCampo();
		if (codigo == null || codigo.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um item na tabela ou informe o código.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int confirmacao = JOptionPane.showConfirmDialog(
				this,
				"Deseja realmente excluir o item '" + codigo.trim() + "'?",
				"Confirmar Exclusão",
				JOptionPane.YES_NO_OPTION);
		if (confirmacao != JOptionPane.YES_OPTION) {
			return;
		}
		try {
			biblioteca.excluirItem(codigo);
			JOptionPane.showMessageDialog(this, "Item excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparFormulario();
			atualizarDados();
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private String obterCodigoSelecionadoOuCampo() {
		int viewRow = tabela.getSelectedRow();
		if (viewRow >= 0) {
			int modelRow = tabela.convertRowIndexToModel(viewRow);
			Object valor = modeloTabela.getValueAt(modelRow, 0);
			if (valor != null) {
				return valor.toString();
			}
		}
		return txtCodigo.getText();
	}

	private void carregarItemSelecionadoNoFormulario() {
		int viewRow = tabela.getSelectedRow();
		if (viewRow < 0) {
			return;
		}
		int modelRow = tabela.convertRowIndexToModel(viewRow);
		Object valorCodigo = modeloTabela.getValueAt(modelRow, 0);
		if (valorCodigo == null) {
			return;
		}
		try {
			ItemAcervo item = biblioteca.buscarItemPorCodigo(valorCodigo.toString());
			txtCodigo.setText(item.getCodigo());
			txtCodigo.setEditable(false);
			btnCadastrar.setEnabled(false);
			txtTitulo.setText(item.getTitulo());
			txtAutor.setText(item.getAutor());
			txtCategoria.setText(item.getCategoria());
			txtAno.setText(String.valueOf(item.getAnoPublicacao()));

			if (item instanceof Livro) {
				cbTipo.setSelectedItem(TIPO_LIVRO);
				Livro l = (Livro) item;
				txtIsbn.setText(l.getIsbn());
				txtPaginas.setText(String.valueOf(l.getNumeroPaginas()));
			} else if (item instanceof Revista) {
				cbTipo.setSelectedItem(TIPO_REVISTA);
				Revista r = (Revista) item;
				txtEdicao.setText(r.getEdicao());
				txtMes.setText(String.valueOf(r.getMes()));
			} else if (item instanceof Jornal) {
				cbTipo.setSelectedItem(TIPO_JORNAL);
				Jornal j = (Jornal) item;
				txtDataEdicao.setText(j.getDataEdicao());
				txtCidade.setText(j.getCidade());
			} else if (item instanceof Tese) {
				cbTipo.setSelectedItem(TIPO_TESE);
				Tese t = (Tese) item;
				txtInstituicao.setText(t.getInstituicao());
				txtOrientador.setText(t.getOrientador());
				txtGrau.setText(t.getGrau());
			}
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void limparFormulario() {
		txtCodigo.setText("");
		txtCodigo.setEditable(true);
		btnCadastrar.setEnabled(true);
		txtTitulo.setText("");
		txtAutor.setText("");
		txtCategoria.setText("");
		txtAno.setText("");
		txtIsbn.setText("");
		txtPaginas.setText("");
		txtEdicao.setText("");
		txtMes.setText("");
		txtDataEdicao.setText("");
		txtCidade.setText("");
		txtInstituicao.setText("");
		txtOrientador.setText("");
		txtGrau.setText("");
		tabela.clearSelection();
	}

	private void pesquisar() {
		String termo = txtBusca.getText();
		carregarTabela(biblioteca.pesquisarItens(termo));
	}

	private void simularScannerIsbn() {
		List<String> exemplos = BuscadorISBNService.listarIsbnsExemplo();
		String[] opcoes = exemplos.toArray(new String[0]);
		Object escolhido = JOptionPane.showInputDialog(
				this,
				"Simulação de leitor de código de barras.\nSelecione um ISBN ou confirme para leitura automática:",
				"Simular Scanner ISBN",
				JOptionPane.QUESTION_MESSAGE,
				null,
				opcoes,
				opcoes[0]);
		String isbn = (escolhido != null) ? escolhido.toString() : BuscadorISBNService.simularLeituraCodigoBarras();
		txtIsbn.setText(isbn);
		buscarIsbnNaApi();
	}

	private void buscarIsbnNaApi() {
		final String isbnInformado = txtIsbn.getText();
		btnSimularScanner.setEnabled(false);
		btnBuscarIsbnApi.setEnabled(false);

		SwingWorker<DadosLivroISBN, Void> worker = new SwingWorker<DadosLivroISBN, Void>() {
			@Override
			protected DadosLivroISBN doInBackground() throws Exception {
				return buscadorIsbnService.buscarPorIsbn(isbnInformado);
			}

			@Override
			protected void done() {
				btnSimularScanner.setEnabled(true);
				btnBuscarIsbnApi.setEnabled(true);
				try {
					DadosLivroISBN dados = get();
					txtIsbn.setText(dados.getIsbn());
					txtTitulo.setText(dados.getTitulo());
					txtAutor.setText(dados.getAutor());
					txtCategoria.setText(dados.getCategoria());
					if (dados.getAnoPublicacao() > 0) {
						txtAno.setText(String.valueOf(dados.getAnoPublicacao()));
					}
					if (dados.getNumeroPaginas() > 0) {
						txtPaginas.setText(String.valueOf(dados.getNumeroPaginas()));
					}
					JOptionPane.showMessageDialog(PainelAcervo.this,
							"Dados carregados automaticamente via " + dados.getFonte() + "!",
							"Busca ISBN", JOptionPane.INFORMATION_MESSAGE);
				} catch (Exception ex) {
					Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
					JOptionPane.showMessageDialog(PainelAcervo.this,
							causa.getMessage(),
							"Busca ISBN", JOptionPane.WARNING_MESSAGE);
				}
			}
		};
		worker.execute();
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
		} else if (origem == btnLimpar) {
			limparFormulario();
		} else if (origem == btnPesquisar) {
			pesquisar();
		} else if (origem == btnListarTodos) {
			txtBusca.setText("");
			atualizarDados();
		} else if (origem == btnSimularScanner) {
			simularScannerIsbn();
		} else if (origem == btnBuscarIsbnApi) {
			buscarIsbnNaApi();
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
