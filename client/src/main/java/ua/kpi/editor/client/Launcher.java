package ua.kpi.editor.client;

// Окремий main-клас, щоб JavaFX запускалась без module-info
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        EditorApplication.main(args);
    }
}
