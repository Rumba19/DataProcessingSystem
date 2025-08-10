public final class Task {
    public final int id;
    public final String payload;
    public final boolean poison;

    public Task(int id, String payload) {
        this.id = id;
        this.payload = payload;
        this.poison = false;
    }

    private Task(boolean poison) {
        this.id = -1;
        this.payload = "";
        this.poison = poison;
    }

    public static Task poisonPill() {
        return new Task(true);
    }
}
