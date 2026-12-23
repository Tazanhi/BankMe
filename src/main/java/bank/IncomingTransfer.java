package bank;

/**
 * Die Klasse IncomingTransfer stellt eine eingehende Überweisung dar.
 *
 * Sie erbt von der Klasse Transfer und überschreibt
 * die Methode calculate(), damit der Betrag einer
 * eingehenden Überweisung positiv berücksichtigt wird.
 *
 * @see Transfer
 * @see Transaction
 */
public class IncomingTransfer extends Transfer {

    /**
     * Erstellt eine eingehende Überweisung mit Datum,
     * Betrag und Beschreibung.
     *
     * @param date Datum der Überweisung
     * @param amount Betrag der Überweisung
     * @param description Beschreibung der Überweisung
     */
    public IncomingTransfer(String date, double amount, String description) {
        super(date, amount, description);
    }

    /**
     * Erstellt eine eingehende Überweisung mit allen Attributen.
     *
     * @param date Datum der Überweisung
     * @param amount Betrag der Überweisung
     * @param description Beschreibung der Überweisung
     * @param sender Name des Senders
     * @param recipient Name des Empfängers
     */
    public IncomingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    /**
     * Erstellt eine Kopie einer bestehenden eingehenden Überweisung.
     *
     * Die Attribute der übergebenen Überweisung werden
     * über den Konstruktor der Oberklasse übernommen.
     *
     * @param other eingehende Überweisung, die kopiert werden soll
     */
    public IncomingTransfer(IncomingTransfer other) {
        super(other);
    }

    /**
     * Berechnet den Betrag einer eingehenden Überweisung.
     *
     * Da das Geld auf dem Konto eingeht, wird der
     * Betrag mit einem positiven Vorzeichen berücksichtigt.
     *
     * @return Betrag der eingehenden Überweisung
     * @see Transfer#calculate()
     */
    @Override
    public double calculate() {
        return getAmount();
    }
}