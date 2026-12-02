package server;

import model.DeviceFileReader;
import model.PlaybackDevice;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class ServerFileCommands {
    public static String execute(String request) {
        try {
            if (request.startsWith("READ_FILE|")) {
                Path file = Path.of(request.substring("READ_FILE|".length()));

                try (InputStream input = Files.newInputStream(file)) {
                    DeviceFileReader.Result result =
                            new DeviceFileReader().load(input);

                    String devices = result.getDevices().stream()
                            .map(PlaybackDevice::toString)
                            .collect(Collectors.joining("\n\n"));

                    return result + (devices.isEmpty() ? "" : "\n" + devices);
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
        } catch (IOException | IllegalArgumentException e) {
            return "Ошибка работы с файлом: " + e.getMessage();
        }

        return "Неизвестная файловая команда";
    }
}