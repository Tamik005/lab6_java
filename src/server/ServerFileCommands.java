package server;

import model.DeviceFileReader;
import model.PlaybackDevice;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ServerFileCommands {
    private static final Map<String, DeviceFileReader> loggers = new HashMap<>();

    public static String execute(String request) {
        try {
            if (request.startsWith("READ_FILE|")) {
                Path file = Path.of(request.substring("READ_FILE|".length()));
                int savedNextId = PlaybackDevice.currentNextId();

                try (InputStream input = Files.newInputStream(file)) {
                    DeviceFileReader.Result result =
                            new DeviceFileReader().load(input);

                    String devices = result.getDevices().stream()
                            .map(PlaybackDevice::toString)
                            .collect(Collectors.joining("\n\n"));

                    return result + (devices.isEmpty() ? "" : "\n" + devices);
                } finally {
                    PlaybackDevice.restoreNextId(savedNextId);
                }
            }

            if (request.startsWith("REPLACE_FILE|")) {
                String[] fields = request.split("\\|", -1);
                if (fields.length != 3) {
                    return "Ошибка: нужны источник и назначение";
                }

                Path source = Path.of(fields[1]);
                Path target = Path.of(fields[2]);
                new DeviceFileReader().replace(source, target);
                return "Файл " + target + " заменён содержимым " + source;
            }

            if (request.startsWith("CSV_TICK|")) {
                String[] fields = request.split("\\|", -1);
                if (fields.length != 3) {
                    return "Ошибка: нужны входной файл и CSV";
                }

                Path input = Path.of(fields[1]);
                Path output = Path.of(fields[2]);
                String key = input.toAbsolutePath().normalize()
                        + "\u0000" + output.toAbsolutePath().normalize();
                DeviceFileReader logger =
                        loggers.computeIfAbsent(key, ignored -> new DeviceFileReader());

                int savedNextId = PlaybackDevice.currentNextId();
                try {
                    DeviceFileReader.Result result = logger.logChanges(input, output);
                    return "CSV: записано строк: " + result.getWrittenRows()
                            + "\n" + result;
                } finally {
                    PlaybackDevice.restoreNextId(savedNextId);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            return "Ошибка работы с файлом: " + e.getMessage();
        }

        return "Неизвестная файловая команда";
    }
}