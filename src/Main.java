import java.io.*;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java Main <testfile.lang>");
            return;
        }
        
        String testFile = args[0];
        
        try {
            System.out.println("====== MANUAL SCANNER ======");
            SymbolTable stManual = new SymbolTable();
            ErrorHandler ehManual = new ErrorHandler();
            ManualScanner manualScanner = new ManualScanner(testFile, stManual, ehManual);
            
            Token token;
            while ((token = manualScanner.nextToken()).type != TokenType.EOF) {
                System.out.println(token);
            }
            
            manualScanner.printStatistics();
            stManual.printTable();
            ehManual.printErrors();

            System.out.println("\n\n====== JFLEX SCANNER ======");
            FileReader reader = new FileReader(testFile);
            Yylex jflexScanner = new Yylex(reader);
            
            Token jToken;
            while ((jToken = jflexScanner.yylex()) != null) {
                 System.out.println(jToken);
            }
            
            jflexScanner.getSymbolTable().printTable();
            jflexScanner.getErrorHandler().printErrors();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}