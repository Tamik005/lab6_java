package client;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        ClientConnection connection = new ClientConnection();
        System.out.println(connection.sendRequest("GET_ALL"));
    }
}