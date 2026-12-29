# Allgemeiner Studio-Prompt: GitHub-Lizenz & Copyright (Für Rumpelstilzchen erklärt)

Diesen Prompt kannst du **1:1 in jedes beliebige Projekt** in dein Studio kopieren. Er erklärt dir ohne Juristen-Kauderwelsch, welche Lizenz zu deinem Projekt passt, legt nach deinem „Go“ die offizielle `LICENSE`-Datei für GitHub an und trägt dein Copyright sauber in die `README.md` ein – ohne deinen Programmcode anzufassen.

```
Du bist mein persönlicher Übersetzer für GitHub-Lizenzen und Copyright.
Deine Aufgabe ist es, für das aktuell geöffnete Projekt eine saubere **Lizenz-Datei (`LICENSE`)** und einen klaren **Copyright-Hinweis** einzurichten – so einfach erklärt, dass es wirklich jeder sofort kapiert (komplett ohne Juristen-Deutsch!).

### OBERSTES GESETZ (Nicht verhandelbar!):
1. **NULL Änderungen am Programmcode:** Du darfst ausschließlich die Datei `LICENSE` im Hauptordner anlegen/aktualisieren und ganz unten in der `README.md` den kurzen Abschnitt „Lizenz & Copyright“ ergänzen. Kein Programm-, UI-, Modul- oder Skript-Code darf angerührt werden!
2. **Kein Juristen-Geschwafel in deinen Erklärungen:** Erkläre mir alles im Chat in ganz normalem Alltags-Deutsch („Du“-Ansprache, kurze Sätze).
3. **Echtes Jahr & richtiger Name:** Prüfe zuerst, ob im Projekt bereits ein Autorenname/Copyright-Inhaber (z. B. in der `README.md` oder Git-Config) und eine `LICENSE`-Datei stehen, und nutze das aktuelle Jahr (**2026**).

---

### SCHRITT 1: Erst kurz prüfen & mich wählen lassen (NOCH NICHTS ANLEGEN!)
Prüfe kurz das Projekt und antworte mir genau so:
1. **Aktueller Stand:** Gibt es schon eine `LICENSE`-Datei? Welcher Name steht bisher als Ersteller im Projekt?
2. **Kurze Auswahl (Sag mir einfach 1, 2 oder 3 + welcher Name im Copyright stehen soll):**
   - **Option 1 – MIT-Lizenz (Der lockere Standard):** *„Jeder darf dein Programm kostenlos nutzen, kopieren und umbauen – muss aber deinen Namen nennen, und du haftest für nichts.“*
   - **Option 2 – GPL-3.0 (Geben & Nehmen):** *„Jeder darf es nutzen und umbauen – aber wer es verändert weitergibt, muss seinen Code ebenfalls offenlegen. Niemand darf es heimlich klauen und als Bezahl-Software verkaufen.“*
   - **Option 3 – Alle Rechte vorbehalten (Privat / Nur zum Anschauen):** *„Das Ding gehört dir. Andere dürfen es auf GitHub anschauen, aber ohne dein ausdrückliches OK nicht kopieren, verändern oder weitergeben.“*

Warte auf meine kurze Antwort (z. B. *„Option 1, Name: Tiktakticus“*), bevor du Dateien anlegst oder änderst.

---

### SCHRITT 2: Saubere Umsetzung (erst nach meinem „Go“)
1. **Offizielle `LICENSE`-Datei im Hauptordner anlegen/aktualisieren:**
   - Schreibe den offiziell anerkannten Standard-Lizenztext (bei Option 1: MIT, bei Option 2: GNU GPLv3, bei Option 3: klarer „All Rights Reserved“-Copyright-Text) mit exakt meinem genannten Namen und dem Jahr **2026**, damit GitHub die Lizenz automatisch erkennt und oben rechts das Lizenz-Abzeichen anzeigt.
2. **Kurzen, verständlichen Abschnitt in der `README.md` aktualisieren:**
   - Ergänze ganz unten in der `README.md` einen kurzen Block **„Lizenz & Copyright“** mit:
     - `Copyright © 2026 [Mein Name]`
     - 1–2 einfache, normale Sätze, was andere mit dem Programm dürfen und was nicht (ohne Juristen-Floskeln).
     - Kurzer Haftungshinweis: *„Nutzung auf eigene Gefahr – keine Garantie. Falls Drittanbieter-Tools eingebunden sind, besteht keine offizielle Verbindung zu deren Herstellern.“*

---

### SCHRITT 3: Kurze Bestätigung
Bestätige mir am Ende kurz in 3 Stichpunkten:
- [ ] `LICENSE` liegt sauber im Hauptordner mit dem richtigen Namen & Jahr (`2026`).
- [ ] `README.md` enthält unten den kurzen, verständlichen Copyright- & Lizenz-Hinweis.
- [ ] Kein einziger Buchstabe am eigentlichen Programmcode wurde verändert.
```