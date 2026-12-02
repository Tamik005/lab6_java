package server;

import model.DeviceManager;
import model.PlaybackDevice;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class ServerStorage {
    private final Path file = Path.of("data/server-state.bin");

    public DeviceManager load() throws IOException {
        DeviceManager manager = new DeviceManager();

        if (Files.exists(file)) {
            try (ObjectInputStream input =
                         new ObjectInputStream(Files.newInputStream(file))) {
                Object data = input.readObject();
                if (!(data instanceof List<?> list)) {
                    throw new IOException("Неверный формат файла состояния");
                }

                for (Object item : list) {
                    if (!(item instanceof PlaybackDevice device)) {
                        throw new IOException("Неверный объект в файле состояния");
                    }
                    manager.addDevice(device);
                    PlaybackDevice.ensureNextId(device.getId());
                }
            } catch (ClassNotFoundException e) {
                throw new IOException("Не удалось восстановить устройства", e);
            }
            System.out.println("Состояние загружено из " + file);
        } else {
            try (InputStream input =
                         Files.newInputStream(Path.of("data/devices.txt"))) {
                manager.loadFromFile(input);
            }
            save(manager);
            System.out.println("Устройства загружены из data/devices.txt");
        }

        return manager;
    }

    public void save(DeviceManager manager) throws IOException {
        Path temporary = Files.createTempFile(
                file.getParent(), "server-state-", ".tmp"
        );

        try {
            try (ObjectOutputStream output =
                         new ObjectOutputStream(Files.newOutputStream(temporary))) {
                output.writeObject(new ArrayList<>(manager.getDevices()));
            }

            try {
                Files.move(temporary, file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}