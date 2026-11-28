# Kia Study Studio

Planner desktop Java rosa e lilla con programma di studio, progressi, timer focus, note, zoom e 10 achievement.

## Avvio e sincronizzazione

1. Scarica il repository con **Code > Download ZIP** ed estrailo in una cartella stabile.
2. Apri **Avvia.cmd**: controlla GitHub, aggiorna l'app e la avvia.
3. Dentro l'app usa **Sincronizza GitHub** per aggiornare e riaprire la versione nuova.

Serve Java 8 o successivo. Senza rete si apre la copia gia scaricata. Il download viene verificato con SHA-256 prima di sostituire l'app; la versione precedente resta come backup.

Progressi, note, achievement e zoom restano sul PC in `%USERPROFILE%\PianoStudioEsonero5\progressi.properties`. Non sono caricati su GitHub. La sincronizzazione riguarda l'app, non i dati tra dispositivi.

I primi scaricamenti o cambiamenti ai file di avvio richiedono di scaricare di nuovo lo ZIP. Gli aggiornamenti ordinari dell'app richiedono solo Avvia.cmd o il pulsante interno.

## Sviluppo

Compila con un JDK moderno:

```powershell
New-Item -ItemType Directory -Force build
javac --release 8 -encoding UTF-8 -d build PianoStudio.java ModernPlanner.java JoyPlanner.java ReadablePlanner.java CalendarPlanner.java ExamPlanner.java
jar cfe PianoStudio.jar ReadablePlanner -C build .
java -Djava.awt.headless=true -jar PianoStudio.jar --self-test
```

Dopo la compilazione aggiorna `version.json` con numero versione e SHA-256 del JAR. Pubblica JAR, sorgenti e manifest nello stesso commit. Il piano incluso riguarda il periodo 27 novembre - 2 dicembre 2026; l'elenco del PDF non e ancora stato verificato.

## Calendario
Calendario mensile con eventi, appelli di esame, lezioni e scadenze. Seleziona un giorno e aggiungi titolo, data, ora facoltativa e note. Puoi modificare o eliminare gli impegni. I dati restano nel salvataggio locale insieme ai progressi; non sono sincronizzati con Google Calendar o altri dispositivi.
## Libretto esami
La scheda Esami permette di aggiungere, modificare e segnare esami superati con CFU e voto facoltativo. Il totale conta solo gli esami completi segnati come superati. Sistemi Operativi ha un pretest separato; Ingegneria del Software ha esoneri con quattro esiti e numero di prove configurabile. Le prove parziali non assegnano CFU e non promuovono automaticamente l'esame finale. I CFU iniziali 6 e 12 sono modificabili e nessun esame e inizialmente segnato come superato.