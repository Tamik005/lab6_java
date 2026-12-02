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

    private static String unsupported(String action) {
        return "Действие " + action + " не поддерживается этим устройством";
    }
}