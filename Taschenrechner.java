import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.UIManager;

/**
 * Taschenrechner mit 3 Modi: Standard, Wissenschaftlich, Programmierer
 * Deutsche Schreibweise: Komma für Dezimal, Punkt für Tausender
 */
public class Taschenrechner extends JFrame implements ActionListener {

    // === Deutsche Zahlenformatierung ===
    private static final DecimalFormat DEUTSCH_FORMAT;

    static {
        DecimalFormatSymbols symbole = new DecimalFormatSymbols(Locale.GERMAN);
        symbole.setDecimalSeparator(',');      // 3,14
        symbole.setGroupingSeparator('.');     // 1.234.567
        DEUTSCH_FORMAT = new DecimalFormat("#,##0.##########", symbole);
    }

    // === Main-Methode ===
    public static void main(String[] args) {
    try {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }
    SwingUtilities.invokeLater(() -> new Taschenrechner());
}

    // === Modus-Enum ===
    public enum Modus {
        STANDARD("Standard"),
        WISSENSCHAFTLICH("Wissenschaftlich"),
        PROGRAMMIERER("Programmierer");

        private String name;
        Modus(String name) { this.name = name; }
        public String getName() { return name; }
    }

    // === Farben ===
    private final Color HINTERGRUND = new Color(45, 52, 54);
    private final Color DISPLAY = new Color(99, 110, 114);
    private final Color ZAHL = new Color(41, 128, 125);
    private final Color OPERATOR = new Color(88, 99, 171);
    private final Color GLEICH = new Color(85, 239, 196);
    private final Color CLEAR = new Color(206, 191, 100);
    private final Color WISSEN = new Color(46, 175, 141);
    private final Color PROG = new Color(223, 230, 233);
    private final Color WEISS = Color.WHITE;

    // === Komponenten ===
    private JTextField display;
    private JLabel historieLabel;  // Zeigt die Rechnung an
    private JPanel kartenPanel;
    private CardLayout cardLayout;
    private JLabel modusLabel;

    // === Zustand ===
    private Berechnung berechnung;
    private String eingabe;  // Intern: immer mit Komma (so wie User eintippt)
    private boolean neueZahl;
    private Modus modus;
    private String historie;  // Speichert die Rechnung für Display

    public Taschenrechner() {
        berechnung = new Berechnung();
        eingabe = "";
        neueZahl = true;
        modus = Modus.STANDARD;
        historie = "";  // Leere Historie zu Beginn

        setTitle("Taschenrechner");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(HINTERGRUND);

        erstelleGUI();
        setVisible(true);
    }

    // === GUI-Erstellung ===

    private void erstelleGUI() {
        JPanel hauptPanel = new JPanel(new BorderLayout(10, 10));
        hauptPanel.setBackground(HINTERGRUND);
        hauptPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(HINTERGRUND);
        topPanel.add(erstelleMenu(), BorderLayout.NORTH);
        topPanel.add(erstelleDisplay(), BorderLayout.CENTER);

        cardLayout = new CardLayout();
        kartenPanel = new JPanel(cardLayout);
        kartenPanel.setBackground(HINTERGRUND);

        kartenPanel.add(erstelleStandard(), Modus.STANDARD.name());
        kartenPanel.add(erstelleWissenschaft(), Modus.WISSENSCHAFTLICH.name());
        kartenPanel.add(erstelleProgrammierer(), Modus.PROGRAMMIERER.name());

        hauptPanel.add(topPanel, BorderLayout.NORTH);
        hauptPanel.add(kartenPanel, BorderLayout.CENTER);
        add(hauptPanel);
    }

    private JPanel erstelleMenu() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(HINTERGRUND);

