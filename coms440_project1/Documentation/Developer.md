Myc.java
    Myc works as a delegater of tasks.
    it reads the input and based on the mode that is wanted it then outputs the correct thing.

Lexer.java
    Lexer is used for Lexing a file.
    on construction it takes a string that is the path to the file that is wanted to be lexed.
    it imports the java packages File, Hashmap and, Scanner.
    the Hashmap is Used to create a hashmap of the keywords and, dual char operatoers.
        I Used hashmaps becasue of the speed at which it can look up without the need of if statements, and becasue of its ability to hold 2 values, the key and value assosiated with it. so I can hold all the token values for the spsific keywords or other operations.
    File and Scanner are Used to read from the need file.

    Token current
         which is the current token that is being created.
    
    File infile, 
        this is will be used to read from the file.

    int lineNum,
         it is used to keep track of the current line number.

    boolean isQuote,
         is used in the normLex() function to keep track of if a quote is currently being read.

    String filename, 
        it is used to know the name of the file that is being read from.

    contains 3 string arrays.
    string[] Keys
        keys is used to keep track of the keys for the hashmap keywords. an array is used to minimize needed code to fill the hashmap.

    string[] eqlOpsKeys
        eqlOpsKeys is used to keep track of the keys for the hashmap duelmap. and similarly to keys it is used to minimize needed code.

    string[] types
        types is not used in a hashmap but is used to see of the chars that are read are consided types
    
    Lexer(String fileName)
        a constructor that is used inichalise everything and call fillmap() so the hashmaps can be filled.
    
    void setCurrent(Token current)
        a setter for the current token.
    
    Token getCurrent()
        a getter for the current Token.

    void setLineNum(int lineNum)
        a setter for the lineNum

    int getLineNum()
        a getter for the LineNum

    void setFilename(String filename)
        a setter for the filename

    String getFilename()
        a getter for the filename

    void printToken(Token token)
        used to print the token to the output file

    void fillMap()
        this is used to fill the 2 hashmaps, keywords duelmap, uses two for loops one for each hashmap.
        the i and k in the for loops start at unusual start numbers because the keywords are in linier numarical order so a loop will put them in the hashmap with the aprapriate value for the token when needed. then there are 4 direct puts. this is used becasue there is a jump in the needed token values into duelmap so I just manualy put in the 4.

    boolean isNumber(int tok)
        this takes an int value, tipicaly and ascii value, and compares it to the ascii value of 0-9 and returns true if it is and false if not.

    boolean isSingle(int tok)
        similer to isNumber but compares the provided ascii value to the known single token operateors i.e. ; ( ) { }

    boolean isDuelOps(int tok)
        similer to isSingle but compares the provied ascii value to the known duel operations. by duel operations I am refering to +=, -=, ==, !=, &&, etc.
        tecnecly this is comparing to potenchal duel operations i.e. the first char in the duel ops. so  +, -, !, =, etc.
        
    boolean isLetter(int tok)
        similer to isNumber but compares the provied ascii value to the ascii value of the upper and lower case letter and underscore.
    
    void setToken(int tok)
        used to minimize repeated code in the normLex() function
    
    boolean isKeyword(token tok)
        used to see if the leximes in the tok is in the set of keywords my seeing if it is in the keywords hashmap

    boolean isDuel(String tok)
        similer to isKeyword() used to see if the String is a valid duelops

    boolean isType(token tok)
        sees if the provied token's leximes are a valid type i.e. int, char, etc

    void normLex()
        this is the brain of the lexer and uses the above functions to reduse the needed code and increase readability (its still a bitch to read though). it uses some of its own variables.
            String line
                a String that contains the current line in the file that is being read
            int pos
                the index of the current lexeme that we are looking at.
            boolean isComment
                a deprecated and uneeded variable
            
        the etirety of the function is put in a try catch block becasue a file is opened so a fileNotFound exeption is possible

        a new scanner is made and opened on the provied file.
        and so long as there is a next file to read the lexer will contiue to read.

        then another while loop is used to read throughe the current line.

        then it reads the char from the line at pos and it will then fall into one of the if statements

            if(isSingle)
                this is the simplest of the ifs and it simpley sets the current token based on the single op read and prints it.
            
            if(isLetter)
                if the read char is a letter then it goes into another while loop where it reads all other chars that are next to it to make a word. it then sees if its a keyword or type if so it gets the new needed token value. then it sees if the identifyer is too long, if it is then it throws a new error. otherwise it prints the token and moves pos one back. this is needed to not miss token becasue the only way to know when a word ends is to read a token that is not a letter.

            if(isNumber)
                reads numbers and addes it to a single token so it has all the numbers. if it encounters and e or a . it changes to make sure that it can read floats and exponents. it then compares the length of the number with 48 and if it is longer then that it then throws a new error. then it prints the token and moves pos one back.

            if(isDuelOps)
                sees if the char at pos could be a duelOps. first it sets a temp which is the current pos combined with the char next in the line.
                then it sees if that combination is a valid duelOps. if it is then it adds in the new char to the current token and it finds the type through the hashmap duelmap. but it is also looking out for the spechial duelOps // and /* becasue these are used for comments and need their own logic.
                    //, simpley clears the token and and moves pos to the end of the line so a new line will be read.

                    /*, first sees if the current line has a */ in it and it does sets the pos to the index of that, if it not found it then goes to the next line and trys again.
                if no comment is found the token is then printed.
            if(isComment)
                not acutrally called that but thats what it does if it sees a quote then it keeps concating the char at the next position until it finds the closing quote, if it gets to the end of the line then it goes to the next line and starts looking there for the closing quote.
            
            if(isChar)
                again not actually called that. it gets the charector inbetween two single quotes and stores it.
    

                

    
    


