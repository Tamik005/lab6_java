package common;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PacketHandler {
    private static final int CHUNK_SIZE = 1460;
    private static final int MAX_MESSAGE_SIZE = 10_000_000;

    public static void sendMessage(OutputStream output, String message) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_MESSAGE_SIZE) {
            throw new IOException("Сообщение слишком большое");
        }

        DataOutputStream out = new DataOutputStream(output);
        out.writeInt(data.length);

        for (int offset = 0; offset < data.length; offset += CHUNK_SIZE) {
            out.write(data, offset, Math.min(CHUNK_SIZE, data.length - offset));
        }
        out.flush();
    }

    public static String receiveMessage(InputStream input) throws IOException {
        DataInputStream in = new DataInputStream(input);
        int length = in.readInt();
        if (length < 0 || length > MAX_MESSAGE_SIZE) {
            throw new IOException("Некорректная длина сообщения");
        }

        byte[] data = new byte[length];
        in.readFully(data);
        return new String(data, StandardCharsets.UTF_8);
    }
}