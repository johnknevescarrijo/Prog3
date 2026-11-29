package model;

public enum PerfilOperador {
	BIBLIOTECARIO("Bibliotecário"),
	ADMINISTRADOR("Administrador");

	private final String rotulo;

	PerfilOperador(String rotulo) {
		this.rotulo = rotulo;
	}

	public String getRotulo() {
		return rotulo;
	}

	@Override
	public String toString() {
		return rotulo;
	}
}