Token.java
    holds the information about the token, including type, linenum and the atrabute
    has getters and setters.

    concatAtr()
        the only non getter or setter function in Token.
        it takes a char that is then added to the String atribute of the token.


Parser.java
    parses the list of tokens that is made from the lexer to see if the program is valid

    Lexer lexer
        a lexer that is put into the parser so it can read the ArrayList of tokens.
    
    ArrayList<Token> tokens
        a list of tokens that is gotten from the lexer.

    int currentTokenIndex
        the index of the current token in the list of tokens.

    Token currentToken
        the token at the current index

    BufferedWriter writer
        the writer to the outfile for the parser
    
    File outFile
        the File object to write to
    
    boolean isFunction
        lets the program understand if the varible is inside of a fuction and therefore is a global or local varible

    Parser(Lexer lexer)
        the default constructor. takes a lexer so it can be inichalized in the parser. gets the list of tokens from the lexer and inichalized tthe rest of the variables and sets up the writer and renames the outfile to add the .parser extention

    public void parse()
        while there are more tokens to read and the currentToken is a type then call parseDeclaration() else print an error. after all tokens have been read close the writer so the outfile is properly saved.

    boolean isType(Token token)
        checks if the token pervided is of type 301

    void parseDeclaration()
        if the current token is type also takes into account const varibles. from there gests the next 2 tokens. if the next token is a variable check the token after that, if it is a '(' then call parseFunctionDefinition() else call parseVariableDeclaration(). if any of the expected token types are not there print the appropreate error and close the program.

    void parseFunctionDefinition()
        consume the type token and set isFunction to true so if any varibles are defined they are local varibles not global. from there it looks for '(' and peramaters. afterwords it looks for a curily brace or semicolon. if it sees a curily brace then it calls parseBlock(). if its a semicolon then it consumes the semicolon because it is a prototype.

    void parseVariableDeclaration()
        first it finds and consumes the type then so long as there are itentifiers. continue to find and consume the identifiyers, this inclues array identifiyers. then if there is an equal sign call parseExpression().
        then if there is a comma consume it, and if there is a semicolon or a equal sign, continue. then at the very end look for another equal sign and a semicolon, the equal sign is optional but the semicolon is manditory

    void parseParameters()
        so long as the current token is not a ')' see if the token is a type then look for an identifier after that. and if there is a ',' advance. 
    
    void parseBlock()
        find a '{' and so long as there isent '}' call parseStatement()

    void parseStatement()
        if the current token is a type then call parseDeclaration()
        if the current token is a ';' then simply advance
        if the current token is "break" or "continue" then call parseBreak()
        if the current token is "return" then call parseReturn()
        if the current token is "if" call parseIf()
        if the current token is "while" call parseWhile()
        if the current token is "for" than call parseFor()
        if the current token is "do" than call parseDo()
        in all other cases call parseExpression(), after that look for a ';'

    void parseExpression()
        if the current token is an idntifier call parseIdentifier()
        if the current token is a literal advance
        if the current token is a '(' call parseLParExpression()
        if the current token is a unary opperator, advance and call parseExpression() 
        if none of the above cases happen close the program
        next check if the current token is a binary opearator, if so advance and call parseExpression()
        if the current token is a '?' advance, call parseExpression() then if the new current token is a ':' advance and call parseExpression()

    boolean isAssignment(Token token)
        returns true if the provided token is an assignment operator
    
    boolean isBinary(Token token)
        returns true if the provided token is a binary operator

    boolean isUnary(Token token)
        returns true is the provided token is a unary operator

    void parseBreak()
        advance and see if the current token is a ';' if so advance else close the program
    
    void parseReturn()
        advance and if the current token is not a ';' call parseExpression(). than in either case if current token is a ';' advance else close the program.

    void parseIf()
        advance and call parseExpression(), cheak if the next token is a ')' if so advance and see if new current token is a '{' if so call parseBlock() else call parseStatement(). than if the current token is a "else" advance and if the new current token is a '{' call parseBlock() else call parseStatement()

    void parseFor()
        advance and check for '(' if so advance and cheak the new current token, if it is a ';' if not call parseExperssion() else advance. repeat 2 more times exept for the last one check for ')' instead of ';'. afterwards cheak for '{' if so call parseStatement()

    void advance()
        incremment the currentTokenIndex. see if the index is outside of valid indexes return else set currentToken to the token at the new index.

    void parseLValue()
        check for identifier, if so advance and see if the next token is '[' advance and call parseExpression() and find check for ']' if it is found advance

    void parseIdentifier()
        advance and check if it is an array value, very simmiler to parseLValue()
        then cheak if it is a funtion call, if it is call parseFuntionCall(). lastly see if the new current token is an assignment, if it is advance and call parseExpression(), else if there is an increment or decrement value advance

    void parseLParExpression()
        advance and look for a type and then check for a ')' afterwards if it is found call parseExpression(). if the type is not found call parseExpression() and find ')' else close the program.

    void parseFunctionCall()
        advance and so long as the current token isent a ')' call parseExpression() and look for a ',' if it is found advance. if the token is a ')' break out of the loop. and advance past the ')'
        
