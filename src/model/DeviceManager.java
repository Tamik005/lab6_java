package model;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeviceManager {

    private final List<PlaybackDevice> devices = new ArrayList<>();
    private final DeviceFileReader fileLoader = new DeviceFileReader();

    private Path snapshotPath;
    private byte[] snapshotBytes;
    private DeviceFileReader.Result snapshotResult;

    public void addDevice(PlaybackDevice device) {
        if (device == null) {
            throw new IllegalArgumentException(
                    "Устройство не может быть null"
            );
        }

        devices.add(device);
    }

    public PlaybackDevice findById(int id) {
        for (PlaybackDevice device : devices) {
            if (device.getId() == id) {
                return device;
            }
        }

        return null;
    }

    public boolean removeDevice(int id) {
        PlaybackDevice device = findById(id);
        return device != null && devices.remove(device);
    }

    public List<PlaybackDevice> getDevices() {
        return List.copyOf(devices);
    }

    public int size() {
        return devices.size();
    }

    public boolean isEmpty() {
        return devices.isEmpty();
    }

    public DeviceFileReader.Result loadFromFile(InputStream input)
            throws IOException {

        DeviceFileReader.Result result = fileLoader.load(input);
        devices.addAll(result.getDevices());

        return result;
    }

    public DeviceFileReader.Result readSnapshot(Path file)
            throws IOException {

        if (!Files.isRegularFile(file)) {
            throw new IOException("Файл не найден: " + file);
        }

        Path path = file.toAbsolutePath().normalize();
        byte[] bytes = Files.readAllBytes(path);

        if (path.equals(snapshotPath)
                && Arrays.equals(bytes, snapshotBytes)) {

            return snapshotResult;
        }

        DeviceFileReader.Result result;

        try (InputStream input = new ByteArrayInputStream(bytes)) {
            result = fileLoader.load(input);
        }

        devices.clear();
        devices.addAll(result.getDevices());

        snapshotPath = path;
        snapshotBytes = bytes;
        snapshotResult = result;

        return result;
    }
}