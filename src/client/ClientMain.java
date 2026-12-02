package client;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--help")) {
            showHelp();
            return;
        }

        if (args.length == 3
                && (args[0].equals("--watch") || args[0].equals("--cycle"))) {
            checkFields(args);
            runRepeated("READ_FILE|" + args[1], parsePeriod(args[2]));
            return;
        }

        if (args.length == 4 && args[0].equals("--csv")) {
            checkFields(args);
            String request = String.join("|", "CSV_TICK", args[1], args[2]);
            runRepeated(request, parsePeriod(args[3]));
            return;
        }

        String request;

        if (args.length == 0) {
            request = "GET_ALL";
        } else if (args.length == 2 && args[0].equals("--read")) {
            checkFields(args);
            request = "READ_FILE|" + args[1];
        } else if (args.length == 3 && args[0].equals("--replace")) {
            checkFields(args);
            request = String.join("|", "REPLACE_FILE", args[1], args[2]);
        } else if (args.length == 1) {
            request = "GET_BY_ID " + args[0];
        } else if (args.length == 2 && args[0].equals("remove")) {
            request = "REMOVE " + args[1];
        } else if (args.length == 2 && args[0].equals("add-headphones")) {
            request = "ADD_HEADPHONES " + args[1];
        } else if (args.length == 5 && args[0].equals("add-speaker")) {
            checkFields(args);
            request = String.join("|", "ADD_SPEAKER", args[1], args[2], args[3], args[4]);
        } else if (args.length == 4 && args[0].equals("add-app")) {
            checkFields(args);
            request = String.join("|", "ADD_APP", args[1], args[2], args[3]);
        } else if ((args.length == 3 || args.length == 4) && args[0].equals("action")) {
            checkFields(args);
            request = args.length == 3
                    ? String.join("|", "ACTION", args[1], args[2])
                    : String.join("|", "ACTION", args[1], args[2], args[3]);
        } else {
            showHelp();
            return;
        }

        System.out.println(new ClientConnection().sendRequest(request));
    }

    private static void runRepeated(String request, int seconds) throws Exception {
        ClientConnection connection = new ClientConnection();
        System.out.println("Период: " + seconds + " сек. Остановка: Ctrl+C.");

        while (true) {
            System.out.println(connection.sendRequest(request));
            Thread.sleep(seconds * 1000L);
        }
    }

    private static int parsePeriod(String text) {
        try {
            int seconds = Integer.parseInt(text);
            if (seconds > 0) return seconds;
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("Период должен быть положительным числом секунд");
    }

    private static void checkFields(String[] args) {
        for (int i = 1; i < args.length; i++) {
            if (args[i].contains("|")) {
                throw new IllegalArgumentException("Символ | нельзя использовать в полях команды");
            }
        }
    }

    private static void showHelp() {
        System.out.println("Команды:");
        System.out.println("  ClientMain                         — список устройств");
        System.out.println("  ClientMain ID                      — устройство по ID");
        System.out.println("  ClientMain --read ФАЙЛ");
        System.out.println("  ClientMain --replace ИСТОЧНИК НАЗНАЧЕНИЕ");
        System.out.println("  ClientMain --watch ФАЙЛ СЕКУНДЫ");
        System.out.println("  ClientMain --csv ФАЙЛ CSV СЕКУНДЫ");
        System.out.println("  ClientMain remove ID");
        System.out.println("  ClientMain add-headphones \"Название\"");
        System.out.println("  ClientMain add-speaker \"Название\" \"Помощник\" \"Комната\" МОЩНОСТЬ");
        System.out.println("  ClientMain add-app \"Название\" \"Пользователь\" true|false");
        System.out.println("  ClientMain action ID ДЕЙСТВИЕ [ПАРАМЕТР]");
    }
}