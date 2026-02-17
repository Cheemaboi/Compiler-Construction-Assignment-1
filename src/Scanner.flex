import java.util.*;

%%

%class Yylex
%public
%unicode
%line
%column
%type Token

%{
  private SymbolTable symbolTable = new SymbolTable();
  private ErrorHandler errorHandler = new ErrorHandler();
  private int commentLevel = 0; // Track nesting level

  private Token makeToken(TokenType type, String lexeme) {
      if (type == TokenType.IDENTIFIER) {
          symbolTable.add(lexeme, "Identifier", yyline+1);
      }
      return new Token(type, lexeme, yyline+1, yycolumn+1);
  }
  
  public SymbolTable getSymbolTable() { return symbolTable; }
  public ErrorHandler getErrorHandler() { return errorHandler; }
%}

/* Macro Definitions */
Digit = [0-9]
LetterUpper = [A-Z]
LetterLower = [a-z]
Whitespace = [ \t\r\n]+
Identifier = {LetterUpper}({LetterLower}|{Digit}|_){0,30}
Integer = [+-]?{Digit}+
Float = [+-]?{Digit}+\.{Digit}{1,6}([eE][+-]?{Digit}+)?

/* String and Char Macros */
StringLiteral = \"([^\"\\]|\\.)*\"
CharLiteral = '([^'\\]|\\.)'

/* Single Line Comment */
LineComment = ##[^\n]*

/* Define a special state for handling nested comments */
%state COMMENT

%%

/* ------------------------------------------------- */
/* MAIN RULES                       */
/* ------------------------------------------------- */

<YYINITIAL> {
  /* Keywords */
  "start"       { return makeToken(TokenType.KEYWORD_START, yytext()); }
  "finish"      { return makeToken(TokenType.KEYWORD_FINISH, yytext()); }
  "loop"        { return makeToken(TokenType.KEYWORD_LOOP, yytext()); }
  "condition"   { return makeToken(TokenType.KEYWORD_CONDITION, yytext()); }
  "declare"     { return makeToken(TokenType.KEYWORD_DECLARE, yytext()); }
  "output"      { return makeToken(TokenType.KEYWORD_OUTPUT, yytext()); }
  "input"       { return makeToken(TokenType.KEYWORD_INPUT, yytext()); }
  "function"    { return makeToken(TokenType.KEYWORD_FUNCTION, yytext()); }
  "return"      { return makeToken(TokenType.KEYWORD_RETURN, yytext()); }
  "break"       { return makeToken(TokenType.KEYWORD_BREAK, yytext()); }
  "continue"    { return makeToken(TokenType.KEYWORD_CONTINUE, yytext()); }
  "else"        { return makeToken(TokenType.KEYWORD_ELSE, yytext()); }
  
  /* Boolean */
  "true"        { return makeToken(TokenType.BOOLEAN_LITERAL, yytext()); }
  "false"       { return makeToken(TokenType.BOOLEAN_LITERAL, yytext()); }

  /* Literals */
  {Float}       { return makeToken(TokenType.FLOAT_LITERAL, yytext()); }
  {Integer}     { return makeToken(TokenType.INTEGER_LITERAL, yytext()); }
  {Identifier}  { return makeToken(TokenType.IDENTIFIER, yytext()); }
  {StringLiteral} { return makeToken(TokenType.STRING_LITERAL, yytext()); }
  {CharLiteral} { return makeToken(TokenType.CHAR_LITERAL, yytext()); }

  /* Comments */
  {LineComment} { /* ignore */ }
  
  /* Start of Multi-line comment: Switch to COMMENT state */
  "#*"          { commentLevel = 1; yybegin(COMMENT); }

  /* Operators */
  "**"          { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  "+"           { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  "-"           { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  "*"           { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  "/"           { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  "%"           { return makeToken(TokenType.OP_ARITHMETIC, yytext()); }
  
  "=="          { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  "!="          { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  "<="          { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  ">="          { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  "<"           { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  ">"           { return makeToken(TokenType.OP_RELATIONAL, yytext()); }
  
  "&&"          { return makeToken(TokenType.OP_LOGICAL, yytext()); }
  "||"          { return makeToken(TokenType.OP_LOGICAL, yytext()); }
  "!"           { return makeToken(TokenType.OP_LOGICAL, yytext()); }
  
  "+="          { return makeToken(TokenType.OP_ASSIGNMENT, yytext()); }
  "-="          { return makeToken(TokenType.OP_ASSIGNMENT, yytext()); }
  "*="          { return makeToken(TokenType.OP_ASSIGNMENT, yytext()); }
  "/="          { return makeToken(TokenType.OP_ASSIGNMENT, yytext()); }
  "="           { return makeToken(TokenType.OP_ASSIGNMENT, yytext()); }
  
  "++"          { return makeToken(TokenType.OP_INC_DEC, yytext()); }
  "--"          { return makeToken(TokenType.OP_INC_DEC, yytext()); }

  /* Punctuators */
  "(" | ")" | "{" | "}" | "[" | "]" | "," | ";" | ":"  { return makeToken(TokenType.PUNCTUATOR, yytext()); }

  {Whitespace}  { /* ignore */ }
}

/* ------------------------------------------------- */
/* NESTED COMMENT HANDLING              */
/* ------------------------------------------------- */

<COMMENT> {
  "#*" { commentLevel++; } 
  "*#" { 
         commentLevel--; 
         if (commentLevel == 0) yybegin(YYINITIAL); 
       }
  [^#*]+ { /* ignore content inside comments */ }
  "*"    { /* ignore standalone * inside comments */ }
  "#"    { /* ignore standalone # inside comments */ }
}

/* ------------------------------------------------- */
/* ERROR FALLBACK                    */
/* ------------------------------------------------- */

[^]             { errorHandler.reportError("Illegal Character", yyline+1, yycolumn+1, yytext(), "Character not defined in rules"); }