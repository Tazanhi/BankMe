package bank.exceptions;

/**
 * Exception, die ausgelöst wird, wenn eine Transaktion
 * ungültige Attributwerte besitzt.
 *
 * Beispiele sind ein ungültiger Überweisungsbetrag
 * oder Zinssätze außerhalb des erlaubten Bereichs.
 *
 * @see Exception
 */
public class TransactionAttributeException extends Exception {

    /**
     * Erstellt eine neue TransactionAttributeException
     * mit einer Fehlermeldung.
     *
     * @param message Beschreibung des ungültigen Attributwertes
     */
    public TransactionAttributeException(String message) {
        super(message);
    }
}