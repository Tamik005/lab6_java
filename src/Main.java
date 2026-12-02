import controller.MainController;

public class Main {
    public static void main(String[] args) {
        MainController controller = new MainController();
        int code = controller.run(args);
        if (code != 0) System.exit(code);
    }
}