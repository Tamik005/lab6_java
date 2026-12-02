package model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class DeviceFileReader {
    private static final String HEADER = "timestamp,type,name,property,old_value,new_value,event";
    private Map<String, Map<String, String>> previous = new LinkedHashMap<>();
    private boolean initialized;

    public Result load(InputStream input) throws IOException {
        List<PlaybackDevice> devices = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<String, Map<String, String>> values = new LinkedHashMap<>();
        Map<String, String> fields = new LinkedHashMap<>();
        int records = 0, properties = 0, missing = 0;      
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) continue;
                if (line.equals("---")) {
                    if (!fields.isEmpty()) {
                        records++;
                        missing += add(fields, records, devices, errors, values);
                        fields.clear();
                    }
                    continue;
                }
                int colon = line.indexOf(':');
                if (colon <= 0) { errors.add("Неверная строка: " + line); continue; }
                fields.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
                properties++;
            }
        }
        if (!fields.isEmpty()) { records++; missing += add(fields, records, devices, errors, values); }
        return new Result(records, properties, missing, devices, errors, values);
    }

    private int add(Map<String, String> fields, int record, List<PlaybackDevice> devices,
                    List<String> errors, Map<String, Map<String, String>> values) {
        try {
            PlaybackDevice device = create(fields);
            String key = fields.get("Type") + "\u0000" + fields.get("Name");
            if (values.containsKey(key)) throw new IllegalArgumentException("Повторяются Type и Name: " + fields.get("Name"));
            devices.add(device);
            values.put(key, new LinkedHashMap<>(fields));
            int missing = 0;
            for (String field : expected(fields.get("Type")))
                if (!fields.containsKey(field) || fields.get(field).isBlank()) missing++;
            return missing;
        }
        catch (IllegalArgumentException e) { errors.add("Запись " + record + ": " + e.getMessage()); }
        return 0;
    }

    private Set<String> expected(String type) {
        Set<String> fields = new HashSet<>(Set.of("Type", "Name", "Volume", "BatteryLevel", "Playlist"));
        switch (type) {
            case "Headphones" -> fields.addAll(Set.of("AncEnabled", "AncLevel", "TransparencyMode", "PairedDevice", "AmbientNoiseDb"));
            case "SmartSpeaker" -> fields.addAll(Set.of("AssistantName", "Room", "PowerWatts", "WifiConnected", "NightMode", "AlarmTime"));
            case "MusicApp" -> fields.addAll(Set.of("UserName", "Premium", "SleepTimerMinutes", "PresetIndex", "DownloadedTracks", "LikedTracks"));
        }
        return fields;
    }

    private PlaybackDevice create(Map<String, String> data) {
        String type = data.get("Type"), name = data.get("Name");
        if (type == null || name == null || name.isBlank())
            throw new IllegalArgumentException("Не указан тип или имя устройства");
        PlaybackDevice device = switch (type) {
            case "Headphones" -> new Headphones(name);
            case "SmartSpeaker" -> new SmartSpeaker(name, data.getOrDefault("AssistantName", "Assistant"),
                    data.getOrDefault("Room", "Unknown"), number(data, "PowerWatts", 30, 5, 200));
            case "MusicApp" -> new MusicApp(name, data.getOrDefault("UserName", "User"),
                    flag(data, "Premium"));
            default -> throw new IllegalArgumentException("Неизвестный тип устройства: " + type);
        };
        if (data.containsKey("Volume")) device.setVolume(number(data, "Volume", 50, 0, 100));
        if (data.containsKey("BatteryLevel")) device.setBatteryLevel(number(data, "BatteryLevel", 100, 0, 100));
        for (String track : data.getOrDefault("Playlist", "").split(","))
            if (!track.isBlank()) device.addTrack(track.trim());
        if (device instanceof Headphones h) {
            h.setAncEnabled(flag(data, "AncEnabled"));
            h.setAncLevel(number(data, "AncLevel", 0, 0, 10));
            h.setTransparencyMode(flag(data, "TransparencyMode"));
            if (data.containsKey("PairedDevice")) h.pair(data.get("PairedDevice"));
            h.setAmbientNoiseDb(number(data, "AmbientNoiseDb", 0, 0, 200));
        } else if (device instanceof SmartSpeaker s) {
            s.setWifiConnected(flag(data, "WifiConnected"));
            s.setNightMode(flag(data, "NightMode"));
            if (data.containsKey("AlarmTime")) s.setAlarmTime(data.get("AlarmTime"));
        } else if (device instanceof MusicApp app) {
            app.setSleepTimer(number(data, "SleepTimerMinutes", 0, 0, 120));
            app.setPresetIndex(number(data, "PresetIndex", 0, 0, 4));
            for (String track : data.getOrDefault("DownloadedTracks", "").split(","))
                if (!track.isBlank()) app.addDownloadedTrack(track.trim());
            for (String track : data.getOrDefault("LikedTracks", "").split(","))
                if (!track.isBlank()) app.addLikedTrack(track.trim());
        }
        return device;
    }

    private int number(Map<String, String> data, String field, int fallback, int min, int max) {
        String value = data.get(field);
        if (value == null) return fallback;
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= min && parsed <= max) return parsed;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Свойство " + field + " должно быть от " + min + " до " + max);
    }

    private boolean flag(Map<String, String> data, String field) {
        String value = data.getOrDefault(field, "false");
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("Свойство " + field + " должно быть true или false");
    }

    public void checkOutput(Path input, Path output) throws IOException {
        if (input.toAbsolutePath().normalize().equals(output.toAbsolutePath().normalize())
                || Files.exists(output) && Files.isSameFile(input, output))
            throw new IOException("Входной файл и CSV должны быть разными файлами");
        if (!Files.isDirectory(output.toAbsolutePath().getParent()))
            throw new IOException("Папка для CSV не найдена");
        if (Files.exists(output) && Files.size(output) > 0) {
            try (BufferedReader reader = Files.newBufferedReader(output, StandardCharsets.UTF_8)) {
                if (!HEADER.equals(reader.readLine())) throw new IOException("CSV имеет другой формат: " + output);
            }
        }
    }

    public Result logChanges(Path input, Path output) throws IOException {
        checkOutput(input, output);
        Result result;
        try (InputStream stream = Files.newInputStream(input)) {
            result = load(stream);
        }
        Map<String, Map<String, String>> current = new LinkedHashMap<>(result.values);

        if (!result.errors.isEmpty()) previous.forEach(current::putIfAbsent);

        Map<String, Map<String, String>> oldSnapshot = new LinkedHashMap<>(initialized ? previous : Map.of());
        if (initialized) matchRenamedDevices(oldSnapshot, current);

        List<String> rows = new ArrayList<>();
        String time = LocalDateTime.now().toString();
        Set<String> devices = new LinkedHashSet<>(oldSnapshot.keySet());
        devices.addAll(current.keySet());
        for (String key : devices) {
            Map<String, String> oldFields = oldSnapshot.getOrDefault(key, Map.of());
            Map<String, String> newFields = current.getOrDefault(key, Map.of());
            Map<String, String> identity = newFields.isEmpty() ? oldFields : newFields;
            Set<String> fields = new LinkedHashSet<>(oldFields.keySet());
            fields.addAll(newFields.keySet());
            for (String field : fields) {
                String oldValue = oldFields.get(field), newValue = newFields.get(field);
                if (Objects.equals(oldValue, newValue)) continue;
                String event = oldValue == null ? "ADDED"
                        : newValue == null ? "REMOVED" : "CHANGED";
                rows.add(csv(time, identity.get("Type"), identity.get("Name"), field,
                        oldValue == null ? "" : oldValue, newValue == null ? "" : newValue, event));
            }
        }
        boolean header = !Files.exists(output) || Files.size(output) == 0;
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (header) { writer.write(HEADER); writer.newLine(); }
            for (String row : rows) { writer.write(row); writer.newLine(); }
        }
        previous = current;
        initialized = true;
        return result.withWrittenRows(rows.size());
    }

    private void matchRenamedDevices(Map<String, Map<String, String>> oldSnapshot,
        Map<String, Map<String, String>> current) {
        Map<String, String> candidateByNew = new LinkedHashMap<>();
        Map<String, Integer> matchesByOld = new HashMap<>();
        for (var newEntry : current.entrySet()) {
            if (oldSnapshot.containsKey(newEntry.getKey())) continue;
            String candidate = null;
            int count = 0;
            for (var oldEntry : oldSnapshot.entrySet()) {
                if (current.containsKey(oldEntry.getKey())) continue;
                if (!Objects.equals(oldEntry.getValue().get("Type"), newEntry.getValue().get("Type"))) continue;
                if (!sameExceptName(oldEntry.getValue(), newEntry.getValue())) continue;
                candidate = oldEntry.getKey();
                count++;
            }
            if (count == 1) {
                candidateByNew.put(newEntry.getKey(), candidate);
                matchesByOld.merge(candidate, 1, Integer::sum);
            }
        }
        for (var entry : candidateByNew.entrySet()) {
            if (matchesByOld.get(entry.getValue()) == 1) {
                oldSnapshot.put(entry.getKey(), oldSnapshot.remove(entry.getValue()));
            }
        }
    }

    private boolean sameExceptName(Map<String, String> first, Map<String, String> second) {
        Map<String, String> left = new LinkedHashMap<>(first);
        Map<String, String> right = new LinkedHashMap<>(second);
        left.remove("Name");
        right.remove("Name");
        return left.equals(right);
    }

    private String csv(String... fields) {
        StringJoiner row = new StringJoiner(",");
        for (String field : fields) row.add("\"" + field.replace("\"", "\"\"") + "\"");
        return row.toString();
    }

    public void replace(Path source, Path target) throws IOException {
        if (!Files.isRegularFile(source) || !Files.isRegularFile(target))
            throw new IOException("Оба файла должны существовать");
        if (Files.isSameFile(source, target))
            throw new IOException("Источник и назначение указывают на один файл");
        try (TemporaryFile temporary = new TemporaryFile(target.toRealPath().getParent())) {
            Files.copy(source, temporary.path, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temporary.path, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary.path, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static class TemporaryFile implements AutoCloseable {
        private final Path path;
        TemporaryFile(Path directory) throws IOException {
            path = Files.createTempFile(directory, ".devices-", ".tmp");
        }
        public void close() throws IOException { Files.deleteIfExists(path); }
    }

    public static class Result {
        private final int records, properties, missing;
        private final List<PlaybackDevice> devices;
        private final List<String> errors;
        private final Map<String, Map<String, String>> values;
        private final int writtenRows;
        Result(int records, int properties, int missing, List<PlaybackDevice> devices,
            List<String> errors, Map<String, Map<String, String>> values) {
            this(records, properties, missing, devices, errors, values, 0);
        }
        private Result(int records, int properties, int missing, List<PlaybackDevice> devices,
                    List<String> errors, Map<String, Map<String, String>> values, int writtenRows) {
            this.records = records; this.properties = properties; this.missing = missing;
            this.devices = List.copyOf(devices); this.errors = List.copyOf(errors);
            this.values = values; this.writtenRows = writtenRows;
        }
        private Result withWrittenRows(int rows) {
            return new Result(records, properties, missing, devices, errors, values, rows);
        }
        public int getWrittenRows() { return writtenRows; }
        public List<PlaybackDevice> getDevices() { return devices; }
        public List<String> getErrors() { return errors; }
        public String toString() {
            return "\n=== Статистика загрузки ===\nНайдено записей: " + records
                    + "\nСоздано устройств: " + devices.size()
                    + "\nПрочитано свойств: " + properties
                    + "\nОтсутствует свойств: " + missing
                    + "\nОшибок: " + errors.size()
                    + (errors.isEmpty() ? "" : "\n- " + String.join("\n- ", errors));
        }
    }
}