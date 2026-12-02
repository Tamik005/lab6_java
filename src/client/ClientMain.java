package client;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        String request;

        if (args.length == 0) {
            request = "GET_ALL";
        } else if (args.length == 1) {
            request = "GET_BY_ID " + args[0];
        } else if (args.length == 2 && args[0].equals("add-headphones")) {
            request = "ADD_HEADPHONES " + args[1];
        } else if (args.length == 2 && args[0].equals("remove")) {
            request = "REMOVE " + args[1];
        } else {
            System.out.println("Использование: ClientMain [ID]");
            System.out.println("              ClientMain add-headphones \"Название\"");
            System.out.println("              ClientMain remove ID");
            return;
        }

        ClientConnection connection = new ClientConnection();
        System.out.println(connection.sendRequest(request));
    }
}