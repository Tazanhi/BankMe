package bank;

import java.util.Objects;

/**
 * Abstrakte Oberklasse für Banktransaktionen.
 * Enthält die gemeinsamen Attribute und Methoden von Payment und Transfer.
 * Die Unterklassen legen fest, wie der Betrag berechnet wird.
 *
 * @see CalculateBill
 */
public abstract class Transaction implements CalculateBill {

    /**
     * Datum der Transaktion.
     */
    protected String date;

    /**
     * Gespeicherter Betrag der Transaktion vor der Berechnung von Gebühren.
     */
    protected double amount;

    /**
     * Beschreibung der Transaktion.
     */
    protected String description;
    private String category;
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    /**
     * Initialisiert die gemeinsamen Attribute einer Transaktion.
     * Wird von den Konstruktoren der Unterklassen aufgerufen.
     *
     * @param date das Datum der Transaktion
     * @param amount der Betrag der Transaktion
     * @param description die Beschreibung der Transaktion
     */
    protected Transaction(String date, double amount, String description) {
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    /**
     * Gibt das Datum der Transaktion zurück.
     *
     * @return das Datum der Transaktion
     */
    public String getDate() {
        return date;
    }

    /**
     * Setzt das Datum der Transaktion.
     *
     * @param date das neue Datum der Transaktion
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Gibt die Beschreibung der Transaktion zurück.
     *
     * @return die Beschreibung der Transaktion
     */
    public String getDescription() {
        return description;
    }

    /**
     * Setzt die Beschreibung der Transaktion.
     *
     * @param description die neue Beschreibung der Transaktion
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gibt den gespeicherten Betrag ohne Berechnung von Gebühren zurück.
     *
     * @return der gespeicherte Betrag der Transaktion
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Setzt den Betrag der Transaktion ohne weitere Prüfung.
     * Unterklassen können diese Methode für eigene Prüfungen überschreiben.
     *
     * @param amount der neue Betrag der Transaktion
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Berechnet den Betrag der Transaktion aus Sicht des Bankkontos.
     * Die konkrete Berechnung wird von den Unterklassen festgelegt.
     * Der gespeicherte Betrag darf dabei nicht verändert werden.
     *
     * @return der berechnete Betrag der Transaktion
     */
    @Override
    public abstract double calculate();

    /**
     * Gibt eine Textdarstellung der gemeinsamen Attribute zurück.
     * Für den Betrag wird das Ergebnis von calculate() verwendet.
     *
     * @return Datum, berechneter Betrag und Beschreibung der Transaktion
     */
    @Override
    public String toString() {
        return "date=" + date
                + ", amount=" + calculate()
                + ", description=" + description;
    }

    /**
     * Vergleicht die gemeinsamen Attribute mit denen eines anderen Objekts.
     * Die Objekte müssen derselben konkreten Klasse angehören und in Datum,
     * gespeichertem Betrag und Beschreibung übereinstimmen.
     * Unterklassen ergänzen den Vergleich ihrer zusätzlichen Attribute.
     *
     * @param obj das Objekt, mit dem diese Transaktion verglichen wird
     * @return true bei gleicher Klasse und gleichen gemeinsamen Attributen,
     *         andernfalls false
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Transaction other = (Transaction) obj;

        return Objects.equals(date, other.date)
                && Double.compare(amount, other.amount) == 0
                && Objects.equals(description, other.description);
    }

    /**
     * Berechnet einen Hashcode aus Datum, gespeichertem Betrag und Beschreibung.
     *
     * @return der Hashcode für die gemeinsamen Attribute dieser Transaktion
     */
    @Override
    public int hashCode() {
        return Objects.hash(date, amount, description);
    }
}