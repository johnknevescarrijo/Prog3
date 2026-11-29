package util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Year;

import org.junit.jupiter.api.Test;

import exception.ValidacaoException;

class ValidadorTest {

	@Test
	void deveAceitarCpfValidoComOuSemMascara() {
		assertTrue(Validador.isCpfValido("111.444.777-35"));
		assertTrue(Validador.isCpfValido("52998224725"));
		assertDoesNotThrow(() -> Validador.validarCpf("111.444.777-35"));
	}

	@Test
	void deveRejeitarCpfInvalidoOuComDigitosIguais() {
		assertFalse(Validador.isCpfValido("11111111111"));
		assertFalse(Validador.isCpfValido("12345678900"));
		assertFalse(Validador.isCpfValido("123"));
		assertThrows(ValidacaoException.class, () -> Validador.validarCpf("000.000.000-00"));
	}

	@Test
	void deveValidarEmailsCorretosERejeitarInvalidos() {
		assertTrue(Validador.isEmailValido("ana.silva@universidade.edu.br"));
		assertDoesNotThrow(() -> Validador.validarEmail("usuario@dominio.com"));

		assertFalse(Validador.isEmailValido("sem-arroba.com"));
		assertFalse(Validador.isEmailValido("user@dominio"));
		assertFalse(Validador.isEmailValido("user..nome@dominio.com"));
		assertThrows(ValidacaoException.class, () -> Validador.validarEmail("invalido@"));
	}

	@Test
	void deveAceitarDatasValidasIncluindoViradaDeAno() throws ValidacaoException {
		assertDoesNotThrow(() -> Validador.validarData("10/01/2027"));
		assertDoesNotThrow(() -> Validador.validarData("29/02/2024"));
		assertEquals("11/01/2027", Validador.adicionarDias("28/12/2026", 14));
	}

	@Test
	void deveRejeitarDatasInvalidas() {
		assertThrows(ValidacaoException.class, () -> Validador.validarData("31/02/2026"));
		assertThrows(ValidacaoException.class, () -> Validador.validarData("10/13/2026"));
		assertThrows(ValidacaoException.class, () -> Validador.validarData("29/02/2026"));
		assertThrows(ValidacaoException.class, () -> Validador.validarData("2026-11-29"));
	}

	@Test
	void deveBloquearAnoPublicacaoFuturoOuMenorQueMil() {
		int anoAtual = Year.now().getValue();
		assertDoesNotThrow(() -> Validador.validarAnoPublicacao(anoAtual));
		assertThrows(ValidacaoException.class, () -> Validador.validarAnoPublicacao(anoAtual + 1));
		assertThrows(ValidacaoException.class, () -> Validador.validarAnoPublicacao(999));
	}
}
