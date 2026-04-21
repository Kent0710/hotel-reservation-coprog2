public class Main {
    public static void main(String[] args) {
        App.init();

        if (App.isRunning) {
            App.run();
            App.doRunAgain();
        }

        App.close();
    }
}
