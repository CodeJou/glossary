// ==================================================
// GLOSSARY COUNTER
// ==================================================
// Zweck:
// Automatische Zählung dokumentierter Fachbegriffe
// und Erstellung einer grafischen SVG-Anzeige.
// ==================================================


// 1.0 IMPORTANWEISUNGEN
// --------------------------------------------------

// Klassen zur Verarbeitung von Dateien und Pfaden
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.DirectoryStream;

// Klasse zur Behandlung von Ein- und Ausgabefehlern
import java.io.IOException;

// Klasse zur Festlegung der Zeichenkodierung
import java.nio.charset.StandardCharsets;

// Klassen zur Erkennung von Textmustern
import java.util.regex.Pattern;
import java.util.regex.Matcher;


// 2.0 HAUPTKLASSE
// --------------------------------------------------

public class GlossaryCounter {

    // 2.1 Einstiegspunkt des Programms

    public static void main(String[] args) {

        // 2.2 Verzeichniskonfiguration
        // --------------------------------------------------

        // Pfad zum Verzeichnis der Glossary-Einträge
        Path directory = Paths.get("entries");

        // Pfad zum Ausgabeverzeichnis
        Path outputDirectory = Paths.get("assets");

        // Pfad zur generierten SVG-Datei
        Path outputFile = outputDirectory.resolve("counter.svg");


        // 2.3 Verzeichnisprüfung
        // --------------------------------------------------

        // Prüfen, ob das Eingabeverzeichnis existiert.
        if (!Files.isDirectory(directory)) {

            System.err.println("Glossary directory not found.");
            System.exit(1);
        }


        // 2.4 Zählervariablen
        // --------------------------------------------------

        // Gesamtzahl aller Fachbegriffe
        int totalEntries = 0;

        // Anzahl der verarbeiteten Markdown-Dateien
        int totalFiles = 0;


        // 2.5 Erkennung von Glossary-Einträgen
        // --------------------------------------------------

        // Ein Eintrag beginnt mit einer Überschrift der
        // zweiten Ebene und dem Feld "Full name:".

        Pattern entryPattern = Pattern.compile(
            "(?m)^[ \\t]{0,3}##[ \\t]+[^\\r\\n]+\\R"
            + "(?:[ \\t]*\\R)*"
            + "[ \\t]*\\*\\*Full name:\\*\\*"
        );


        // 2.6 Markdown-Dateien verarbeiten
        // --------------------------------------------------

        try (DirectoryStream<Path> files =
                Files.newDirectoryStream(directory, "*.md")) {

            // Alle gefundenen Dateien durchlaufen.
            for (Path file : files) {

                // Nur reguläre Dateien verarbeiten.
                if (!Files.isRegularFile(file)) {
                    continue;
                }

                // Anzahl der verarbeiteten Dateien erhöhen.
                totalFiles++;

                // Vollständigen Dateiinhalt einlesen.
                String content = Files.readString(
                    file,
                    StandardCharsets.UTF_8
                );

                // Dateiinhalt nach Glossary-Einträgen durchsuchen.
                Matcher matcher = entryPattern.matcher(content);

                // Zähler für die aktuelle Datei
                int fileEntries = 0;

                // Jeden gefundenen Eintrag zählen.
                while (matcher.find()) {
                    fileEntries++;
                }

                // Dateiergebnis zur Gesamtzahl addieren.
                totalEntries += fileEntries;

                // Ergebnis der aktuellen Datei ausgeben.
                System.out.println(
                    file.getFileName() + ": " + fileEntries
                );
            }

        } catch (IOException e) {

            System.err.println(
                "Error reading glossary files: " + e.getMessage()
            );

            System.exit(1);
        }


        // 2.7 Ergebnisprüfung
        // --------------------------------------------------

        // Verhindern, dass bei fehlenden Einträgen
        // versehentlich ein leerer Counter erzeugt wird.

        if (totalFiles == 0 || totalEntries == 0) {

            System.err.println("No glossary entries found.");
            System.exit(1);
        }


        // 2.8 Gesamtergebnis ausgeben
        // --------------------------------------------------

        System.out.println("------------------------------");
        System.out.println("Processed files: " + totalFiles);
        System.out.println("Documented terms: " + totalEntries);
        System.out.println("------------------------------");


        // 2.9 SVG-Datei erstellen
        // --------------------------------------------------

        try {

            // Ausgabeverzeichnis bei Bedarf erstellen.
            Files.createDirectories(outputDirectory);

            // SVG-Inhalt generieren.
            String svg = generateSvg(totalEntries);

            // SVG-Datei mit UTF-8-Kodierung speichern.
            Files.writeString(
                outputFile,
                svg,
                StandardCharsets.UTF_8
            );

            System.out.println(
                "Counter successfully generated: " + outputFile
            );

        } catch (IOException e) {

            System.err.println(
                "Error creating SVG: " + e.getMessage()
            );

            System.exit(1);
        }
    }


    // 3.0 SVG-GENERIERUNG
    // --------------------------------------------------

    // 3.1 Methode zur Erstellung der Counter-Grafik

    private static String generateSvg(int totalEntries) {

        return """
            <svg xmlns="http://www.w3.org/2000/svg"
                 width="300"
                 height="130"
                 viewBox="0 0 300 130">

                <!-- Hintergrund und Rahmen -->

                <rect x="2" y="2"
                      width="296" height="126"
                      rx="8"
                      fill="#111827"
                      stroke="#8B5CF6"
                      stroke-width="1.5"/>

                <!-- Obere Beschriftung -->

                <text x="150" y="27"
                      fill="#06B6D4"
                      font-size="11"
                      letter-spacing="3"
                      text-anchor="middle"
                      font-family="monospace">
                    GLOSSARY DATABASE
                </text>

                <!-- Automatisch ermittelte Gesamtzahl -->

                <text x="150" y="84"
                      fill="#F9FAFB"
                      font-size="52"
                      font-weight="bold"
                      text-anchor="middle"
                      font-family="monospace">
                    %d
                </text>

                <!-- Untere Beschriftung -->

                <text x="150" y="111"
                      fill="#8B5CF6"
                      font-size="11"
                      letter-spacing="3"
                      text-anchor="middle"
                      font-family="monospace">
                    DOCUMENTED TERMS
                </text>

            </svg>
            """.formatted(totalEntries);
    }
}



