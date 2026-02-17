import java.util.ArrayList;
import java.util.List;

public class ErrorHandler {
    private List<String> errors = new ArrayList<>();

    public void reportError(String type, int line, int col, String lexeme, String reason) {
        String errorMsg = String.format("[ERROR] %s at Line %d, Col %d: '%s' -> %s", type, line, col, lexeme, reason);
        errors.add(errorMsg);
        System.err.println(errorMsg);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public void printErrors() {
        System.out.println("\n--- Error Report ---");
        for (String err : errors) {
            System.out.println(err);
        }
    }
}