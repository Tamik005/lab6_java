package model;

import java.util.Locale;

public class SmartSpeaker extends PlaybackDevice {
    private String assistantName;
    private String room;
    private int powerWatts;
    private boolean wifiConnected;
    private String alarmTime;
    private boolean nightMode;

    public SmartSpeaker(String name, String assistantName, String room, int powerWatts) {
        super(name);
        setAssistantName(assistantName);
        setRoom(room);
        setPowerWatts(powerWatts);
        alarmTime = "—";
    }

    @Override
    public String getType() { return "Умная колонка"; }

    @Override
    public String play() {
        if (!wifiConnected) {
            throw new IllegalStateException(name + ": нет Wi-Fi. Сначала подключите колонку к сети.");
        }
        startPlayback();
        return assistantName + ": «Включаю \"" + currentTrack + "\" в комнате "
                + room + "» (громкость " + volume + ", " + powerWatts + " Вт)";
    }

    @Override
    public String equalizer() {
        bass = randomInRange(-5, 5);
        mid = randomInRange(-5, 5);
        treble = randomInRange(-5, 5);
        return name + ": звук подстроен под комнату \"" + room + "\"\n" + getEqualizerInfo();
    }

    @Override
    public String volumeUp() {
        if (nightMode && volume >= 20) {
            return name + ": ночной режим — громкость ограничена 20.";
        }
        return super.volumeUp();
    }

    // Ограничение действует и при ручном изменении, и при загрузке файла.
    @Override
    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Громкость должна быть от 0 до 100");
        }
        super.setVolume(nightMode ? Math.min(volume, 20) : volume);
    }

    public String toggleWifi() {
        setWifiConnected(!wifiConnected);
        return name + ": Wi-Fi " + (wifiConnected ? "подключён" : "отключён");
    }

    public String voiceCommand(String command) {
        command = requireText(command, "Голосовая команда");
        String result;
        switch (command.toLowerCase(Locale.ROOT)) {
            case "играй": result = play(); break;
            case "пауза": result = pause(); break;
            case "стоп": result = stop(); break;
            case "дальше": result = nextTrack(); break;
            case "назад": result = previousTrack(); break;
            case "погода": result = weatherForecast(); break;
            default: result = assistantName + ": «Извините, я не поняла команду.»";
        }
        return "Вы: «" + assistantName + ", " + command + "»\n" + result;
    }

    public String setAlarm(int hour, int minute) {
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Некорректное время будильника");
        }
        setAlarmTime(String.format(Locale.ROOT, "%02d:%02d", hour, minute));
        return assistantName + ": «Будильник поставлен на " + alarmTime + "»";
    }

    public String weatherForecast() {
        int temperature = randomInRange(-25, 35);
        return assistantName + ": «Сейчас на улице " + temperature + "°C»";
    }

    public String toggleNightMode() {
        setNightMode(!nightMode);
        return name + ": ночной режим " + (nightMode ? "включён" : "выключен");
    }

    public void setAssistantName(String assistantName) {
        this.assistantName = requireText(assistantName, "Имя помощника");
    }

    public void setRoom(String room) {
        this.room = requireText(room, "Комната");
    }

    public void setPowerWatts(int powerWatts) {
        if (powerWatts < 5 || powerWatts > 200) {
            throw new IllegalArgumentException("Мощность должна быть от 5 до 200 Вт");
        }
        this.powerWatts = powerWatts;
    }

    public void setWifiConnected(boolean connected) {
        wifiConnected = connected;
        if (!connected) stop();
    }

    public void setNightMode(boolean enabled) {
        nightMode = enabled;
        if (enabled) setVolume(volume);
    }

    public void setAlarmTime(String time) {
        if (time == null || (!time.equals("—") && !time.matches("([01]\\d|2[0-3]):[0-5]\\d"))) {
            throw new IllegalArgumentException("Неверный формат времени: " + time);
        }
        alarmTime = time;
    }

    @Override
    public String toString() {
        return super.toString() + "\n      помощник: " + assistantName + " | комната: " + room
                + " | " + powerWatts + " Вт | Wi-Fi: " + (wifiConnected ? "да" : "нет")
                + " | будильник: " + alarmTime + " | ночной режим: " + (nightMode ? "вкл" : "выкл");
    }
}
