package bank;

import java.util.Objects;

/**
 * Repräsentiert eine Ein- oder Auszahlung auf einem Bankkonto.
 *
 * <p>Ein positiver Betrag beschreibt eine Einzahlung, ein negativer Betrag
 * eine Auszahlung. Die Gebühren werden durch die beiden Gebührensätze
 * {@code incomingInterest} und {@code outgoingInterest} festgelegt.</p>
 *
 * @see Transaction
 * @see CalculateBill
 */
public class Payment extends Transaction {

    /**
     * Gebührensatz für Einzahlungen im Intervall [0, 1].
     * Der Wert {@code 0.05} entspricht fünf Prozent.
     */
    private double incomingInterest;

    /**
     * Gebührensatz für Auszahlungen im Intervall [0, 1].
     * Der Wert {@code 0.1} entspricht zehn Prozent.
     */
    private double outgoingInterest;

    /**
     * Erstellt eine Zahlung mit Datum, Betrag und Beschreibung.
     * Beide Gebührensätze sind zunächst {@code 0.0}.
     *
     * @param date das Datum der Zahlung im Format TT.MM.JJJJ
     * @param amount der Betrag; positiv für eine Einzahlung, negativ für eine
     *               Auszahlung
     * @param description die Beschreibung der Zahlung
     */
    public Payment(String date, double amount, String description) {
        super(date, amount, description);
    }

    /**
     * Erstellt eine Zahlung mit allen Attributen.
     *
     * <p>Ungültige Gebührensätze werden auf der Konsole gemeldet.
     * Der jeweils betroffene Gebührensatz bleibt dann bei {@code 0.0}.</p>
     *
     * @param date das Datum der Zahlung im Format TT.MM.JJJJ
     * @param amount der Betrag; positiv für eine Einzahlung, negativ für eine
     *               Auszahlung
     * @param description die Beschreibung der Zahlung
     * @param inComingInterest der Gebührensatz für Einzahlungen im Intervall [0, 1]
     * @param outgoingInterest der Gebührensatz für Auszahlungen im Intervall [0, 1]
     */
    public Payment(String date, double amount, String description,
                   double inComingInterest, double outgoingInterest) {
        this(date, amount, description);
        setIncomingInterest(inComingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    /**
     * Erstellt eine neue Zahlung mit den Attributwerten einer vorhandenen Zahlung.
     *
     * @param autre die zu kopierende Zahlung; darf nicht null sein
     */
    public Payment(Payment autre) {
        this(autre.getDate(), autre.getAmount(), autre.getDescription(),
                autre.getIncomingInterest(), autre.getOutgoingInterest());
    }

    /**
     * Gibt den Gebührensatz für Einzahlungen zurück.
     *
     * @return der Gebührensatz für Einzahlungen im Intervall [0, 1]
     */
    public double getIncomingInterest() {
        return incomingInterest;
    }

    /**
     * Setzt den Gebührensatz für Einzahlungen.
     *
     * <p>Akzeptiert Werte im Intervall [0, 1]. Bei einer ungültigen Eingabe
     * wird eine Fehlermeldung ausgegeben; der bisherige Wert bleibt erhalten.</p>
     *
     * @param incomingInterest der neue Gebührensatz für Einzahlungen
     */
    public void setIncomingInterest(double incomingInterest) {
        if (incomingInterest >= 0 && incomingInterest <= 1) {
            this.incomingInterest = incomingInterest;
        } else {
            System.out.println("Ungültiger incomingInterest: " + incomingInterest
                    + ". Erlaubt sind Werte zwischen 0 und 1.");
        }
    }

    /**
     * Gibt den Gebührensatz für Auszahlungen zurück.
     *
     * @return der Gebührensatz für Auszahlungen im Intervall [0, 1]
     */
    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    /**
     * Setzt den Gebührensatz für Auszahlungen.
     *
     * <p>Akzeptiert Werte im Intervall [0, 1]. Bei einer ungültigen Eingabe
     * wird eine Fehlermeldung ausgegeben; der bisherige Wert bleibt erhalten.</p>
     *
     * @param outgoingInterest der neue Gebührensatz für Auszahlungen
     */
    public void setOutgoingInterest(double outgoingInterest) {
        if (outgoingInterest >= 0 && outgoingInterest <= 1) {
            this.outgoingInterest = outgoingInterest;
        } else {
            System.out.println("Ungültiger outgoingInterest: " + outgoingInterest
                    + ". Erlaubt sind Werte zwischen 0 und 1.");
        }
    }

    /**
     * Berechnet den Betrag der Zahlung unter Berücksichtigung der Gebühren.
     *
     * <p>Bei einer Einzahlung wird die Gebühr vom Betrag abgezogen.
     * Bei einer Auszahlung belasten die Gebühren das Konto zusätzlich.
     * Der gespeicherte Betrag bleibt unverändert.</p>
     *
     * @return der Betrag nach Berücksichtigung der Gebühren aus Sicht des Bankkontos
     */
    @Override
    public double calculate() {
        if (amount >= 0) {
            return amount * (1 - incomingInterest);
        } else {
            return amount * (1 + outgoingInterest);
        }
    }

    /**
     * Gibt eine Textdarstellung der Zahlung zurück.
     *
     * @return die Angaben aus {@code Transaction.toString()}, ergänzt um beide
     *         Gebührensätze
     */
    @Override
    public String toString() {
        return "Payment{" + super.toString()
                + ", incomingInterest=" + incomingInterest
                + ", outgoingInterest=" + outgoingInterest
                + "}";
    }

    /**
     * Vergleicht diese Zahlung mit einem anderen Objekt.
     *
     * <p>Verwendet den Vergleich der gemeinsamen Attribute aus der Oberklasse
     * und vergleicht zusätzlich die beiden Gebührensätze.</p>
     *
     * @param obj das Objekt, mit dem diese Zahlung verglichen wird
     * @return {@code true}, wenn der Vergleich der Oberklasse erfolgreich ist
     *         und beide Gebührensätze übereinstimmen, andernfalls {@code false}
     */
    @Override
    public boolean equals(Object obj) {
        if(this==obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }

        Payment other = (Payment) obj;

        return Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0;
    }

    /**
     * Berechnet einen Hashcode aus dem Hashcode der Oberklasse und beiden
     * Gebührensätzen.
     *
     * @return der Hashcode dieser Zahlung
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                super.hashCode(), incomingInterest, outgoingInterest
        );
    }
}