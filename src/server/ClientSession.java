package server;

import common.PacketHandler;
import model.DeviceManager;
import model.PlaybackDevice;

import java.io.IOException;
import java.net.Socket;
import java.util.stream.Collectors;

public class ClientSession {
    public static void handle(Socket client, DeviceManager manager) {
        try (Socket socket = client) {
            String request = PacketHandler.receiveMessage(socket.getInputStream());
            System.out.println("Запрос: " + request);

            String response = processRequest(request, manager);
            PacketHandler.sendMessage(socket.getOutputStream(), response);
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }

    private static String processRequest(String request, DeviceManager manager) {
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
                return device == null ? "Устройство с ID " + id + " не найдено" : device.toString();
            } catch (NumberFormatException e) {
                return "ID должен быть целым числом";
            }
        }

        return "Неизвестная команда: " + request;
    }
}