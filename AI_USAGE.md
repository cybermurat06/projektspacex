# KI-Nutzungsdokumentation

Die Nutzung von KI-Agenten war in dieser Aufgabe erlaubt. Das Team hat KI als
Hilfsmittel verwendet, um das bereitgestellte Framework zu verstehen, das
Sensor-Protokoll zu entwerfen, einzelne Implementierungsideen zu prüfen und
Tests zu erstellen. Der endgültige Code wurde an die tatsächliche
Projektstruktur und die vorhandenen Methodensignaturen angepasst.

## Emre - Protokollimplementierung und Message-Klassen

### Prompt 1: Analyse der vorhandenen Protokollstruktur

**Prompt**

> Analysiere die Klassen SLPProtocol und SLPMsg und erkläre die Aufgabenverteilung zwischen Protocol-Klasse und Message-Klassen.

**Zweck**

Emre nutzte diesen Prompt, um die Architektur des bereitgestellten Frameworks zu
verstehen. Ziel war es zu erkennen, welche Aufgaben in die Protocol-Klassen und
welche Aufgaben in die Message-Klassen gehören.

**Ergebnis**

Die Erklärung zeigte, dass das Parsen und Erzeugen von Nachrichten hauptsächlich
in den Message-Klassen stattfinden soll, während die Protocol-Klasse die
Kommunikation über die PHY-Schicht koordiniert.

### Prompt 2: CRC32-Integration

**Prompt**

> Zeige ein Beispiel für die Verwendung der Java-Klasse CRC32 zur Integritätsprüfung von Nachrichten.

**Zweck**

Emre nutzte diesen Prompt, um zu verstehen, wie die Java-Standardklasse `CRC32`
für Integritätsprüfungen von Nachrichten verwendet werden kann.

**Ergebnis**

Das CRC32-Beispiel wurde an das stringbasierte Nachrichtenformat des
Sensor-Protokolls angepasst. Die Prüfsumme wird über den Nachrichteninhalt ohne
das CRC-Feld selbst berechnet.

### Prompt 3: Entwurf eines Nachrichtenformats

**Prompt**

> Schlage ein einfaches, erweiterbares String-basiertes Nachrichtenformat für Sensor-Messwerte und ACK-Nachrichten vor.

**Zweck**

Emre nutzte diesen Prompt, um Ideen für ein einfaches und erweiterbares
Nachrichtenformat zu sammeln, das zum Stil der bereitgestellten SLP-Klassen
passt.

**Ergebnis**

Die finalen Nachrichtenformate wurden so festgelegt:

```text
sp meas <sender> <receiver> <value> <crc>
sp ack <sender> <receiver> <status> <crc>
```

Diese Formate wurden anschließend in `SPMsg`, `SPMeasurementMsg`, `SPAckMsg` und
`SPProtocol` umgesetzt.

## Murat - Client- und Server-Anwendungen

### Prompt 1: Aufbau des Sensor-Clients

**Prompt**

> Erstelle ein einfaches Java-Beispiel für eine Sensor-Client-App, die Messwerte erzeugt, über ein Protocol-Objekt sendet und danach auf ein ACK wartet.

**Zweck**

Murat nutzte diesen Prompt, um den erwarteten Ablauf der Client-Anwendung zu
verstehen.

**Ergebnis**

Die Idee wurde an das vorhandene Framework angepasst. Der finale `SensorClient`
erzeugt zufällige Schallwerte, verpackt sie in `SPMeasurementMsg`-Objekte und
sendet sie über `SPProtocol`.

### Prompt 2: Aufbau des Sensor-Servers

**Prompt**

> Zeige ein Beispiel für einen Server, der eine Messwert-Nachricht empfängt, den Wert ausgibt und danach ein ACK an den richtigen Client zurücksendet.

**Zweck**

Murat nutzte diesen Prompt, um zu klären, wie der Server Messwerte empfangen und
Bestätigungen an den richtigen Client zurücksenden soll.

**Ergebnis**

Die Server-Logik wurde an die Projektklassen angepasst. Der finale
`SensorServer` empfängt `SPMeasurementMsg`-Objekte, gibt den Messwert aus und
sendet ein `SPAckMsg` über die Konfiguration der empfangenen Nachricht zurück.

## Enes - JUnit- und Mockito-Tests

### Prompt 1: Unit-Tests für Message-Klassen

**Prompt**

> Erstelle Beispiele für JUnit-Tests einer Message-Klasse, die create(), parse(), Getter und CRC-Validierung prüfen.

**Zweck**

Enes nutzte diesen Prompt, um eine Struktur für Tests zur Nachrichtenerzeugung,
zum Parsen und zur CRC-Validierung zu erhalten.

**Ergebnis**

Die Beispiele wurden in Tests für `SPMsg`, `SPMeasurementMsg` und `SPAckMsg`
übernommen und angepasst. Die Tests prüfen gültige Nachrichten, ungültige Header,
ungültige Formate und ungültige CRC-Werte.

### Prompt 2: Mockito-Test für receive()

**Prompt**

> Erstelle ein Beispiel für einen Mockito-basierten Test einer receive()-Methode, bei dem die untere PHY-Schicht gemockt wird.

**Zweck**

Enes nutzte diesen Prompt, um zu verstehen, wie `SPProtocol.receive()` getestet
werden kann, ohne echte Netzwerksockets zu öffnen.

**Ergebnis**

Das Beispiel wurde an die tatsächlichen Framework-Klassen angepasst.
`SPProtocolTest` mockt `PhyProtocol`, gibt eine vorbereitete eingehende
Nachricht zurück und prüft, ob `SPProtocol.receive()` daraus den richtigen
Sensor-Protokoll-Nachrichtentyp erzeugt.

### Prompt 3: Mockito-Konfiguration

**Prompt**

> Wie kann man Mockito so konfigurieren, dass Tests auch mit einer neueren Java-Version ohne Inline-Mocking-Probleme laufen?

**Zweck**

Enes nutzte diesen Prompt, nachdem beim Ausführen der Tests Probleme mit
Mockito/Byte Buddy und der lokalen Java-Version auftraten.

**Ergebnis**

Unter `src/test/resources` wurde eine Mockito-Erweiterungsdatei ergänzt, damit
der Subclass-Mockmaker verwendet wird. Nach dieser Anpassung liefen alle
Maven-Tests erfolgreich durch.
