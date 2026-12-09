# Текстовий редактор

Курсовий проєкт з дисципліни «Технології розроблення програмного забезпечення», КПІ ім. Ігоря Сікорського, ІА-43.

Настільний текстовий редактор (JavaFX + RichTextFX) і REST-сервіс зберігання (Spring Boot + SQLite).

## Можливості

- Підсвічування синтаксису Java і Python, вибір за розширенням файлу, фоновий розбір тексту.
- Визначення кодування (UTF-8, UTF-16 з BOM, Windows-1251 тощо) і збереження в тому самому кодуванні.
- Скасування й повтор дій (Ctrl+Z / Ctrl+Y), вирізання, копіювання, вставка.
- Закладки: Ctrl+F2 поставити/зняти, F2 і Shift+F2 перехід, позначки біля номерів рядків.
- Перехід до рядка (Ctrl+G) і до сторінки (Ctrl+Shift+G, 50 рядків на сторінку).
- Підказки (Ctrl+Space): ключові слова мови та слова з документа.
- Сніппети: тригер + Tab; керування в меню «Сніппети».
- Макроси: запис (Ctrl+Shift+R), зупинка (Ctrl+Shift+T), відтворення (Ctrl+Shift+P), збереження на сервісі.
- Налаштування шрифту, теми (світла/темна) і відступу Tab.
- Офлайн-режим: без сервісу сніппети, макроси й налаштування беруться з кешу `~/.text-editor`.

## Архітектура

```
text-editor
├── client                     настільний застосунок
│   ├── ui                     вікна, меню, тулбар, попап підказок
│   ├── document               модель документа, події, закладки, сторінки
│   ├── editing                команди, історія, макроси, сніппети, автодоповнення
│   ├── fileio                 читання/запис файлів, визначення кодування
│   ├── highlighting           стратегії підсвічування, спільні стилі
│   └── remote                 HTTP-клієнт сервісу і локальний кеш
└── server                     REST-сервіс
    ├── controller             /api/snippets, /api/macros, /api/settings, /health
    ├── model                  Snippet, Macro, EditorSettings
    └── repository             доступ до SQLite через JdbcTemplate
```

Клієнт і сервіс спілкуються JSON через HTTP (порт 8000).

| Патерн | Де застосовано | Навіщо |
|---|---|---|
| Command | `editing.*Command`, `CommandHistory` | Undo/Redo, запис і відтворення макросів |
| Strategy | `highlighting.HighlightingStrategy` | підсвічування для різних мов без зміни редактора |
| Observer | `document.EditorEventBus` | заголовок, рядок стану й закладки оновлюються самі |
| Template Method | `fileio.AbstractFileHandler` | спільний порядок перевірки та обробки помилок для читання й запису |
| Flyweight | `highlighting.StyleFlyweightFactory` | один об'єкт стилю на тип токена замість тисяч копій |
| SOA | `server`, `client.remote` | сніппети, макроси й налаштування — окремий сервіс |

## Запуск

Потрібен JDK 17 або новіший (`JAVA_HOME`).

```powershell
.\gradlew.bat :server:bootRun
.\gradlew.bat :client:run
```

Готовий застосунок і сервіс з вбудованою Java (Gradle і JDK для запуску не потрібні):

```powershell
.\gradlew.bat :client:jpackage :server:jpackage
.\server\build\jpackage\TextEditorServer\TextEditorServer.exe
.\client\build\jpackage\TextEditor\TextEditor.exe
```

Сервіс слухає порт 8000, база `editor.db` створюється поруч із `TextEditorServer.exe`.
Щоб зупинити сервіс, закрийте його консольне вікно.

Тести і перевірка стилю коду:

```powershell
.\gradlew.bat check
```

Звіт покриття JaCoCo (створюється після тестів): `client\build\reports\jacoco\test\html\index.html`
і `server\build\reports\jacoco\test\html\index.html`. Вікна JavaFX (`client.ui`) і точки входу
перевіряються вручну й у звіт не входять.

## REST API

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/health` | перевірка доступності |
| GET, POST | `/api/snippets` | список, створення |
| GET, PUT, DELETE | `/api/snippets/{id}` | один сніппет |
| GET, POST | `/api/macros` | список, створення |
| GET, DELETE | `/api/macros/{id}` | один макрос |
| GET, PUT | `/api/settings` | налаштування редактора |

Помилки повертаються як `{"error": "...", "fields": {...}}` з кодами 400, 404 або 409.
