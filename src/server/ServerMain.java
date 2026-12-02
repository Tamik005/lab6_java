package server;

import model.DeviceManager;

import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("application.properties"))) {
            properties.load(input);
        }
        int port = Integer.parseInt(properties.getProperty("server.port"));

        ServerStorage storage = new ServerStorage();
        DeviceManager manager = storage.load();

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Сервер слушает порт " + port);

            while (true) {
                Socket client = server.accept();
                ClientSession.handle(client, manager, storage);
            }
        }
    }
}