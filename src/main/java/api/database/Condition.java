package api.database;

public record Condition(String column, Object value, String operator) {
    public static Condition equalTo(String column, Object value) {
        return new Condition(column, value, "=");
    }
}
