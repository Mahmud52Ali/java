# Мастерская

REST-сервер для приёма устройств в ремонт. Проект использует Java 25, Spring Boot 4.0.10 и Gradle Wrapper. Обычная заявка проходит четыре статуса: `RECEIVED → IN_PROGRESS → READY → ISSUED`.

## Запуск и тесты

Нужен JDK 25. Gradle Wrapper входит в проект. Хранилище работает в памяти, поэтому можно сразу запустить сервер без отдельной базы данных. При первой сборке Gradle скачает зависимости.

В PowerShell клонируй ветку и укажи свой путь к JDK 25 вместо `C:\Java\jdk-25`.

```powershell
git clone --branch pr_final --single-branch https://github.com/Mahmud52Ali/java.git
cd java
$env:JAVA_HOME = 'C:\Java\jdk-25'
& "$env:JAVA_HOME\bin\java.exe" -version
.\gradlew.bat clean build
.\gradlew.bat bootRun
```

`clean build` запускает все тесты и собирает `build/libs/repair-shop.jar`. Для запуска только тестов есть `.\gradlew.bat test`. На Linux и macOS используй `./gradlew clean build` и `./gradlew bootRun`.

Сервер принимает HTTP-запросы на `http://127.0.0.1:8080`. Первый запрос для проверки - `GET http://127.0.0.1:8080/tickets`. Остановить `bootRun` можно сочетанием Ctrl+C.

При старте создаются мастера с ID `1` и `2` и три заявки. Заявка №1 срочная и просрочена, её можно назначить. №2 уже в ремонте, №3 готова к выдаче. После перезапуска заявки в памяти создаются заново.

## Показ в Postman

Базовый адрес - `http://127.0.0.1:8080`. Для запросов с телом выбери **Body → raw → JSON**. Вместо `{id}` подставь идентификатор из ответа первого запроса.

| Действие | Запрос | Тело JSON | Ожидаемый ответ |
|---|---|---|---|
| Принять устройство | `POST /tickets` | `{"deviceName":"Ноутбук","issueDescription":"Не включается"}` | `201 Created` и заголовок `Location` |
| Назначить мастера | `PATCH /tickets/{id}/status` | `{"status":"IN_PROGRESS","technicianId":1}` | `200 OK` |
| Попробовать выдать до завершения ремонта | `PATCH /tickets/{id}/status` | `{"status":"ISSUED"}` | `409 INVALID_TRANSITION` |
| Завершить ремонт | `PATCH /tickets/{id}/status` | `{"status":"READY","resolution":"Заменили аккумулятор"}` | `200 OK` |
| Выдать устройство | `PATCH /tickets/{id}/status` | `{"status":"ISSUED"}` | `200 OK` |
| Проверить сохранённую заявку | `GET /tickets/{id}` | — | `200 OK`, статус `ISSUED` |

## Показ через curl

При запущенном сервере посмотри очередь и создай заявку в PowerShell. Ключ `-i` выводит строку статуса и заголовки ответа. `--data-binary '@-'` читает JSON из строки слева от `|`.

```powershell
$base = 'http://127.0.0.1:8080'
curl.exe "$base/tickets"

'{"deviceName":"Laptop","issueDescription":"Does not turn on"}' |
    curl.exe -i -X POST "$base/tickets" -H 'Content-Type: application/json' --data-binary '@-'
```

Сервер вернёт `201 Created` и `Location` с адресом заявки. Подставь этот путь в `$ticket`. На свежем сервере это `/tickets/4`.

```powershell
$ticket = "$base/tickets/4"

# Assign a technician. Expect 200.
'{"status":"IN_PROGRESS","technicianId":1}' |
    curl.exe -i -X PATCH "$ticket/status" -H 'Content-Type: application/json' --data-binary '@-'

# Try to issue the device early. Expect 409 INVALID_TRANSITION.
'{"status":"ISSUED"}' |
    curl.exe -i -X PATCH "$ticket/status" -H 'Content-Type: application/json' --data-binary '@-'

# Finish the repair and issue the device. Expect 200 each time.
'{"status":"READY","resolution":"Replaced the battery"}' |
    curl.exe -i -X PATCH "$ticket/status" -H 'Content-Type: application/json' --data-binary '@-'
'{"status":"ISSUED"}' |
    curl.exe -i -X PATCH "$ticket/status" -H 'Content-Type: application/json' --data-binary '@-'

curl.exe "$ticket"
curl.exe "$base/tickets?status=RECEIVED&priority=URGENT"
curl.exe "$base/reports/workload"
```

Выданная заявка доступна по прежнему адресу. В списке поле `overdue` отмечает просрочку. В отчёте `byStatus` содержит все четыре статуса, а `overdueCount` считает просроченные заявки.

## Сроки из YAML

В `application.yml` обычный срок равен 48 часам, срочный 8 часам. Уже собранный JAR можно запустить на втором порту со срочным сроком в 4 часа.

```powershell
& "$env:JAVA_HOME\bin\java.exe" -jar .\build\libs\repair-shop.jar --server.port=8081 --repair.sla.urgent=4h
```

Создай новые заявки обычного и срочного приоритета на порту 8081. Разница между `deadline` и `receivedAt` составит 48 и 4 часа соответственно. При запуске с `--repair.sla.urgent=48h` или `0h` приложение завершится ошибкой конфигурации.

## Модуль «Файлы»

```powershell
curl.exe -i -X POST "$base/reports/workload/csv"
curl.exe "$base/reports/workload/csv"
```

POST публикует отчёт и возвращает `204`, GET отдаёт последний файл. Каталог отчёта задаётся свойством `repair.reports.directory`, по умолчанию это `./reports`. Формат UTF-8, заголовок `metric,count`, далее строки для `RECEIVED`, `IN_PROGRESS`, `READY`, `ISSUED` и `OVERDUE`.

`CsvWorkloadExporter` записывает временный файл рядом с `workload.csv`, затем публикует его атомарным перемещением. Если перемещение недоступно, POST возвращает `500 REPORT_EXPORT_FAILED`. Последний опубликованный файл доступен через GET. `CsvWorkloadExporterTest` имитирует этот отказ и проверяет чтение предыдущего файла.

## Что объяснить на защите

1. **Запрос.** `TicketController` читает JSON, проверяет входные значения при создании команды и вызывает `TicketService`. `TicketMapper` собирает ответ, а `ApiErrors` отдаёт Problem Details с полем `code`.
2. **Правила и хранение.** В `Ticket` описаны переходы, расчёт срока ремонта и проверка просрочки. `TicketService` работает через интерфейсы репозиториев. `InMemoryTicketRepository` хранит заявки в `ConcurrentHashMap`.
3. **Два запроса одновременно.** `computeIfPresent` выполняет проверку и запись для одной заявки атомарно. Один запрос назначает мастера. Второй видит `IN_PROGRESS` и получает `409`. Тест отправляет оба запроса и проверяет, чей мастер сохранился.
4. **Конфигурация.** `SlaProperties` читает из YAML две `Duration` и проверяет их. `RepairConfiguration` передаёт сроки и `Clock` в сервис. Unit-тесты подставляют фиксированное время и проверяют в том числе границу просрочки.

Для показа достаточно первых трёх действий из примера. Это POST с `201`, назначение с `200` и ранняя выдача с `409`.

## Зависимости

| Зависимость | Зачем |
|---|---|
| `spring-boot-starter-webmvc` | REST, JSON и встроенный Tomcat |
| `spring-boot-starter-webmvc-test` | JUnit Jupiter, MockMvc и запуск Spring в тестах |
| `junit-platform-launcher` | Запуск JUnit Platform из Gradle |
