package bank.exceptions;

/**
 * Exception, die ausgelöst wird, wenn ein angegebenes
 * Bankkonto nicht existiert.
 *
 * Diese Exception wird beispielsweise verwendet,
 * wenn eine Transaktion zu einem nicht vorhandenen
 * Konto hinzugefügt oder daraus entfernt werden soll.
 *
 * @see Exception
 */
public class AccountDoesNotExistException extends Exception {

    /**
     * Erstellt eine neue AccountDoesNotExistException
     * mit einer Fehlermeldung.
     *
     * @param message Beschreibung des Fehlers
     */
    public AccountDoesNotExistException(String message) {
        super(message);
    }
}