# AI Agent

Сервис на Spring Boot и Spring AI, который отправляет сообщения в локальную LLM (Ollama) и возвращает структурированный анализ: тональность, срочность, список проблем и черновик ответа. Диалоги сохраняются в PostgreSQL по идентификатору сессии.

Текущая версия: **1.0.0**. Список изменений см. в [CHANGELOG.md](CHANGELOG.md).

## Стек

- Java 21, Spring Boot 4.2.0, Spring Web MVC
- Spring AI 2.1.0 (Ollama, Session JDBC)
- PostgreSQL 17, Liquibase
- Lombok, Maven, Docker

## Структура проекта

```
src/main/java/com/example/aiagent/
├── AiAgentApplication.java      точка входа
├── config/AIConfiguration.java  ChatClient с системным промптом и компактацией сессий
├── service_ai/AgentService.java бизнес-логика чата
├── web/AgentController.java     REST-контроллер /api/chat
├── system_prompt/SystemPrompts.java системные промпты
└── system_dto/                  DTO запросов, ответов и модель ReviewAnalysis
src/main/resources/
├── application.yml
└── db/changelog/                миграции Liquibase
workspace/                       папка проекта, с которым работает агент
```

## API

### `POST /api/chat`

Заголовки:

| Заголовок  | Обязательный | Описание                                   |
|------------|--------------|--------------------------------------------|
| `X-Chat-Id` | нет         | Идентификатор сессии, по умолчанию `default` |

Тело запроса:

```json
{
  "message": "Оплата списалась дважды, верните деньги, это срочно!"
}
```

Пример ответа:

```json
{
  "answer": {
    "sentiment": "NEGATIVE",
    "urgencyScore": 8,
    "issues": ["Двойное списание оплаты"],
    "suggestedReply": "Здравствуйте! Приносим извинения за неудобства..."
  }
}
```

Поля ответа:

- `sentiment`: `POSITIVE`, `NEGATIVE` или `NEUTRAL`
- `urgencyScore`: срочность от 1 до 10
- `issues`: список проблем, найденных в тексте
- `suggestedReply`: черновик ответа клиенту

Сообщения с одним и тем же `X-Chat-Id` образуют один диалог, история хранится в PostgreSQL. После 20 ходов в диалоге контекст сжимается, остаются последние 10.

## Конфигурация

Переменные окружения:

| Переменная            | По умолчанию                  | Описание                              |
|-----------------------|-------------------------------|---------------------------------------|
| `OLLAMA_URL`          | `http://localhost:11434`      | Адрес сервера Ollama                  |
| `OLLAMA_MODEL`        | `qwen3:8b`                    | Модель для чата                       |
| `AGENT_WORKSPACE`     | `./workspace`                 | Путь к рабочей папке агента           |
| `AGENT_WORKSPACE_HOST`| `./workspace`                 | Путь на хосте (только для Docker Compose) |
| `JIRA_BASE_URL`, `JIRA_TOKEN` | пусто                 | Зарезервировано, интеграция не реализована |
| `WIKI_BASE_URL`, `WIKI_TOKEN` | пусто                 | Зарезервировано, интеграция не реализована |

База данных по умолчанию: `jdbc:postgresql://localhost:5432/ai_agent`, пользователь и пароль `postgres`/`postgres`. Миграции Liquibase применяются при старте приложения.

## Запуск

### Через Docker Compose

Из корня проекта:

```bash
docker compose up --build
```

Будут запущены PostgreSQL, Ollama (с GPU, если доступен), однократная загрузка моделей `qwen3:8b`, `qwen2.5-coder:7b`, `qwen3:14b` и приложение на порту `8080`.

Чтобы использовать свой проект как рабочую папку агента, укажите его путь в файле `.env`:

```env
AGENT_WORKSPACE_HOST=C:/path/to/your/project
```

### Локально

1. Запустите PostgreSQL на `localhost:5432` с базой `ai_agent`.
2. Запустите Ollama и загрузите модель: `ollama pull qwen3:8b`.
3. Соберите и запустите приложение:

```bash
mvn clean package
java -jar target/ai-agent-*.jar
```

Пример запроса:

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Chat-Id: client-42" \
  -d "{\"message\": \"Не могу войти в личный кабинет\"}"
```

## Известные ограничения

- Системный промпт поддержки (`SYSTEM_SUPPORT_PROMPT`) сейчас не работает: конструктор enum в `SystemPrompts` не сохраняет текст, и в модель передаётся имя константы. Нужно хранить поле `prompt` и возвращать его из метода `toString()` или геттера.
- Интеграции с Jira, Wiki и файлами проекта описаны в конфигурации и промпте `SYSTEM_AGENT_AI_PROMPT`, но в коде пока не реализованы.
- Автотестов пока нет.
