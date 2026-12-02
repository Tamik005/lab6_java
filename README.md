# Лабораторная работа №5

Воспроизводящие устройства: наушники, умная колонка и музыкальное приложение.
Требуется JDK 21. Структура MVC соответствует примеру лабораторной.

## Структура

- `src/Main.java` — точка входа.
- `src/controller/MainController.java` — управление приложением и разбор аргументов.
- `src/model/` — устройства и состояние; `DeviceFileReader.java` объединяет чтение, создание устройств, CSV и замену файлов.
- `src/view/ConsoleView.java` — консольный ввод, вывод, меню и справка.
- `data/` — входные файлы.
- `pom.xml` — настройка Maven и точки входа исполняемого JAR.

## Сборка через IntelliJ IDEA

1. Открыть папку `java_lab5` как проект. Если IDEA предлагает импорт Maven, подтвердить.
2. В Project Structure выбрать Project SDK 21.
3. Если панель Maven не появилась, нажать правой кнопкой по `pom.xml` и выбрать Add as Maven Project.
4. В настройках Maven выбрать встроенный Maven — Bundled (Maven 3), а для Maven JDK — Project SDK 21.
5. В правой панели Maven обновить проект кнопкой Reload All Maven Projects.
6. Раскрыть `lab5 → Lifecycle`, выполнить `clean`, затем `package`.
7. После BUILD SUCCESS появится `target/lab5-1.0-SNAPSHOT.jar`.

Wrapper не используется. Сборка не запускает приложение.
При первой сборке Maven может потребоваться интернет для загрузки плагинов.

## Самостоятельный запуск JAR

Открыть терминал в корневой папке проекта и выполнить нужную команду:

```bash
java -jar target/lab5-1.0-SNAPSHOT.jar --help
java -jar target/lab5-1.0-SNAPSHOT.jar --menu
java -jar target/lab5-1.0-SNAPSHOT.jar --read data/devices.txt
java -jar target/lab5-1.0-SNAPSHOT.jar --watch data/devices.txt 3
java -jar target/lab5-1.0-SNAPSHOT.jar --csv data/devices.txt data/changes.csv 3
```

Замена содержимого существующего файла:

```bash
java -jar target/lab5-1.0-SNAPSHOT.jar --replace источник.txt назначение.txt
```

Первым указывается источник, вторым — заменяемый файл.
CSV записывает начальные значения и только изменившиеся свойства с отметкой времени.
Период задаётся в секундах. Остановка циклических режимов — Ctrl+C.
Без аргументов выводится справка. Для выхода из меню выбрать 0.
Файл `data/devices_test.txt` предназначен для проверки обработки ошибок.