Phase 4
    new methods have to be added to Parser.java to implement type checking. and most methods have been changed to take into account types. I will only be listing notible changes.

        void typeError(String expected, String got)
            prints out a type error printing the expected type and what the function got.

        void typePrint(String type)
            prints the type that the statment got.

        String typecalc(String LHS, String RHS, String op)
            calculates the overall type and returns it based on the LHS, RHS and if there is any op.
            calls lhsnullops(), rhsnullops(), or duelOps() as needed based on what is null.

        String lhsnullops(String RHS, String ops)
            returns the new type based on operational logic if LHS is null

        String rhsNullops(String LHS, String ops)
            returns the new type based on operational logic if NHS is null
        
        String duelOps(String LHS, String RHS, String ops)
            returns the new type based on operational logic if neither LHS or RHS are null

        void dupLocalVars(String vars)
            checks if vars exists in local variable hashmap, and if it does it throws a type error

        void dupGlobalVars(String)
            same as dupLocalVars but checks the global hashmap

        void peramNumber(String name)
            throws an error with the name being used as more of a descripter 

        void dupfunc(String name)
            same as dupLocalVars but checks the function hashmap

        String typecheck(String var)
            returns the type of the given variable var, first checks local, global then function hash maps

        String threeExper(String LHS, String RHS, String THS)
            returns the type of the exprestion T ? N : N. a new function is needed becasue this is a turnerary experetion

        large changes to parseExprestion() and most functions that it can call so they return a type. it then checks and verifys all the types it got so type logic holds.
            

