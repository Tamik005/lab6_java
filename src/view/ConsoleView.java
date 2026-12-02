package view;

import model.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

// Единственное место, которое читает консоль и выводит сообщения.
public class ConsoleView {

    private final Scanner scanner =
            new Scanner(System.in, StandardCharsets.UTF_8);

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showHelp() {
        showMessage("""
                ----- Воспроизводящие устройства: команды -----
                --help, -h                         Справка
                --menu, --legacy, -l              Интерактивное меню
                --read, -r <файл>                 Разовый вывод устройств
                --watch, --cycle <файл> <секунды> Периодическое чтение
                --csv <файл> <CSV> <секунды>       Запись изменений свойств с временем
                --replace <источник> <назначение> Замена файла
                """);
    }

    public void showError(String message) {
        showMessage("Ошибка: " + message);
    }

    private String readLine() {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Ввод завершён");
        }

        return scanner.nextLine().trim();
    }

    public void showDevices(List<PlaybackDevice> devices) {
        if (devices.isEmpty()) {
            System.out.println("Устройств пока нет.");
            return;
        }

        for (PlaybackDevice device : devices) {
            System.out.println(device);
        }
    }

    public void showPlaylist(PlaybackDevice device) {
        List<String> tracks = device.getPlaylist();

        if (tracks.isEmpty()) {
            System.out.println(device.getName() + ": плейлист пуст.");
            return;
        }

        System.out.println("Плейлист \"" + device.getName() + "\":");

        for (int i = 0; i < tracks.size(); i++) {
            String marker =
                    i == device.getCurrentIndex() ? "  <- текущий" : "";

            System.out.println(
                    "  " + (i + 1) + ". " + tracks.get(i) + marker
            );
        }
    }

    public void showLikedTracks(MusicApp app) {
        List<String> tracks = app.getLikedTracks();

        if (tracks.isEmpty()) {
            System.out.println(
                    app.getName() + ": в «Мне нравится» пусто."
            );
            return;
        }

        System.out.println("«Мне нравится» (" + app.getUserName() + "):");

        for (String track : tracks) {
            System.out.println("  ♥ " + track);
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = readLine();

            try {
                int value = Integer.parseInt(line);

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println(
                        "Число должно быть от " + min + " до " + max + "."
                );

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    // Пустую строку не принимаем.
    public String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine();

            if (!line.isEmpty()) {
                return line;
            }

            System.out.println("Строка не может быть пустой.");
        }
    }

    public void showMainMenu() {
        System.out.println("\n===== ВОСПРОИЗВОДЯЩИЕ УСТРОЙСТВА =====");
        System.out.println("1. Добавить устройство");
        System.out.println("2. Удалить устройство");
        System.out.println("3. Показать все устройства");
        System.out.println("4. Изменить свойства устройства");
        System.out.println("5. Работа с устройством");
        System.out.println("6. Режим вечеринки");
        System.out.println("7. Загрузить устройства из файла");
        System.out.println("8. Изменить имя файла");
        System.out.println("0. Выход");
    }

    public void showTypeMenu() {
        System.out.println(
                "Тип: 1 — Умная колонка, "
                        + "2 — Музыкальное приложение, 3 — Наушники"
        );
    }

    public void showEditMenu(PlaybackDevice device) {
        System.out.println("Что изменить у \"" + device.getName() + "\":");
        System.out.println("1. Название");
        System.out.println("2. Громкость");

        if (device instanceof SmartSpeaker) {
            System.out.println("3. Имя помощника");
            System.out.println("4. Комната");
            System.out.println("5. Мощность");
        } else if (device instanceof MusicApp) {
            System.out.println("3. Имя пользователя");
        } else if (device instanceof Headphones) {
            System.out.println("3. Уровень шумоподавления");
        }
    }

    public void showDeviceMenu(PlaybackDevice device) {
        System.out.println(
                "\n--- " + device.getType()
                        + " \"" + device.getName() + "\" ---"
        );
        System.out.println("1. Воспроизвести     2. Пауза          3. Стоп");
        System.out.println("4. Следующий трек    5. Предыдущий     6. Эквалайзер");
        System.out.println("7. Громче            8. Тише           9. Плейлист");
        System.out.println("10. Добавить трек    11. Удалить трек  12. Перемешать");
        System.out.println("13. Зарядить         14. Случайный эквалайзер");
        System.out.println("15. Функции устройства");
        System.out.println("0. Назад");
    }

    public void showSpeakerMenu() {
        System.out.println(
                "1. Wi-Fi вкл/выкл  2. Голосовая команда  3. Будильник"
        );
        System.out.println(
                "4. Погода          5. Ночной режим       0. Назад"
        );
    }

    public void showAppMenu() {
        System.out.println(
                "1. Скачать трек     2. Мне нравится    3. Список лайков"
        );
        System.out.println(
                "4. Премиум вкл/выкл 5. Таймер сна      6. Рекомендация"
        );
        System.out.println("0. Назад");
    }

    public void showHeadphonesMenu() {
        System.out.println(
                "1. Подключить Bluetooth  2. Отключить  3. ANC вкл/выкл"
        );
        System.out.println(
                "4. Уровень ANC           5. Прозрачность  6. Замер шума"
        );
        System.out.println("0. Назад");
    }
}