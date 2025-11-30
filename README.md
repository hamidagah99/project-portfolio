# Veranstaltungsmanagement

## Übersicht

Noch nicht viel das festgehalten werden kann. :)

Eine erste Datenbankübersicht:
![databaseOverview.png](img/databaseOverview.png)

## Nutzungsempfehlungen

* Bitte erstellt nur Branches in dem Format `vorname/thema-der-branch`.

## Wie die Ordnerstruktur aufgebaut ist
Die Übersicht über die relevantesten Dateien und Ordner.
```
├── src/                                                    # Source Dateien des Projekts
│   ├── main/frontend/                                      # Frontend Dateien
│   │   └── themes/
│   │       ├── default/
│   │       │   ├── styles.css
│   │       │   └── theme.json
│   │       └── index.html
│   ├── main/java/de/ateam/veranstaltungsmanagement/        # Backend und Fronted Logik 
│   │   ├── data                                            # Backend Definitionen
│   │   │   └── entity                                      # Entity Klassen
│   │   │   └── service                                     # Logik und Repository Klassen
│   │   └── views                                           # Frontend Definitionen
│   │       └── auth                                        # Views bezüglich Login/Register/Logout
│   │       └── base                                        # Main layout
│   │       └── landing                                     # Landing Page
│   ├── main/java/resources                                 # Backend Dateien
│   │   └── application.properties                          # Springboot/Vaadin Einstellugnen
│   └── test/java/de/ateam/veranstaltungsmanagement/        # Source Dateien für Tests 
├── wiki/
│   └── protokolle/                                         # Ordner mit Markdown Dateien zu unseren Besprechungen
│   └── pflichtenheft.md                                    # Enthält unser Pflichtenheft
└── .mvn/                                                   # Maven relevante Dateien
└── pom.xml                                                 # Projektspezifische Definitionen    
```

## Aufbau der Entwicklungsumgebung

* Vaadin Framework mit Springboot
* [MariaDB](https://mariadb.org/download/)
* [JetBrains IntelliJ IDEA](https://www.jetbrains.com/de-de/idea/download/)
* JetBrains IntelliJ IDEA Plugin [Vaadin](https://plugins.jetbrains.com/plugin/23758-vaadin)
* JetBrains IntelliJ IDEA Plugin [Vaadin Designer](https://plugins.jetbrains.com/plugin/9519-vaadin-designer)
* [JetBrains Datagrip](https://www.jetbrains.com/datagrip/download/)
* [JetBrains Student License](https://www.jetbrains.com/academy/student-pack/)
* [mailhog Docker Image](https://hub.docker.com/r/mailhog/mailhog/)
* [HeidiSQL](https://www.heidisql.com/download.php) (Nur Windows)