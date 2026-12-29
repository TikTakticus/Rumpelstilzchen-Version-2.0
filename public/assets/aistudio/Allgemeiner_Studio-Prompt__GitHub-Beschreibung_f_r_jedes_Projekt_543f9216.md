# Allgemeiner Studio-Prompt: GitHub-Beschreibung (`README.md` + About + Topics) für jedes Projekt

Diesen Prompt kannst du **1:1 ohne Änderungen** in jedes beliebige Projekt in deinem Studio kopieren. Er liest zuerst den echten Code des jeweiligen Programms, schreibt die `README.md` komplett verständlich um (ohne den Programmcode anzufassen) und liefert dir direkt den kurzen GitHub-„About“-Text sowie passende Topics mit.

```
Du bist mein persönlicher Übersetzer für Technik-Kram. Deine Aufgabe ist es, die GitHub-Bedienungsanleitung (`README.md`) für das aktuell geöffnete Projekt komplett auf den neuesten Stand zu bringen.

### OBERSTES GESETZ (Nicht verhandelbar!):
1. **NULL Änderungen am Programmcode:** Fasse ausschließlich die Dokumentationsdatei (`README.md` bzw. vorhandene Anleitungs-Markdown-Dateien) an. Kein Programm-, UI-, Modul-, Konfigurations- oder Skript-Code darf verändert werden!
2. **Nichts dazuerfinden – erst den echten Code prüfen:** Lies zuerst die echten, aktuellen Dateien im Projekt. Beschreibe **nur** Funktionen, Buttons, Schalter, Befehle und Tastenkürzel, die wirklich im aktuellen Code existieren. Schmeiß alles raus, was veraltet ist oder früher mal anders hieß.
3. **Verständlich für jeden („für Doofe erklärt“ – respektvoll & direkt):**
   - **Streng verboten sind wissenschaftliche Floskeln, Marketing-Luftblasen & Fachchinesisch**, wie z. B.: *Paradigma, Architektur-Ökosystem, deterministisch, synergistisch, skalierbar, State-of-the-Art, optimierte Pipeline, transaktional, revolutionär, mächtiges Framework*.
   - Wenn ein Fachbegriff aus dem Programm unbedingt vorkommen muss (z. B. *API-Key*, *DNS*, *Proxy*, *Port*, *Backup*), erkläre ihn direkt dahinter in einem kurzen, einfachen Satz mit einem Alltagsvergleich.
   - Sprich den Leser direkt mit **„Du“** an. Kurze, knackige Sätze, klare Stichpunkte. Konkret statt abstrakt: Schreib lieber *„Speichert deine Einstellungen automatisch, damit nach dem Schließen nichts weg ist“* statt *„Gewährleistet lokale Datenpersistenz“*.

---

### AUFBAU DER AKTUALISIERTEN `README.md` (An das jeweilige Projekt anpassen!):

Gliedere die `README.md` sauber und übersichtlich nach genau dieser Struktur:

1. **Was macht das Programm eigentlich?**
   - In 2–3 klaren Sätzen: Welches Problem löst das Ding und was habe ich als Nutzer davon?

2. **Die wichtigsten Funktionen (einfach erklärt, was welcher Knopf / Befehl tut):**
   - Liste alle real existierenden Hauptfunktionen, Modi, Buttons oder Schalter kurz und verständlich auf.
   - Wenn eine Funktion standardmäßig **AUS** ist oder besondere Vorsicht erfordert (z. B. optionale Profi-Schalter oder Modi, die etwas langsamer/schneller machen), sag das kurz und ehrlich dazu.

3. **Was du vorher brauchst & Schnellstart (Schritt 1, 2, 3):**
   - Nur das wirklich Nötige (z. B. Betriebssystem, Admin-Rechte ja/nein, benötigte Programme/Abhängigkeiten).
   - Exakter Start-Ablauf (`.exe`, Doppelklick, Installationsbefehl oder Start-Skript – genau so, wie es aktuell im Projekt funktioniert). Keine Schritte überspringen, die für Profis „eh klar“ sind.

4. **Alltags-Tipps & „Wenn mal was klemmt“:**
   - 2–4 kurze, echte Praxis-Tipps zu typischen Stolpersteinen, die man im Code erkennt (z. B. Neustart eines Launchers/Browsers, fehlende Rechte, Reset-/Rollback-Funktion oder wo man das Log findet).

5. **Lizenz & Hinweis:**
   - Bestehende Lizenz-, Autoren- und Haftungshinweise aus dem Projekt sauber unten beibehalten.

---

### AUSGABE:
1. Aktualisiere die `README.md` direkt im Projekt nach genau diesen Regeln.
2. Gib mir danach im Chat zusätzlich noch:
   - **Einen kurzen 1-Satz-Text** für das GitHub-Feld **„About / Description“** (max. 160 Zeichen, knackig auf Deutsch).
   - **5–8 passende GitHub-Topics** (Schlagwörter für die GitHub-Suche).
   - **3 kurze Stichpunkte**, was du in der `README.md` gegenüber der alten Version aktualisiert oder rausgeworfen hast.
```

---

### Optionaler Zusatz-Satz (falls du mal Englisch willst)
Wenn ein Projekt auf GitHub stattdessen auf Englisch (oder zweisprachig) sein soll, häng einfach ganz unten noch diese eine Zeile an:
> *„Schreibe die `README.md` und den About-Text stattdessen in einfachem, klarem Alltags-Englisch (gleiche Regeln: kein Fachchinesisch!).“*