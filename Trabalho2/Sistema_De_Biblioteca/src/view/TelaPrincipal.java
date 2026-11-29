package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import exception.BibliotecaException;
import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Operador;
import persistence.SeedDados;
import service.Biblioteca;
import service.ServicoAutenticacao;

public class TelaPrincipal extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String CARD_ACERVO = "ACERVO";
	private static final String CARD_USUARIOS = "USUARIOS";
	private static final String CARD_EMPRESTIMOS = "EMPRESTIMOS";
	private static final String CARD_RELATORIOS = "RELATORIOS";

	private Biblioteca biblioteca;
	private ServicoAutenticacao servicoAuth;
	private Operador operadorLogado;

	private CardLayout cardLayout;
	private JPanel painelConteudo;
	private JLabel lblRodapeOperador;

	private PainelAcervo painelAcervo;
	private PainelUsuarios painelUsuarios;
	private PainelEmprestimos painelEmprestimos;
	private PainelRelatorios painelRelatorios;

	private JButton btnAcervo;
	private JButton btnUsuarios;
	private JButton btnEmprestimos;
	private JButton btnRelatorios;

	private JMenuItem menuItemAcervo;
	private JMenuItem menuItemUsuarios;
	private JMenuItem menuItemEmprestimos;
	private JMenuItem menuItemRelatorios;
	private JMenuItem menuItemSair;
	private JMenuItem menuItemTrocarUsuario;
	private JMenuItem menuItemGerenciarOperadores;
	private JMenuItem menuItemPopularExemplos;
	private JMenuItem menuItemSobre;

	public TelaPrincipal(Biblioteca biblioteca) {
		this(biblioteca, null, null);
	}

	public TelaPrincipal(Biblioteca biblioteca, ServicoAutenticacao servicoAuth, Operador operadorLogado) {
		super("Sistema de Gestão de Biblioteca");
		this.biblioteca = biblioteca;
		this.servicoAuth = servicoAuth;
		this.operadorLogado = operadorLogado;
		inicializarComponentes();
		aplicarOperadorLogado();
	}

	private void inicializarComponentes() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1050, 680);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(5, 5));

		criarMenuBar();
		criarBarraAtalhos();
		criarPaineisCentrais();
		criarRodape();

		mostrarModulo(CARD_ACERVO);
	}

	private void criarRodape() {
		lblRodapeOperador = new JLabel("Operador: -");
		lblRodapeOperador.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
		add(lblRodapeOperador, BorderLayout.SOUTH);
	}

	private void aplicarOperadorLogado() {
		if (operadorLogado != null) {
			String info = operadorLogado.getNome() + " (" + operadorLogado.getPerfil().getRotulo() + ")";
			setTitle("Sistema de Gestão de Biblioteca - " + info);
			lblRodapeOperador.setText("Operador logado: " + info + " | Login: " + operadorLogado.getLogin());
		} else {
			setTitle("Sistema de Gestão de Biblioteca");
			lblRodapeOperador.setText("Operador logado: Modo sem autenticação");
		}
		boolean admin = servicoAuth != null && operadorLogado != null && operadorLogado.isAdministrador();
		menuItemGerenciarOperadores.setEnabled(admin);
		menuItemPopularExemplos.setEnabled(operadorLogado == null || operadorLogado.isAdministrador());
		menuItemTrocarUsuario.setEnabled(servicoAuth != null);
		painelAcervo.setOperadorLogado(operadorLogado);
		painelUsuarios.setOperadorLogado(operadorLogado);
	}

	private void criarMenuBar() {
		JMenuBar menuBar = new JMenuBar();

		JMenu menuModulos = new JMenu("Módulos");
		menuItemAcervo = new JMenuItem("Acervo");
		menuItemUsuarios = new JMenuItem("Usuários");
		menuItemEmprestimos = new JMenuItem("Empréstimos e Reservas");
		menuItemRelatorios = new JMenuItem("Relatórios");
		menuItemSair = new JMenuItem("Sair");

		menuItemAcervo.addActionListener(this);
		menuItemUsuarios.addActionListener(this);
		menuItemEmprestimos.addActionListener(this);
		menuItemRelatorios.addActionListener(this);
		menuItemSair.addActionListener(this);

		menuModulos.add(menuItemAcervo);
		menuModulos.add(menuItemUsuarios);
		menuModulos.add(menuItemEmprestimos);
		menuModulos.add(menuItemRelatorios);
		menuModulos.addSeparator();
		menuModulos.add(menuItemSair);

		JMenu menuConta = new JMenu("Conta");
		menuItemTrocarUsuario = new JMenuItem("Trocar Usuário");
		menuItemGerenciarOperadores = new JMenuItem("Gerenciar Operadores");
		menuItemPopularExemplos = new JMenuItem("Popular Dados de Exemplo");
		menuItemTrocarUsuario.addActionListener(this);
		menuItemGerenciarOperadores.addActionListener(this);
		menuItemPopularExemplos.addActionListener(this);
		menuConta.add(menuItemTrocarUsuario);
		menuConta.add(menuItemGerenciarOperadores);
		menuConta.addSeparator();
		menuConta.add(menuItemPopularExemplos);

		JMenu menuAjuda = new JMenu("Ajuda");
		menuItemSobre = new JMenuItem("Sobre");
		menuItemSobre.addActionListener(this);
		menuAjuda.add(menuItemSobre);

		menuBar.add(menuModulos);
		menuBar.add(menuConta);
		menuBar.add(menuAjuda);
		setJMenuBar(menuBar);
	}

	private void criarBarraAtalhos() {
		JPanel painelAtalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

		btnAcervo = new JButton("Acervo");
		btnUsuarios = new JButton("Usuários");
		btnEmprestimos = new JButton("Empréstimos e Reservas");
		btnRelatorios = new JButton("Relatórios");

		btnAcervo.addActionListener(this);
		btnUsuarios.addActionListener(this);
		btnEmprestimos.addActionListener(this);
		btnRelatorios.addActionListener(this);

		painelAtalhos.add(btnAcervo);
		painelAtalhos.add(btnUsuarios);
		painelAtalhos.add(btnEmprestimos);
		painelAtalhos.add(btnRelatorios);

		add(painelAtalhos, BorderLayout.NORTH);
	}

	private void criarPaineisCentrais() {
		cardLayout = new CardLayout();
		painelConteudo = new JPanel(cardLayout);

		painelAcervo = new PainelAcervo(biblioteca);
		painelUsuarios = new PainelUsuarios(biblioteca);
		painelEmprestimos = new PainelEmprestimos(biblioteca);
		painelRelatorios = new PainelRelatorios(biblioteca);

		painelConteudo.add(painelAcervo, CARD_ACERVO);
		painelConteudo.add(painelUsuarios, CARD_USUARIOS);
		painelConteudo.add(painelEmprestimos, CARD_EMPRESTIMOS);
		painelConteudo.add(painelRelatorios, CARD_RELATORIOS);

		add(painelConteudo, BorderLayout.CENTER);
	}

	private void mostrarModulo(String card) {
		if (CARD_ACERVO.equals(card)) {
			painelAcervo.atualizarDados();
		} else if (CARD_USUARIOS.equals(card)) {
			painelUsuarios.atualizarDados();
		} else if (CARD_EMPRESTIMOS.equals(card)) {
			painelEmprestimos.atualizarDados();
		} else if (CARD_RELATORIOS.equals(card)) {
			painelRelatorios.atualizarDados();
		}
		cardLayout.show(painelConteudo, card);
	}

	private void confirmarSaida() {
		int opcao = JOptionPane.showConfirmDialog(
				this,
				"Deseja realmente sair do sistema?",
				"Confirmar Saída",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE);
		if (opcao == JOptionPane.YES_OPTION) {
			dispose();
			System.exit(0);
		}
	}

	private void exibirSobre() {
		JOptionPane.showMessageDialog(
				this,
				"Sistema de Gestão de Biblioteca\n"
						+ "Módulos: Acervo, Usuários, Empréstimos, Reservas e Relatórios.\n"
						+ "Interface gráfica em Java Swing.",
				"Sobre o Sistema",
				JOptionPane.INFORMATION_MESSAGE);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origem = e.getSource();
		if (origem == btnAcervo || origem == menuItemAcervo) {
			mostrarModulo(CARD_ACERVO);
		} else if (origem == btnUsuarios || origem == menuItemUsuarios) {
			mostrarModulo(CARD_USUARIOS);
		} else if (origem == btnEmprestimos || origem == menuItemEmprestimos) {
			mostrarModulo(CARD_EMPRESTIMOS);
		} else if (origem == btnRelatorios || origem == menuItemRelatorios) {
			mostrarModulo(CARD_RELATORIOS);
		} else if (origem == menuItemSair) {
			confirmarSaida();
		} else if (origem == menuItemTrocarUsuario) {
			trocarUsuario();
		} else if (origem == menuItemGerenciarOperadores) {
			abrirGerenciamentoOperadores();
		} else if (origem == menuItemPopularExemplos) {
			popularDadosDeExemplo();
		} else if (origem == menuItemSobre) {
			exibirSobre();
		}
	}

	private void atualizarTodosPaineis() {
		painelAcervo.atualizarDados();
		painelUsuarios.atualizarDados();
		painelEmprestimos.atualizarDados();
		painelRelatorios.atualizarDados();
	}

	private void popularDadosDeExemplo() {
		if (operadorLogado != null && !operadorLogado.isAdministrador()) {
			JOptionPane.showMessageDialog(this,
					"Acesso negado: apenas Administradores podem popular dados de exemplo.",
					"Permissão Insuficiente", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			SeedDados.ResultadoSeed res = SeedDados.carregarExemplosFaltantes(biblioteca);
			atualizarTodosPaineis();
			JOptionPane.showMessageDialog(this,
					"Carga de exemplos concluída!\n"
							+ "Itens adicionados: " + res.getItensAdicionados() + "\n"
							+ "Usuários adicionados: " + res.getUsuariosAdicionados() + "\n"
							+ "Empréstimos adicionados: " + res.getEmprestimosAdicionados(),
					"Popular Dados de Exemplo", JOptionPane.INFORMATION_MESSAGE);
		} catch (BibliotecaException ex) {
			JOptionPane.showMessageDialog(this,
					"Erro ao popular dados de exemplo: " + ex.getMessage(),
					"Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void trocarUsuario() {
		if (servicoAuth == null) {
			return;
		}
		TelaLogin loginDialog = new TelaLogin(this, servicoAuth);
		Operador novoOperador = loginDialog.exibirDialogo();
		if (novoOperador != null) {
			this.operadorLogado = novoOperador;
			aplicarOperadorLogado();
		}
	}

	private void abrirGerenciamentoOperadores() {
		if (servicoAuth == null || operadorLogado == null || !operadorLogado.isAdministrador()) {
			return;
		}
		DialogoOperadores dialogo = new DialogoOperadores(this, servicoAuth, operadorLogado);
		dialogo.setVisible(true);
	}

	public static Biblioteca inicializarBibliotecaComDialogo() {
		try {
			return new Biblioteca(true);
		} catch (PersistenciaException e) {
			Object[] opcoes = { "Continuar em Memória", "Sair" };
			int escolha = JOptionPane.showOptionDialog(
					null,
					"Não foi possível conectar ao banco de dados MySQL.\n"
							+ "Detalhes: " + e.getMessage() + "\n\n"
							+ "Deseja continuar operando apenas em memória (sem persistência)?",
					"Erro de Persistência",
					JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE,
					null,
					opcoes,
					opcoes[0]);
			if (escolha == JOptionPane.YES_OPTION) {
				return new Biblioteca();
			}
			return null;
		} catch (ValidacaoException e) {
			JOptionPane.showMessageDialog(
					null,
					"Erro ao validar dados carregados do banco: " + e.getMessage(),
					"Erro de Inicialização",
					JOptionPane.ERROR_MESSAGE);
			return null;
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				Biblioteca biblioteca = inicializarBibliotecaComDialogo();
				if (biblioteca == null) {
					System.exit(0);
					return;
				}
				try {
					ServicoAutenticacao servicoAuth = new ServicoAutenticacao(biblioteca.isUsarPersistencia());
					TelaLogin login = new TelaLogin(null, servicoAuth);
					Operador operador = login.exibirDialogo();
					if (operador == null) {
						System.exit(0);
						return;
					}
					TelaPrincipal tela = new TelaPrincipal(biblioteca, servicoAuth, operador);
					tela.setVisible(true);
				} catch (PersistenciaException | ValidacaoException ex) {
					JOptionPane.showMessageDialog(
							null,
							"Erro ao inicializar serviço de autenticação: " + ex.getMessage(),
							"Erro de Autenticação",
							JOptionPane.ERROR_MESSAGE);
					System.exit(0);
				}
			}
		});
	}
}