        JButton menuBtn = new JButton("☰");
        menuBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 24));
        menuBtn.setFocusPainted(false);
        menuBtn.setBackground(new Color(33, 40, 42));
        menuBtn.setForeground(WEISS);
        menuBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        menuBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(new Color(33, 40, 42));
        popup.setBorder(BorderFactory.createLineBorder(WEISS, 1));

        for (Modus m : Modus.values()) {
            JMenuItem item = new JMenuItem(m.getName());
            item.setFont(new Font("Arial", Font.PLAIN, 16));
            item.setBackground(new Color(33, 40, 42));
            item.setForeground(WEISS);
            item.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            item.addActionListener(e -> wechsleModus(m));
            popup.add(item);
        }

        menuBtn.addActionListener(e -> popup.show(menuBtn, 0, menuBtn.getHeight()));
        panel.add(menuBtn, BorderLayout.WEST);

        modusLabel = new JLabel(modus.getName());
        modusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        modusLabel.setForeground(WEISS);
        modusLabel.setHorizontalAlignment(JLabel.CENTER);
        panel.add(modusLabel, BorderLayout.CENTER);

        return panel;
    }

    // Display mit Historie
    private JPanel erstelleDisplay() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(DISPLAY);

        // Historie-Label oben (kleiner)
        historieLabel = new JLabel(" ");
        historieLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        historieLabel.setHorizontalAlignment(JLabel.RIGHT);
        historieLabel.setForeground(new Color(200, 200, 200));  // Hellgrau
        historieLabel.setBorder(BorderFactory.createEmptyBorder(5, 15, 0, 15));
        panel.add(historieLabel, BorderLayout.NORTH);

        // Haupt-Display unten (groß)
        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 36));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(DISPLAY);
        display.setForeground(WEISS);
        display.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panel.add(display, BorderLayout.CENTER);

        return panel;
    }

    private JPanel erstelleStandard() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 10, 10));
        panel.setBackground(HINTERGRUND);

        String[][] buttons = {
                {"C", "←", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", "00", ",", "="}
        };

        Color[][] farben = {
                {CLEAR, CLEAR, OPERATOR, OPERATOR},
                {ZAHL, ZAHL, ZAHL, OPERATOR},
                {ZAHL, ZAHL, ZAHL, OPERATOR},
                {ZAHL, ZAHL, ZAHL, OPERATOR},
                {ZAHL, ZAHL, ZAHL, GLEICH}
        };

        for (int i = 0; i < buttons.length; i++) {
            for (int j = 0; j < buttons[i].length; j++) {
                panel.add(button(buttons[i][j], farben[i][j]));
            }
        }

        return panel;
    }

    private JPanel erstelleWissenschaft() {
        JPanel panel = new JPanel(new GridLayout(7, 5, 8, 8));
        panel.setBackground(HINTERGRUND);

        Object[][] buttons = {
                {"C", "←", "(", ")", "÷"},
                {"sin", "cos", "tan", "7", "8"},
                {"x²", "x³", "x^y", "9", "×"},
                {"√", "log", "ln", "4", "5"},
                {"1/x", "n!", "%", "6", "-"},
                {"π", "e", "1", "2", "3"},
                {"0", "00", ",", "+", "="}
        };

        for (Object[] zeile : buttons) {
            for (Object btn : zeile) {
                String text = btn.toString();
                Color farbe = ZAHL;

                if (text.matches("[0-9]") || text.equals("00") || text.equals(",")) {
                    farbe = ZAHL;
                } else if (text.matches("[+\\-×÷]")) {
                    farbe = OPERATOR;
                } else if (text.equals("=")) {
                    farbe = GLEICH;
                } else if (text.equals("C") || text.equals("←")) {
                    farbe = CLEAR;
                } else {
                    farbe = WISSEN;
                }

                panel.add(button(text, farbe));
            }
        }

        return panel;
    }

    private JPanel erstelleProgrammierer() {
        JPanel haupt = new JPanel(new BorderLayout(10, 10));
        haupt.setBackground(HINTERGRUND);

        JPanel systemPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        systemPanel.setBackground(HINTERGRUND);

        ButtonGroup gruppe = new ButtonGroup();
        for (Berechnung.Zahlensystem sys : Berechnung.Zahlensystem.values()) {
            JRadioButton radio = new JRadioButton(sys.getName());
            radio.setFont(new Font("Arial", Font.BOLD, 14));
            radio.setBackground(PROG);
            radio.setForeground(Color.BLACK);
            radio.setSelected(sys == Berechnung.Zahlensystem.DEZIMAL);
            radio.addActionListener(e -> wechsleSystem(sys));
            gruppe.add(radio);
            systemPanel.add(radio);
        }

        haupt.add(systemPanel, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(6, 5, 8, 8));
        panel.setBackground(HINTERGRUND);

        String[][] buttons = {
                {"C", "←", "Mod", "AND", "÷"},
                {"A", "B", "7", "8", "9"},
                {"C", "D", "4", "5", "6"},
                {"E", "F", "1", "2", "3"},
                {"<<", ">>", "0", "OR", "×"},
                {"NOT", "XOR", "+", "-", "="}
        };

        for (String[] zeile : buttons) {
            for (String text : zeile) {
                Color farbe = ZAHL;

                if (text.matches("[0-9]")) {
                    farbe = ZAHL;
                } else if (text.matches("[A-F]") || text.equals("Mod") ||
                        text.equals("AND") || text.equals("OR") || text.equals("XOR") ||
                        text.equals("NOT") || text.equals("<<") || text.equals(">>")) {
                    farbe = PROG;
                } else if (text.matches("[+\\-×÷]")) {
                    farbe = OPERATOR;
                } else if (text.equals("=")) {
                    farbe = GLEICH;
                } else if (text.equals("C") || text.equals("←")) {
                    farbe = CLEAR;
                }

                panel.add(button(text, farbe));
            }
        }

        haupt.add(panel, BorderLayout.CENTER);
        return haupt;
    }

    private JButton button(String text, Color farbe) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, text.length() > 2 ? 16 : 20));
        btn.setFocusPainted(false);
        btn.setBackground(farbe);
        btn.setForeground(farbe == PROG ? Color.BLACK : WEISS);
        btn.setBorder(BorderFactory.createLineBorder(HINTERGRUND, 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this);
        return btn;
    }

    // === Event-Handler ===

    private void wechsleModus(Modus neuerModus) {
        modus = neuerModus;
        modusLabel.setText(modus.getName());
        cardLayout.show(kartenPanel, modus.name());

        if (modus == Modus.PROGRAMMIERER) {
            berechnung.setSystem(Berechnung.Zahlensystem.DEZIMAL);
        }

        eingabe = "";
        historie = "";
        display.setText("0");
        historieLabel.setText(" ");
        berechnung.zuruecksetzen();
        neueZahl = true;
    }

    private void wechsleSystem(Berechnung.Zahlensystem sys) {
        try {
            if (!eingabe.isEmpty() && !eingabe.equals("0")) {
                long dez = berechnung.stringZuDezimal(eingabe);
                berechnung.setSystem(sys);
                eingabe = berechnung.dezimalZuString(dez);
                display.setText(eingabe);
            } else {
                berechnung.setSystem(sys);
            }
        } catch (Exception e) {
            display.setText("Fehler");
            eingabe = "";
            neueZahl = true;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            verarbeite(e.getActionCommand());
        } catch (Exception ex) {
            display.setText("Fehler: " + ex.getMessage());
            eingabe = "";
            berechnung.zuruecksetzen();
            neueZahl = true;
        }
    }

    // === Eingabe-Verarbeitung ===

    private void verarbeite(String cmd) {
        System.out.println("DEBUG: Befehl = '" + cmd + "'");
        System.out.println("DEBUG: eingabe = '" + eingabe + "', neueZahl = " + neueZahl);

        // Zahlen
        if (istZifferGueltig(cmd)) {
            System.out.println("DEBUG: Ziffer erkannt");
            if (neueZahl) {
                eingabe = cmd;
                neueZahl = false;
            } else {
                eingabe += cmd;
            }
            display.setText(eingabe);
            aktualisiereHistorie();
        }
        // Komma (deutsche Dezimaltrennung)
        else if (cmd.equals(",") && modus != Modus.PROGRAMMIERER) {
            System.out.println("DEBUG: Komma erkannt");
            if (neueZahl) {
                eingabe = "0,";
                neueZahl = false;
            } else if (!eingabe.contains(",")) {
                eingabe += ",";
            }
            display.setText(eingabe);
            aktualisiereHistorie();
        }
        // Clear
        else if (cmd.equals("C")) {
            System.out.println("DEBUG: Clear");
            eingabe = "";
            historie = "";
            display.setText("0");
            historieLabel.setText(" ");
            berechnung.zuruecksetzen();
            neueZahl = true;
        }
        // Backspace
        else if (cmd.equals("←")) {
            if (!eingabe.isEmpty()) {
                eingabe = eingabe.substring(0, eingabe.length() - 1);
                display.setText(eingabe.isEmpty() ? "0" : eingabe);
            }
        }
        // Konstanten
        else if (cmd.equals("π")) {
            double pi = Math.PI;
            eingabe = String.valueOf(pi).replace('.', ',');
            display.setText(formatiereDeutsch(pi));
            neueZahl = true;
        }
        else if (cmd.equals("e")) {
            double e = Math.E;
            eingabe = String.valueOf(e).replace('.', ',');
            display.setText(formatiereDeutsch(e));
            neueZahl = true;
        }
        // Klammern (noch nicht implementiert)
        else if (cmd.equals("(") || cmd.equals(")")) {
            // TODO: Klammer-Logik
        }
        // Operatoren
        else {
            // WICHTIG: "=" erst prüfen BEVOR fromString!
            if (cmd.equals("=")) {
                System.out.println("DEBUG: Gleichheitszeichen");
                berechneErgebnis();
            } else {
                Operatoren op = Operatoren.fromString(cmd);
                System.out.println("DEBUG: Operator gefunden: " + op);
                if (op != Operatoren.KEINER) {
                    if (op.istUnaer()) {
                        System.out.println("DEBUG: Unärer Operator");
                        berechneUnaer(op);
                    } else {
                        System.out.println("DEBUG: Binärer Operator");
                        berechneBinaer(op);
                    }
                } else {
                    System.out.println("DEBUG: Operator NICHT erkannt! cmd='" + cmd + "'");
                }
            }
        }
    }

    private boolean istZifferGueltig(String cmd) {
        if (modus == Modus.PROGRAMMIERER) {
            Berechnung.Zahlensystem sys = berechnung.getSystem();

            if (cmd.matches("[0-9]") || cmd.equals("00")) {
                int ziffer = cmd.equals("00") ? 0 : Integer.parseInt(cmd);
                return ziffer < sys.getBasis();
            }

            if (cmd.matches("[A-F]")) {
                return sys == Berechnung.Zahlensystem.HEXADEZIMAL;
            }

            return false;
        }

        return cmd.matches("[0-9]") || cmd.equals("00");
    }

    // === Berechnungen ===

    private void berechneUnaer(Operatoren op) {
        if (!eingabe.isEmpty()) {
            double wert = parseEingabe();

            // Spezialbehandlung für Prozent
            if (op == Operatoren.PROZENT) {
                // Wenn ein Operator gesetzt ist (z.B. 100 - 20%)
                if (berechnung.getOperator() != Operatoren.KEINER) {
                    // 20% von 100 = 20
                    wert = (berechnung.getZahl1() * wert) / 100;
                    System.out.println("DEBUG: Prozent von " + berechnung.getZahl1() + " = " + wert);

                    // Setze als zweite Zahl und berechne direkt
                    berechnung.setZahl2(wert);
                    double erg = berechnung.berechne();

                    historie = formatiereDeutsch(berechnung.getZahl1()) + " " +
                            berechnung.getOperator().getSymbol() + " " +
                            eingabe + "% = ";
                    historieLabel.setText(historie);

                    zeigeErgebnis(erg);
                    berechnung.setZahl1(erg);
                    berechnung.setOperator(Operatoren.KEINER);
                    neueZahl = true;
                    return;
                } else {
                    // Ohne Operator: 20% = 0,2
                    wert = wert / 100;
                }
            }

            berechnung.setZahl1(wert);
            berechnung.setOperator(op);

            double erg = berechnung.berechne();
            zeigeErgebnis(erg);

            berechnung.setZahl1(erg);
            berechnung.setOperator(Operatoren.KEINER);
            neueZahl = true;
        }
    }

    private void berechneBinaer(Operatoren op) {
        System.out.println("DEBUG berechneBinaer: eingabe='" + eingabe + "', op=" + op);
        System.out.println("DEBUG: berechnung.getOperator()=" + berechnung.getOperator());

        // Wenn eine Zahl vorhanden ist, diese als erste Zahl verwenden
        if (!eingabe.isEmpty() && !eingabe.equals("0")) {
            // Wenn bereits eine Operation läuft UND User hat neue Zahl eingegeben
            if (berechnung.getOperator() != Operatoren.KEINER && !neueZahl) {
                System.out.println("DEBUG: Schließe vorherige Operation ab");
                // Erst vorherige Operation abschließen
                berechneErgebnis();
            } else {
                // Erste Zahl speichern
                double wert = parseEingabe();
                System.out.println("DEBUG: Setze zahl1 = " + wert);
                berechnung.setZahl1(wert);
            }
        } else if (berechnung.getOperator() == Operatoren.KEINER) {
            // Keine Eingabe und kein vorheriger Operator → setze 0
            System.out.println("DEBUG: Setze zahl1 = 0 (default)");
            berechnung.setZahl1(0);
        }
        // Sonst: Verwende vorheriges Ergebnis weiter

        // Historie aktualisieren
        historie = formatiereDeutsch(berechnung.getZahl1()) + " " + op.getSymbol() + " ";
        historieLabel.setText(historie);

        System.out.println("DEBUG: Setze Operator = " + op);
        berechnung.setOperator(op);
        neueZahl = true;
    }

    private void berechneErgebnis() {
        System.out.println("DEBUG berechneErgebnis: operator=" + berechnung.getOperator());

        if (berechnung.getOperator() != Operatoren.KEINER) {
            // Wenn keine neue Eingabe, verwende erste Zahl auch als zweite
            if (eingabe.isEmpty() || neueZahl) {
                System.out.println("DEBUG: Keine neue Eingabe, nutze zahl1 als zahl2");
                berechnung.setZahl2(berechnung.getZahl1());
            } else {
                double wert = parseEingabe();
                System.out.println("DEBUG: Setze zahl2 = " + wert);
                berechnung.setZahl2(wert);
            }

            System.out.println("DEBUG: Berechne " + berechnung.getZahl1() + " " +
                    berechnung.getOperator().getSymbol() + " " + berechnung.getZahl2());

            // Historie vervollständigen
            historie = formatiereDeutsch(berechnung.getZahl1()) + " " +
                    berechnung.getOperator().getSymbol() + " " +
                    formatiereDeutsch(berechnung.getZahl2()) + " =";
            historieLabel.setText(historie);

            double erg = berechnung.berechne();
            System.out.println("DEBUG: Ergebnis = " + erg);
            zeigeErgebnis(erg);

            berechnung.setZahl1(erg);
            berechnung.setOperator(Operatoren.KEINER);
            neueZahl = true;
        } else {
            System.out.println("DEBUG: Kein Operator gesetzt!");
        }
    }

    private double parseEingabe() {
        if (modus == Modus.PROGRAMMIERER) {
            return berechnung.stringZuDezimal(eingabe);
        }

        // Sicherheit: Leerer String = 0
        if (eingabe.isEmpty() || eingabe.equals("")) {
            return 0.0;
        }

        // Komma durch Punkt ersetzen für Java
        try {
            return Double.parseDouble(eingabe.replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void zeigeErgebnis(double erg) {
        if (modus == Modus.PROGRAMMIERER) {
            long ganz = (long) erg;
            eingabe = berechnung.dezimalZuString(ganz);
            display.setText(eingabe);
        } else {
            // Eingabe mit Komma speichern (für weitere Berechnungen)
            eingabe = String.valueOf(erg).replace('.', ',');
            // Display formatiert anzeigen
            display.setText(formatiereDeutsch(erg));
        }
    }

    // === Deutsche Zahlenformatierung ===

    // Aktualisiert die Historie während der Eingabe
    private void aktualisiereHistorie() {
        if (berechnung.getOperator() != Operatoren.KEINER) {
            // Zeige: "100 - 20"
            historie = formatiereDeutsch(berechnung.getZahl1()) + " " +
                    berechnung.getOperator().getSymbol() + " " + eingabe;
            historieLabel.setText(historie);
        }
    }

    // Formatiert: 1234567.89 → "1.234.567,89" (nur für Display)
    private String formatiereDeutsch(double zahl) {
        if (zahl == (long) zahl) {
            return DEUTSCH_FORMAT.format((long) zahl);
        }
        return DEUTSCH_FORMAT.format(zahl);
    }
}
