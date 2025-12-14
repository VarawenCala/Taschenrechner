/**
 * Berechnungslogik für alle drei Taschenrechner-Modi
 */
public class Berechnung {
    private double zahl1;
    private double zahl2;
    private Operatoren operator;
    private Zahlensystem system; // Für Programmierer-Modus

    // Zahlensysteme für Programmierer-Modus
    public enum Zahlensystem {
        DEZIMAL(10, "DEC"),
        HEXADEZIMAL(16, "HEX"),
        OKTAL(8, "OCT"),
        BINAER(2, "BIN");

        private int basis;
        private String name;

        Zahlensystem(int basis, String name) {
            this.basis = basis;
            this.name = name;
        }

        public int getBasis() { return basis; }
        public String getName() { return name; }
    }

    public Berechnung() {
        zuruecksetzen();
        this.system = Zahlensystem.DEZIMAL;
    }

    // === Getter & Setter ===
    public double getZahl1() { return zahl1; }
    public void setZahl1(double zahl1) { this.zahl1 = zahl1; }
    public double getZahl2() { return zahl2; }
    public void setZahl2(double zahl2) { this.zahl2 = zahl2; }
    public Operatoren getOperator() { return operator; }
    public void setOperator(Operatoren operator) { this.operator = operator; }
    public Zahlensystem getSystem() { return system; }
    public void setSystem(Zahlensystem system) { this.system = system; }

    // === Hauptberechnung ===
    public double berechne() {
        switch (operator) {
            // Basis-Operationen
            case ADDITION: return zahl1 + zahl2;
            case SUBTRAKTION: return zahl1 - zahl2;
            case MULTIPLIKATION: return zahl1 * zahl2;
            case DIVISION:
                if (zahl2 == 0) throw new ArithmeticException("Division durch 0!");
                return zahl1 / zahl2;

            // Wissenschaftlich - 2 Zahlen
            case POTENZ: return Math.pow(zahl1, zahl2);

            // Wissenschaftlich - 1 Zahl
            case WURZEL:
                if (zahl1 < 0) throw new ArithmeticException("√ nur für positive Zahlen!");
                return Math.sqrt(zahl1);
            case QUADRAT: return zahl1 * zahl1;
            case KUBIK: return zahl1 * zahl1 * zahl1;
            case SINUS: return Math.sin(Math.toRadians(zahl1));
            case COSINUS: return Math.cos(Math.toRadians(zahl1));
            case TANGENS: return Math.tan(Math.toRadians(zahl1));
            case LOGARITHMUS:
                if (zahl1 <= 0) throw new ArithmeticException("log nur für positive Zahlen!");
                return Math.log10(zahl1);
            case NATLOG:
                if (zahl1 <= 0) throw new ArithmeticException("ln nur für positive Zahlen!");
                return Math.log(zahl1);
            case FAKULTAET: return fakultaet((int) zahl1);
            case PROZENT: return zahl1 / 100;
            case EINS_DURCH_X:
                if (zahl1 == 0) throw new ArithmeticException("1/0 nicht möglich!");
                return 1.0 / zahl1;

            // Programmierer - Bitweise Operationen
            case AND: return (long) zahl1 & (long) zahl2;
            case OR: return (long) zahl1 | (long) zahl2;
            case XOR: return (long) zahl1 ^ (long) zahl2;
            case NOT: return ~(long) zahl1;
            case LINKS_SHIFT: return (long) zahl1 << (long) zahl2;
            case RECHTS_SHIFT: return (long) zahl1 >> (long) zahl2;
            case MODULO:
                if (zahl2 == 0) throw new ArithmeticException("Mod durch 0!");
                return (long) zahl1 % (long) zahl2;

            default: return zahl1;
        }
    }

    // Berechnet n! (Fakultät)
    private double fakultaet(int n) {
        if (n < 0) throw new ArithmeticException("n! nur für n >= 0!");
        if (n > 170) throw new ArithmeticException("Zahl zu groß!");

        double ergebnis = 1;
        for (int i = 2; i <= n; i++) {
            ergebnis *= i;
        }
        return ergebnis;
    }

    // === Zahlensystem-Konvertierung ===

    // Konvertiert String zu Dezimal (z.B. "FF" hex → 255)
    public long stringZuDezimal(String wert) {
        return Long.parseLong(wert, system.getBasis());
    }

    // Konvertiert Dezimal zu String (z.B. 255 → "FF" hex)
    public String dezimalZuString(long wert) {
        return Long.toString(wert, system.getBasis()).toUpperCase();
    }

    public void zuruecksetzen() {
        zahl1 = 0;
        zahl2 = 0;
        operator = Operatoren.KEINER;
    }
}

