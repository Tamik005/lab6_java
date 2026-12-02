package model;

public class Headphones extends PlaybackDevice {
    private boolean ancEnabled;
    private int ancLevel;
    private boolean transparencyMode;
    private String pairedDevice;
    private int ambientNoiseDb;

    public Headphones(String name) {
        super(name);
        ancLevel = 5;
        ambientNoiseDb = randomInRange(30, 90);
    }

    @Override
    public String getType() { return "Наушники"; }

    @Override
    public String play() {
        if (pairedDevice == null) {
            throw new IllegalStateException(name + ": наушники не подключены по Bluetooth.");
        }
        startPlayback();
        if (ancEnabled) batteryLevel = Math.max(0, batteryLevel - 2);
        String mode = ancEnabled ? "ANC вкл (уровень " + ancLevel + ")"
                : (transparencyMode ? "режим прозрачности" : "ANC выкл");
        return name + ": в наушниках \"" + currentTrack + "\" с " + pairedDevice + " | " + mode;
    }

    @Override
    public String equalizer() {
        bass = 8;
        mid = 0;
        treble = ancEnabled ? 2 : 4;
        return name + ": эквалайзер Bass Boost\n" + getEqualizerInfo();
    }

    public String toggleAnc() {
        setAncEnabled(!ancEnabled);
        return name + ": шумоподавление " + (ancEnabled ? "включено" : "выключено");
    }

    public String setAncLevel(int level) {
        if (level < 0 || level > 10) {
            throw new IllegalArgumentException("Уровень ANC должен быть от 0 до 10");
        }
        ancLevel = level;
        return name + ": уровень шумоподавления " + ancLevel;
    }

    public String toggleTransparency() {
        setTransparencyMode(!transparencyMode);
        return name + ": режим прозрачности " + (transparencyMode ? "включён" : "выключен");
    }

    public String measureNoise() {
        ambientNoiseDb = randomInRange(30, 100);
        String result = name + ": шум вокруг " + ambientNoiseDb + " дБ";
        if (ancEnabled) {
            ancLevel = Math.min(10, (ambientNoiseDb - 30) / 7);
            result += "\n" + name + ": уровень ANC подстроен -> " + ancLevel;
        }
        return result;
    }

    public String pair(String device) {
        pairedDevice = requireText(device, "Имя Bluetooth-устройства");
        return name + ": подключены к " + pairedDevice;
    }

    public String unpair() {
        if (pairedDevice == null) return name + ": и так не подключены.";
        String previousDevice = pairedDevice;
        pairedDevice = null;
        stop();
        return name + ": отключены от " + previousDevice;
    }

    // Шумоподавление и прозрачность не могут работать одновременно.
    public void setAncEnabled(boolean enabled) {
        ancEnabled = enabled;
        if (enabled) transparencyMode = false;
    }

    public void setTransparencyMode(boolean enabled) {
        transparencyMode = enabled;
        if (enabled) ancEnabled = false;
    }

    public void setAmbientNoiseDb(int noiseDb) {
        if (noiseDb < 0 || noiseDb > 200) {
            throw new IllegalArgumentException("Уровень шума должен быть от 0 до 200 дБ");
        }
        ambientNoiseDb = noiseDb;
    }

    @Override
    public String toString() {
        return super.toString() + "\n      ANC: " + (ancEnabled ? "вкл, уровень " + ancLevel : "выкл")
                + " | прозрачность: " + (transparencyMode ? "вкл" : "выкл")
                + " | Bluetooth: " + (pairedDevice == null ? "не подключены" : pairedDevice)
                + " | шум: " + ambientNoiseDb + " дБ";
    }
}
