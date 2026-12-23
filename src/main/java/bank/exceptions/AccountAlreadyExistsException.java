package bank.exceptions;

/**
 * Die Klasse AccountAlreadyExistsException stellt eine
 * benutzerdefinierte Exception dar.
 *
 * Sie wird ausgelöst, wenn versucht wird, ein Bankkonto
 * zu erstellen, das bereits existiert.
 *
 * Die Exception wird insbesondere bei den Methoden
 * createAccount() der Klassen PrivateBank und
 * PrivateBankAlt verwendet.
 *
 * @see Exception
 */
public class AccountAlreadyExistsException extends Exception {

    /**
     * Erstellt eine neue AccountAlreadyExistsException
     * mit einer entsprechenden Fehlermeldung.
     *
     * Die Fehlermeldung wird an den Konstruktor
     * der Oberklasse Exception weitergegeben.
     *
     * @param message Beschreibung des aufgetretenen Fehlers
     */
    public AccountAlreadyExistsException(String message) {
        super(message);
    }
}