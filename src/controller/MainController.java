package controller;

import model.*;
import view.ConsoleView;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class MainController {

    private final ConsoleView view = new ConsoleView();
    private final DeviceManager manager = new DeviceManager();
    private final DeviceFileReader fileReader = new DeviceFileReader();

    private String fileName = "data/devices.txt";

    public int run(String[] args) {
        try {
            if (args.length == 0 || args[0].equals("--help") || args[0].equals("-h")) {
                requireArgs(args, args.length == 0 ? 0 : 1, "--help");
                view.showHelp();
                return 0;
            }

            switch (args[0]) {
                case "--menu", "--legacy", "-l" -> {
                    requireArgs(args, 1, "--menu");
                    runInteractiveMode();
                    return 0;
                }
                case "--read", "-r" -> {
                    requireArgs(args, 2, "--read <файл>");
                    return readOnce(Path.of(args[1]));
                }
                case "--watch", "--cycle" -> {
                    requireArgs(args, 3, "--watch <файл> <секунды>");
                    return watchFile(Path.of(args[1]), interval(args[2]));
                }
                case "--csv" -> {
                    requireArgs(args, 4, "--csv <файл> <CSV> <секунды>");
                    return logCsv(Path.of(args[1]), Path.of(args[2]), interval(args[3]));
                }
                case "--replace" -> {
                    requireArgs(args, 3, "--replace <источник> <назначение>");
                    return replaceFile(Path.of(args[1]), Path.of(args[2]));
                }
                default -> throw new IllegalArgumentException("Неизвестный ключ: " + args[0]);
            }
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            view.showHelp();
            return 2;
        }
    }

    private void requireArgs(String[] args, int count, String usage) {
        if (args.length != count) {
            throw new IllegalArgumentException("Использование: " + usage);
        }
        for (int i = 1; i < args.length; i++) {
            if (args[i].isBlank()) {
                throw new IllegalArgumentException("Использование: " + usage);
            }
        }
    }

    private int interval(String value) {
        try {
            int seconds = Integer.parseInt(value);
            if (seconds > 0) return seconds;
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("Период должен быть целым положительным числом секунд");
    }

    private int readOnce(Path file) {
        if (!Files.isRegularFile(file)) {
            view.showError("Файл не найден или не является обычным файлом: " + file);
            return 1;
        }

        view.showMessage("Файл: " + file);

        try (InputStream input = Files.newInputStream(file)) {
            DeviceFileReader.Result result = manager.loadFromFile(input);

            view.showMessage(result.toString());
            view.showDevices(result.getDevices());

            return result.getErrors().isEmpty() ? 0 : 1;

        } catch (IOException e) {
            view.showError("Не удалось прочитать файл: " + e.getMessage());
            return 1;
        }
    }

    // Периодическая запись начальных значений и изменений свойств.
    private int logCsv(Path input, Path output, int intervalSeconds) {
        DeviceFileReader logger = new DeviceFileReader();

        try {
            logger.checkOutput(input, output);
        } catch (IOException e) {
            view.showError(e.getMessage());
            return 1;
        }

        view.showMessage("CSV: " + input + " -> " + output);
        view.showMessage("Период: " + intervalSeconds + " сек. Остановка: Ctrl+C.");

        while (!Thread.currentThread().isInterrupted()) {
            try {
                DeviceFileReader.Result result = logger.logChanges(input, output);
                for (String error : result.getErrors()) view.showError(error);
                view.showMessage("Записано строк: " + result.getWrittenRows());

            } catch (IOException | IllegalArgumentException e) {
                view.showError(e.getMessage());
            }

            try {
                Thread.sleep(intervalSeconds * 1000L);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return 0;
            }
        }

        return 0;
    }

    private int watchFile(Path file, int intervalSeconds) {
        view.showMessage("Наблюдение за файлом: " + file);
        view.showMessage("Период: " + intervalSeconds + " сек. Остановка: Ctrl+C.");

        while (!Thread.currentThread().isInterrupted()) {
            view.showMessage("\n=== " + LocalDateTime.now().withNano(0) + " ===");

            try {
                DeviceFileReader.Result result = manager.readSnapshot(file);

                view.showMessage(result.toString());
                view.showDevices(result.getDevices());

            } catch (IOException e) {
                view.showError("Не удалось прочитать файл: " + e.getMessage());
            }

            try {
                Thread.sleep(intervalSeconds * 1000L);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return 0;
            }
        }

        return 0;
    }

    private int replaceFile(Path source, Path target) {
        try {
            fileReader.replace(source, target);

            view.showMessage("Файл " + target + " заменён содержимым " + source);

            return 0;

        } catch (IOException e) {
            view.showError("Не удалось заменить файл: " + e.getMessage());
            return 1;
        }
    }

    private void runInteractiveMode() {
        try {
            runMenu();
        } catch (NoSuchElementException e) {
            view.showMessage("Ввод завершён. До свидания!");
        }
    }

    private void runMenu() {
        while (true) {
            view.showMainMenu();

            int choice = view.readInt("Выберите пункт: ", 0, 8);

            try {
                switch (choice) {
                    case 1: addDevice(); break;
                    case 2: removeDevice(); break;
                    case 3: view.showDevices(manager.getDevices()); break;
                    case 4: editDevice(); break;
                    case 5: workWithDevice(); break;
                    case 6: partyMode(); break;
                    case 7: loadDevicesFromFile(); break;
                    case 8: changeFileName(); break;

                    case 0:
                        view.showMessage("До свидания!");
                        return;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void addDevice() {
        view.showTypeMenu();

        int type = view.readInt("Ваш выбор: ", 1, 3);
        String name = view.readString("Название: ");

        PlaybackDevice device;

        if (type == 1) {
            String assistant = view.readString("Имя голосового помощника: ");
            String room = view.readString("Комната: ");
            int watts = view.readInt("Мощность (5–200 Вт): ", 5, 200);

            device = new SmartSpeaker(name, assistant, room, watts);

        } else if (type == 2) {
            String user = view.readString("Имя пользователя: ");

            boolean premium = view.readInt(
                    "Премиум? (1 — да, 0 — нет): ", 0, 1
            ) == 1;

            device = new MusicApp(name, user, premium);

        } else {
            device = new Headphones(name);
        }

        device.addTrack("Кино — Группа крови");
        device.addTrack("Queen — Bohemian Rhapsody");
        device.addTrack("Daft Punk — Get Lucky");

        manager.addDevice(device);
        view.showMessage("Добавлено: " + device);
    }

    private void removeDevice() {
        PlaybackDevice device = chooseDevice();
        if (device == null) return;
        manager.removeDevice(device.getId());
        view.showMessage("Удалено: " + device.getName());
    }

    private void editDevice() {
        PlaybackDevice device = chooseDevice();
        if (device == null) return;

        view.showEditMenu(device);

        int max = (device instanceof SmartSpeaker) ? 5 : 3;
        int choice = view.readInt("Выберите пункт (0 — назад): ", 0, max);

        switch (choice) {
            case 0:
                return;

            case 1:
                device.setName(view.readString("Новое название: "));
                break;

            case 2:
                device.setVolume(view.readInt("Громкость (0–100): ", 0, 100));
                break;

            default:
                editSpecific(device, choice);
        }

        view.showMessage("Готово: " + device);
    }

    private void editSpecific(PlaybackDevice device, int choice) {
        if (device instanceof SmartSpeaker) {
            SmartSpeaker speaker = (SmartSpeaker) device;

            if (choice == 3) {
                speaker.setAssistantName(
                        view.readString("Имя помощника: ")
                );
            }

            if (choice == 4) {
                speaker.setRoom(view.readString("Комната: "));
            }

            if (choice == 5) {
                speaker.setPowerWatts(
                        view.readInt("Мощность (5–200 Вт): ", 5, 200)
                );
            }

        } else if (device instanceof MusicApp) {
            MusicApp app = (MusicApp) device;
            app.setUserName(view.readString("Имя пользователя: "));

        } else if (device instanceof Headphones) {
            Headphones headphones = (Headphones) device;

            view.showMessage(headphones.setAncLevel(view.readInt("Уровень ANC (0–10): ", 0, 10)));
        }
    }

    private PlaybackDevice chooseDevice() {
        if (manager.isEmpty()) {
            view.showMessage("Список пуст.");
            return null;
        }

        view.showDevices(manager.getDevices());

        int id = view.readInt("ID устройства: ", 1, Integer.MAX_VALUE);
        PlaybackDevice device = manager.findById(id);

        if (device == null) {
            view.showMessage("Устройство с ID " + id + " не найдено.");
        }

        return device;
    }

    private void workWithDevice() {
        PlaybackDevice device = chooseDevice();
        if (device == null) return;

        while (true) {
            view.showDeviceMenu(device);

            int choice = view.readInt("Выберите: ", 0, 15);

            try {
                switch (choice) {
                    case 0:
                        return;

                    case 1: view.showMessage(device.play()); break;
                    case 2: view.showMessage(device.pause()); break;
                    case 3: view.showMessage(device.stop()); break;
                    case 4: view.showMessage(device.nextTrack()); break;
                    case 5: view.showMessage(device.previousTrack()); break;
                    case 6: view.showMessage(device.equalizer()); break;
                    case 7: view.showMessage(device.volumeUp()); break;
                    case 8: view.showMessage(device.volumeDown()); break;
                    case 9: view.showPlaylist(device); break;

                    case 10:
                        view.showMessage(device.addTrack(view.readString("Название трека: ")));
                        break;

                    case 11:
                        view.showPlaylist(device);

                        view.showMessage(
                                device.removeTrack(
                                        view.readInt(
                                                "Номер трека: ",
                                                1,
                                                Integer.MAX_VALUE
                                        )
                                )
                        );
                        break;

                    case 12:
                        view.showMessage(device.shufflePlaylist());
                        break;

                    case 13:
                        view.showMessage(device.charge());
                        break;

                    case 14:
                        view.showMessage(device.randomEqualizer());
                        break;

                    case 15:
                        specialFunctions(device);
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void specialFunctions(PlaybackDevice device) {
        if (device instanceof SmartSpeaker) {
            speakerMenu((SmartSpeaker) device);
        } else if (device instanceof MusicApp) {
            appMenu((MusicApp) device);
        } else if (device instanceof Headphones) {
            headphonesMenu((Headphones) device);
        }
    }

    private void speakerMenu(SmartSpeaker speaker) {
        view.showSpeakerMenu();

        int choice = view.readInt("Выберите: ", 0, 5);

        switch (choice) {
            case 1:
                view.showMessage(speaker.toggleWifi());
                break;

            case 2:
                view.showMessage("Команды: играй, пауза, стоп, дальше, назад, погода");

                view.showMessage(speaker.voiceCommand(view.readString("Команда: ")));
                break;

            case 3:
                int hour = view.readInt("Час (0–23): ", 0, 23);
                int minute = view.readInt("Минуты (0–59): ", 0, 59);

                view.showMessage(speaker.setAlarm(hour, minute));
                break;

            case 4:
                view.showMessage(speaker.weatherForecast());
                break;

            case 5:
                view.showMessage(speaker.toggleNightMode());
                break;
        }
    }

    private void appMenu(MusicApp app) {
        view.showAppMenu();

        int choice = view.readInt("Выберите: ", 0, 6);

        switch (choice) {
            case 1: view.showMessage(app.downloadCurrentTrack()); break;
            case 2: view.showMessage(app.likeCurrentTrack()); break;
            case 3: view.showLikedTracks(app); break;
            case 4: view.showMessage(app.togglePremium()); break;

            case 5:
                view.showMessage(
                        app.setSleepTimer(
                                view.readInt(
                                        "Минут (0 — выключить, до 120): ",
                                        0,
                                        120
                                )
                        )
                );
                break;

            case 6: view.showMessage(app.recommendTrack()); break;
        }
    }

    private void headphonesMenu(Headphones headphones) {
        view.showHeadphonesMenu();

        int choice = view.readInt("Выберите: ", 0, 6);

        switch (choice) {
            case 1:
                view.showMessage(headphones.pair(view.readString("К чему подключить (например, iPhone): ")));
                break;

            case 2: view.showMessage(headphones.unpair()); break;
            case 3: view.showMessage(headphones.toggleAnc()); break;

            case 4:
                view.showMessage(headphones.setAncLevel(view.readInt("Уровень (0–10): ", 0, 10)));
                break;

            case 5: view.showMessage(headphones.toggleTransparency()); break;
            case 6: view.showMessage(headphones.measureNoise()); break;
        }
    }

    private void partyMode() {
        if (manager.isEmpty()) {
            view.showMessage("Нет устройств для вечеринки.");
            return;
        }

        String track = view.readString(
                "Какой трек включаем на всех устройствах? "
        );

        view.showMessage("\n*** РЕЖИМ ВЕЧЕРИНКИ: \"" + track + "\" ***");

        int started = 0;
        List<String> failed = new ArrayList<>();

        for (PlaybackDevice device : manager.getDevices()) {
            device.selectTrack(track);

            try {
                view.showMessage(device.play());
                started++;
            } catch (IllegalStateException e) {
                failed.add(device.getName());
                view.showMessage(e.getMessage());
            }
        }

        view.showMessage("Играют " + started + " из " + manager.size() + " устройств.");

        if (!failed.isEmpty()) {
            view.showMessage("Не подключились: " + failed);
        }
    }

    private void loadDevicesFromFile() {
        view.showMessage("\n=== ЗАГРУЗКА УСТРОЙСТВ ===");
        view.showMessage("Файл: " + fileName);

        try (InputStream input = Files.newInputStream(Path.of(fileName))) {
            DeviceFileReader.Result result = manager.loadFromFile(input);

            view.showMessage(result.toString());
            view.showMessage("Устройства добавлены в общий список.");

            view.showMessage("Всего устройств в программе: " + manager.size());

        } catch (IOException e) {
            view.showMessage("Ошибка чтения файла: " + e.getMessage());
        } catch (InvalidPathException e) {
            view.showMessage("Неверный путь к файлу: " + e.getMessage());
        }
    }

    private void changeFileName() {
        view.showMessage("\nТекущий файл: " + fileName);

        String newFileName = view.readString(
                "Введите новый путь к файлу: "
        );

        try {
            Path path = Path.of(newFileName);

            if (!Files.isRegularFile(path)) {
                view.showMessage("Файл не найден: " + newFileName);
                return;
            }

            fileName = newFileName;
            view.showMessage("Файл изменён: " + fileName);

        } catch (InvalidPathException e) {
            view.showMessage("Неверный путь к файлу: " + e.getMessage());
        }
    }

}