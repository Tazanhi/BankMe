package bank;

import java.util.Objects;

/**
 * Repräsentiert eine Überweisung von einem Absender an einen Empfänger.
 * Als Überweisungsbetrag werden nur positive Werte akzeptiert.
 * Für Überweisungen fallen in diesem Praktikum keine Gebühren an.
 *
 * @see Transaction
 */
public class Transfer extends Transaction {

    /**
     * Absender der Überweisung.
     */
    private String sender;

    /**
     * Empfänger der Überweisung.
     */
    private String recipient;

    /**
     * Erstellt eine Überweisung mit Datum, Betrag und Beschreibung.
     * Der Betrag wird mit setAmount() geprüft.
     * Bei einem ungültigen Betrag wird eine Fehlermeldung ausgegeben
     * und der gespeicherte Betrag bleibt bei 0.0.
     * Absender und Empfänger sind zunächst null.
     *
     * @param date das Datum der Überweisung
     * @param amount der Überweisungsbetrag; muss größer als 0 sein
     * @param description die Beschreibung der Überweisung
     */
    public Transfer(String date, double amount, String description) {
        super(date, 0, description);
        setAmount(amount);
    }

    /**
     * Erstellt eine Überweisung mit allen Attributen.
     * Bei einem ungültigen Betrag wird eine Fehlermeldung ausgegeben
     * und der gespeicherte Betrag bleibt bei 0.0.
     *
     * @param date das Datum der Überweisung
     * @param amount der Überweisungsbetrag; muss größer als 0 sein
     * @param description die Beschreibung der Überweisung
     * @param sender der Absender der Überweisung
     * @param recipient der Empfänger der Überweisung
     */
    public Transfer(String date, double amount, String description,
                    String sender, String recipient) {
        this(date, amount, description);
        setSender(sender);
        setRecipient(recipient);
    }

    /**
     * Erstellt eine neue Überweisung mit den Attributwerten einer vorhandenen
     * Überweisung. Der kopierte Betrag wird mit setAmount() geprüft.
     *
     * @param autre die zu kopierende Überweisung; darf nicht null sein
     */
    public Transfer(Transfer autre) {
        this(autre.getDate(), autre.getAmount(), autre.getDescription(),
                autre.getSender(), autre.getRecipient());
    }

    /**
     * Setzt den Überweisungsbetrag, wenn er größer als 0 ist.
     * Bei einer ungültigen Eingabe wird eine Fehlermeldung ausgegeben
     * und der bisherige Betrag bleibt erhalten.
     *
     * @param amount der neue Überweisungsbetrag; muss größer als 0 sein
     */
    @Override
    public void setAmount(double amount) {
        if (amount > 0) {
            super.setAmount(amount);
        } else {
            System.out.println("Ungültiger Überweisungsbetrag: " + amount
                    + ". Der Betrag muss größer als 0 sein.");
        }
    }

    /**
     * Gibt den Absender der Überweisung zurück.
     *
     * @return der Absender der Überweisung
     */
    public String getSender() {
        return sender;
    }

    /**
     * Setzt den Absender der Überweisung.
     *
     * @param sender der neue Absender der Überweisung
     */
    public void setSender(String sender) {
        this.sender = sender;
    }

    /**
     * Gibt den Empfänger der Überweisung zurück.
     *
     * @return der Empfänger der Überweisung
     */
    public String getRecipient() {
        return recipient;
    }

    /**
     * Setzt den Empfänger der Überweisung.
     *
     * @param recipient der neue Empfänger der Überweisung
     */
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    /**
     * Gibt den Überweisungsbetrag unverändert zurück, da keine Gebühren anfallen.
     * Der gespeicherte Betrag wird nicht verändert.
     *
     * @return der gespeicherte Überweisungsbetrag
     */
    @Override
    public double calculate() {
        return amount;
    }

    /**
     * Gibt eine Textdarstellung der Überweisung zurück.
     * Ergänzt die Angaben der Oberklasse um Absender und Empfänger.
     *
     * @return die Textdarstellung mit allen Attributen der Überweisung
     */
    @Override
    public String toString() {
        return "Transfer{" + super.toString()
                + ", sender=" + sender
                + ", recipient=" + recipient
                + "}";
    }

    /**
     * Vergleicht diese Überweisung mit einem anderen Objekt.
     * Verwendet den Vergleich der gemeinsamen Attribute aus der Oberklasse
     * und vergleicht zusätzlich Absender und Empfänger.
     *
     * @param obj das Objekt, mit dem diese Überweisung verglichen wird
     * @return true, wenn der Vergleich der Oberklasse erfolgreich ist
     *         und Absender sowie Empfänger übereinstimmen, andernfalls false
     */
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        if(this==obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Transfer other = (Transfer) obj;

        return Objects.equals(sender, other.sender)
                && Objects.equals(recipient, other.recipient);
    }

    /**
     * Berechnet einen Hashcode aus dem Hashcode der Oberklasse sowie
     * Absender und Empfänger.
     *
     * @return der Hashcode dieser Überweisung
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), sender, recipient);
    }
}