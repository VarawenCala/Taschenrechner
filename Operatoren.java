/**
 * Alle Operatoren des Taschenrechners
 */
public enum Operatoren {
    // Basis (benötigen 2 Zahlen)
    ADDITION("+"),
    SUBTRAKTION("-"),
    MULTIPLIKATION("×"),
    DIVISION("÷"),

    // Wissenschaftlich (benötigen 2 Zahlen)
    POTENZ("x^y"),

    // Wissenschaftlich (benötigen 1 Zahl)
    WURZEL("√"),
    QUADRAT("x²"),
    KUBIK("x³"),
    SINUS("sin"),
    COSINUS("cos"),
    TANGENS("tan"),
    LOGARITHMUS("log"),
    NATLOG("ln"),
    FAKULTAET("n!"),
    PROZENT("%"),
    EINS_DURCH_X("1/x"),

    // Programmierer (benötigen 2 Zahlen)
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    LINKS_SHIFT("<<"),
    RECHTS_SHIFT(">>"),
    MODULO("Mod"),

    // Programmierer (benötigen 1 Zahl)
    NOT("NOT"),

    KEINER("");

    private String symbol;

    Operatoren(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    // Prüft ob Operator nur 1 Zahl benötigt (unär)
    public boolean istUnaer() {
        return this == WURZEL || this == QUADRAT || this == KUBIK ||
                this == SINUS || this == COSINUS || this == TANGENS ||
                this == LOGARITHMUS || this == NATLOG || this == FAKULTAET ||
                this == PROZENT || this == EINS_DURCH_X || this == NOT;
    }

    // Findet Operator anhand des Symbols
    public static Operatoren fromString(String symbol) {
        for (Operatoren op : Operatoren.values()) {
            if (op.symbol.equals(symbol)) {
                return op;
            }
        }
        return KEINER;
    }
}

