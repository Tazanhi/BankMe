package bank;

import com.google.gson.*;
import java.lang.reflect.Type;

/**
 * Ermöglicht die Serialisierung und Deserialisierung
 * von Transaktionen unter Berücksichtigung ihres konkreten Typs.
 *
 * @see Transaction
 * @see JsonSerializer
 * @see JsonDeserializer
 */
public class TransactionSerializer
        implements JsonSerializer<Transaction>,
        JsonDeserializer<Transaction> {

    /**
     * Serialisiert eine Transaktion in ein JSON-Objekt.
     *
     * Das JSON-Objekt enthält den konkreten Klassennamen
     * und die Attribute der Transaktion.
     *
     * @param src zu serialisierende Transaktion
     * @param typeOfSrc Typ der Transaktion
     * @param context Serialisierungskontext
     * @return JSON-Darstellung der Transaktion
     */
    @Override
    public JsonElement serialize(
            Transaction src,
            Type typeOfSrc,
            JsonSerializationContext context) {

        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty(
                "CLASSNAME", src.getClass().getSimpleName()
        );

        jsonObject.add(
                "INSTANCE", context.serialize(src)
        );

        return jsonObject;
    }


    /**
     * Deserialisiert ein JSON-Objekt in eine Transaktion.
     *
     * Der konkrete Typ der Transaktion wird anhand
     * des Klassennamens bestimmt.
     *
     * @param json zu deserialisierendes JSON-Element
     * @param typeOfT Zieltyp der Deserialisierung
     * @param context Deserialisierungskontext
     * @return deserialisierte Transaktion
     * @throws JsonParseException bei einem unbekannten Transaktionstyp
     */
    @Override
    public Transaction deserialize(
            JsonElement json,
            Type typeOfT,
            JsonDeserializationContext context)
            throws JsonParseException {

        JsonObject jsonObject = json.getAsJsonObject();

        String className = jsonObject.get("CLASSNAME").getAsString();

        JsonElement instance = jsonObject.get("INSTANCE");

        switch (className) {

            case "Payment":
                return context.deserialize(instance, Payment.class);

            case "IncomingTransfer":
                return context.deserialize(instance, IncomingTransfer.class);

            case "OutgoingTransfer":
                return context.deserialize(instance, OutgoingTransfer.class);

            default:
                throw new JsonParseException(
                        "Unbekannter Transaktionstyp: " + className
                );
        }
    }
}