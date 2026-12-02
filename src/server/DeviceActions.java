package server;

import model.PlaybackDevice;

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
            default -> "Неизвестное действие: " + action;
        };
    }
}