package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class PainelGraficoBarras extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final Color[] PALETA = {
			new Color(52, 120, 198),
			new Color(62, 168, 120),
			new Color(224, 146, 52),
			new Color(152, 94, 186),
			new Color(214, 84, 84),
			new Color(58, 170, 184)
	};

	private final String titulo;
	private Map<String, Long> dados;

	public PainelGraficoBarras(String titulo) {
		this.titulo = titulo;
		this.dados = new LinkedHashMap<String, Long>();
		setBackground(Color.WHITE);
		setBorder(BorderFactory.createLineBorder(new Color(215, 220, 226)));
	}

	public void setDados(Map<String, Long> dados) {
		this.dados = (dados != null) ? new LinkedHashMap<String, Long>(dados) : new LinkedHashMap<String, Long>();
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			int w = getWidth();
			int h = getHeight();

			g2.setFont(new Font("SansSerif", Font.BOLD, 14));
			g2.setColor(new Color(40, 48, 56));
			FontMetrics fmTitulo = g2.getFontMetrics();
			int tituloX = Math.max(12, (w - fmTitulo.stringWidth(titulo)) / 2);
			g2.drawString(titulo, tituloX, 26);

			if (dados.isEmpty()) {
				g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
				g2.setColor(new Color(120, 128, 136));
				String msg = "Sem dados para exibir neste gráfico.";
				int msgX = Math.max(12, (w - g2.getFontMetrics().stringWidth(msg)) / 2);
				g2.drawString(msg, msgX, h / 2);
				return;
			}

			int margemEsq = 48;
			int margemDir = 20;
			int margemSup = 46;
			int margemInf = 48;

			int areaW = Math.max(40, w - margemEsq - margemDir);
			int areaH = Math.max(40, h - margemSup - margemInf);
			int baseY = margemSup + areaH;

			long maxValor = 1L;
			for (Long val : dados.values()) {
				if (val != null && val.longValue() > maxValor) {
					maxValor = val.longValue();
				}
			}

			int linhasGrade = 4;
			g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
			FontMetrics fmLabel = g2.getFontMetrics();
			for (int i = 0; i <= linhasGrade; i++) {
				int y = baseY - (areaH * i / linhasGrade);
				g2.setColor(new Color(232, 236, 240));
				g2.drawLine(margemEsq, y, margemEsq + areaW, y);

				long valorEscala = Math.round((double) maxValor * i / linhasGrade);
				String textoEscala = String.valueOf(valorEscala);
				g2.setColor(new Color(100, 108, 116));
				g2.drawString(textoEscala, margemEsq - fmLabel.stringWidth(textoEscala) - 6, y + 4);
			}

			g2.setColor(new Color(160, 168, 176));
			g2.drawLine(margemEsq, baseY, margemEsq + areaW, baseY);

			int qtd = dados.size();
			int espacoSlot = Math.max(24, areaW / qtd);
			int larguraBarra = Math.max(14, Math.min(56, (int) (espacoSlot * 0.6)));

			int idx = 0;
			for (Map.Entry<String, Long> entry : dados.entrySet()) {
				long val = entry.getValue() != null ? entry.getValue().longValue() : 0L;
				int alturaBarra = (int) Math.round(((double) val / maxValor) * (areaH - 14));
				int slotX = margemEsq + idx * espacoSlot;
				int x = slotX + (espacoSlot - larguraBarra) / 2;
				int y = baseY - alturaBarra;

				g2.setColor(PALETA[idx % PALETA.length]);
				g2.fillRoundRect(x, y, larguraBarra, alturaBarra, 6, 6);

				g2.setColor(new Color(40, 48, 56));
				String valStr = String.valueOf(val);
				int valX = x + (larguraBarra - fmLabel.stringWidth(valStr)) / 2;
				g2.drawString(valStr, valX, Math.max(margemSup + 10, y - 5));

				String rotulo = truncarTexto(entry.getKey(), fmLabel, espacoSlot - 6);
				int rotX = slotX + (espacoSlot - fmLabel.stringWidth(rotulo)) / 2;
				g2.setColor(new Color(70, 78, 86));
				g2.drawString(rotulo, rotX, baseY + 18);

				idx++;
			}
		} finally {
			g2.dispose();
		}
	}

	private String truncarTexto(String texto, FontMetrics fm, int maxLargura) {
		if (texto == null) {
			return "";
		}
		if (fm.stringWidth(texto) <= maxLargura || maxLargura <= 12) {
			return texto;
		}
		String t = texto;
		while (t.length() > 1 && fm.stringWidth(t + "...") > maxLargura) {
			t = t.substring(0, t.length() - 1);
		}
		return t + "...";
	}
}
