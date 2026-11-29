package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExportadorCSVTest {

	@TempDir
	Path tempDir;

	@Test
	void deveExportarCsvComBomUtf8ELerViaBufferedReader() throws IOException {
		File destino = tempDir.resolve("relatorio.csv").toFile();
		List<String> cabecalhos = Arrays.asList("Código", "Título", "Status");
		List<List<String>> linhas = Arrays.asList(
				Arrays.asList("LIV-001", "Clean Code", "ATIVO"),
				Arrays.asList("REV-001", "Java Magazine", "DEVOLVIDO"));

		ExportadorCSV.exportar(destino, cabecalhos, linhas);
		assertTrue(destino.exists());

		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(new FileInputStream(destino), StandardCharsets.UTF_8))) {
			String primeira = reader.readLine();
			assertEquals("\uFEFFCódigo;Título;Status", primeira);
			assertEquals("LIV-001;Clean Code;ATIVO", reader.readLine());
			assertEquals("REV-001;Java Magazine;DEVOLVIDO", reader.readLine());
		}
	}

	@Test
	void deveEscaparPontoEVirgulaAspasEQuebraDeLinha() throws IOException {
		File destino = tempDir.resolve("escape.csv").toFile();
		List<String> cabecalhos = Arrays.asList("Campo1", "Campo2");
		List<List<String>> linhas = Collections.singletonList(
				Arrays.asList("Texto; com ponto e vírgula", "Diz \"olá\"\nlinha2"));

		ExportadorCSV.exportar(destino, cabecalhos, linhas);

		assertEquals("\"Texto; com ponto e vírgula\"", ExportadorCSV.escaparCampo("Texto; com ponto e vírgula"));
		assertEquals("\"Diz \"\"olá\"\"\nlinha2\"", ExportadorCSV.escaparCampo("Diz \"olá\"\nlinha2"));
		assertTrue(destino.length() > 0);
	}

	@Test
	void deveRejeitarParametrosInvalidos() {
		File destino = tempDir.resolve("invalido.csv").toFile();
		List<String> cab = Arrays.asList("A", "B");
		List<List<String>> vazio = Collections.emptyList();

		assertThrows(IllegalArgumentException.class, () -> ExportadorCSV.exportar(null, cab, vazio));
		assertThrows(IllegalArgumentException.class, () -> ExportadorCSV.exportar(destino, null, vazio));
		assertThrows(IllegalArgumentException.class, () -> ExportadorCSV.exportar(destino, Collections.emptyList(), vazio));
		assertThrows(IllegalArgumentException.class, () -> ExportadorCSV.exportar(destino, cab, null));
	}
}
