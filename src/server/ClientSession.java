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

            String response;
            if ("GET_ALL".equals(request)) {
                response = manager.getDevices().stream()
                        .map(PlaybackDevice::toString)
                        .collect(Collectors.joining("\n\n"));
                if (response.isEmpty()) response = "Устройств нет";
            } else {
                response = "Неизвестная команда: " + request;
            }

            PacketHandler.sendMessage(socket.getOutputStream(), response);
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }
}