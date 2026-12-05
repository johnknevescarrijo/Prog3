import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame implements ActionListener {
	private JLabel labelNum1, labelNum2, labelOperacao, labelResultado;
	private JTextField campoNum1, campoNum2, campoResultado;
	private JComboBox<String> comboOperacao;
	private JCheckBox checkDialogo;
	private JButton botaoCalcular;

	public Main() {
		this.labelNum1 = new JLabel("Número 1:");
		this.campoNum1 = new JTextField();
		this.labelNum2 = new JLabel("Número 2:");
		this.campoNum2 = new JTextField();
		this.labelOperacao = new JLabel("Operação:");

		String[] operacoes = { "Somar", "Subtrair", "Multiplicar", "Dividir" };
		this.comboOperacao = new JComboBox<String>(operacoes);

		this.checkDialogo = new JCheckBox("Mostrar em JOptionPane");
		this.botaoCalcular = new JButton("Calcular");
		this.botaoCalcular.addActionListener(this);

		this.labelResultado = new JLabel("Resultado:");
		this.campoResultado = new JTextField();
		this.campoResultado.setEditable(false);

		this.setTitle("Calculadora");
		this.setSize(380, 220);
		this.setLocation(150, 100);

		this.getContentPane().setLayout(new GridLayout(5, 2, 5, 5));
		this.getContentPane().add(this.labelNum1);
		this.getContentPane().add(this.campoNum1);
		this.getContentPane().add(this.labelNum2);
		this.getContentPane().add(this.campoNum2);
		this.getContentPane().add(this.labelOperacao);
		this.getContentPane().add(this.comboOperacao);
		this.getContentPane().add(this.checkDialogo);
		this.getContentPane().add(this.botaoCalcular);
		this.getContentPane().add(this.labelResultado);
		this.getContentPane().add(this.campoResultado);
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.botaoCalcular) {
			try {
				double n1 = Double.parseDouble(this.campoNum1.getText().trim());
				double n2 = Double.parseDouble(this.campoNum2.getText().trim());
				String op = this.comboOperacao.getSelectedItem().toString();
				double resultado = 0;

				if (op.equals("Somar")) {
					resultado = n1 + n2;
				} else if (op.equals("Subtrair")) {
					resultado = n1 - n2;
				} else if (op.equals("Multiplicar")) {
					resultado = n1 * n2;
				} else if (op.equals("Dividir")) {
					if (n2 == 0) {
						JOptionPane.showMessageDialog(null, "Não é possível dividir por zero!", "Erro",
								JOptionPane.ERROR_MESSAGE);
						this.campoResultado.setText("Erro");
						return;
					}
					resultado = n1 / n2;
				}

				this.campoResultado.setText("" + resultado);
				if (this.checkDialogo.isSelected()) {
					JOptionPane.showMessageDialog(null, "Resultado: " + resultado, "Resultado",
							JOptionPane.INFORMATION_MESSAGE);
				}
			} catch (NumberFormatException erro) {
				JOptionPane.showMessageDialog(null, "Digite números válidos!", "Erro",
						JOptionPane.ERROR_MESSAGE);
				this.campoResultado.setText("Erro");
			}
		}
	}

	public static void main(String[] args) {
		JFrame janela = new Main();
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setVisible(true);
	}
}
