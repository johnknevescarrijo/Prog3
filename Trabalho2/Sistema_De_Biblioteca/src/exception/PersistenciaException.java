package exception;

public class PersistenciaException extends BibliotecaException {

	private static final long serialVersionUID = 1L;

	public PersistenciaException(String msg) {
		super(msg);
	}

	public PersistenciaException(String msg, Throwable causa) {
		super(msg, causa);
	}
}
