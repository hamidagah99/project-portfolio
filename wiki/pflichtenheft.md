# Pflichtenheft
**Veranstaltungsmanagementsoftware für akademische Personalentwicklung**  
**Projekt:** Entwicklung einer webbasierten Veranstaltungsmanagementsoftware  
**Auftraggeber:** Bergische Universität Wuppertal, Andre Urban  

| Version | Autor    | Datum      | Kommentar                                                  |
|---------|----------|------------|------------------------------------------------------------|
| 0.1     | Stachura | 2025-10-28 | Erste Version                                              |
| 0.2     | Stachura | 2025-10-29 | Konsolidierung mit Lastenheft, Ergänzung fehlender Details |
| 0.3     | Wallrodt | 2025-11-04 | Übertragung nach Markdown                                  |

# 1 Einleitung 
## 1.1 Projektbeschreibung
Die zu entwickelnde Software dient der Organisation, Durchführung und dem Monitoring von Workshops und
Zertifikatskursen im Rahmen der akademischen Personalentwicklung an der Bergischen Universität Wuppertal. Das
System integriert Funktionen zur Verwaltung von Portfolios und Microcredentials für verschiedene Zielgruppen.

## 1.2 Zielsetzung
* Optimierung der Veranstaltungsorganisation und -durchführung
* Systematische Verwaltung von Teilnehmerportfolios
* Integration und Verwaltung von Microcredentials
* Umfassendes Monitoring und Reporting
* Verbesserung der Kompetenzentwicklung der Zielgruppen

## 1.3 Zielgruppen
* Studentische Tutor*innen
* Wissenschaftliche Mitarbeitende
* Professor*innen
* Mitarbeitende externer Universitäten

# 2 Systemarchitektur und technische Rahmenbedingungen
## 2.1 Plattform
* **Art:** Webbasierte Anwendung
* **Design:** Responsive Design für Desktop und mobile Endgeräte
* **Hosting:** Zunächst Lokale Testversion, später auf Universitätsserver
* **Architektur:** Modularer Aufbau für zukünftige Erweiterbarkeit

## 2.2 Technische Anforderungen
### 2.2.1 Sicherheit
* Verschlüsselte Datenübertragung (TLS 1.3)
* DSGVO-konforme Datenspeicherung und -verarbeitung
* Implementierung eines Rechte- und Rollensystems
* Regelmäßige Sicherheitsupdates
* Datenschutzkonformes Logging und Monitoring
* Sichere Passwort-Hashing (Argon2/bcrypt)
* Session-Management mit Timeout
* Brute-Force-Schutz

### 2.2.2 Performance
* Optimierung für parallele Nutzung durch mehrere hundert User
* Ladezeiten unter 3 Sekunden für Standardseiten
* Datenbankoptimierung für schnelle Abfragen
* Caching-Mechanismen für häufig abgerufene Daten

### 2.2.3 Kompatibilität
* Browserunabhängige Funktionalität (Chrome, Firefox, Safari, Edge)
* Responsive Design für Tablets und Smartphones
* Barrierefreiheit nach WCAG 2.1 Level AA

## 2.3 Optionale Systemintegrationen
### 2.3.1 Shibboleth Single Sign-On
* Implementierung des Shibboleth-Protokolls (SAML 2.0) nach Universitätsrichtlinien
* Authentifizierung über universitäre Zugangsdaten
* Automatische Profilerstellung beim ersten Login
* Rollenbasierte Zuordnung basierend auf Shibboleth-Metadaten
* Automatische Synchronisation von Nutzerdaten
* DSGVO-konforme Datenminimierung

**Zu übertragende Metadaten:**
* Name, Vorname
* E-Mail-Adresse
* Fakultät/Einrichtungszugehörigkeit
* Nutzerrolle (Student, Mitarbeiter, Professor)

### 2.3.2 Zoom-API Integration
* OAuth 2.0 Authentifizierung
* Automatische Erstellung von Zoom-Meetings für Online-Workshops
* Versand von Zoom-Links an Teilnehmende
* Synchronisation von Meeting-Daten
* Webhook für Meeting-Events

### 2.3.3 Raumplanungssystem
* [Zu klären: Welches Raumplanungssystem wird verwendet? hisinone?]
* Verfügbarkeitsabgleich von Räumen
* Automatische Raumbuchung
* RESTful API oder Webservice-Integration

### 2.3.5 Learning Management System
* Moodle/ILIAS Web Services
* Kurssynchronisation
* Notenaustausch
* SSO-Integration

### 2.3.6 HR-System
* Mitarbeiterdaten-Synchronisation
* Personalentwicklungspläne
* Reporting-Schnittstelle

### 2.3.7 Ticketsystem
* Für Supportanfragen

# 3 Funktionale Anforderungen
## 3.1 Workshopplanung und -verwaltung

### 3.1.1 Workshop verwalten

