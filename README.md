# MessengerApp

- Ermi Huti (ic26b009@technikum-wien.at)
- Glejdi Nika (ic26b005@technikum-wien.at)
- Erisa Puka (ic26b081@technikum-wien.at)

> Chatten wie früher: Buzzenger ist ein Desktop-Messenger im Stil des MSN Messengers für die Mitarbeiter einer Firma. Man sieht auf einen Blick, wer online ist, startet einen Chat und kann dem Gegenüber sogar einen Nudge schicken.

---

## Features im Überblick

### 🔐 Konto

| Feature | Was es kann |
|---|---|
| **Registrierung & Login** | Anmeldung mit Benutzername und Passwort, die Userdaten liegen in einer Datei auf dem Server |
| **Status** | Online, Beschäftigt oder Abwesend, dazu eine eigene Statusnachricht neben dem Namen |
| **Einstellungen merken** | Theme (hell/dunkel) und Fenstergröße werden beim nächsten Start wiederhergestellt |

### 👥 Kontakte

| Feature | Was es kann |
|---|---|
| **Live-Kontaktliste** | Zeigt alle eingeloggten UserInnen und aktualisiert sich sofort bei Login und Logout |
| **Filter** | Die Liste lässt sich per Suchfeld nach Namen einschränken |
| **Ungelesen-Zähler** | Neben jedem Kontakt steht, wie viele neue Nachrichten warten |

### 💬 Chat

| Feature | Was es kann |
|---|---|
| **1:1-Chat in Echtzeit** | Nachrichten kommen ohne Neuladen beim Gegenüber an |
| **Gespeicherter Verlauf** | Konversationen bleiben erhalten und sind nach dem nächsten Login wieder da |
| **Gruppenchats** | Chats mit mehr als zwei Personen |
| **Bearbeiten & Löschen** | Gesendete Nachrichten lassen sich nachträglich ändern oder entfernen, das Gegenüber sieht es sofort |

### ✨ Extras

| Feature | Was es kann |
|---|---|
| **Nudge** | Lässt das Chatfenster des Gegenübers kurz wackeln |
| **Dateiübertragung** | Dateien direkt an andere UserInnen schicken, mit Fortschrittsanzeige |

### 🛠️ Hinter den Kulissen

| Feature | Was es kann |
|---|---|
| **Server-Logfile** | Protokolliert Logins, Logouts und Verbindungsfehler mit Zeitstempel |
| **Reine Java-Sockets** | Kommunikation über TCP, ohne externe Libraries |

---

## Meilensteine

### PP1: Setup und Must haves
- [x] Repo, Board, README, Protokoll und Server-Grundgerüst
- [x] Registrierung und Login
- [x] Live-Kontaktliste
- [x] 1:1-Chat und gespeicherter Verlauf

### PP2: Should haves
- [x] Server-Logfile
- [x] Kontaktliste filtern
- [x] Ungelesen-Zähler

### PP3: Nice to haves
- [ ] Gruppenchats
- [ ] Nudge
- [ ] Theme und Fenstergröße (Properties)

### PP4: Overkill
- [ ] Status und Statusnachricht
- [ ] Dateiübertragung
- [ ] Nachrichten bearbeiten und löschen
