package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Общие данные и действия всех воспроизводящих устройств.
public abstract class PlaybackDevice implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private static int nextId = 1;
    public static void ensureNextId(int existingId) {
        nextId = Math.max(nextId, existingId + 1);
    }
    public static int currentNextId() {
    return nextId;
}
public static void restoreNextId(int value) {
    nextId = value;
}
    protected static final Random random = new Random();
    protected final int id;
    protected final List<String> playlist;
    protected String name;
    protected String currentTrack;
    protected int volume;
    protected int batteryLevel;
    protected int bass;
    protected int mid;
    protected int treble;
    protected int currentIndex;
    protected boolean playing;
    protected boolean paused;

    public PlaybackDevice(String name) {
        setName(name);
        this.id = nextId++;
        this.playlist = new ArrayList<>();
        this.currentTrack = "—";
        this.volume = 50;
        this.batteryLevel = randomInRange(20, 100);
    }

    protected static int randomInRange(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " не может быть пустым");
        }
        return value.trim();
    }

    public abstract String getType();

    // Модель возвращает результат действия, а вывод выполняет вызывающий код.
    public abstract String play();
    public abstract String equalizer();

    protected void startPlayback() {
        if (playlist.isEmpty()) {
            throw new IllegalStateException(name + ": плейлист пуст, нечего воспроизводить.");
        }
        if (batteryLevel == 0) {
            throw new IllegalStateException(name + ": батарея разряжена! Зарядите устройство.");
        }
        currentTrack = playlist.get(currentIndex);
        playing = true;
        paused = false;
        batteryLevel = Math.max(0, batteryLevel - randomInRange(1, 5));
    }

    public String addTrack(String track) {
        track = requireText(track, "Название трека");
        playlist.add(track);
        if (playlist.size() == 1) {
            currentIndex = 0;
            currentTrack = track;
        }
        return name + ": добавлен трек \"" + track + "\".";
    }

    public String removeTrack(int number) {
        if (number < 1 || number > playlist.size()) {
            return name + ": нет трека с номером " + number + ".";
        }
        int removedIndex = number - 1;
        String removedTrack = playlist.remove(removedIndex);
        if (playlist.isEmpty()) {
            currentIndex = 0;
            currentTrack = "—";
            stop();
        } else {
            if (removedIndex < currentIndex) currentIndex--;
            if (currentIndex >= playlist.size()) currentIndex = 0;
            currentTrack = playlist.get(currentIndex);
        }
        return name + ": удалён трек \"" + removedTrack + "\".";
    }

    public void selectTrack(String track) {
        track = requireText(track, "Название трека");
        if (!playlist.contains(track)) playlist.add(track);
        currentIndex = playlist.indexOf(track);
        currentTrack = track;
    }

    public String nextTrack() {
        if (playlist.isEmpty()) return name + ": плейлист пуст.";
        currentIndex = (currentIndex + 1) % playlist.size();
        currentTrack = playlist.get(currentIndex);
        return name + ": следующий трек -> " + currentTrack;
    }

    public String previousTrack() {
        if (playlist.isEmpty()) return name + ": плейлист пуст.";
        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        currentTrack = playlist.get(currentIndex);
        return name + ": предыдущий трек -> " + currentTrack;
    }

    public String shufflePlaylist() {
        if (playlist.size() < 2) return name + ": перемешивать нечего.";
        Collections.shuffle(playlist, random);
        currentIndex = 0;
        currentTrack = playlist.get(0);
        return name + ": плейлист перемешан.";
    }

    public String pause() {
        if (!playing) return name + ": сейчас ничего не играет.";
        playing = false;
        paused = true;
        return name + ": пауза на треке \"" + currentTrack + "\".";
    }

    public String stop() {
        playing = false;
        paused = false;
        return name + ": воспроизведение остановлено.";
    }

    public String charge() {
        batteryLevel = randomInRange(batteryLevel, 100);
        return name + ": заряжено до " + batteryLevel + "%";
    }

    public String volumeUp() {
        setVolume(Math.min(100, volume + 10));
        return name + ": громкость " + volume;
    }

    public String volumeDown() {
        setVolume(Math.max(0, volume - 10));
        return name + ": громкость " + volume;
    }

    public String randomEqualizer() {
        bass = randomInRange(-10, 10);
        mid = randomInRange(-10, 10);
        treble = randomInRange(-10, 10);
        return name + ": случайные настройки эквалайзера\n" + getEqualizerInfo();
    }

    protected String getEqualizerInfo() {
        return "  Басы: " + bass + " | Средние: " + mid + " | Высокие: " + treble;
    }

    public void setName(String name) {
        this.name = requireText(name, "Название устройства");
    }

    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Громкость должна быть от 0 до 100");
        }
        this.volume = volume;
    }

    public void setBatteryLevel(int batteryLevel) {
        if (batteryLevel < 0 || batteryLevel > 100) {
            throw new IllegalArgumentException("Заряд должен быть от 0 до 100");
        }
        this.batteryLevel = batteryLevel;
        if (batteryLevel == 0) stop();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getVolume() { return volume; }
    public int getBatteryLevel() { return batteryLevel; }
    public String getCurrentTrack() { return currentTrack; }
    public int getCurrentIndex() { return currentIndex; }
    public boolean isPlaying() { return playing; }
    public boolean isPaused() { return paused; }

    // Неизменяемая копия защищает плейлист от правок в обход модели.
    public List<String> getPlaylist() { return List.copyOf(playlist); }

    @Override
    public String toString() {
        String state = playing ? "играет" : (paused ? "пауза" : "остановлено");
        return "[ID " + id + "] " + getType() + " \"" + name
                + "\" | трек: " + currentTrack + " | " + state
                + " | громкость: " + volume + " | заряд: " + batteryLevel
                + "% | треков: " + playlist.size();
    }
}