Phase 5:
    new code was added to parser to call the codeGen class to generate and write the code. most new things are in the codeGen class
        CodeGen.java

            BufferedWriter writer; // used to write to the .j file that it ceates
            String fileName;    //keeps track of the fileName to be used else where
            String methodVars;  //keeps track of the method variables during function call and defs
            int varCount = 0;   //tracks the number of variables
            int stackCount = 0; //tracks the stack limit
            HashMap<String, String> varTypes = new HashMap<String, String>();   //map for the variable name and types
            HashMap<String, Integer> varMap = new HashMap<String, Integer>();   //map for the variable name and number
            String buffer;  //where all the code is writen to before it is writen to file. mainly used for calulating stack limit.
            String uniqeMethods = "putstring getint putint putfloat getfloat putchar getchar";  //a string of the uniqeMethods so when a function call happens it can be found
            Parser parser2; //so the codegen can call the parser if it needs to

            public void start()
                writes the first thing in the file

            public void globalVar(String name, String type)
                writes a global variable

            public void localVar(String name, String type)
                writes a local variable

            String typeContracter(String type)
                converts the given type to an Upper case representation, ie int -> I

            void methodStart(String name, String type)
                writes the method def to the buffer

            void methodEnd()
                writes the end of a method to the buffer

            void varCall(String name)
                loads the given variable name

            void addToMethodVars(String type)
                adds the given type to methodVars

            String writeInt(String i)
                writes the int to the buffer taking into account size to do icontst_ or bipush or sipush

            void assignVar(String name,String type)
                assigns the given name to the type then duping storing and poping

            void generateInitMethod()
                writes the needed init method

            void mainStart()
                writes the main method for java

            String writeString(String str)
                writes the given string to the buffer

            void writemethodCall(String name, String returnType, ArrayList<String> args)
                writes the method call including the hard coded ones

            void writeReturn(String type)
                writes the return to the file

            String lowerTypeContracter(String type)
                similer to typeConstracter but returns a lower case

            void writeBuffer()
                writes the buffer to the file, taking into acount stack and locals and replaces them with the right number

            void closeWriter()
                colses the writer

            String writeChar(String i)
                writes the char to the buffer

            String writeFloat(String i)
                writes the float to the buffer

            void writeBinaryOperation(String type, String op,String varName)
                writes the binary op when needed for + or -, and =

            void writeUnaryOperation(String type, String op)
                writes unary ops to the buffer, including ++ and --

            void writeUniqeOp(String name)
                writes the hardcoded functions when the name matches

            void writeCast(String type, String type2)
                writes casts to the buffer depending on the two given types

            void writeArray(String name, String type)
                writes a new array and stores it in the varMap

            void getArray(String name, String type)
                gets the index inside the array and loads it.

Phase 6 additions
    I would have to redo how alot of the buffer stuff in order to get for loops to work becasue of incrementation they have. the incrementation part of it would need to be held inside of a side buffer to be added to the main buffer once the loop is complete. or its possible I reverse the incrementaion so I do the opisate then I would enter the loop and have incrementaion be one of the first things done so it would be equal to doing at the end but at the beginning
    
    i would add a newLabel function to CodeGen so a new label could be generated, should be farly simple to add. just need a counter for number of labels and concat that onto L and return that string for the label. 

    for parser I would need to add things for the parseFor, parseIf functions but shouldent be terrably difficult, when I see on if statment, create 2 new labels, label1, label2 and 3, print the label1,  parse the condition. which would be a little difficult to do, and have the goto have the created label1, concat the things inside the if statement and add label2 to the buffer and write the buffer. to add the else part to that, before label2 add a goto label3 parse the else block then write label3.

    for while loops it would be 3 labels, L1, L2 and L3. write L1, gen condition with goto L2. add goto L3, write L2, gen the code block and add goto L1 at end then write L3 outside of loop.
    natraly the spsifics arnt here but this is how I would do it if I had the time, (and desire) to complete it
    please don't grade it too harshly, I know this isent what you're looking for but I explained exactly what I would do


    
