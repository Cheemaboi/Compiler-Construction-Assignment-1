import java.io.*;
import java.util.*;

public class ManualScanner {
    private String source;
    private int pos = 0;
    private int line = 1;
    private int col = 1;
    private int length;
    private SymbolTable symbolTable;
    private ErrorHandler errorHandler;

    // Statistics tracking
    private int totalTokens = 0;
    private int commentsRemoved = 0; // Added for assignment requirement
    private Map<TokenType, Integer> tokenCounts = new HashMap<>();

    public ManualScanner(String filePath, SymbolTable st, ErrorHandler eh) throws IOException {
        byte[] bytes = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath));
        this.source = new String(bytes);
        this.length = source.length();
        this.symbolTable = st;
        this.errorHandler = eh;
    }

    private char peek(int offset) {
        if (pos + offset >= length) return '\0';
        return source.charAt(pos + offset);
    }

    private char nextChar() {
        if (pos >= length) return '\0';
        char c = source.charAt(pos++);
        if (c == '\n') {
            line++;
            col = 1;
        } else {
            col++;
        }
        return c;
    }

    public Token nextToken() {
        while (pos < length) {
            char current = peek(0);
            
            // 1. Whitespace
            if (Character.isWhitespace(current)) {
                nextChar();
                continue;
            }

            int startLine = line;
            int startCol = col;

            // 2. Comments
            if (current == '#') {
                if (peek(1) == '*') { // Multi-line comment
                    int commentStartLine = line;
                    int commentStartCol = col;
                    nextChar(); nextChar(); // skip #*
                    
                    int nestedLevel = 1; 
                    while (pos < length && nestedLevel > 0) {
                        if (peek(0) == '#' && peek(1) == '*') {
                            nestedLevel++;
                            nextChar(); nextChar();
                        } else if (peek(0) == '*' && peek(1) == '#') {
                            nestedLevel--;
                            nextChar(); nextChar();
                        } else {
                            nextChar();
                        }
                    }
                    if (nestedLevel > 0) {
                        errorHandler.reportError("Unclosed Comment", commentStartLine, commentStartCol, "#*", "Multi-line comment not closed");
                        return new Token(TokenType.EOF, "", line, col);
                    }
                    commentsRemoved++; // Count it!
                    continue; 
                } else if (peek(1) == '#') { // Single-line comment
                    while (pos < length && peek(0) != '\n') {
                        nextChar();
                    }
                    commentsRemoved++; // Count it!
                    continue;
                }
            }

            // 3. Numbers
            if (Character.isDigit(current) || ((current == '+' || current == '-') && Character.isDigit(peek(1)))) {
                return scanNumber();
            }

            // 4. Identifiers
            if (current >= 'A' && current <= 'Z') {
                return scanIdentifier();
            }

            // 5. String Literals
            if (current == '"') {
                return scanString();
            }

            // 6. Character Literals
            if (current == '\'') {
                return scanChar();
            }

            // 7. Boolean Literals
            if (source.startsWith("true", pos) && !Character.isLetterOrDigit(peek(4))) {
                for(int i=0; i<4; i++) nextChar();
                return makeToken(TokenType.BOOLEAN_LITERAL, "true", startLine, startCol);
            }
            if (source.startsWith("false", pos) && !Character.isLetterOrDigit(peek(5))) {
                for(int i=0; i<5; i++) nextChar();
                return makeToken(TokenType.BOOLEAN_LITERAL, "false", startLine, startCol);
            }
            
            // 8. Keywords
            if (current >= 'a' && current <= 'z') {
                return scanLowercaseKeyword();
            }

            // 9. Operators
            return scanOperatorOrPunctuator();
        }
        return new Token(TokenType.EOF, "", line, col);
    }

    private Token scanNumber() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        
        if (peek(0) == '+' || peek(0) == '-') sb.append(nextChar());
        while (Character.isDigit(peek(0))) sb.append(nextChar());
        
        boolean isFloat = false;
        if (peek(0) == '.') {
            isFloat = true;
            sb.append(nextChar());
            int decimalCount = 0;
            while (Character.isDigit(peek(0))) { sb.append(nextChar()); decimalCount++; }
            if (decimalCount == 0 || decimalCount > 6) errorHandler.reportError("Malformed Float", startLine, startCol, sb.toString(), "Decimal part must be 1-6 digits");
        }
        
        if (peek(0) == 'e' || peek(0) == 'E') {
            isFloat = true;
            sb.append(nextChar());
            if (peek(0) == '+' || peek(0) == '-') sb.append(nextChar());
            if (!Character.isDigit(peek(0))) errorHandler.reportError("Malformed Float", startLine, startCol, sb.toString(), "Exponent must have digits");
            while (Character.isDigit(peek(0))) sb.append(nextChar());
        }

        return makeToken(isFloat ? TokenType.FLOAT_LITERAL : TokenType.INTEGER_LITERAL, sb.toString(), startLine, startCol);
    }

    private Token scanIdentifier() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        sb.append(nextChar()); 
        while ((peek(0) >= 'a' && peek(0) <= 'z') || Character.isDigit(peek(0)) || peek(0) == '_') {
            sb.append(nextChar());
        }
        String lexeme = sb.toString();
        if (lexeme.length() > 31) errorHandler.reportError("Invalid Identifier", startLine, startCol, lexeme, "Length exceeds 31 characters");
        symbolTable.add(lexeme, "Identifier", startLine);
        return makeToken(TokenType.IDENTIFIER, lexeme, startLine, startCol);
    }

    private Token scanLowercaseKeyword() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        while (Character.isLetter(peek(0))) sb.append(nextChar());
        String word = sb.toString();
        TokenType type = null;
        switch (word) {
            case "start": type = TokenType.KEYWORD_START; break;
            case "finish": type = TokenType.KEYWORD_FINISH; break;
            case "loop": type = TokenType.KEYWORD_LOOP; break;
            case "condition": type = TokenType.KEYWORD_CONDITION; break;
            case "declare": type = TokenType.KEYWORD_DECLARE; break;
            case "output": type = TokenType.KEYWORD_OUTPUT; break;
            case "input": type = TokenType.KEYWORD_INPUT; break;
            case "function": type = TokenType.KEYWORD_FUNCTION; break;
            case "return": type = TokenType.KEYWORD_RETURN; break;
            case "break": type = TokenType.KEYWORD_BREAK; break;
            case "continue": type = TokenType.KEYWORD_CONTINUE; break;
            case "else": type = TokenType.KEYWORD_ELSE; break;
            default: errorHandler.reportError("Invalid Token", startLine, startCol, word, "Lowercase words must be keywords"); return nextToken();
        }
        return makeToken(type, word, startLine, startCol);
    }

    private Token scanString() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        sb.append(nextChar());
        boolean closed = false;
        while (pos < length) {
            char c = nextChar();
            if (c == '"' && sb.charAt(sb.length()-1) != '\\') { sb.append(c); closed = true; break; }
            if (c == '\n') break;
            sb.append(c);
        }
        if (!closed) errorHandler.reportError("Unterminated String", startLine, startCol, sb.toString(), "String missing closing quote");
        return makeToken(TokenType.STRING_LITERAL, sb.toString(), startLine, startCol);
    }

    private Token scanChar() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        sb.append(nextChar());
        if (peek(0) == '\\') { sb.append(nextChar()); sb.append(nextChar()); } else { sb.append(nextChar()); }
        if (peek(0) == '\'') { sb.append(nextChar()); return makeToken(TokenType.CHAR_LITERAL, sb.toString(), startLine, startCol); }
        else { errorHandler.reportError("Invalid Char", startLine, startCol, sb.toString(), "Malformed character literal"); return nextToken(); }
    }

    private Token scanOperatorOrPunctuator() {
        int startLine = line;
        int startCol = col;
        char c = nextChar();
        String twoChars = "" + c + peek(0);
        switch (twoChars) {
            case "**": case "==": case "!=": case "<=": case ">=": case "&&": case "||": 
            case "+=": case "-=": case "*=": case "/=": case "++": case "--":
                pos++; col++; return makeToken(getMultiCharType(twoChars), twoChars, startLine, startCol);
        }
        switch (c) {
            case '+': case '-': case '*': case '/': case '%': return makeToken(TokenType.OP_ARITHMETIC, String.valueOf(c), startLine, startCol);
            case '<': case '>': return makeToken(TokenType.OP_RELATIONAL, String.valueOf(c), startLine, startCol);
            case '!': return makeToken(TokenType.OP_LOGICAL, String.valueOf(c), startLine, startCol);
            case '=': return makeToken(TokenType.OP_ASSIGNMENT, String.valueOf(c), startLine, startCol);
            case '(': case ')': case '{': case '}': case '[': case ']': case ',': case ';': case ':': return makeToken(TokenType.PUNCTUATOR, String.valueOf(c), startLine, startCol);
        }
        errorHandler.reportError("Unknown Character", startLine, startCol, String.valueOf(c), "Character not recognized");
        return nextToken();
    }

    private TokenType getMultiCharType(String op) {
        if (op.equals("**")) return TokenType.OP_ARITHMETIC;
        if (op.equals("==") || op.equals("!=") || op.equals("<=") || op.equals(">=")) return TokenType.OP_RELATIONAL;
        if (op.equals("&&") || op.equals("||")) return TokenType.OP_LOGICAL;
        if (op.equals("++") || op.equals("--")) return TokenType.OP_INC_DEC;
        return TokenType.OP_ASSIGNMENT;
    }

    private Token makeToken(TokenType type, String lexeme, int l, int c) {
        totalTokens++;
        tokenCounts.put(type, tokenCounts.getOrDefault(type, 0) + 1);
        return new Token(type, lexeme, l, c);
    }

    public void printStatistics() {
        System.out.println("\n--- Scanner Statistics ---");
        System.out.println("Total Tokens: " + totalTokens);
        System.out.println("Lines Processed: " + line);
        System.out.println("Comments Removed: " + commentsRemoved); // REQUIRED by Rubric
        for (Map.Entry<TokenType, Integer> entry : tokenCounts.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}