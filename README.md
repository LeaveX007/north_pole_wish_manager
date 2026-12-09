# Weihnachtsmanager

Der Weihnachtsmanager nimmt Geschenkewünsche über eine HTTP-Schnittstelle entgegen und verteilt sie über RabbitMQ an die Weihnachtswerkstatt, den Rentier-Express oder die Wichtelprüfung. Der Dienst basiert auf Kotlin und Ktor.

## Voraussetzungen

- JDK 21
- Docker mit Docker Compose für RabbitMQ

## Starten

Im Projektverzeichnis zuerst RabbitMQ starten:

```shell
docker compose -f docker/docker-compose.yaml up -d
```

Anschließend den Server über den Gradle Wrapper starten:

```shell
./gradlew run
```

Unter Windows lautet der Befehl `.\gradlew.bat run`. Der Server ist unter `http://localhost:8080` erreichbar. RabbitMQ verwendet Port `5672`; die Verwaltungsoberfläche ist unter `http://localhost:15672` mit Benutzer `user` und Passwort `pass` erreichbar. Diese Zugangsdaten sind für die lokale Entwicklung in `docker/.env` und `src/main/resources/application.yaml` hinterlegt.

Zum Stoppen von RabbitMQ:

```shell
docker compose -f docker/docker-compose.yaml down
```

## Geschenkewunsch senden

`POST /wish` erwartet JSON mit `child_name` und `gift`. Das optionale Feld `is_last_minute` ist standardmäßig `false`.

```http
POST http://localhost:8080/wish
Content-Type: application/json

{
  "child_name": "Noah",
  "gift": "Fahrrad",
  "is_last_minute": true
}
```

Nach dem Veröffentlichen der Nachricht antwortet der Dienst mit HTTP `200 OK`. Weitere Beispiele stehen in `requests/Wishes.http`.

## Verarbeitung

<img src="img/WishFlow.png" alt="Ablauf der Wunschverarbeitung" style="background-color: white;">

Der direkte Exchange `gift-exchange` leitet normale Wünsche mit dem Routing-Key `wish.standard` an `standard-gift-queue` und Last-Minute-Wünsche mit `wish.express` an `express-gift-queue`. Die jeweiligen Consumer protokollieren die Verarbeitung.

Geschenke aus der Liste `gifts.special` in `src/main/resources/application.yaml` werden von diesen Consumern abgelehnt und über den Dead-Letter-Exchange `northpole-dlx` an `special-elf-review-dlq` weitergeleitet. Der Wichtelprüfung-Consumer protokolliert sie. Dort sind zunächst `Esel`, `Weisse Weihnachten` und `Einhorn` als Sonderwünsche konfiguriert.

## Build und Tests

```shell
./gradlew build
./gradlew test
```

Unter Windows entsprechend `.\gradlew.bat build` beziehungsweise `.\gradlew.bat test` verwenden.
