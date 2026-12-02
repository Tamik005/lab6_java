package server;

import model.Headphones;
import model.MusicApp;
import model.PlaybackDevice;
import model.SmartSpeaker;

public class DeviceActions {
    public static String execute(PlaybackDevice device, String action) {
        return switch (action) {
            case "play" -> device.play();
            case "pause" -> device.pause();
            case "stop" -> device.stop();
            case "next" -> device.nextTrack();
            case "previous" -> device.previousTrack();
            case "shuffle" -> device.shufflePlaylist();
            case "equalizer" -> device.equalizer();
            case "random-equalizer" -> device.randomEqualizer();
            case "volume-up" -> device.volumeUp();
            case "volume-down" -> device.volumeDown();
            case "charge" -> device.charge();

            case "anc" -> device instanceof Headphones h
                    ? h.toggleAnc() : unsupported(action);
            case "transparency" -> device instanceof Headphones h
                    ? h.toggleTransparency() : unsupported(action);
            case "noise" -> device instanceof Headphones h
                    ? h.measureNoise() : unsupported(action);
            case "unpair" -> device instanceof Headphones h
                    ? h.unpair() : unsupported(action);

            case "wifi" -> device instanceof SmartSpeaker s
                    ? s.toggleWifi() : unsupported(action);
            case "weather" -> device instanceof SmartSpeaker s
                    ? s.weatherForecast() : unsupported(action);
            case "night-mode" -> device instanceof SmartSpeaker s
                    ? s.toggleNightMode() : unsupported(action);

            case "download" -> device instanceof MusicApp app
                    ? app.downloadCurrentTrack() : unsupported(action);
            case "like" -> device instanceof MusicApp app
                    ? app.likeCurrentTrack() : unsupported(action);
            case "liked-tracks" -> device instanceof MusicApp app
                    ? app.getLikedTracks().toString() : unsupported(action);
            case "premium" -> device instanceof MusicApp app
                    ? app.togglePremium() : unsupported(action);
            case "recommend" -> device instanceof MusicApp app
                    ? app.recommendTrack() : unsupported(action);

            default -> "Неизвестное действие: " + action;
        };
    }

    public static String execute(PlaybackDevice device, String action, String argument) {
        return switch (action) {
            case "add-track" -> device.addTrack(argument);
            case "remove-track" -> device.removeTrack(Integer.parseInt(argument));
            case "select-track" -> {
                device.selectTrack(argument);
                yield "Выбран трек: " + device.getCurrentTrack();
            }
            case "set-name" -> {
                device.setName(argument);
                yield "Название изменено: " + device.getName();
            }
            case "set-volume" -> {
                device.setVolume(Integer.parseInt(argument));
                yield "Громкость: " + device.getVolume();
            }

            case "pair" -> device instanceof Headphones h
                    ? h.pair(argument) : unsupported(action);
            case "set-anc" -> device instanceof Headphones h
                    ? h.setAncLevel(Integer.parseInt(argument)) : unsupported(action);

            case "voice" -> device instanceof SmartSpeaker s
                    ? s.voiceCommand(argument) : unsupported(action);
            case "alarm" -> setAlarm(device, argument);
            case "set-assistant" -> {
                if (device instanceof SmartSpeaker s) {
                    s.setAssistantName(argument);
                    yield "Имя помощника изменено";
                }
                yield unsupported(action);
            }
            case "set-room" -> {
                if (device instanceof SmartSpeaker s) {
                    s.setRoom(argument);
                    yield "Комната изменена";
                }
                yield unsupported(action);
            }
            case "set-watts" -> {
                if (device instanceof SmartSpeaker s) {
                    s.setPowerWatts(Integer.parseInt(argument));
                    yield "Мощность изменена";
                }
                yield unsupported(action);
            }

            case "sleep-timer" -> device instanceof MusicApp app
                    ? app.setSleepTimer(Integer.parseInt(argument)) : unsupported(action);
            case "set-user" -> {
                if (device instanceof MusicApp app) {
                    app.setUserName(argument);
                    yield "Имя пользователя изменено";
                }
                yield unsupported(action);
            }

            default -> "Неизвестное действие с параметром: " + action;
        };
    }

    private static String setAlarm(PlaybackDevice device, String value) {
        if (!(device instanceof SmartSpeaker speaker)) {
            return unsupported("alarm");
        }
        String[] time = value.split(":", -1);
        if (time.length != 2) {
            return "Время укажите в формате ЧЧ:ММ";
        }
        return speaker.setAlarm(
                Integer.parseInt(time[0]),
                Integer.parseInt(time[1])
        );
    }

    private static String unsupported(String action) {
        return "Действие " + action + " не поддерживается этим устройством";
    }
}