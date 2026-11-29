package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utilitário de exportação de dados tabulares para arquivos CSV usando java.io.
 */
public class ExportadorCSV {

	private static final String SEPARADOR = ";";
	private static final String BOM_UTF8 = "\uFEFF";

	private ExportadorCSV() {
	}

	/**
	 * Exporta cabeçalhos e linhas para um arquivo CSV em UTF-8 com BOM.
	 *
	 * @param arquivo    arquivo de destino
	 * @param cabecalhos colunas do cabeçalho
	 * @param linhas     lista de linhas com os valores
	 * @throws IOException caso ocorra erro de escrita ou parâmetros inválidos
	 */
	public static void exportar(File arquivo, List<String> cabecalhos, List<List<String>> linhas)
			throws IOException {
		if (arquivo == null) {
			throw new IllegalArgumentException("O arquivo de destino não pode ser nulo.");
		}
		if (cabecalhos == null || cabecalhos.isEmpty()) {
			throw new IllegalArgumentException("Os cabeçalhos do CSV são obrigatórios.");
		}
		if (linhas == null) {
			throw new IllegalArgumentException("A lista de linhas não pode ser nula.");
		}

		File pai = arquivo.getParentFile();
		if (pai != null && !pai.exists()) {
			pai.mkdirs();
		}

		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {
			writer.write(BOM_UTF8);
			writer.write(formatarLinha(cabecalhos));
			writer.newLine();

			for (List<String> linha : linhas) {
				if (linha != null) {
					writer.write(formatarLinha(linha));
					writer.newLine();
				}
			}
		}
	}

	static String formatarLinha(List<String> valores) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < valores.size(); i++) {
			if (i > 0) {
				sb.append(SEPARADOR);
			}
			sb.append(escaparCampo(valores.get(i)));
		}
		return sb.toString();
	}

	static String escaparCampo(String valor) {
		if (valor == null) {
			return "";
		}
		boolean precisaAspas = valor.contains(SEPARADOR)
				|| valor.contains("\"")
				|| valor.contains("\n")
				|| valor.contains("\r");
		if (!precisaAspas) {
			return valor;
		}
		return "\"" + valor.replace("\"", "\"\"") + "\"";
	}
}
