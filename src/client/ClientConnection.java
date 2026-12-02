package client;

import common.PacketHandler;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ClientConnection {
    private final String serverIp;
    private final int serverPort;

    public ClientConnection() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(Path.of("application.properties"))) {
            properties.load(input);
        }

        serverIp = properties.getProperty("server.ip");
        try {
            serverPort = Integer.parseInt(properties.getProperty("server.port"));
        } catch (NumberFormatException e) {
            throw new IOException("Некорректный server.port", e);
        }

        if (serverIp == null || serverIp.isBlank()) {
            throw new IOException("Не указан server.ip");
        }
    }

    public String sendRequest(String request) throws IOException {
        try (Socket socket = new Socket(serverIp, serverPort)) {
            PacketHandler.sendMessage(socket.getOutputStream(), request);
            return PacketHandler.receiveMessage(socket.getInputStream());
        }
    }
}