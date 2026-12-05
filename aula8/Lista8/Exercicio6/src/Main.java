import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ItemListener {
	private JLabel labelTexto;
	private JCheckBox checkNegrito, checkItalico;
	private JRadioButton radioPequeno, radioMedio, radioGrande;
	private ButtonGroup grupoTamanho;
	private JPanel painelEstilo, painelTamanho;

	public Main() {
		this.labelTexto = new JLabel("Texto de exemplo", JLabel.CENTER);
		this.labelTexto.setFont(new Font("Arial", Font.PLAIN, 18));

		this.checkNegrito = new JCheckBox("Negrito");
		this.checkItalico = new JCheckBox("Itálico");
		this.checkNegrito.addItemListener(this);
		this.checkItalico.addItemListener(this);

		this.painelEstilo = new JPanel();
		this.painelEstilo.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
		this.painelEstilo.add(this.checkNegrito);
		this.painelEstilo.add(this.checkItalico);

		this.radioPequeno = new JRadioButton("Pequeno");
		this.radioMedio = new JRadioButton("Médio");
		this.radioGrande = new JRadioButton("Grande");
		this.radioMedio.setSelected(true);

		this.grupoTamanho = new ButtonGroup();
		this.grupoTamanho.add(this.radioPequeno);
		this.grupoTamanho.add(this.radioMedio);
		this.grupoTamanho.add(this.radioGrande);

		this.radioPequeno.addItemListener(this);
		this.radioMedio.addItemListener(this);
		this.radioGrande.addItemListener(this);

		this.painelTamanho = new JPanel();
		this.painelTamanho.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
		this.painelTamanho.add(this.radioPequeno);
		this.painelTamanho.add(this.radioMedio);
		this.painelTamanho.add(this.radioGrande);

		this.setTitle("Preferências de Texto");
		this.setSize(360, 200);
		this.setLocation(150, 100);

		this.getContentPane().setLayout(new GridLayout(3, 1));
		this.getContentPane().add(this.labelTexto);
		this.getContentPane().add(this.painelEstilo);
		this.getContentPane().add(this.painelTamanho);
	}

	public void itemStateChanged(ItemEvent e) {
		int estilo = Font.PLAIN;
		if (this.checkNegrito.isSelected() && this.checkItalico.isSelected()) {
			estilo = Font.BOLD + Font.ITALIC;
		} else if (this.checkNegrito.isSelected()) {
			estilo = Font.BOLD;
		} else if (this.checkItalico.isSelected()) {
			estilo = Font.ITALIC;
		}

		int tamanho = 18;
		if (this.radioPequeno.isSelected()) {
			tamanho = 12;
		} else if (this.radioMedio.isSelected()) {
			tamanho = 18;
		} else if (this.radioGrande.isSelected()) {
			tamanho = 24;
		}

		this.labelTexto.setFont(new Font("Arial", estilo, tamanho));
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
