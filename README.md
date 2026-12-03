# Лабораторная работа №6 — TCP клиент и сервер

Устройства: наушники, умная колонка, музыкальное приложение. Требуется JDK 21.

Сервер хранит устройства, выполняет команды и сохраняет состояние в
data/server-state.bin. Клиент отправляет запросы и выводит ответы.
Адрес сервера и порт задаются в application.properties.

## Сборка

Из корня проекта:

    javac -d out $(find src -name '*.java')

В IntelliJ IDEA также можно выполнить Maven → Lifecycle → package.
Результат: target/lab6-1.0-SNAPSHOT.jar.

## Запуск

В первом терминале:

    java -cp out server.ServerMain

Во втором терминале:

    java -cp out Main
    java -cp out Main 2
    java -cp out Main action 2 volume-up
    java -cp out Main add-headphones "Новые наушники"
    java -cp out Main --read data/devices.txt
    java -cp out Main --replace источник.txt назначение.txt
    java -cp out Main --watch data/devices.txt 3
    java -cp out Main --csv data/devices.txt data/changes.csv 3
    java -cp out Main --help

Команды --watch и --csv повторяются до Ctrl+C. Пути к файлам
относятся к компьютеру сервера. Для запуска JAR: сервер —
java -cp target/lab6-1.0-SNAPSHOT.jar server.ServerMain;
клиент — java -jar target/lab6-1.0-SNAPSHOT.jar с аргументами выше.

## Сетевой обмен и Wireshark

Используется TCP. Сообщение начинается с четырёх байт длины, затем
передаётся текст UTF-8. Программа записывает данные частями до 1460 байт;
границы записей могут не совпадать с границами TCP-сегментов.

Для обмена через 127.0.0.1 в Wireshark выбрать lo0 и фильтр
tcp.port == 8080. Видны установка соединения, запрос, ответ и закрытие.