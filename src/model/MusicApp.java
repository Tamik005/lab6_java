package model;

import java.util.ArrayList;
import java.util.List;

public class MusicApp extends PlaybackDevice {
    private static final String[] PRESET_NAMES = {
            "Обычный", "Поп", "Рок", "Джаз", "Классика"
    };
    private static final int[][] PRESET_VALUES = {
            {0, 0, 0}, {2, 4, 3}, {6, -2, 5}, {3, 2, -1}, {-2, 0, 4}
    };
    private static final String[] CATALOG = {
            "Земфира — Искала", "Nirvana — Come As You Are", "ABBA — Dancing Queen",
            "Сплин — Выхода нет", "Coldplay — Yellow", "The Beatles — Let It Be"
    };

    private String userName;
    private boolean premium;
    private final List<String> downloadedTracks = new ArrayList<>();
    private final List<String> likedTracks = new ArrayList<>();
    private int sleepTimerMinutes;
    private int presetIndex;

    public MusicApp(String name, String userName, boolean premium) {
        super(name);
        setUserName(userName);
        this.premium = premium;
    }

    @Override
    public String getType() { return "Музыкальное приложение"; }

    @Override
    public String play() {
        startPlayback();
        String advertisement = !premium && random.nextInt(100) < 30
                ? name + ": [РЕКЛАМА] Оформите Премиум и слушайте без рекламы!\n" : "";
        String mode = downloadedTracks.contains(currentTrack) ? "офлайн" : "онлайн";
        return advertisement + name + " (" + userName + "): играет \"" + currentTrack + "\" [" + mode + "]";
    }

    @Override
    public String equalizer() {
        setPresetIndex((presetIndex + 1) % PRESET_NAMES.length);
        return name + ": пресет эквалайзера \"" + PRESET_NAMES[presetIndex] + "\"\n" + getEqualizerInfo();
    }

    public String downloadCurrentTrack() {
        if (!premium) return name + ": скачивание доступно только с Премиум.";
        if (playlist.isEmpty()) return name + ": нет текущего трека.";
        if (downloadedTracks.contains(currentTrack)) return name + ": трек уже скачан.";
        downloadedTracks.add(currentTrack);
        return name + ": скачан \"" + currentTrack + "\" (доступен офлайн).";
    }

    public String likeCurrentTrack() {
        if (playlist.isEmpty()) return name + ": нет текущего трека.";
        if (likedTracks.contains(currentTrack)) return name + ": трек уже в «Мне нравится».";
        likedTracks.add(currentTrack);
        return name + ": ♥ \"" + currentTrack + "\" добавлен в «Мне нравится».";
    }

    public String togglePremium() {
        premium = !premium;
        return name + ": Премиум " + (premium ? "оформлен" : "отключён");
    }

    public String setSleepTimer(int minutes) {
        if (minutes < 0 || minutes > 120) {
            throw new IllegalArgumentException("Таймер сна должен быть от 0 до 120 минут");
        }
        sleepTimerMinutes = minutes;
        return name + (minutes == 0 ? ": таймер сна выключен."
                : ": музыка выключится через " + minutes + " мин.");
    }

    public String recommendTrack() {
        String track = CATALOG[random.nextInt(CATALOG.length)];
        String result = name + ": рекомендуем — \"" + track + "\"";
        if (!playlist.contains(track)) result += "\n" + addTrack(track);
        return result;
    }

    public void setUserName(String userName) {
        this.userName = requireText(userName, "Имя пользователя");
    }

    public void setPresetIndex(int index) {
        if (index < 0 || index >= PRESET_NAMES.length) {
            throw new IllegalArgumentException("Неверный номер пресета: " + index);
        }
        presetIndex = index;
        bass = PRESET_VALUES[index][0];
        mid = PRESET_VALUES[index][1];
        treble = PRESET_VALUES[index][2];
    }

    public void addDownloadedTrack(String track) {
        if (track == null || track.isBlank()) return;
        track = track.trim();
        if (!downloadedTracks.contains(track)) downloadedTracks.add(track);
    }

    public void addLikedTrack(String track) {
        if (track == null || track.isBlank()) return;
        track = track.trim();
        if (!likedTracks.contains(track)) likedTracks.add(track);
    }

    public String getUserName() { return userName; }
    public List<String> getLikedTracks() { return List.copyOf(likedTracks); }

    @Override
    public String toString() {
        return super.toString() + "\n      пользователь: " + userName
                + " | Премиум: " + (premium ? "да" : "нет")
                + " | скачано: " + downloadedTracks.size() + " | лайков: " + likedTracks.size()
                + " | таймер сна: " + (sleepTimerMinutes == 0 ? "выкл" : sleepTimerMinutes + " мин")
                + " | пресет: " + PRESET_NAMES[presetIndex];
    }
}
