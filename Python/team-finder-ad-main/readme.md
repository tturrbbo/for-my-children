# TeamFinder

Веб-приложение для поиска команды и IT-проектов. Пользователи регистрируются, создают проекты, указывают необходимые навыки, присоединяются к чужим инициативам и просматривают профили участников.

Реализован **вариант 3**: навыки привязаны к проектам, список проектов можно фильтровать по навыку.

## Функциональность

- регистрация, вход и выход;
- профиль пользователя с аватаром, контактами и списком проектов;
- редактирование профиля и смена пароля;
- список проектов с пагинацией и фильтром по навыкам;
- создание, редактирование и завершение проектов;
- участие в проектах и управление навыками проекта;
- список участников платформы;
- демо-данные и автотесты.

## Стек

- Python 3, Django 5.2
- PostgreSQL 16
- Docker Compose
- Pillow (генерация аватаров)

## Автор

- GitHub: [tturrbbo](https://github.com/tturrbbo)

## Переменные окружения

Скопируйте пример и заполните значения:

```bash
cp .env_example .env
```

| Переменная | Описание |
|------------|----------|
| `DJANGO_SECRET_KEY` | Секретный ключ Django |
| `DJANGO_DEBUG` | Режим отладки (`True` для разработки) |
| `ALLOWED_HOSTS` | Разрешённые хосты через запятую |
| `POSTGRES_DB` | Имя базы данных |
| `POSTGRES_USER` | Пользователь PostgreSQL |
| `POSTGRES_PASSWORD` | Пароль PostgreSQL |
| `POSTGRES_HOST` | Хост БД (обычно `localhost`) |
| `POSTGRES_PORT` | Порт БД (обычно `5432`) |

## Запуск

```bash
cp .env_example .env
docker compose up -d
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
python manage.py migrate
python manage.py load_demo_data
python manage.py runserver
```

Сайт: http://localhost:8000

### Тестовые аккаунты

| Email | Пароль | Роль |
|-------|--------|------|
| maria@yandex.ru | password | пользователь |
| alex@example.com | password | пользователь |
| elena@example.com | password | пользователь |
| admin@teamfinder.ru | admin | суперпользователь |

Админ-панель: http://localhost:8000/admin/

## Тесты и линтер

```bash
python manage.py test
pip install ruff && ruff check users projects team_finder --line-length 100
```
