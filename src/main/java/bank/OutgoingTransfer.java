package bank;

/**
 * Die Klasse OutgoingTransfer stellt eine ausgehende Überweisung dar.
 *
 * Sie erbt von der Klasse Transfer und überschreibt
 * die Methode calculate(), damit der Betrag einer
 * ausgehenden Überweisung negativ berücksichtigt wird.
 *
 * @see Transfer
 * @see Transaction
 */
public class OutgoingTransfer extends Transfer {

    /**
     * Erstellt eine ausgehende Überweisung mit Datum,
     * Betrag und Beschreibung.
     *
     * @param date Datum der Überweisung
     * @param amount Betrag der Überweisung
     * @param description Beschreibung der Überweisung
     */
    public OutgoingTransfer(String date, double amount, String description) {
        super(date, amount, description);
    }

    /**
     * Erstellt eine ausgehende Überweisung mit allen Attributen.
     *
     * @param date Datum der Überweisung
     * @param amount Betrag der Überweisung
     * @param description Beschreibung der Überweisung
     * @param sender Name des Senders
     * @param recipient Name des Empfängers
     */
    public OutgoingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    /**
     * Erstellt eine Kopie einer bestehenden ausgehenden Überweisung.
     *
     * Die Attribute der übergebenen Überweisung werden
     * über den Konstruktor der Oberklasse übernommen.
     *
     * @param other ausgehende Überweisung, die kopiert werden soll
     */
    public OutgoingTransfer(OutgoingTransfer other) {
        super(other);
    }

    /**
     * Berechnet den Betrag einer ausgehenden Überweisung.
     *
     * Da das Geld vom Konto abgezogen wird,
     * wird der Betrag mit einem negativen Vorzeichen
     * zurückgegeben.
     *
     * @return negativer Betrag der Überweisung
     * @see Transfer#calculate()
     */
    @Override
    public double calculate() {
        return -getAmount();
    }
}