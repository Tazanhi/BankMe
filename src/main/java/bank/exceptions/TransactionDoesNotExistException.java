package bank.exceptions;

/**
 * Exception, die ausgelöst wird, wenn eine bestimmte
 * Transaktion in einem Bankkonto nicht vorhanden ist.
 *
 * Sie wird beispielsweise verwendet, wenn versucht wird,
 * eine nicht vorhandene Transaktion zu entfernen.
 *
 * @see Exception
 */
public class TransactionDoesNotExistException extends Exception {

    /**
     * Erstellt eine neue TransactionDoesNotExistException
     * mit einer Fehlermeldung.
     *
     * @param message Beschreibung des Fehlers
     */
    public TransactionDoesNotExistException(String message) {
        super(message);
    }
}