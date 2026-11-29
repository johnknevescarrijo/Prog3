package view;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class PainelGraficoBarrasTest {

	@Test
	void deveGerarEscalaInteiraSemDuplicatasParaValoresPequenosEMaiores() {
		assertEquals(Arrays.asList(0L, 1L), PainelGraficoBarras.calcularEscalaY(1L));
		assertEquals(Arrays.asList(0L, 1L, 2L), PainelGraficoBarras.calcularEscalaY(2L));
		assertEquals(Arrays.asList(0L, 1L, 2L, 3L), PainelGraficoBarras.calcularEscalaY(3L));
		assertEquals(Arrays.asList(0L, 1L, 2L, 3L, 4L), PainelGraficoBarras.calcularEscalaY(4L));
		assertEquals(Arrays.asList(0L, 2L, 4L, 6L, 8L), PainelGraficoBarras.calcularEscalaY(5L));
		assertEquals(Arrays.asList(0L, 3L, 6L, 9L, 12L), PainelGraficoBarras.calcularEscalaY(10L));

		for (long max : new long[] { 1L, 2L, 3L, 4L, 5L, 10L }) {
			List<Long> escala = PainelGraficoBarras.calcularEscalaY(max);
			assertEquals(0L, escala.get(0).longValue());
			assertTrue(escala.get(escala.size() - 1).longValue() >= max);
			for (int i = 1; i < escala.size(); i++) {
				assertTrue(escala.get(i).longValue() > escala.get(i - 1).longValue());
			}
		}
	}

	@Test
	void deveRenderizarEmBufferedImageSemExcecoesParaVazioUmaBarraEMultiplasBarras() {
		PainelGraficoBarras painel = new PainelGraficoBarras("Teste");
		painel.setSize(400, 300);

		BufferedImage img = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		try {
			painel.setDados(Collections.emptyMap());
			assertDoesNotThrow(() -> painel.paint(g2));

			painel.setDados(Collections.singletonMap("11/2026", 3L));
			assertDoesNotThrow(() -> painel.paint(g2));

			Map<String, Long> multi = new LinkedHashMap<String, Long>();
			multi.put("Programação", 5L);
			multi.put("Banco de Dados", 2L);
			multi.put("Engenharia de Software", 1L);
			painel.setDados(multi);
			assertDoesNotThrow(() -> painel.paint(g2));
		} finally {
			g2.dispose();
		}
	}
}
