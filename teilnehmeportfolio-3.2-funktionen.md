# Funktionsbeschreibungen - Teilnahmeportfolio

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