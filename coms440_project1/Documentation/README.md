The program can be made by calling make from the Source file.
it will then create the .class and the .jar files needed.
from there you can run it

Commands to Run: from main file
____________________________________________
cd Source
make
java -jar Myc.jar *arguments*

{note I dont belive I used any packages that need to be installed. I ran it on pirite without any other steps so to my knowlage it shouldnt need any}

*arguments*
    -0
        returns auther information (that me).
    -1  *filepath*
        when given a file path it will read and lex that file
    -2  *filepath*
        when given a file path it will read the file, lex it then parse the toekns that the lexer made.
example:
java -jar Myc.jar -1 Test2.txt // this will lex the file Test2.txt

then to clean your system you can call make clean, if your on linix, or make cleanWin if you're on windows.


implemeted phase 2
    all things in the basic lexer
    real literals with exponets.
    errors for very long lexemes,
    output file removed on error

implementing phase 3
    all thing in basic parser
    2.1 function Prototypes
    2.2 variable inichization

implementing phase 4
    all things in the basic type checker
        since my type checker is intigrated into my parser there is no way to run the parser without also running the type checker.
        this might lead to issue if running phase 3 tests as they might not have been made to be type sound.
        but the lexer still works normally.

implementing phase 5
    added most of the basic code Generator
        I decided to do code generation at parse time, has lead to some issues but I think it should work quite well.

implementing phase 6
    I have run out of time and havent done much of the things on the rubric, however I will describe what I wanted to do in Develoopers so i might get some points in there
    I also expect the track back to work and at least some points from experessions and function calls and type checking but the actual if statments and while loops will not work.