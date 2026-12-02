package client;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        if (args.length > 1) {
            System.out.println("Использование: ClientMain [ID]");
            return;
        }

        String request = args.length == 0 ? "GET_ALL" : "GET_BY_ID " + args[0];
        ClientConnection connection = new ClientConnection();
        System.out.println(connection.sendRequest(request));
    }
}