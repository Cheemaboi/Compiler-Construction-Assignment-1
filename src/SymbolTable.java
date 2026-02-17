import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    private static class SymbolInfo {
        String type;
        int firstLine;
        int frequency;

        public SymbolInfo(String type, int firstLine) {
            this.type = type;
            this.firstLine = firstLine;
            this.frequency = 1;
        }
    }

    private Map<String, SymbolInfo> table = new HashMap<>();

    public void add(String lexeme, String type, int line) {
        if (table.containsKey(lexeme)) {
            table.get(lexeme).frequency++;
        } else {
            table.put(lexeme, new SymbolInfo(type, line));
        }
    }

    public void printTable() {
        System.out.println("\n--- Symbol Table ---");
        System.out.printf("%-20s %-15s %-10s %-10s%n", "Identifier", "Type", "First Line", "Frequency");
        System.out.println("-----------------------------------------------------------");
        for (Map.Entry<String, SymbolInfo> entry : table.entrySet()) {
            SymbolInfo info = entry.getValue();
            System.out.printf("%-20s %-15s %-10d %-10d%n", entry.getKey(), info.type, info.firstLine, info.frequency);
        }
    }
}