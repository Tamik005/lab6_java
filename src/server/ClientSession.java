package server;

import common.PacketHandler;
import model.DeviceManager;
import model.Headphones;
import model.MusicApp;
import model.PlaybackDevice;
import model.SmartSpeaker;

import java.io.IOException;
import java.net.Socket;
import java.util.stream.Collectors;

public class ClientSession {
    public static void handle(
            Socket client,
            DeviceManager manager,
            ServerStorage storage
    ) {
        try (Socket socket = client) {
            String request = PacketHandler.receiveMessage(socket.getInputStream());
            System.out.println("Запрос: " + request);

            String response = processRequest(request, manager);
            

            if (request.startsWith("ADD_")
                    || request.startsWith("REMOVE ")
                    || request.startsWith("ACTION|")) {
                storage.save(manager);
            }

            PacketHandler.sendMessage(socket.getOutputStream(), response);
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }

    private static String processRequest(String request, DeviceManager manager) {
      if (request.startsWith("READ_FILE|")
        || request.startsWith("REPLACE_FILE|")
        || request.startsWith("CSV_TICK|")) {
    return ServerFileCommands.execute(request);
}
        if ("GET_ALL".equals(request)) {
            String result = manager.getDevices().stream()
                    .map(PlaybackDevice::toString)
                    .collect(Collectors.joining("\n\n"));
            return result.isEmpty() ? "Устройств нет" : result;
        }

        if (request.startsWith("GET_BY_ID ")) {
            try {
                int id = Integer.parseInt(request.substring("GET_BY_ID ".length()).trim());
                PlaybackDevice device = manager.findById(id);
                return device == null
                        ? "Устройство с ID " + id + " не найдено"
                        : device.toString();
            } catch (NumberFormatException e) {
                return "ID должен быть целым числом";
            }
        }

        try {
            if (request.startsWith("ADD_HEADPHONES ")) {
                Headphones device = new Headphones(
                        request.substring("ADD_HEADPHONES ".length()).trim()
                );
                addDefaultTracks(device);
                manager.addDevice(device);
                return "Добавлено устройство с ID " + device.getId();
            }

            if (request.startsWith("ADD_SPEAKER|")) {
                String[] fields = request.split("\\|", -1);
                if (fields.length != 5) {
                    return "Ошибка: нужны название, помощник, комната и мощность";
                }

                SmartSpeaker device = new SmartSpeaker(
                        fields[1], fields[2], fields[3],
                        Integer.parseInt(fields[4])
                );
                addDefaultTracks(device);
                manager.addDevice(device);
                return "Добавлено устройство с ID " + device.getId();
            }

            if (request.startsWith("ADD_APP|")) {
                String[] fields = request.split("\\|", -1);
                if (fields.length != 4) {
                    return "Ошибка: нужны название, пользователь и премиум";
                }
                if (!fields[3].equals("true") && !fields[3].equals("false")) {
                    return "Премиум должен быть true или false";
                }

                MusicApp device = new MusicApp(
                        fields[1], fields[2],
                        Boolean.parseBoolean(fields[3])
                );
                addDefaultTracks(device);
                manager.addDevice(device);
                return "Добавлено устройство с ID " + device.getId();
            }

            if (request.startsWith("REMOVE ")) {
                int id = Integer.parseInt(request.substring("REMOVE ".length()).trim());
                return manager.removeDevice(id)
                        ? "Устройство с ID " + id + " удалено"
                        : "Устройство с ID " + id + " не найдено";
            }

            if (request.startsWith("ACTION|")) {
                String[] fields = request.split("\\|", -1);
                if (fields.length != 3 && fields.length != 4) {
                    return "Ошибка формата команды ACTION";
                }

                int id = Integer.parseInt(fields[1]);
                PlaybackDevice device = manager.findById(id);
                if (device == null) {
                    return "Устройство с ID " + id + " не найдено";
                }

                return fields.length == 3
                        ? DeviceActions.execute(device, fields[2])
                        : DeviceActions.execute(device, fields[2], fields[3]);
            }
        } catch (NumberFormatException e) {
            return "Числовой параметр должен быть целым числом";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "Ошибка действия: " + e.getMessage();
        }

        return "Неизвестная команда: " + request;
    }

    private static void addDefaultTracks(PlaybackDevice device) {
        device.addTrack("Кино — Группа крови");
        device.addTrack("Queen — Bohemian Rhapsody");
        device.addTrack("Daft Punk — Get Lucky");
    }
}