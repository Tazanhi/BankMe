package bank.exceptions;

/**
 * Exception, die ausgelöst wird, wenn eine Transaktion
 * bereits in einem Bankkonto vorhanden ist.
 *
 * Sie verhindert, dass dieselbe Transaktion mehrfach
 * zu einem Konto hinzugefügt wird.
 *
 * @see Exception
 */
public class TransactionAlreadyExistException extends Exception {

    /**
     * Erstellt eine neue TransactionAlreadyExistException
     * mit einer Fehlermeldung.
     *
     * @param message Beschreibung des Fehlers
     */
    public TransactionAlreadyExistException(String message) {
        super(message);
    }
}