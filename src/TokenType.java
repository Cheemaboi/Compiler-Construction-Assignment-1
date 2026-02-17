public enum TokenType {
    // Keywords (Exact match required)
    KEYWORD_START, KEYWORD_FINISH, KEYWORD_LOOP, KEYWORD_CONDITION, 
    KEYWORD_DECLARE, KEYWORD_OUTPUT, KEYWORD_INPUT, KEYWORD_FUNCTION, 
    KEYWORD_RETURN, KEYWORD_BREAK, KEYWORD_CONTINUE, KEYWORD_ELSE,

    // Literals
    IDENTIFIER,         // Starts with Uppercase
    INTEGER_LITERAL,    // Digits
    FLOAT_LITERAL,      // Decimals or Exponents
    STRING_LITERAL,     // "text"
    CHAR_LITERAL,       // 'c'
    BOOLEAN_LITERAL,    // true or false

    // Operators
    OP_ARITHMETIC,  // +, -, *, /, %, **
    OP_RELATIONAL,  // ==, !=, <=, >=, <, >
    OP_LOGICAL,     // &&, ||, !
    OP_ASSIGNMENT,  // =, +=, -=, *=, /=
    OP_INC_DEC,     // ++, --

    // Punctuators
    PUNCTUATOR,     // ( ) { } [ ] , ; :

    // End of File
    EOF
}