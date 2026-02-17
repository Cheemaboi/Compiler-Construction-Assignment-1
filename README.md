# Custom Language Compiler (CS4031 Assignment 01)
**Team:** 22i-0912 (Section D) & 22i-0817 (Section C)

## 1. Language Specifications
**Language Name:** MyLang
**File Extension:** `.lang`

### [cite_start]1.1 Keywords & Meanings [cite: 273]
The language reserves the following 12 case-sensitive keywords:
* `start`: Marks the beginning of the program.
* `finish`: Marks the end of the program.
* `declare`: Used to define variables.
* `input`: Takes user input.
* `output`: Prints data to the console.
* `if` / `else`: Conditional branching (Note: PDF uses `condition` and `else`).
* `condition`: Starts a conditional block (equivalent to `if`).
* `loop`: Initiates a loop structure (equivalent to `while` or `for`).
* `break`: Exits a loop immediately.
* `continue`: Skips to the next iteration of a loop.
* `function`: Defines a function.
* `return`: Returns a value from a function.

### [cite_start]1.2 Identifiers [cite: 274]
* **Rule:** Must start with an Uppercase letter (`A-Z`). Can be followed by lowercase letters, digits, or underscores.
* **Max Length:** 31 characters.
* **Valid Examples:** `Count`, `My_Var`, `Result123`.
* **Invalid Examples:** `count` (starts with lower), `2var` (starts with digit).

### [cite_start]1.3 Literals [cite: 275]
* **Integers:** Signed/Unsigned digits. (`+10`, `-500`, `42`)
* **Floats:** Standard or Scientific. (`3.14`, `-0.01`, `1.5e-2`)
* **Strings:** Enclosed in double quotes. Supports escapes. (`"Hello\nWorld"`)
* **Chars:** Single character in single quotes. (`'A'`, `'\t'`)
* **Booleans:** `true` or `false`.

### [cite_start]1.4 Operators & Precedence [cite: 276]
Operators are listed from **Highest** to **Lowest** precedence:
1.  **Exponentiation:** `**`
2.  **Multiplicative:** `*`, `/`, `%`
3.  **Additive:** `+`, `-`
4.  **Relational:** `>`, `<`, `>=`, `<=`, `==`, `!=`
5.  **Logical:** `!`, `&&`, `||`
6.  **Assignment:** `=`, `+=`, `-=`, `*=`, `/=`

### [cite_start]1.5 Comments [cite: 277]
* **Single-line:** Starts with `##`. Ends at newline.
    ```text
    ## This is a comment
    ```
* **Multi-line:** Enclosed in `#*` and `*#`. (Supports Nesting!)
    ```text
    #* This is a
       multi-line comment *#
    ```

---

## [cite_start]2. Sample Programs [cite: 278]

### Sample 1: Hello World
```text
start
    output "Hello World"
finish


###Sample 2: Mathematical Operations
Plaintext
start
    declare Radius = 5
    declare Area = 3.14 * Radius ** 2
    condition (Area >= 50.0) {
        output "Large Circle"
    } else {
        output "Small Circle"
    }
finish

###Sample 3: Looping with Bonus Nested Comments
Plaintext
start
    declare Count = 10
    #* Outer Comment
       #* Nested Comment *#
       Back in Outer *#
    loop (Count > 0) {
        output Count
        Count -= 1
    }
finish
3. Compilation & Execution 

Prerequisites
Java Development Kit (JDK)

JFlex (added to PATH)

Steps
Navigate to Source Directory:

Bash
cd src
Generate JFlex Scanner:

Bash
jflex Scanner.flex
Compile Java Files:

Bash
javac *.java
Run Main Driver:

Bash
java Main ../tests/test1.lang


4. Team Members 

Roll No: 22i-0912 (Section D)

Roll No: 22i-0817 (Section C)