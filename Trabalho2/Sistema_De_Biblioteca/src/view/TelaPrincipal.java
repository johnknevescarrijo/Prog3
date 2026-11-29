package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import exception.PersistenciaException;
import exception.ValidacaoException;
import service.Biblioteca;

public class TelaPrincipal extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String CARD_ACERVO = "ACERVO";
	private static final String CARD_USUARIOS = "USUARIOS";
	private static final String CARD_EMPRESTIMOS = "EMPRESTIMOS";
	private static final String CARD_RELATORIOS = "RELATORIOS";

	private Biblioteca biblioteca;

	private CardLayout cardLayout;
	private JPanel painelConteudo;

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
	private JMenuItem menuItemSobre;

	public TelaPrincipal(Biblioteca biblioteca) {
		super("Sistema de Gestão de Biblioteca");
		this.biblioteca = biblioteca;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1050, 680);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(5, 5));

		criarMenuBar();
		criarBarraAtalhos();
		criarPaineisCentrais();

		mostrarModulo(CARD_ACERVO);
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

		JMenu menuAjuda = new JMenu("Ajuda");
		menuItemSobre = new JMenuItem("Sobre");
		menuItemSobre.addActionListener(this);
		menuAjuda.add(menuItemSobre);

		menuBar.add(menuModulos);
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
		} else if (origem == menuItemSobre) {
			exibirSobre();
		}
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
				TelaPrincipal tela = new TelaPrincipal(biblioteca);
				tela.setVisible(true);
			}
		});
	}
}
