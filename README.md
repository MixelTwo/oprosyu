# Опросы

Приложение для сбора обратной связи после игровых плейтестов.

Для запуска нужны Java 21 и Maven. Из каталога `java`:

```sh
mvn clean package
java -jar target/surveys-1.0.jar --server.address=127.0.0.1
```

Открыть http://localhost:8080/. База `surveys.db` создаётся автоматически в текущем каталоге. Для демонстрации с готовыми ответами можно скопировать `demo/surveys.db` в `java/surveys.db` перед запуском

Запуск через докер (из корня проекта):
```sh
docker compose up -d --force-recreate
```

Процедурный расчёт из корня проекта (Python 3):

```sh
python python/statistics.py python/example.json
```

Модульные тесты из корня проекта:

```sh
python -m unittest discover -s python
```

Для Java из каталога `java`:

```sh
mvn test
```

Тесты Java также выполняются при `mvn clean package`