#### /F 10/ (&rarr; /LF 3.1.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Daten speichern/bearbeiten |
| **Beschreibung**       | Speichert/aktualisiert neue oder bestehende Workshop Daten |
| **Eingabedaten**       | 0. Workshop <br> 1. Wochentag und Datum (Pflichtfeld) <br> 2. Uhrzeit (Start- und Endzeit) <br> 3. Format (Dropdown: Präsenz, Online via Zoom, Hybrid) <br> 4. Raum (bei Präsenz/Hybrid mit Verfügbarkeitscheck) <br> 5. Workshoptitel (Pflichtfeld, max. 200 Zeichen) <br> 6. Name der Trainer*innen (Mehrfachauswahl möglich) <br> 7. Anrechenbare Arbeitseinheiten (AE, numerisch, 1 AE = 45 Min.) <br> 8. Ausführliche Workshopbeschreibung (Rich-Text-Editor) <br> 9. Drei zentrale Lernziele (Textfelder) <br> 10. Mindestteilnehmendenzahl (numerisch) <br> 11. Höchstteilnehmendenzahl (numerisch) <br> 12. Eingesetzte Methoden (Mehrfachauswahl/Tags) <br> 13. Strukturierung Lernphasen (synchron/asynchron, Checkboxen) <br> 14. Verantwortlicher Anmeldungslink (falls extern) <br> 15. Verknüpfung mit Microcredentials (Mehrfachauswahl) <br> 16. Verknüpfung mit Zertifikatsprogrammen (Mehrfachauswahl) |
| **Ausgabedaten**       | Keine |
| **Aktion**             | Geänderte Workshopdaten in der Datenbank speichern |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle <br> Keine Raum-, Keine Trainerkonflikte <br> Pflichtfelder ausgefüllt |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 11/ (&rarr; /LF 3.1.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop veröffentlichen |
| **Beschreibung**       | Der Workshop wird den aktuell zugehörigen Daten veröffentlicht |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Keine |
| **Aktion**             | Speichert neuen Status in der Datenbank |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 12/ (&rarr; /LF 3.1.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop zurücknehmen |
| **Beschreibung**       | Der Workshop wird nicht länger für Nutzer angezeigt |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Keine |
| **Aktion**             | Speichert neuen Status in der Datenbank |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 13/ (&rarr; /LF 3.1.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop duplizieren |
| **Beschreibung**       | Ein neuer Workshop wird anhand eines bestehenden Workshop erstellt |
| **Eingabedaten**       | Bestehender Workshop |
| **Ausgabedaten**       | Neuer Workshop |
| **Aktion**             | Kopiert neuen Workshop aus alten Workshopdaten und fügt diesen der Datenbank hinzu |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Neuer Workshop ist noch nicht veröffentlicht |
| **Seiteneffekte**      | Keine |

#### /F 14/ (&rarr; /LF 3.1.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop in Serie umwandeln |
| **Beschreibung**       | Ein Workshop wird in eine Vorlage verwandelt, aus welcher weitere neue Workshop esrstellt werden kann |
| **Eingabedaten**       | Bestehender Workshop |
| **Ausgabedaten**       | Neue Workshop Vorlage |
| **Aktion**             | Setzt bestehenden Workshop als Vorlage |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Workshop Vorlage an sich kann nicht veröffentlicht werden <br> Abgeleitete Workhops müssen zugeordnet sein |
| **Seiteneffekte**      | Keine |

### 3.1.2 Workshopkalender

#### /F 20/ (&rarr; /LF 3.1.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshopkalender ansehen |
| **Beschreibung**       | Zeigt verfügbare Workshops |
| **Eingabedaten**       | Veröffentlichte Workshops und ihre Zeiträume <br> Ansicht: <br> • Monatsansicht <br> • Wochenansicht <br> • Monatsansicht <br> • Jahresansicht <br> Filter: <br> • Nach Themenfeld/Kategorie <br> • Nach Zielgruppe <br> • Nach Format (Präsenz/Online/Hybrid) <br> • Nach Trainer*in <br> • Nach verfügbaren Plätzen <br> • Nach Datum/Zeitraum <br> • Nach Zertifikatsprogramm <br> • Nach Microcredentials |
| **Ausgabedaten**       | Workshopkalender Ansicht |
| **Aktion**             | Nutzer ruft Kalender (auf mit Filteroptionen) <br> Seite gibt Varianten der Darstellung aus |
| **Vorbedingung**       | Keine |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 21/ (&rarr; /LF 3.1.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshopkalender exportieren/teilen |
| **Beschreibung**       | Exportiert belegte? Workshops als Datei bzw. Link zum teilen |
| **Eingabedaten**       | Veröffentlichte Workshops und ihre Zeiträume |
| **Ausgabedaten**       | *.ics Datei <br> Als Link |
| **Aktion**             | Funktion zum ausführen in der Workshopkalenderansicht |
| **Vorbedingung**       | Keine |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

### 3.1.3 Workshop-Buchung

#### /F 30/ (&rarr; /LF 3.1.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop buchen |
| **Beschreibung**       | Nutzer können ausgewähte Workshops belegen. |
| **Eingabedaten**       | Workshop <br> Titel (Dropdown: Herr/Frau/Divers) <br> Name (automatisch aus Shibboleth übernommen, editierbar) <br> Vorname (automatisch aus Shibboleth übernommen, editierbar) <br> E-Mail (automatisch aus Shibboleth übernommen) <br> Einrichtung/Fakultät (automatisch aus Shibboleth übernommen, editierbar) <br> Angestrebtes Zertifikat (Dropdown mit "Keines" als Option) <br> Einverständnis Vorgesetzte*r (Checkbox, Pflichtfeld) <br> Zustimmung Datenschutzerklärung (Checkbox mit Link, Pflichtfeld) <br> Bemerkungen/besondere Bedürfnisse (optionales Textfeld) |
| **Ausgabedaten**       | Bestätigungs-E-Mail mit: <br> Workshop-Details <br> Zoom-Link (bei Online-Workshops) <br> Raumangabe (bei Präsenz) <br> iCal-Anhang <br> Stornierungslink <br> Eintrag im persönlichen Portfolio <br> Warteliste bei ausgebuchten Workshops |
| **Aktion**             | 1. Workshop auswählen <br> 2. Formular ausfüllen |
| **Vorbedingung**       | Angemeldet |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Bei Warteliste nachrücken |

#### /F 31/ (&rarr; /LF 3.1.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop automatisch stornieren |
| **Beschreibung**       | Nutzer werden automatisch aus Workshops abgemeldet, wenn diese den Workshop nicht rechtzeitig stornieren |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Keine |
| **Aktion**             | Zugehörigen Workshop stornieren |
| **Vorbedingung**       | X Tage vor Veranstaltung Teilnahme nicht bestätigt |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

### 3.1.4 Teilnehmendenverwaltung

#### /F 40/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende anzeigen |
| **Beschreibung**       | Teilnehmende eines Kurses können angezeigt werden |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen  |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 41/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende exportieren |
| **Beschreibung**       | Teilnehmende eines Kurses können exportiert werden |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Teilnehmendendaten als: <br> • Excel <br> • PDF |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen  |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 42/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende manuell hinzufügen/entfernen |
| **Beschreibung**       | Workshop Teilnehmende können manuell durch Admnisistratoen hinzugefügt/entfernt werden |
| **Eingabedaten**       | Workshop, Teilnehmer |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen <br> 3. Teilnehmer anzeigen/entfernen |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 43/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmender Anwesenheit bestätigen |
| **Beschreibung**       | Workshop Teilnehmende können manuell durch Admnisistratoen für einen Termin die anwesenheit bestätigen |
| **Eingabedaten**       | Workshop, Termin, Teilnehmer |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen <br> 3. Teilnehmer für Termin bestätigen |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 44/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende manuell zur Wartelsite hinzufügen/entfernen |
| **Beschreibung**       | Workshop Teilnehmende können manuell durch Admnisistratoen zur Wartelsite hinzugefügt/entfernt werden |
| **Eingabedaten**       | Workshop, Teilnehmer |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Warteliste ansehen <br> 3. Teilnehmer Wartelistenstatus hinzufügen/entfernen |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 45/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende Globales Mailing |
| **Beschreibung**       | Alle Teilnehmende eines Workshops können manuell durch Admnisistratoen durch Emails kontaktiert werden |
| **Eingabedaten**       | Workshop |
| **Ausgabedaten**       | Benachrichtigung |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen <br> 3. Benachrichtigung/Mail versenden |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 46/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende Notiz |
| **Beschreibung**       | Einem Workshop Teilnehmener kann manuell eine Notiz zugeordnet werden |
| **Eingabedaten**       | Workshop, Teilnehmer, Notiz |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen <br> 3. Notiz zum Teilnehmer hinzufügen |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

#### /F 47/ (&rarr; /LF 3.1.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop Teilnehmende Status |
| **Beschreibung**       | Einem Workshop Teilnehmener kann manuell eine Notiz zugeordnet werden |
| **Eingabedaten**       | Workshop, Teilnehmer, Status: <br> • Angemeldet <br> • Teilgenommen <br> • Nicht teilgenommen (mit Grund) <br> • Storniert <br> • Warteliste |
| **Ausgabedaten**       | Keine |
| **Aktion**             | 1. Workshop auswählen <br> 2. Teilnehmende ansehen <br> 3. Status setzen |
| **Vorbedingung**       | Angemeldet, und nur mit Administrator-Rolle |
| **Nachbedingung**      | Keine |
| **Seiteneffekte**      | Keine |

## 3.2 Teilnehmendenportfolio
## 3.2.1 Persönliches Dashboard

#### /F 010/ (&rarr; /LF 3.2.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Dashboard-Übersicht anzeigen |
| **Beschreibung**       | Zeigt eine personalisierte Übersichtsseite mit den wichtigsten Informationen für den Teilnehmer |
| **Eingabedaten**       | Benutzer-ID (aus Session) |
| **Ausgabedaten**       | Personalisierte Dashboard-Ansicht mit Begrüßung, nächsten Workshops, Zertifikatsfortschritt, absolvierten AE und erworbenen Microcredentials |
| **Aktion**             | Das System lädt die relevanten Daten des angemeldeten Benutzers aus der Datenbank und stellt diese übersichtlich dar: <br>- Begrüßung mit Benutzernamen <br>- Anzeige der nächsten gebuchten Workshops mit Countdown <br>- Progressbar für Zertifikatsfortschritt <br>- Anzahl absolvierter Arbeitseinheiten (AE) <br>- Badge-Anzeige erworbener Microcredentials |
| **Vorbedingung**       | Benutzer ist authentifiziert und eingeloggt |
| **Nachbedingung**      | Dashboard wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

## 3.2.2 Meine Workshops

#### /F 020/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop-Übersicht anzeigen |
| **Beschreibung**       | Zeigt alle Workshops des Teilnehmers gegliedert nach Status (gebucht, absolviert, archiviert) |
| **Eingabedaten**       | Benutzer-ID, optionaler Filterparameter (zukünftig/absolviert/archiviert) |
| **Ausgabedaten**       | Liste der Workshops nach Kategorie |
| **Aktion**             | Das System lädt alle Workshops des Benutzers aus der Datenbank und gliedert sie in drei Kategorien: <br>- Gebuchte Workshops (zukünftig) <br>- Absolvierte Workshops <br>- Archivierte Workshops <br>Die Workshops werden mit Basisdaten (Titel, Datum, Kategorie) angezeigt |
| **Vorbedingung**       | Benutzer ist authentifiziert |
| **Nachbedingung**      | Workshop-Liste wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 030/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop-Details anzeigen |
| **Beschreibung**       | Zeigt detaillierte Informationen zu einem ausgewählten Workshop |
| **Eingabedaten**       | Workshop-ID, Benutzer-ID |
| **Ausgabedaten**       | Detailansicht des Workshops inkl. Beschreibung, Termin, Dozent, Inhalte, Status |
| **Aktion**             | Das System lädt alle verfügbaren Informationen zum ausgewählten Workshop und stellt diese in einer Detailansicht dar |
| **Vorbedingung**      | Workshop existiert und ist dem Benutzer zugeordnet |
| **Nachbedingung**      | Detailansicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 040/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Teilnahmebescheinigung herunterladen |
| **Beschreibung**       | Generiert und lädt die Teilnahmebescheinigung eines absolvierten Workshops als PDF herunter |
| **Eingabedaten**       | Workshop-ID, Benutzer-ID |
| **Ausgabedaten**       | PDF-Datei mit Teilnahmebescheinigung |
| **Aktion**             | Das System überprüft, ob der Workshop absolviert wurde, generiert eine Teilnahmebescheinigung im PDF-Format mit allen relevanten Daten (Workshoptitel, Datum, Teilnehmername, AE-Anzahl) und stellt diese zum Download bereit |
| **Vorbedingung**       | Workshop wurde vom Benutzer absolviert |
| **Nachbedingung**      | PDF wird generiert und zum Download angeboten, Download-Zeitpunkt wird in Datenbank protokolliert |
| **Seiteneffekte**      | Keine |

#### /F 050/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop-Notizen hinzufügen/bearbeiten |
| **Beschreibung**       | Ermöglicht dem Teilnehmer, persönliche Notizen zu einem Workshop hinzuzufügen oder zu bearbeiten |
| **Eingabedaten**       | Workshop-ID, Benutzer-ID, Notiztext |
| **Ausgabedaten**       | Bestätigung der Speicherung |
| **Aktion**             | Das System öffnet ein Textfeld, in dem der Benutzer Notizen eingeben oder bestehende Notizen bearbeiten kann. Nach Bestätigung werden die Notizen in der Datenbank gespeichert |
| **Vorbedingung**       | Workshop ist dem Benutzer zugeordnet |
| **Nachbedingung**      | Notizen sind im Workshop-Datensatz des Benutzers in der Datenbank hinterlegt |
| **Seiteneffekte**      | Keine |

#### /F 060/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop bewerten |
| **Beschreibung**       | Ermöglicht dem Teilnehmer, einen absolvierten Workshop zu bewerten |
| **Eingabedaten**       | Workshop-ID, Benutzer-ID, Bewertungsdaten (Bewertungsskala, optionale Kommentare) |
| **Ausgabedaten**       | Bestätigung der Speicherung |
| **Aktion**             | Das System zeigt ein Bewertungsformular an, in dem der Benutzer den Workshop nach verschiedenen Kriterien bewerten kann. Nach Absenden wird die Bewertung in der Datenbank gespeichert |
| **Vorbedingung**       | Workshop wurde vom Benutzer absolviert und noch nicht bewertet |
| **Nachbedingung**      | Bewertung ist in der Datenbank hinterlegt, Workshop ist als bewertet markiert |
| **Seiteneffekte**      | Durchschnittsbewertung des Workshops wird aktualisiert |

#### /F 070/ (&rarr; /LF 3.2.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop zum Kalender hinzufügen |
| **Beschreibung**       | Generiert eine Kalenderdatei (iCal/ICS) für einen gebuchten Workshop |
| **Eingabedaten**       | Workshop-ID, Benutzer-ID |
| **Ausgabedaten**       | ICS-Datei zum Download oder Kalenderintegration |
| **Aktion**             | Das System generiert eine standardisierte Kalenderdatei (iCal-Format) mit den Workshop-Informationen (Titel, Datum, Uhrzeit, Ort, Beschreibung) und bietet diese zum Download an oder ermöglicht die direkte Integration in den Kalender des Benutzers |
| **Vorbedingung**       | Workshop ist gebucht |
| **Nachbedingung**      | ICS-Datei wird generiert und zum Download angeboten |
| **Seiteneffekte**      | Keine |

## 3.2.3 Zertifikatsfortschritt

#### /F 080/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikatsübersicht anzeigen |
| **Beschreibung**       | Zeigt eine Übersicht aller verfügbaren Zertifikate und den Fortschritt des Benutzers |
| **Eingabedaten**       | Benutzer-ID |
| **Ausgabedaten**       | Liste aller verfügbaren Zertifikate mit Statusinformationen |
| **Aktion**             | Das System lädt alle verfügbaren Zertifikate aus der Datenbank und zeigt für jedes Zertifikat an, ob es aktiv verfolgt wird, teilweise absolviert ist oder noch nicht begonnen wurde |
| **Vorbedingung**       | Benutzer ist authentifiziert |
| **Nachbedingung**      | Zertifikatsübersicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 090/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikatsdetails anzeigen |
| **Beschreibung**       | Zeigt detaillierte Informationen zum aktuell verfolgten Zertifikat oder einem ausgewählten Zertifikat |
| **Eingabedaten**       | Zertifikat-ID, Benutzer-ID |
| **Ausgabedaten**       | Detailansicht mit Fortschritt, Modulen und Zeitleiste |
| **Aktion**             | Das System zeigt eine Detailansicht des Zertifikats mit folgenden Informationen: <br>- Absolvierte AE vs. benötigte AE (numerisch und als Progressbar) <br>- Liste der Pflichtmodule mit Status (erfüllt/offen) <br>- Liste der Wahlmodule mit Status <br>- Zeitlicher Fortschritt auf einer Zeitleiste <br>- Geschätzte Dauer bis zum Abschluss |
| **Vorbedingung**       | Zertifikat existiert im System |
| **Nachbedingung**      | Detailansicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 100/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikat auswählen/ändern |
| **Beschreibung**       | Ermöglicht dem Benutzer, ein Zertifikat als aktiv verfolgtes Ziel auszuwählen oder zu ändern |
| **Eingabedaten**       | Benutzer-ID, Zertifikat-ID |
| **Ausgabedaten**       | Bestätigung der Auswahl |
| **Aktion**             | Das System speichert das ausgewählte Zertifikat als aktiv verfolgtes Zertifikat des Benutzers in der Datenbank. Falls bereits ein anderes Zertifikat aktiv verfolgt wurde, wird dieses entsprechend aktualisiert |
| **Vorbedingung**       | Benutzer ist authentifiziert, Zertifikat existiert |
| **Nachbedingung**      | Zertifikatsauswahl ist im Benutzerprofil in der Datenbank hinterlegt |
| **Seiteneffekte**      | Dashboard wird aktualisiert und zeigt Fortschritt des neuen Zertifikats an |

#### /F 110/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Empfohlene Workshops zur Vervollständigung anzeigen |
| **Beschreibung**       | Zeigt dem Benutzer Workshops an, die zur Vervollständigung des aktuellen Zertifikats empfohlen werden |
| **Eingabedaten**       | Benutzer-ID, Zertifikat-ID |
| **Ausgabedaten**       | Liste empfohlener Workshops |
| **Aktion**             | Das System analysiert die noch fehlenden Module des Zertifikats und ermittelt passende Workshops aus dem Katalog. Diese werden priorisiert nach: <br>- Pflichtmodulen, die noch nicht erfüllt sind <br>- Verfügbarkeit/Terminen <br>- Wahlmodulen zur Vervollständigung <br>Die Workshops werden mit Titel, Termin und zugeordnetem Modul angezeigt |
| **Vorbedingung**       | Zertifikat ist ausgewählt und noch nicht abgeschlossen |
| **Nachbedingung**      | Empfehlungsliste wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 120/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Abschlussdauer schätzen |
| **Beschreibung**       | Berechnet die geschätzte Dauer bis zum Abschluss des Zertifikats |
| **Eingabedaten**       | Benutzer-ID, Zertifikat-ID, bisheriges Tempo (optional) |
| **Ausgabedaten**       | Geschätzte Restdauer in Monaten/Wochen |
| **Aktion**             | Das System berechnet basierend auf folgenden Faktoren eine Schätzung: <br>- Anzahl fehlender AE <br>- Durchschnittliche Workshop-Teilnahme des Benutzers (vergangene Monate) <br>- Verfügbarkeit passender Workshops <br>- Obligatorische Zeitabstände zwischen Modulen (falls vorhanden) <br>Die Schätzung wird als Zeitangabe ausgegeben |
| **Vorbedingung**       | Zertifikat ist ausgewählt und mindestens teilweise begonnen |
| **Nachbedingung**      | Schätzung wird angezeigt und in Datenbank gespeichert |
| **Seiteneffekte**      | Keine |

#### /F 130/ (&rarr; /LF 3.2.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikat-PDF herunterladen |
| **Beschreibung**       | Generiert und lädt das abgeschlossene Zertifikat als PDF herunter |
| **Eingabedaten**       | Zertifikat-ID, Benutzer-ID |
| **Ausgabedaten**       | PDF-Datei mit Zertifikat |
| **Aktion**             | Das System überprüft, ob alle Anforderungen des Zertifikats erfüllt sind, generiert ein formales Zertifikat im PDF-Format mit allen relevanten Daten (Zertifikatsbezeichnung, Teilnehmername, absolvierte Module, AE-Anzahl, Ausstellungsdatum, Zertifikatsnummer) und stellt dieses zum Download bereit |
| **Vorbedingung**       | Alle Anforderungen des Zertifikats sind erfüllt |
| **Nachbedingung**      | PDF wird generiert, Download-Zeitpunkt wird in Datenbank protokolliert |
| **Seiteneffekte**      | Zertifikat wird als "heruntergeladen" markiert |

## 3.2.4 Microcredentials

#### /F 140/ (&rarr; /LF 3.2.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredentials-Übersicht anzeigen |
| **Beschreibung**       | Zeigt alle Microcredentials des Benutzers nach Status gegliedert |
| **Eingabedaten**       | Benutzer-ID |
| **Ausgabedaten**       | Übersicht der Microcredentials nach Kategorien |
| **Aktion**             | Das System lädt alle Microcredentials aus der Datenbank und gliedert sie in drei Kategorien: <br>- Erworbene Microcredentials (mit Badge-Anzeige) <br>- In Bearbeitung befindliche Microcredentials (mit Fortschrittsanzeige) <br>- Verfügbare Microcredentials (noch nicht begonnen) |
| **Vorbedingung**       | Benutzer ist authentifiziert |
| **Nachbedingung**      | Microcredentials-Übersicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 150/ (&rarr; /LF 3.2.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredential-Details anzeigen |
| **Beschreibung**       | Zeigt detaillierte Informationen zu einem ausgewählten Microcredential |
| **Eingabedaten**       | Microcredential-ID, Benutzer-ID |
| **Ausgabedaten**       | Detailansicht des Microcredentials |
| **Aktion**             | Das System zeigt folgende Informationen zum Microcredential an: <br>- Beschreibung und Lernziele <br>- Anforderungen zur Erlangung <br>- Aktueller Fortschritt (falls in Bearbeitung) <br>- Erwerbsdatum und Badge (falls erworben) <br>- Liste der verknüpften Workshops |
| **Vorbedingung**       | Microcredential existiert im System |
| **Nachbedingung**      | Detailansicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 160/ (&rarr; /LF 3.2.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredential-Nachweis herunterladen |
| **Beschreibung**       | Generiert und lädt den Nachweis eines erworbenen Microcredentials als PDF herunter |
| **Eingabedaten**       | Microcredential-ID, Benutzer-ID |
| **Ausgabedaten**       | PDF-Datei mit Microcredential-Nachweis |
| **Aktion**             | Das System überprüft, ob das Microcredential erworben wurde, generiert einen Nachweis im PDF-Format mit Badge, Beschreibung, Erwerbsdatum und Teilnehmerdaten und stellt diesen zum Download bereit |
| **Vorbedingung**       | Microcredential wurde vom Benutzer erworben |
| **Nachbedingung**      | PDF wird generiert, Download-Zeitpunkt wird in Datenbank protokolliert |
| **Seiteneffekte**      | Keine |

#### /F 170/ (&rarr; /LF 3.2.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Verknüpfte Workshops zu Microcredential anzeigen |
| **Beschreibung**       | Zeigt alle Workshops an, die für ein Microcredential relevant sind oder angerechnet werden können |
| **Eingabedaten**       | Microcredential-ID, Benutzer-ID |
| **Ausgabedaten**       | Liste der verknüpften Workshops mit Status |
| **Aktion**             | Das System lädt alle Workshops, die für das Microcredential relevant sind und zeigt diese mit folgenden Informationen an: <br>- Workshop-Titel und Termin <br>- Status (absolviert/gebucht/verfügbar) <br>- Anrechnungsstatus für Microcredential |
| **Vorbedingung**       | Microcredential existiert im System |
| **Nachbedingung**      | Workshop-Liste wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

## 3.2.5 Dokumente und Nachweise

#### /F 180/ (&rarr; /LF 3.2.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Dokumentenübersicht anzeigen |
| **Beschreibung**       | Zeigt alle verfügbaren Dokumente und Nachweise des Benutzers in einer zentralen Übersicht |
| **Eingabedaten**       | Benutzer-ID, optionaler Filterparameter (Dokumenttyp) |
| **Ausgabedaten**       | Liste aller Dokumente nach Typ sortiert |
| **Aktion**             | Das System lädt alle verfügbaren Dokumente des Benutzers und gliedert sie nach Typ: <br>- Alle Teilnahmebescheinigungen <br>- Zertifikate <br>- Microcredential-Nachweise <br>- Kompetenzberichte <br>Für jedes Dokument werden Titel, Ausstellungsdatum und Download-Option angezeigt |
| **Vorbedingung**       | Benutzer ist authentifiziert |
| **Nachbedingung**      | Dokumentenübersicht wird angezeigt, keine Datenänderungen |
| **Seiteneffekte**      | Keine |

#### /F 190/ (&rarr; /LF 3.2.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Einzelnes Dokument herunterladen |
| **Beschreibung**       | Lädt ein ausgewähltes Dokument als PDF herunter |
| **Eingabedaten**       | Dokument-ID, Benutzer-ID |
| **Ausgabedaten**       | PDF-Datei |
| **Aktion**             | Das System überprüft die Berechtigung des Benutzers für das Dokument und stellt die entsprechende PDF-Datei zum Download bereit |
| **Vorbedingung**       | Dokument existiert und gehört dem Benutzer |
| **Nachbedingung**      | PDF wird zum Download angeboten, Download-Zeitpunkt wird protokolliert |
| **Seiteneffekte**      | Keine |

#### /F 200/ (&rarr; /LF 3.2.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Sammelübersicht generieren |
| **Beschreibung**       | Generiert eine Sammelübersicht aller Leistungen des Benutzers als PDF |
| **Eingabedaten**       | Benutzer-ID, optionaler Zeitraum |
| **Ausgabedaten**       | PDF-Datei mit Sammelübersicht |
| **Aktion**             | Das System erstellt ein umfassendes PDF-Dokument mit folgenden Inhalten: <br>- Persönliche Daten des Teilnehmers <br>- Alle absolvierten Workshops mit Datum und AE <br>- Erworbene Zertifikate <br>- Erworbene Microcredentials <br>- Gesamtstatistik (gesamt absolvierte AE, Zeitraum) <br>- Optional: Beschränkung auf einen bestimmten Zeitraum |
| **Vorbedingung**       | Benutzer hat mindestens eine Leistung erbracht |
| **Nachbedingung**      | PDF wird generiert und zum Download angeboten, Generierungszeitpunkt wird protokolliert |
| **Seiteneffekte**      | Keine |

#### /F 210/ (&rarr; /LF 3.2.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Kompetenzbericht generieren |
| **Beschreibung**       | Erstellt einen detaillierten Kompetenzbericht basierend auf absolvierten Workshops |
| **Eingabedaten**       | Benutzer-ID, optionale Filterparameter (Kompetenzbereich, Zeitraum) |
| **Ausgabedaten**       | PDF-Datei mit Kompetenzbericht |
| **Aktion**             | Das System analysiert alle absolvierten Workshops und erstellt einen Kompetenzbericht, der folgende Elemente enthält: <br>- Übersicht erworbener Kompetenzen nach Kategorien <br>- Detaillierung der Kompetenzen mit zugeordneten Workshops <br>- Kompetenzniveau (falls im System hinterlegt) <br>- Empfehlungen für weiterführende Qualifizierungen |
| **Vorbedingung**       | Benutzer hat mindestens einen Workshop absolviert |
| **Nachbedingung**      | PDF wird generiert und zum Download angeboten, Generierungszeitpunkt wird protokolliert |
| **Seiteneffekte**      | Keine |

## 3.3 Verwaltung von Microcredentials

### 3.3.1 Microcredential-Erstellung (Administrator)
#### /F 331/ (&rarr; /LF 3.3.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredential erstellen |
| **Beschreibung**       | Ermöglicht Administratoren die Erstellung von Microcredentials inklusive Beschreibung, Kategorie, erforderlichen Workshops und alternativen Nachweisen |
| **Eingabedaten**       | Bezeichnung (Pflichtfeld), Beschreibung, Kategorie/Kompetenzbereich, erforderliche Workshops (Mehrfachauswahl), alternative Nachweismöglichkeiten, Badge-Design (Upload), Gültigkeitsdauer (optional) |
| **Ausgabedaten**       | Neues Microcredential ist erstellt und gespeichert |
| **Aktion**             | Das System ermöglicht die Eingabe aller Felder im Editor <br> Verknüpft das Microcredential mit Workshops und Zertifikatsprogrammen <br> Ermöglicht Veröffentlichung oder Archivierung <br> Unterstützt Stapelbearbeitung |
| **Vorbedingung**       | Benutzer ist als Administrator authentifiziert |
| **Nachbedingung**      | Microcredential ist gespeichert und verfügbar |
| **Seiteneffekte**      | Erstellung wird im System-Log protokolliert |

### 3.3.2 Vergabe von Microcredentials
#### /F 332/ (&rarr; /LF 3.3.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredential vergeben |
| **Beschreibung**       | Ermöglicht die automatische oder manuelle Vergabe von Microcredentials an Teilnehmende |
| **Eingabedaten**       | Benutzer, Microcredential, Trigger-Kriterien (Workshopabschluss, AE-Schwellwerte, bestandene Prüfung), manuelle Vergabe (Begründung, Prüfung externer Nachweise) |
| **Ausgabedaten**       | Microcredential ist an Teilnehmende vergeben |
| **Aktion**             | Das System prüft automatisch definierte Kriterien <br> Verleiht Microcredentials bei Erfüllung der Bedingungen <br> Administrator kann manuell vergeben und Begründung hinzufügen |
| **Vorbedingung**       | Microcredential ist definiert, Benutzer ist berechtigt |
| **Nachbedingung**      | Vergabe ist dokumentiert und nachvollziehbar |
| **Seiteneffekte**      | Vergabe wird im System-Log erfasst |

### 3.3.3 Microcredential-Tracking
#### /F 333/ (&rarr; /LF 3.3.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Microcredential-Tracking durchführen |
| **Beschreibung**       | Stellt Statistiken über vergebene Microcredentials bereit und analysiert Verteilung, Beliebtheit und zeitlichen Verlauf |
| **Eingabedaten**       | Zeitraum, Zielgruppe, Kategorie, Microcredential-IDs |
| **Ausgabedaten**       | Anzahl vergebener Microcredentials, beliebteste Microcredentials, Verteilung nach Zielgruppen, zeitlicher Verlauf |
| **Aktion**             | Das System aggregiert alle Vergaben <br> Berechnet statistische Kennzahlen <br> Visualisiert Beliebtheit, Verteilung und zeitliche Entwicklung |
| **Vorbedingung**       | Microcredentials sind definiert und Vergaben vorhanden |
| **Nachbedingung**      | Tracking-Daten stehen für Auswertung und Reporting bereit |
| **Seiteneffekte**      | Zugriff wird im Log protokolliert |


## 3.4 Reporting und Monitoring
## 3.4.1 Teilnehmendenstatistiken

#### /F 340/ (&rarr; /LF 3.4.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Teilnehmendenstatistiken generieren |
| **Beschreibung**       | Ermöglicht die statistische Auswertung von Teilnehmendendaten mit verschiedenen Kennzahlen und Filteroptionen zur Analyse von Teilnahmeverhalten und -quoten |
| **Eingabedaten**       | Zeitraum (Monat, Semester, Jahr, Custom), Zielgruppe, Fakultät/Einrichtung, Format (Präsenz/Online/Hybrid), Trainer*in, Zertifikatsprogramm |
| **Ausgabedaten**       | Teilnehmendenzahlen pro Workshop, Aufschlüsselung nach Zielgruppen, Verteilung nach Fakultäten/Einrichtungen, Teilnahmequoten, No-Show-Rate mit Gründen, Durchschnittliche Bewertungen |
| **Aktion**             | Das System ruft nach Auswahl der Filterkriterien relevante Daten aus der Datenbank ab, aggregiert und berechnet statistische Kennzahlen und stellt die Ergebnisse in tabellarischer und grafischer Form dar |
| **Vorbedingung**       | Benutzer ist als Administrator oder Zertifikatskoordinator*in authentifiziert, Workshopdaten und Teilnehmendendaten sind vorhanden |
| **Nachbedingung**      | Statistiken werden angezeigt und können exportiert werden |
| **Seiteneffekte**      | Aufruf wird im Log protokolliert |

## 3.4.2 Workshop-Reporting

#### /F 341/ (&rarr; /LF 3.4.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop-Report erstellen |
| **Beschreibung**       | Generiert umfassende Reports über durchgeführte Workshops mit Kennzahlen und Visualisierungen zur Analyse von Workshop-Performance und Trends |
| **Eingabedaten**       | Zeitraum, Workshop-IDs (optional), Kategorien, Trainer*innen |
| **Ausgabedaten**       | Gesamtzahl durchgeführter Workshops, Kategorisierung nach Themenfeldern, Durchschnittliche Teilnehmendenzahl, Auslastungsquoten, Stornierungsquoten, Bewertungsdurchschnitt, Diagramme, Heatmaps, Trendanalysen 
| **Aktion**             | Das System sammelt nach Festlegung der Reportparameter relevante Workshop-Daten, berechnet Kennzahlen und Durchschnittswerte, erstellt Visualisierungen und generiert ein Report-Dokument |
| **Vorbedingung**       | Benutzer ist als Administrator authentifiziert, Workshop-Daten sind vorhanden |
| **Nachbedingung**      | Workshop-Report ist erstellt und kann weiterverarbeitet werden |
| **Seiteneffekte**      | Report-Generierung wird geloggt, temporäre Dateien werden bei Export erstellt |

## 3.4.3 Zertifikats-Monitoring

#### /F 342/ (&rarr; /LF 3.4.3/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikats-Monitoring durchführen |
| **Beschreibung**       | Ermöglicht die Überwachung und Analyse von Zertifikatsprogrammen mit Kennzahlen zu aktiven Teilnehmenden, Abschlussquoten und Fortschrittsverteilung |
| **Eingabedaten**       | Zertifikatsprogramm-ID (optional für Detailansicht), Zeitraum, Zielgruppe |
| **Ausgabedaten**       | Aktive Teilnehmende pro Zertifikat, Abschlussquoten, Durchschnittliche Dauer bis Abschluss, Verteilung nach Zielgruppen, Beliebte vs. wenig genutzte Zertifikate, Teilnehmendenliste mit Status,             |Fortschrittsverteilung, Kritische Teilnehmende |
| **Aktion**             | Das System lädt nach Auswahl der Ansicht Zertifikatsdaten und Teilnehmendenfortschritte, berechnet Statistiken, identifiziert kritische Teilnehmende und visualisiert die Fortschrittsverteilung |
| **Vorbedingung**       | Benutzer ist als Administrator oder Zertifikatskoordinator*in authentifiziert, Zertifikatsprogramme sind definiert |
| **Nachbedingung**      | Monitoring-Daten sind aktualisiert und angezeigt, bei Bedarf können Maßnahmen für kritische Teilnehmende eingeleitet werden |
| **Seiteneffekte**      | Zugriff wird protokolliert, eventuell Trigger für automatische Benachrichtigungen an inaktive Teilnehmende |

## 3.4.4 Datenexport

#### /F 343/ (&rarr; /LF 3.4.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Datenexport durchführen |
| **Beschreibung**       | Ermöglicht den Export von Reporting-Daten in verschiedenen Formaten, sowohl als vordefinierte Berichte als auch als individuell konfigurierbare Custom Reports |
| **Eingabedaten**       | Exportformat (Excel, CSV, PDF, JSON), Berichtstyp (vordefiniert oder custom), Filterparameter, Report-Template (bei Custom Reports) |
| **Ausgabedaten**       | Exportdatei im gewählten Format mit den angeforderten Daten |
| **Aktion**             | Das System sammelt nach Auswahl von Exportformat und Berichtstyp sowie Konfiguration der Filter relevante Daten, formatiert sie entsprechend dem gewählten Format, generiert die Exportdatei und bietet einen |Download-Link an. Optional erfolgt bei geplanten Reports automatischer Versand per E-Mail |
| **Vorbedingung**       | Benutzer verfügt über Export-Berechtigung, relevante Daten sind vorhanden |
| **Nachbedingung**      | Exportdatei ist erstellt und steht zum Download bereit oder wurde versendet |
| **Seiteneffekte**      | Temporäre Datei wird auf Server erstellt, Export wird geloggt, bei geplanten Reports wird E-Mail versendet |

#### /F 344/ (&rarr; /LF 3.4.4/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Custom Report Template verwalten |
| **Beschreibung**       | Ermöglicht das Erstellen, Speichern und Verwalten von individuell konfigurierbaren Report-Templates für wiederkehrende Auswertungen |
| **Eingabedaten**       | Template-Name, Beschreibung, Datenquellen, Filterkriterien, Ausgabeformat, Visualisierungsoptionen, Zeitplan (für automatischen Versand) |
| **Ausgabedaten**       | Gespeichertes Report-Template, Bestätigung der erfolgreichen Speicherung |
| **Aktion**             | Das System ermöglicht im Template-Editor die Konfiguration von Report-Parametern, testet das Template mit aktuellen Daten, validiert die Konfiguration und speichert das Template in der Datenbank. Optional |wird ein Cronjob für automatischen Versand erstellt |
| **Vorbedingung**       | Benutzer ist als Administrator authentifiziert |
| **Nachbedingung**      | Template ist gespeichert und kann für zukünftige Exports verwendet werden |
| **Seiteneffekte**      | Template wird in Datenbank gespeichert, bei Zeitplan wird Cronjob erstellt |

## 3.4.5 Dashboards

#### /F 345/ (&rarr; /LF 3.4.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Administrator-Dashboard anzeigen |
| **Beschreibung**       | Stellt eine zentrale Übersicht aller wichtigen KPIs, aktuellen Workshops, Buchungen, Warnungen und System-Benachrichtigungen für Administratoren dar |
| **Eingabedaten**       | Benutzer-Authentifizierung, optionale Filter für Zeitraum |
| **Ausgabedaten**       | Übersicht aller wichtigen KPIs, Liste aktueller Workshops und Buchungen, Warnungen (Unterauslastung, Überbuchungen), Neueste Feedbacks, System-Benachrichtigungen |
| **Aktion**             | Das System authentifiziert den Benutzer als Administrator, lädt aktuelle KPI-Daten, identifiziert kritische Situationen, lädt neueste Feedbacks und Benachrichtigungen, aggregiert alle Informationen und zeigt |das Dashboard mit regelmäßiger Auto-Aktualisierung an |
| **Vorbedingung**       | Benutzer ist als Administrator authentifiziert, System ist initialisiert |
| **Nachbedingung**      | Dashboard ist angezeigt und zeigt aktuelle Systeminformationen |
| **Seiteneffekte**      | Dashboard-Zugriff wird geloggt, regelmäßige Datenbankabfragen für Auto-Refresh |

#### /F 346/ (&rarr; /LF 3.4.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Zertifikatskoordinator*innen-Dashboard anzeigen |
| **Beschreibung**       | Bietet Zertifikatskoordinatoren eine spezifische Übersicht über Teilnehmende, Fortschritte und Statistiken des eigenen Zertifikatsprogramms |
| **Eingabedaten**       | Benutzer-Authentifizierung, Zertifikatsprogramm-Zuordnung |
| **Ausgabedaten**       | Teilnehmende des eigenen Zertifikats, Fortschrittsübersicht (grafisch), Liste anstehender Workshops, Statistiken des eigenen Programms |
| **Aktion**             | Das System authentifiziert den Benutzer als Zertifikatskoordinator*in, ermittelt das zugeordnete Zertifikatsprogramm, lädt Teilnehmendendaten, berechnet Fortschritte und Statistiken und zeigt das Dashboard |mit programmspezifischen Daten an |
| **Vorbedingung**       | Benutzer ist als Zertifikatskoordinator*in authentifiziert und einem Programm zugeordnet |
| **Nachbedingung**      | Dashboard zeigt aktuelle Informationen zum zugeordneten Zertifikatsprogramm |
| **Seiteneffekte**      | Dashboard-Zugriff wird geloggt |

#### /F 347/ (&rarr; /LF 3.4.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Trainer*innen-Dashboard anzeigen |
| **Beschreibung**       | Stellt Trainern eine persönliche Übersicht ihrer Workshops, Teilnehmendenlisten, Bewertungen und anstehenden Termine bereit |
| **Eingabedaten**       | Benutzer-Authentifizierung, Trainer-ID |
| **Ausgabedaten**       | Liste eigener Workshops (vergangene und zukünftige), Teilnehmendenlisten der eigenen Workshops, Bewertungen und Feedback, Anstehende Termine |
| **Aktion**             | Das System authentifiziert den Benutzer als Trainer* in, lädt alle Workshops der Trainer*in, lädt Teilnehmendenlisten, ruft Bewertungen und Feedback ab, identifiziert kommende Termine und zeigt das Dashboard |mit trainerspezifischen Daten an |
| **Vorbedingung**       | Benutzer ist als Trainer*in authentifiziert und mindestens einem Workshop zugeordnet |
| **Nachbedingung**      | Dashboard zeigt aktuelle Informationen zu den eigenen Workshops |
| **Seiteneffekte**      | Dashboard-Zugriff wird geloggt, Trainer*in kann Anwesenheit erfassen über das Dashboard |

#### /F 348/ (&rarr; /LF 3.4.5/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Dashboard-Warnung generieren |
| **Beschreibung**       | Automatisches System zur Identifikation und Anzeige von kritischen Situationen (Unterauslastung, Überbuchungen, lange Inaktivität) auf den Dashboards |
| **Eingabedaten**       | Workshop-Daten (Buchungsstatus, Min/Max Teilnehmende), Teilnehmendendaten (letzte Aktivität), Systemschwellwerte |
| **Ausgabedaten**       | Warnmeldungen mit Priorität (kritisch, wichtig, informativ), betroffene Entitäten (Workshop-ID, Teilnehmer-ID), empfohlene Aktionen |
| **Aktion**             | Das System prüft kontinuierlich definierte Schwellwerte, vergleicht bei Unterauslastung aktuelle Buchungen mit Mindestteilnehmendenzahl, prüft auf Überbuchungen, identifiziert inaktive Teilnehmende, |generiert Warnungen mit entsprechendem Schweregrad und zeigt diese auf relevanten Dashboards an |
| **Vorbedingung**       | Schwellwerte für Warnungen sind definiert, relevante Daten sind vorhanden |
| **Nachbedingung**      | Warnung ist erstellt und auf Dashboard(s) sichtbar, optional wurde Benachrichtigung versendet |
| **Seiteneffekte**      | Warnung wird in Datenbank gespeichert, eventuell automatische E-Mail-Benachrichtigung, Log-Eintrag wird erstellt |

## 3.5 Feedback- und Evaluationssystem

### 3.5.1 Workshop-Evaluation
#### /F 351/ (&rarr; /LF 3.5.1/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Workshop-Evaluation durchführen |
| **Beschreibung**       | Erfasst Feedback der Teilnehmenden zu Workshops, inklusive standardisierter Fragen, Freitextfeldern und optionaler Pre-Workshop-Surveys |
| **Eingabedaten**       | Zeitpunkt der Evaluation (automatische E-Mail nach Workshop, Erinnerung nach X Tagen, optional Pre-Workshop-Survey), Antworten auf Standardfragen (Skala 1-5), Freitextantworten, optionale Workshop-spezifische Zusatzfragen |
| **Ausgabedaten**       | Zusammenfassung der Evaluation, Anzeige für Trainer*innen und Administratoren, optional anonymisierte Freitextantworten |
| **Aktion**             | System sendet automatische E-Mail an Teilnehmende <br> Aggregiert Antworten nach Auswertungszeitpunkt <br> Berechnet Durchschnittswerte der Standardfragen <br> Visualisiert Ergebnisse für Trainer*innen und Administratoren <br> Optional: Anonymisierung der Freitextantworten |
| **Vorbedingung**       | Benutzer ist als Administrator oder Trainer*in authentifiziert, Workshop ist abgeschlossen |
| **Nachbedingung**      | Ergebnisse der Workshop-Evaluation stehen für Analyse und Feedback bereit |
| **Seiteneffekte**      | Versand- und Zugriffsvorgänge werden im Log protokolliert |

### 3.5.2 Kompetenzbasierte Selbsteinschätzung
#### /F 352/ (&rarr; /LF 3.5.2/)
|                        |                        |
|------------------------|------------------------|
| **Funktion**           | Selbsteinschätzung der Teilnehmenden erfassen und vergleichen |
| **Beschreibung**       | Erfasst die Kompetenz der Teilnehmenden vor und nach Workshops, um den Lernfortschritt zu visualisieren |
| **Eingabedaten**       | Selbsteinschätzung vor Workshop (optional), Selbsteinschätzung nach Workshop, Kompetenzskala 1-5 |
| **Ausgabedaten**       | Visualisierung des Kompetenzzuwachses, Vergleich Pre-Post, aggregierte Statistiken |
| **Aktion**             | System sammelt Selbsteinschätzungen <br> Berechnet Veränderung des Kompetenzniveaus <br> Visualisiert Fortschritt für Trainer*innen und Administratoren |
| **Vorbedingung**       | Benutzer hat Workshop besucht und Selbsteinschätzungen abgegeben |
| **Nachbedingung**      | Kompetenzzuwachs ist sichtbar und auswertbar |
| **Seiteneffekte**      | Zugriff und Auswertung werden im System-Log protokolliert |


# 4 Zusatzfunktionen (optional, priorisiert)
## 4.1 Priorität A (Wünschenswert für Phase 1)
### 4.1.1 Kompetenzframework-Integration
* Definition von Kompetenzbereichen (z.B. DigCompEdu)
* Mapping von Workshops zu Kompetenzen
* Visualisierung des Kompetenzprofils (Kompetenzrad)
* Aggregierte Kompetenzanalysen

### 4.1.2 Personalisierte Entwicklungspläne
* Definition persönlicher Entwicklungsziele
* Workshop-Empfehlungen basierend auf Zielen
* Zeitplanung zur Zielerreichung
* Meilensteine und Erinnerungen

### 4.1.3 Wartelisten-Management
* Automatische Warteschlange
* Benachrichtigung bei freiem Platz
* Priorisierung nach Anmeldezeitpunkt
* Manuelle Platzvergabe durch Admin

## 4.2 Priorität B (Phase 2)
### 4.2.1 Gamification-Elemente
* Badge-System für Achievements
* Fortschrittsbalken und Level
* Motivations-Notifications

### 4.2.2 Interaktive Visualisierungen
* Kompetenzrad mit Drill-Down
* Zeitleisten des Lernfortschritts
* Interaktive Dashboards

### 4.2.3 Peer-Feedback
* Feedback von Kolleg*innen einholen
* Gruppenbewertungen

## 4.3 Priorität C (Langfristig/Phase 3)
### 4.3.1 LMS-Integration
* Anbindung an Moodle/ILIAS
* Synchronisation von Kursmaterialien
* Single Sign-On übergreifend

### 4.3.2 OER-Bibliothek
* Zugriff auf Open Educational Resources
* Verlinkung mit Workshops
* Empfehlungen für Selbstlernphasen

### 4.3.3 Alumni-Netzwerk
* Absolventen-Bereich
* Networking-Funktionen
* Langzeit-Tracking der Karriereentwicklung

# 5 Benutzerrollen und Berechtigungen
## 5.1 Rollenkonzept
### 5.1.1 Superadministrator
**Berechtigungen:**
* Alle Systemfunktionen
* Nutzerverwaltung
* Rollenvergabe
* Systemkonfiguration
* Datenbankzugriff (lesend)

### 5.1.2 Administrator
**Berechtigungen:**
* Workshop-Verwaltung (alle)
* Teilnehmenden-Verwaltung
* Reporting (alle Daten)
* Zertifikatsprogramm-Verwaltung
* Microcredential-Verwaltung
* Massen-E-Mails

### 5.1.3 Zertifikatskoordinator*in
**Berechtigungen:**
* Workshop-Verwaltung (eigenes Zertifikat)
* Teilnehmenden-Verwaltung (eigenes Zertifikat)
* Reporting (eigenes Zertifikat)
* Microcredential-Vergabe (eigener Bereich)

### 5.1.4 Trainer*in
**Berechtigungen:**
* Einsicht in eigene Workshops
* Teilnehmendenlisten (eigene Workshops)
* Anwesenheit erfassen
* Feedback einsehen
* Profil bearbeiten

### 5.1.5 Teilnehmer (Studentische Tutor*innen)
**Berechtigungen:**
* Workshop-Buchung
* Portfolio-Verwaltung
* Bewertungen abgeben
* Profil bearbeiten

### 5.1.6 Teilnehmer*in (Wissenschaftliche Mitarbeitende)
**Berechtigungen:**
* Wie Tutor*innen
* Zugriff auf erweiterte Zertifikatsprogramme

### 5.1.7 Teilnehmer\*in (Professor\*innen)
**Berechtigungen:**
* Wie Mitarbeitende
* Zugriff auf spezifische Professorenprogramme

### 5.1.8 Gast (extern)
**Berechtigungen:**
* Ansicht öffentlicher Workshops
* Buchung nach Freischaltung
* Eingeschränktes Portfolio

## 5.2 Rechteverwaltung
**Funktionen:**
* Granulare Rechtevergabe
* Zeitlich befristete Rollen
* Vererbung von Rechten
* Audit-Log für Rechteänderungen

# 6 Benutzeroberfläche und User Experience
## 6.1 Design-Anforderungen
### 6.1.1 Corporate Design
* Integration des CI der Bergischen Universität Wuppertal
* Farbschema gemäß Universitätsvorgaben
* Logo-Einbindung
* Typografie nach CD-Manual

### 6.1.2 Usability-Prinzipien
* Intuitive Navigation (max. 3 Klicks zum Ziel)
* Konsistente Bedienelemente
* Klare Informationsarchitektur
* Barrierefreiheit (WCAG 2.1 Level AA)
* Progressive Disclosure (nur relevante Infos zeigen)

### 6.1.3 Responsive Design
* Mobile-First-Ansatz
* Breakpoints für Tablet und Desktop
* Touch-optimierte Bedienelemente
* Optimierte Ladezeiten für mobile Daten

## 6.2 Navigation
### 6.2.1 Hauptnavigation
* Dashboard
* Workshops (Kalender/Liste)
* Mein Portfolio
* Zertifikate
* Microcredentials
* [Admin] Verwaltung
* [Admin] Reporting
* Hilfe

### 6.2.2 Sekundärnavigation
* Suchfunktion (prominent)
* Benutzermenü (Profil, Einstellungen, Logout)
* Benachrichtigungen (Bell-Icon mit Badge)
* Sprachwahl (DE/EN)

## 6.3 Hilfe- und Support-System
### 6.3.1 Integrierte Hilfe
* Kontextsensitive Hilfetexte (Tooltips)
* Video-Tutorials
* FAQ-Bereich
* Guided Tours für neue Nutzer*innen

### 6.3.2 Support-Kontakt
* Kontaktformular
* E-Mail-Support
* Ticketsystem-Integration (optional)

# 7 Mehrsprachigkeit
### 7.1 Unterstützte Sprachen
/F 701/ (→ /LF 7.1.1/)
| Funktion | Die Anwendung muss mindestens zwei Sprachen unterstützen. |
| :--- | :--- |
| **Beschreibung** | Festlegung der Sprachen, die in der Anwendung unterstützt werden. |
| **Eingabedaten** | Keine |
| **Ausgabedaten** | Liste der verfügbaren Sprachen. |
| **Aktion** | Unterstützung der folgenden Sprachen: <br> • Deutsch (Standardsprache)<br> • Englisch<br> • [Optional] Weitere Sprachen |
| **Vorbedingung** | Die Sprachressourcen müssen vorliegen. |
| **Nachbedingung** | Die Sprachen sind zur Auswahl verfügbar. |
| **Seiteneffekte** | Keine |

### 7.2 Übersetzungsumfang
/F 702/ (→ /LF 7.2.1/)
| Funktion | Die Anwendung muss den gesamten Umfang übersetzen. |
| :--- | :--- |
| **Beschreibung** | Definition, welche Komponenten und Inhalte mehrsprachig verfügbar sein müssen. |
| **Eingabedaten** | Keine |
| **Ausgabedaten** | Übersetzte Komponenten. |
| **Aktion** | Sicherstellung der Mehrsprachigkeit für: <br> • Vollständige UI-Übersetzung<br> • Workshop-Inhalte (pflegbar)<br> • Automatische E-Mails<br> • Hilfetexte und Dokumentation |
| **Vorbedingung** | Redaktionelle Übersetzungen müssen vorliegen. |
| **Nachbedingung** | Alle definierten Bereiche sind mehrsprachig. |
| **Seiteneffekte** | Erhöhter Pflegeaufwand für Inhalte. |

### 7.3 Sprachwahl
/F 703/ (→ /LF 7.3.1/)
| Funktion | Die Anwendung muss eine flexible Sprachauswahl ermöglichen. |
| :--- | :--- |
| **Beschreibung** | Definition der Mechanismen, über die Nutzer die Sprache der Anwendung festlegen können. |
| **Eingabedaten** | Browsereinstellungen (optional), manuelle Benutzerauswahl. |
| **Ausgabedaten** | Die Benutzeroberfläche in der gewählten Sprache. |
| **Aktion** | Implementierung folgender Sprachwahl-Mechanismen: <br> • Automatische Erkennung (Browser)<br> • Manuelle Umschaltung<br> • Speicherung der Präferenz (im Profil) |
| **Vorbedingung** | Die Sprachen aus 7.1 sind verfügbar. |
| **Nachbedingung** | Die UI wird in der gewünschten Sprache angezeigt. |
| **Seiteneffekte** | Keine |

# 8 Benachrichtigungssystem
## 8.1.1 E-Mail-Benachrichtigungen (Teilnehmende)

#### /F 811/ (&rarr; /LF 8.1.1.1/)
| | |
|------------------------|------------------------|
| **Funktion** | Buchungsbestätigung senden |
| **Beschreibung** | Das System sendet automatisch eine E-Mail an Teilnehmende, um eine erfolgreiche Workshop-Buchung zu bestätigen. |
| **Eingabedaten** | Teilnehmerdaten (Name, E-Mail), Workshop-Daten (Name, Datum, Ort), Buchungs-ID |
| **Ausgabedaten** | Bestätigungs-E-Mail |
| **Aktion** | 1. Teilnehmender schließt Buchung ab.<br>2. System generiert E-Mail-Inhalt.<br>3. System sendet E-Mail an Teilnehmer. |
| **Vorbedingung** | Buchung ist erfolgreich abgeschlossen und im System gespeichert. |
| **Nachbedingung** | E-Mail-Versand wird protokolliert. Teilnehmer erhält die Bestätigungs-E-Mail. |
| **Seiteneffekte** | Keine (außer der Protokollierung). |



## 8.1.2 E-Mail-Benachrichtigungen (Administratoren/Koordinatoren)

#### /F 812/ (&rarr; /LF 8.1.2.1/)
| | |
|------------------------|------------------------|
| **Funktion** | Neue Buchung benachrichtigen (Admin) |
| **Beschreibung** | Benachrichtigung an Administratoren/Koordinatoren, sobald eine neue Buchung für einen Workshop eingegangen ist. |
| **Eingabedaten** | Buchungs-ID, Teilnehmer-E-Mail, Workshop-ID, Admin-E-Mail-Liste |
| **Ausgabedaten** | E-Mail-Benachrichtigung an Admin |
| **Aktion** | 1. Buchung wird erfolgreich gespeichert.<br>2. System prüft, ob Admin-Benachrichtigung aktiv ist.<br>3. System sendet E-Mail mit Buchungsdetails an alle Administratoren/Koordinatoren. |
| **Vorbedingung** | Eine neue, gültige Buchung wurde abgeschlossen. |
| **Nachbedingung** | Admin-Benachrichtigungs-E-Mail wurde gesendet und der Vorgang protokolliert. |
| **Seiteneffekte** | Mögliche Aktualisierung des Auslastungs-Counters. |


## 8.2 In-App-Benachrichtigungen

#### /F 820/ (&rarr; /LF 8.2.1/)
| | |
|------------------------|------------------------|
| **Funktion** | Anzeigen des Notification-Centers |
| **Beschreibung** | Das In-App Notification-Center zeigt alle ungelesenen und gelesenen Benachrichtigungen des Nutzers gesammelt an (z.B. neue Mitteilungen, Aktualisierungen, etc.). |
| **Eingabedaten** | Benutzer-ID, Benachrichtigungsstatus (gelesen/ungelesen), Benachrichtigungsdaten |
| **Ausgabedaten** | Liste formatierter Benachrichtigungen im Notification-Center-UI |
| **Aktion** | 1. Nutzer klickt auf das Notification-Center-Icon.<br>2. System lädt Benachrichtigungen des Nutzers.<br>3. Benachrichtigungen werden nach Datum/Priorität im Center angezeigt. |
| **Vorbedingung** | Nutzer ist in der App/Web-Anwendung angemeldet. |
| **Nachbedingung** | Das Notification-Center wird dem Nutzer mit den aktuellen Benachrichtigungen dargestellt. |
| **Seiteneffekte** | Ggf. Aktualisierung des Badge-Counters nach dem Klick (wenn alle als gelesen markiert werden). |




## 8.3 Benachrichtigungseinstellungen

#### /F 830/ (&rarr; /LF 8.3.1/)
| | |
|------------------------|------------------------|
| **Funktion** | Speichern der Benachrichtigungseinstellungen |
| **Beschreibung** | Ermöglicht dem Benutzer, feingranulare Kontrollen (welche Benachrichtigung, welcher Kanal) für das Benachrichtigungssystem zu speichern. |
| **Eingabedaten** | Benutzer-ID, Liste der Einstellungs-Parameter (z.B. E-Mail an/aus für Buchungsbestätigung, Kanal-Wahl) |
| **Ausgabedaten** | Gespeicherte Konfigurationsdaten |
| **Aktion** | 1. Nutzer ändert Einstellungen im UI.<br>2. Nutzer klickt auf "Speichern".<br>3. System validiert und speichert die neuen Einstellungen in der Nutzerdatenbank. |
| **Vorbedingung** | Nutzer ist angemeldet und die Einstellungs-Seite ist geladen. |
| **Nachbedingung** | Die neuen Benachrichtigungseinstellungen sind für zukünftige Benachrichtigungsereignisse aktiv. |
| **Seiteneffekte** | Keine. |

# 9 Datenschutz und Sicherheit
## 9.1 DSGVO-Konformität
### 9.1.1 Datenminimierung
* Nur notwendige Daten erfassen
* Zweckbindung dokumentieren
* Regelmäßige Löschung alter Daten

### 9.1.2 Betroffenenrechte
* Auskunft über gespeicherte Daten
* Datenportabilität (Export)
* Löschung (Recht auf Vergessenwerden)
* Widerspruch gegen Verarbeitung

### 9.1.3 Datenschutzerklärung
* Verständlich formuliert
* Aktuell gehalten
* Bei Anmeldung zustimmungspflichtig
* Versionierung und Änderungshistorie

## 9.2 Datensicherheit
### 9.2.1 Verschlüsselung
* TLS 1.3 für Datenübertragung
* Verschlüsselung sensibler Daten in Datenbank
* Sichere Passwort-Hashing (Argon2/bcrypt)

### 9.2.2 Zugriffsschutz
* Multi-Faktor-Authentifizierung (optional)
* Session-Management mit Timeout
* IP-basierte Zugriffsbeschränkung (optional)
* Brute-Force-Schutz

### 9.2.3 Audit-Logging
* Protokollierung sicherheitsrelevanter Events
* Manipulationssichere Logs
* Aufbewahrung gemäß Compliance-Anforderungen

## 9.3 Backup und Recovery
### 9.3.1 Backup-Strategie
* Tägliche automatische Backups
* Inkrementelle und Full-Backups
* Geografisch getrennte Speicherung
* Verschlüsselte Backup-Daten

### 9.3.2 Disaster Recovery
* Recovery Time Objective (RTO): [Zu definieren]
* Recovery Point Objective (RPO): [Zu definieren]
* Dokumentierter Wiederherstellungsprozess
* Regelmäßige Recovery-Tests

# 11 Testing und Qualitätssicherung
## 11.1 Teststrategie
### 11.1.1 Unit-Tests
* Code-Coverage-Ziel: Minimum 80%
* Automatisierte Test-Suites
* Continuous Integration

### 11.1.2 Integrationstests
* API-Tests
* Datenbankinteraktionstests
* Schnittstellentests

### 11.1.3 Systemtests
* End-to-End-Tests
* Performance-Tests
* Lasttests (min. 500 parallele User)
* Sicherheitstests

### 11.1.4 User Acceptance Testing (UAT)
* Feedbackrunden mit Vertreter*innen der Zielgruppen
* Beta-Testphase mit repräsentativen Endnutzer*innen
* Usability-Tests
* Barrierefreiheitstests

# 12 Projektmanagement
## 12.1 Meilensteine
**Meilenstein 1: Anforderungsanalyse**
* Workshop mit Auftraggeber zur Detailabstimmung
* Priorisierung der Features
* Klärung technischer Rahmenbedingungen

**Meilenstein 2: Prototyping**
* Entwicklung eines klickbaren Prototyps
* Veranschaulichung der Benutzeroberfläche
* Feedback-Runde mit Stakeholdern

**Meilenstein 3: Implementierung Phase 1**
* Workshopverwaltung
* Shibboleth-Integration
* Grundlegendes Portfolio

**Meilenstein 4: Implementierung Phase 2**
* Microcredentials
* Reporting und Monitoring
* Evaluation-System

**Meilenstein 5: Testing**
* Interne Tests
* Feedbackrunden mit Zielgruppen
* Bugfixing

**Meilenstein 6: Go-Live**
* Rollout der Software
* Schulung der Mitarbeitenden
* Dokumentation

## 12.2 Kommunikation und Reporting
### 12.2.1 Regelmäßige Meetings
* Wöchentliche oder zweiwöchentliche Statusmeetings
* Monatliche Review-Meetings mit Stakeholdern

### 12.2.2 Ansprechpartner
* Feste Ansprechpartner*innen auf beiden Seiten
* Eskalationspfad definiert

### 12.2.3 Berichterstattung
* Regelmäßige Statusberichte
* Dokumentation von Fortschritten
* Transparenz bei Herausforderungen

# 13 Abnahmekriterien
## 13.1 Funktionale Abnahme
* Alle in Kapitel 3 beschriebenen Kernfunktionen sind umgesetzt
* Erfolgreich durchgeführte Tests gemäß Kapitel 1 1
* Keine kritischen oder schwerwiegenden Bugs
* Erfolgreiche Integration aller Pflichtsysteme (Shibboleth, Zoom)

## 13.2 Nicht-funktionale Abnahme
* Performance-Anforderungen erfüllt (siehe 2.2.2)
* Sicherheitsanforderungen erfüllt (siehe 2.2.1)
* Barrierefreiheit nach WCAG 2.1 Level AA nachgewiesen
* DSGVO-Konformität bestätigt

## 13.3 Usability-Abnahme
* Positive Rückmeldungen von Testnutzenden
* Erfolgreiche Durchführung von Usability-Tests
* Intuitive Bedienbarkeit für alle Zielgruppen nachgewiesen

## 13.4 Dokumentation
* Vollständige technische Dokumentation
* Benutzerhandbuch für alle Rollen
* Administrator-Dokumentation
* API-Dokumentation (falls zutreffend)

# 14 Schulung und Support
## 14.1 Schulungskonzept
* Schulungen für Administratoren
* Schulungen für Zertifikatskoordinatoren
* Schulungen für Trainer*innen
* Einführungsvideos für Teilnehmende

## 14.2 Support-Modell
* Definition der Supportzeiten
* Ticketsystem für Support-Anfragen
* Eskalationsprozess
* Wartungsvertrag und SLA [Zu definieren]

## 14.3 Dokumentation
* Online-Hilfe und FAQ
* Video-Tutorials
* Best-Practice-Leitfäden
* Changelog für Updates

# 15 Offene Punkte und Klärungsbedarf
## 15.1 Technische Klärungen
* Hosting-Entscheidung: Universitäre Server oder externes Hosting?
* Welches Raumplanungssystem wird verwendet?
* Spezifikation der Schnittstelle zum Raumplanungssystem
* Bevorzugte Technologie-Stack (Backend, Frontend, Datenbank)
* Verfügbarkeit und Dokumentation der Shibboleth-Infrastruktur

## 15.2 Organisatorische Klärungen
* Stornierungsfrist für Workshops (X Tage vor Veranstaltung)
* Erinnerungszeitpunkt für Evaluationen (X Tage nach Workshop)
* Definition der Recovery Time Objective (RTO)
* Definition der Recovery Point Objective (RPO)
* Zielgrößen: Erwartete Teilnehmendenzahlen pro Jahr
* Budget und Zeitrahmen für Projektphasen

## 15.3 Inhaltliche Klärungen
* Priorisierung bei Budget- oder Zeitbeschränkungen
* Detaillierung der Kompetenzframeworks (z.B. DigCompEdu)
* Definition der Zertifikatsprogramme und deren Anforderungen
* Gestaltung der Badge-Designs für Microcredentials
* Festlegung der Evaluationsfragebögen

## 15.4 Rechtliche Klärungen
* Abstimmung mit Datenschutzbeauftragten der Universität
* Prüfung der Zoom-Nutzung bzgl. DSGVO
* Klärung der Datenaufbewahrungsfristen
* Regelungen für externe Teilnehmende

# 16 Anhänge
## 16.1 Glossar
**AE (Arbeitseinheit):** 45 Minuten Lernzeit

**Microcredential:** Kleinteiliger, nachweisbarer Kompetenznachweis für spezifische Fähigkeiten

**Shibboleth:** Single Sign-On System für föderierte Authentifizierung im akademischen Umfeld

**WCAG:** Web Content Accessibility Guidelines - Standard für barrierefreie Webinhalte

**DSGVO:** Datenschutz-Grundverordnung der Europäischen Union

**OER:** Open Educational Resources - frei zugängliche Bildungsmaterialien

**LMS:** Learning Management System - Lernmanagementsystem

## 16.2 User Stories (Zusammenfassung)
**Workshopplanung**
* Als Administrator möchte ich Workshops mit allen relevanten Details anlegen, um ein vollständiges Programm zu erstellen
* Als Administrator möchte ich Raumkonflikte automatisch erkennen, um Doppelbuchungen zu vermeiden
* Als Teilnehmer*in möchte ich Workshops einfach filtern und buchen können

**Portfolio**
* Als Teilnehmer*in möchte ich meinen Zertifikatsfortschritt in Echtzeit einsehen
* Als Teilnehmer*in möchte ich alle meine Bescheinigungen zentral verwalten und herunterladen

**Microcredentials**
* Als Administrator möchte ich Microcredentials mit Workshops verknüpfen
* Als Teilnehmer*in möchte ich meinen Fortschritt bei Microcredentials visualisiert sehen

**Monitoring**
* Als Administrator möchte ich Teilnehmendenzahlen nach verschiedenen Kriterien auswerten
* Als Zertifikatskoordinator*in möchte ich den Status meines Programms überwachen
* Als Administrator möchte ich No-Show-Raten analysieren, um Verbesserungen zu identifizieren

**Evaluation**
* Als Teilnehmer*in möchte ich einfach und schnell Feedback zu Workshops geben
* Als Trainer*in möchte ich Evaluationsergebnisse einsehen, um meine Workshops zu verbessern

## 16.3 Referenzen und Standards
**Technische Standards:**
* SAML 2.0 (Shibboleth)
* OAuth 2.0 (Zoom API)
* TLS 1.
* WCAG 2.1 Level AA

**Rechtliche Grundlagen:**
* DSGVO (Datenschutz-Grundverordnung)
* Landesdatenschutzgesetz NRW
* Universitäre Datenschutzrichtlinien

**Best Practices:**
* ISO/IEC 27001 (Informationssicherheit)
* OWASP Top 10 (Web Application Security)
* Barrierefreiheit nach BITV 2.
