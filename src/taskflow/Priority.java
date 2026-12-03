package taskflow;

public enum Priority {
    LOW, MEDIUM, HIGH;

    public static Priority parse(String input) {
        try { return valueOf(input.trim().toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM, or HIGH");
        }
    }
}
