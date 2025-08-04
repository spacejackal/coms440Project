
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;



public class Parser{
    Lexer lexer;
    ArrayList<Token> tokens;
    int currentTokenIndex;
    Token currentToken;
    BufferedWriter writer;
    BufferedWriter typeWriter;
    File outFile;
    File typeFile;
    String code;
    Node root;
    CodeGen codeGen;
    
    boolean isFunction = false;
    HashMap<String, String> globalvariable = new HashMap<>();
    HashMap<String, String> localvariable = new HashMap<>();
    HashMap<String, String> functionReturnType = new HashMap<>();
    HashMap<String, ArrayList<String>> function = new HashMap<>();
    String[] N = {"int", "float", "char","int[]", "float[]", "char[]"};
    String[] I = {"int","char","int[]","char[]"};
    String[] T = {"int", "float", "char", "void", "int[]", "float[]", "char[]"};
    String largeFunctionName = null;



    Parser(Lexer lexer){
        this.lexer = lexer;
        tokens = lexer.getTokenList();
        currentTokenIndex = 0;
        currentToken = tokens.get(currentTokenIndex);
        String temp = lexer.filename.substring(0, lexer.filename.indexOf("."));
        code = temp;
        String type = temp + ".type";
        temp = temp+".parser";
        try {
            typeFile = new File(type);
            typeWriter = new BufferedWriter(new FileWriter(type));
            outFile = new File(temp);
            writer = new BufferedWriter(new FileWriter(temp));
        } catch (Exception ex) {
        }
        
    }

    public void parse(){
        inichalMaping();
        //System.out.println("functions"+ function);

        while(currentTokenIndex < tokens.size()){
            if(isType(currentToken)){
                parseDeclaration();
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Syntax Error: Expected type at line " + currentToken.getLineNum());
                System.exit(0);
            }
        }
        
        try {
            //writer.write("File " + lexer.filename + " parsed successfully\n");
            writer.close();
            typeWriter.close();
        } catch (IOException ex) {
        }
    }

    boolean isType(Token token){
        if(token.getType() == 301 ){
            //System.out.println("found a type ");
            return true;
        }
        return false;
    }

    void parseDeclaration(){
        //System.out.println("found a declaration");
        String type = null;
        if (isType(currentToken)||currentToken.type == 401) {
            if(currentToken.type == 401){
                //type = currentToken.getAtribute();
                advance();
                if(isType(currentToken) != true){
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected identifier after type name");
                    System.exit(0);
                }
            }
            Token nextToken = tokens.get(currentTokenIndex + 1);
            if (nextToken != null && nextToken.type == 306) {
                Token nextNextToken = tokens.get(currentTokenIndex + 2);
                //codeGen.methodStart(currentToken.getAtribute() ,type);
                if (nextNextToken != null && nextNextToken.type == 40) {
                    parseFunctionDefinition();
                } else {
                    parseVariableDeclaration();
                }
            } else {
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected identifier after type name");
                System.exit(0);
            }
        } else {
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected type name");
            System.exit(0);
        }
        //codeGen.methodEnd();
    }
    
    void parseFunctionDefinition() {
        String type = currentToken.getAtribute();
        advance();
        isFunction = true;
        String functionName = null;
        String functionreturn =null;
        localvariable.clear();

        if(currentToken.getType() == 306){
            functionName = currentToken.getAtribute();
            codeGen.methodStart(functionName, type);
            dupfunc(functionName);
            largeFunctionName = functionName;
            functionreturn = tokens.get(currentTokenIndex - 1).getAtribute();
            functionReturnType.put(functionName, functionreturn);
            //System.out.println("found a function name " + currentToken.getAtribute());
            function.put(currentToken.getAtribute(), new ArrayList<String>());
            
            try {
                //System.out.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "function "  +currentToken.getAtribute());
                writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "function "  +currentToken.getAtribute()+"\n");
            } catch (IOException ex) {
            }
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected identifier after type name");
            System.exit(0);
        }
        advance();

        // Consume the '('
        if(currentToken.getType() == 40){
            advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected '(' after function name");
            System.exit(0);
        }

        // Parse parameters
        parseParameters(functionName);

        //System.out.println("found a parameter " + functionName + " with perameter type " + functionReturnType.get(functionName));
        //System.out.println("with arguments " + function.get(functionName));

        // Consume the ')'
        if(currentToken.getType() == 41){
           advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected ')' after parameters in function definition");
            System.exit(0); 
        }
        if(currentToken.getType() == 123){
            parseBlock();
            codeGen.methodEnd();
            codeGen.writeBuffer();
        }else if(currentToken.getType() == 59){
            advance();
        }
        
        localvariable.clear();
        isFunction = false;
        largeFunctionName = null;
    }

    void parseVariableDeclaration() {
        //System.out.print("found a variable declaration " + currentToken.getAtribute());
        // Consume the type
        String name = null;
        String type = currentToken.getAtribute();
        if(type.equals("void")){
            typeError("not void", "void");
        }
        if(currentToken.type == 301){
            advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected identifier after type name");
            System.exit(0);
        }
        //System.out.print(currentToken.getAtribute());

        // Consume the identifier
        while(currentToken.type == 306){
            name = currentToken.getAtribute();
            advance();

            if (currentToken.type == 91) { // is an array
                type = type + "[]";
                advance();
                parseExpression();
                codeGen.writeArray(name, type);
                if (currentToken.type == 93) { // ']'
                    advance();
                } else {
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected ']' after literal value in variable declaration");
                    System.exit(0);
                }
                
            }
            try {
                if(isFunction){
                    //System.out.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "local variable "  +tokens.get(currentTokenIndex).getAtribute());
                    writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "local variable "  +name + "\n");
                    dupLocalvars(name);
                    localvariable.put(name, type);
                    
                }else{
                //System.out.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "global variable "  +tokens.get(currentTokenIndex).getAtribute() );
                writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "global variable "  +name+"\n");
                dupGlobalvars(name);
                globalvariable.put(name, type);
                }
            } catch (IOException ex) {
            }

            if(currentToken.type == 61){
                advance();
                parseExpression();
            }

            if(currentToken.type == 44){
                advance();
                if(currentToken.type == 59) { 
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println(", is not allowed at the end of variable declaration");
                    System.exit(0);
            }
                
            }else if(currentToken.type == 59 || currentToken.type == 61){
                
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ',' after identifiers in variable declaration");
                System.exit(0);
            }
            if(currentToken.type == 44) { 
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ',' after identifiers in variable declaration");
                System.exit(0);
            }
        }
        
        // Check for optional initialization
        if (currentToken.type == 61) { // '='
            advance();
            parseExpression();
        }

        // Consume the ';'
        if (currentToken.type == 59) { // ';'
            advance();
        } else {
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected ';' at the end of variable declaration");
            System.exit(0);
        }
    }

    void parseParameters(String functionName) {
        String type = null;
        while (currentToken.type != 41) { // ')'
            if (isType(currentToken) || currentToken.type == 401) {
                type = currentToken.getAtribute();
                Token nextishToken = tokens.get(currentTokenIndex + 2);
                codeGen.addToMethodVars(type);
                if(nextishToken.getAtribute().equals("[")){
                    type = type + "[]";
                }
                function.get(functionName).add(type);
                
                advance();
                if(currentToken.type == 401){
                    advance();
                    //type = currentToken.getAtribute();
                    if(isType(currentToken) != true){
                        System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                        System.err.println("Expected identifier after type");
                        System.exit(0);
                    }
                }

                if (currentToken.type == 306) { // Identifier
                    dupLocalvars(currentToken.getAtribute());
                    localvariable.put(currentToken.getAtribute(), type);
                    try {
                        writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": parameter " +  currentToken.getAtribute()+"\n");
                        //System.out.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": perameter " +  currentToken.getAtribute());
                    } catch (Exception e) {
                    }
                    //System.out.println("found a parameter " + currentToken.getAtribute());
                    parseLValue();
                    //advance();
                } else {
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected identifier in parameter list");
                    System.exit(0);
                }

                if (currentToken.type == 44) { // ','
                    advance();
                    if (currentToken.type == 41) { // 
                        System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                        System.err.println(") is not allowed at the end of parameter list");
                        System.exit(0);
                    }
                } else if (currentToken.type != 41) { // ')'
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected ',' or ')' in parameter list");
                    System.exit(0);
               }
            } else {
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected type in parameter list");
                System.exit(0);
            }
        }
    }

    void parseBlock() {
        
        if (currentToken.type == 123) { // '{'
            advance();

            while (currentToken.type != 125) { // '}'
                parseStatement();
                //try {
                //    writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": perameter " +  currentToken.getAtribute()+ "\n");
                //    System.err.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": perameter " +  currentToken.getAtribute());
                //} catch (Exception e) {
                //}
            }

            // Consume the '}'
            advance();
        } else {
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected '{' at the beginning of block");
            System.exit(0);
        }
        
    }

    void parseStatement() {
       // System.out.println("found a statement "+ currentToken.getAtribute());
       String type = null;
       Node node = new Node();
        if (isType(currentToken)) {
            parseDeclaration();
        }else if(currentToken.type == 59){
            advance();
        }else if("break".equals(currentToken.getAtribute()) || "continue".equals(currentToken.getAtribute())){
            parseBreak();
        }else if("return".equals(currentToken.getAtribute())){
            parseReturn();
        }else if("if".equals(currentToken.getAtribute())){
            parseIf();
        }else if("while".equals(currentToken.getAtribute())){
            parseWhile();
        }else if("for".equals(currentToken.getAtribute())){
            parseFor();
        }else if("do".equals(currentToken.getAtribute())){
            parseDo();
        }else {
            type = parseExpression();
            //type = node.type;
            if (currentToken.type == 59) { // ';'
                if(type != null){
                    typePrint(type);
                }
                advance();
            } else {
                System.err.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ';' at the end of statement");
                System.exit(0);
            }
            
        }
        //codeGen.writeBuffer();

    }

    String parseExpression() {
        Node node = new Node();
        String type = null;
        String LHS = null;
        String RHS = null;
        String op = null;
        if(currentToken.type == 306){ //is an identifier
            //System.out.println(localvariable);
            //System.out.println("found an identifier " + currentToken.getAtribute() + " on line " + currentToken.getLineNum());
            LHS = typecheck(currentToken.getAtribute());
            LHS = localvariable.get(currentToken.getAtribute());

            Token nexToken = tokens.get(currentTokenIndex + 1);
            if(nexToken.getAtribute().equals("[")){
                LHS = LHS.replace("[]", "");
            }
            //System.out.println("found an identifier " + currentToken.getAtribute() + " on line " + currentToken.getLineNum());
            LHS = parseIdentifier(); 

            codeGen.varCall(currentToken.getAtribute());

        }else if (currentToken.type == 302 || currentToken.type == 303 || currentToken.type == 304 || currentToken.type == 305) { // is of type literal
            if(currentToken.type == 302){
                LHS = "char";
                node.code = codeGen.writeChar(currentToken.getAtribute());
            }else if(currentToken.type == 303){
                LHS = "int";
                node.code = codeGen.writeInt(currentToken.getAtribute());
            }else if(currentToken.type == 304){
                LHS = "float";
                node.code = codeGen.writeFloat(currentToken.getAtribute());
            } else if(currentToken.type == 305){

                LHS = "char[]";
                node.code = codeGen.writeString(currentToken.getAtribute());
            } 
            
            advance();
        }else if (currentToken.type == 355 || currentToken.type == 356) { // is an increment or decrement
            //System.out.println("found an increment or decrement " + currentToken.getAtribute());
            op = currentToken.getAtribute();
            advance();
            LHS = parseLValue();
            codeGen.writeUnaryOperation(LHS, op);
            
        }else if(currentToken.type == 40){ //
            //System.out.println("found a '(' " + currentToken.getAtribute());
            LHS = parseLParExpression();


        }else if(isUnary(currentToken)){
            //System.out.println("found a unary operation " + currentToken.getAtribute());
            if(currentToken.getAtribute().equals("?")){

            }
            op = currentToken.getAtribute();
            advance();
            RHS = parseExpression();
            type = typecalc(LHS, RHS, op);
            codeGen.writeUnaryOperation(type, op);
        }else if (currentToken.type == 93) { // is an identifier
            advance();
            
        }
        else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected expression ");
            System.exit(0);
        }
        if(isBinary(currentToken)){
            op = currentToken.getAtribute();
            //System.out.println("found a binary operation " + currentToken.getAtribute());
            advance();
            RHS = parseExpression();
            codeGen.writeBinaryOperation(LHS , op , tokens.get(currentTokenIndex - 1).getAtribute());
        }else if(currentToken.type == 63){
            String THS = null;
            advance();
            RHS = parseExpression();
            if(currentToken.type == 58){
                advance();
                THS = parseExpression();
                type = threeExper(LHS, RHS, THS);

            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ':' in ternary expression");
                System.exit(0);
            }
        }
        //currentTokenIndex++;
        //currentToken = tokens.get(currentTokenIndex);
        if(LHS != null && RHS != null && op == null && type == null){
            if(LHS.equals(RHS)){
                type = LHS;
            }else if(LHS.equals("int") && RHS.equals("float")){
                type = "float";
            }else if(LHS.equals("float") && RHS.equals("int")){
                type = "float";
            }else if(LHS.equals("char") && RHS.equals("string")){
                type = "string";
            }else if(LHS.equals("string") && RHS.equals("char")){
                type = "string";
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Type Error: Expected same type in expression");
                System.exit(0);
            }
        }else if(LHS != null && RHS == null && op == null){
            type = LHS;
            //System.out.println("LHS " + LHS + " RHS " + RHS + " op " + op+ " type " + type);
        } else if(LHS == null && RHS != null && op == null){
            type = RHS;
        }
        if(op != null){
            type = typecalc(LHS, RHS, op);
        }
        //node.type = type;
        return type;
    }

    boolean isAssignment(Token token){
        if(token.getType() == 61 || token.getType() == 361 || token.getType() == 362 || token.getType() == 363 || token.getType() == 364){
            return true;
        }
        return false;
    }

    boolean isBinary(Token token){
        if(token.getType() >= 351 && token.getType() <= 354 || token.getType() == 43 || token.getType() == 42 || token.getType() == 45 || token.getType() == 47|| token.getType() == 37 ||token.getType()==38||token.getType()==124||token.getType()==358||token.getType()==357 ||token.getType() == 60 || token.getType() == 62){
            return true;
        }
        return false;
    }

    boolean isUnary(Token token){
        if( token.getType() == 45 || token.getType() == 33 || token.getType() == 126){
            return true;
        }
        return false;
    }

    void parseBreak(){
        advance();
        if(currentToken.getType() == 59){
            advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected ';' at the end of break or continue statement");
            System.exit(0);
        }
        //try {
        //    System.out.println("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "break / continue");
        //    writer.write("File " + lexer.filename + " Line "+ currentToken.getLineNum() +": " +  "break / continue");
        //} catch (IOException ex) {
        //}
    }

    void parseReturn(){
        String type = null;
        advance();
        if(currentToken.getType() != 59){
            type = parseExpression();
            codeGen.writeReturn(type);
        }
        if(currentToken.getType() == 59){
            advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected ';' at the end of return statement");
            System.exit(0);
        }
        if(functionReturnType.containsKey(largeFunctionName)){
            String functionType = functionReturnType.get(largeFunctionName);
            if(type != null && !type.equals(functionType)){
                typeError(functionType, type);
            }else if(type == null && functionType =="void"){
                typeError(functionType, "void");
            }
        }
    }

    void parseIf(){
        advance();
        if(currentToken.getType() == 40){
            advance();
            parseExpression();
            if(currentToken.getType() == 41){
                advance();
                if(currentToken.getType() == 123){
                    //advance();
                    parseBlock();
                }else{
                    parseStatement();
                }
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ')' after expression in if statement");
                System.exit(0);
            }
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected '(' after if statement");
            System.exit(0);
        }

        if(currentToken.getType() == 407){
            advance();
            if(currentToken.getType() == 123){
                //advance();
                parseBlock();
            }else{
                parseStatement();
            }
        }

    }

    void parseFor(){
        advance();
        if(currentToken.getType() == 40){
            advance();
            if(currentToken.getType() != 59){
                parseExpression();
            }
            if(currentToken.getType() == 59){
                advance();
                if(currentToken.getType() != 59){
                    parseExpression();
                }
                if(currentToken.getType() == 59){
                    advance();
                    if(currentToken.getType() != 41){
                        parseExpression();
                    }
                    if(currentToken.getType() == 41){
                        advance();
                    
                        if(currentToken.getType() == 123){
                            //advance();
                            parseBlock();
                        }else{
                            //advance();
                            parseStatement();
                            
                        }
                    }
                    else{
                        System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                        System.err.println("Expected ')' after expression in for statement");
                        System.exit(0);
                        
                    }
                }else{
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected ';' after expression in for statement");
                    System.exit(0);
                }
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ';' after expression in for statement");
                System.exit(0);
            }
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected '(' after for statement");
            System.exit(0);
        }
    }

    void parseWhile(){
        advance();
        if(currentToken.getType() == 40){
            advance();
            parseExpression();
            if(currentToken.getType() == 41){
                advance();
                if(currentToken.getType() == 123){
                    advance();
                    parseBlock();
                }else{
                    parseStatement();
                }
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ')' after expression in while statement");
                System.exit(0);
            }
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected '(' after while statement");
            System.exit(0);
        }
    }

    void advance(){
        currentTokenIndex++;
        if(currentTokenIndex >= tokens.size()){
            return;
        } else {
        currentToken = tokens.get(currentTokenIndex);
        }
    }

    void parseDo(){
        advance();
        if(currentToken.getType() != 123){
            advance();
            parseStatement();
        }else{
            parseBlock();
        }
        if(currentToken.getAtribute().equals("while")){
            parseWhile();
        }
    }

    String parseLValue(){
        String type = null;
        String var = null;
        if(currentToken.getType() == 306){
                type = typecheck(currentToken.getAtribute());
                advance();
            
            if(currentToken.getType() == 91){
                advance();
                if(currentToken.getType() != 93)
                    var = parseExpression();
                if(currentToken.getType() == 93){
                    advance();
                }else{
                    System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                    System.err.println("Expected ']' in lvalue");
                    System.exit(0);
                }
            }
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected identifier in lvalue");
            System.exit(0);
        }
        if(var != null && !var.equals("int")){
            typeError("int", var);
        }
        return type;
    }
    
    String parseIdentifier(){
        boolean isArray = false;
        String type = null;
        String name = currentToken.getAtribute();
        codeGen.varCall(currentToken.getAtribute());
        advance();
        if(currentToken.type == 91){// is an array
            advance();
            type = parseExpression();
            codeGen.getArray2(name, type);
            isArray = true;
            //codeGen.writeArray(type, currentToken.getAtribute());
            if(!type.equals("int")){
                typeError("int", type);
            }
            if(currentToken.type == 93){
                advance();
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ']' in expression");
                System.exit(0);
            }
        }
        if(currentToken.type == 40){ // is a function call
            type = parseFunctionCall();
        }
        if(isAssignment(currentToken)){
            //System.out.println("found an assignment " + currentToken.getAtribute());
            advance();
            String t = tokens.get(currentTokenIndex - 2).getAtribute();
           type = parseExpression();
           codeGen.assignVar(name, type,isArray);
           isArray = false;
            
            //if(isArray){
            //codeGen.getArray(name, type);
            //}else{
            //    codeGen.assignVar(name, type);
            //}
            //codeGen.writeAssignment(type, currentToken.getAtribute());
           //codeGen.assignVar(t,type);
        }else if(currentToken.type == 355 || currentToken.type == 356){ // is an increment or decrement
            //System.out.println("found an increment or decrement " + currentToken.getAtribute());
            advance();
            
        }
        return type;
    }

    String parseLParExpression(){
        String type = null;
        String type2 = null;
        advance();
        if(currentToken.type == 301){
            //System.out.println("found an type " + currentToken.getAtribute());
            type = currentToken.getAtribute();
            advance();
            if(currentToken.type == 41){
                advance();
                type2 = parseExpression();
                codeGen.writeCast(type, type2);
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ')' after Type");
                System.exit(0);
            }
        }else{
            type = parseExpression();
            if(currentToken.type == 41){
                advance();
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ')' after expression");
                System.exit(0);
            }
        }
        return type;
    }

    String parseFunctionCall(){
        Token functionName = tokens.get(currentTokenIndex - 1);
        int paramNum = function.get(functionName.getAtribute()).size();
        
        if(function.containsKey(functionName.getAtribute())){
            //System.out.println("found a function call " + currentToken.getAtribute());
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Function not defined");
            System.exit(0);
        }
        String typeneeded = functionReturnType.get(functionName.getAtribute());
        String neededparamType = null;
        String foundparamType = null;
        int i = 0;
        advance();
        while(currentToken.type != 41){
            neededparamType = function.get(functionName.getAtribute()).get(i);
            foundparamType = parseExpression();
            i++;
            //System.out.println(foundparamType);
            if(foundparamType != null){
                //System.out.println("type needed " +neededparamType + " type found " + foundparamType);
                if(neededparamType.equals(foundparamType)){
                    //System.out.println("found a match " + typefound);
                }else{
                    typeError(neededparamType, foundparamType);
                }
                
            }
                //System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            if(currentToken.type == 44 && currentToken.type != 41){
                advance();
            }else if(currentToken.type == 41){
                break;
            }else{
                System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
                System.err.println("Expected ',' in function call");
                System.exit(0);
            }
            //i++;
            if(i > paramNum){
                peramNumber("To many");
            }
        }if(currentToken.type == 41){
            advance();
        }else{
            System.err.println("Parser Error at: file " + lexer.filename + " Line "+ currentToken.getLineNum() +": " + "lexeme " + currentToken.getAtribute());
            System.err.println("Expected ')' in expression");
            System.exit(0);
        }
        if(i < paramNum){
            peramNumber("not enough");
        }
        //typePrint(typeneeded);
        codeGen.writemethodCall(functionName.getAtribute(), functionReturnType.get(functionName), function.get(functionName.getAtribute()));
        return functionReturnType.get(functionName.getAtribute());
    }

    void typeError(String expected, String found){
        System.err.println("Type checking error in file " + lexer.filename + " line "+ currentToken.getLineNum());
        System.err.println("Type Error: Expected type name " + expected + " but found " + found);
        System.exit(0);
    }

    void typePrint(String type){
        if(type.equals("string")){
            type = "char[]";
        }
        try {
            typeWriter.write("File " + lexer.filename + " Line "+ (currentToken.getLineNum()) +": " + "expression has type " +  type  + "\n");
        } catch (IOException ex) {
        }
    }

    String typecalc(String LHS, String RHS, String op){
        String type = null;
        if(LHS == null){
            type = lhsNullops(RHS, op);
        }else if(RHS == null){
            type = rhsNullops(LHS, op);
        }else{
            type =duelOps(LHS, RHS, op);
        }

        return type;
    }

    String lhsNullops(String RHS, String ops){
        String type = null;
        if(ops.equals("~")){
            if(Arrays.asList(I).contains(RHS)){
                type = RHS;
            }else{
                typeError("int or char", RHS);
            }
        }else if(ops.equals("-")){
            if(Arrays.asList(N).contains(RHS)){
                type = RHS;
            }else{
                typeError("int, float or char", RHS);
            }
        }else if(ops.equals("!")){
            if(Arrays.asList(N).contains(RHS)){
                type = "char";
            }else{
                typeError("int, float or char", RHS);
            }
        }else if(ops.equals("(char)")){
            if(Arrays.asList(N).contains(RHS)){
                type = "char";
            }else{
                typeError("char", RHS);
            }
        }else if(ops.equals("(int)")){
            if(Arrays.asList(N).contains(RHS)){
                type = "int";
            }else{
                typeError("int", RHS);
            }
        }
        else if(ops.equals("(float)")){
            if(Arrays.asList(N).contains(RHS)){
                type = "float";
            }else{
                typeError("float", RHS);
            }
        }else if(ops.equals("++") || ops.equals("--")){
            if(Arrays.asList(N).contains(RHS)){
                type = RHS;
            }else{
                typeError("int, float, or char", RHS);
            }
        }
        return type;
    }

    String rhsNullops(String LHS, String ops){
        String type = null;

        if(ops.equals("++") || ops.equals("--")){
            if(Arrays.asList(N).contains(LHS)){
                type = LHS;
            }else{
                typeError("int, float, or char", LHS);
            }
        }else{
            type = LHS;
        }
       
        return type;
    }

    String duelOps(String LHS, String RHS, String ops){
        String type = null;
        if(!LHS.equals(RHS)){
            typeError(LHS, RHS);
        }
        if(ops.equals("%") || ops.equals("&") || ops.equals("|")){
            if(Arrays.asList(I).contains(LHS) && Arrays.asList(I).contains(RHS)){
                type = "int";
            }else{
                typeError("int, char", LHS + " and " + RHS);
            }
        }else if (ops.equals("+") || ops.equals("-") || ops.equals("*") || ops.equals("/")){
            //System.out.println("Found a plus op with types " + LHS + " and " + RHS);
            if(Arrays.asList(N).contains(LHS) && Arrays.asList(N).contains(RHS)){
                type = LHS;
            }else{
                typeError("int, float, or char", LHS + " and " + RHS);
            }
        }else if(ops.equals("==") || ops.equals("!=") || ops.equals("<") || ops.equals("<=") || ops.equals(">") || ops.equals(">=")){
            if(Arrays.asList(N).contains(LHS) && Arrays.asList(N).contains(RHS)){
                type = "char";
            }else{
                typeError("int, float, or char", LHS + " and " + RHS);
            }
        }else if(ops.equals("+=") || ops.equals("-=") || ops.equals("*=") || ops.equals("/=")){
            if(Arrays.asList(N).contains(LHS) && Arrays.asList(N).contains(RHS)){
                type = LHS;
            }else{
                typeError("int, float, or char", LHS + " and " + RHS);
            }
        } else if(ops.equals("=")){
            if(Arrays.asList(T).contains(LHS) && Arrays.asList(T).contains(RHS)){
                type = LHS;
            }else{
                typeError("int, float, char or string", LHS + " and " + RHS);
            }
        }

        return type;
    }

    void dupLocalvars(String var){
        if(localvariable.containsKey(var)){
            System.err.println("type error in file " + lexer.filename + " Line "+ currentToken.getLineNum());
            System.err.println("Duplicate variable declaration: " + var);
            System.exit(0);
        }
    }

    void dupGlobalvars(String var){
        if(globalvariable.containsKey(var)){
            System.err.println("Type cheaking error in file " + lexer.filename + " Line "+ currentToken.getLineNum());
            System.err.println("Duplicate variable declaration: " + var);
            System.exit(0);
        }
    }

    void peramNumber(String name){
        System.err.println("Type checking error in file " + lexer.filename + " line "+ currentToken.getLineNum());
        System.err.println(name +" parameters in function call");
        System.exit(0);
    }

    void dupfunc(String name){
        if(function.containsKey(name)){
            System.err.println("Type checking error in file " + lexer.filename + " Line "+ currentToken.getLineNum());
            System.err.println("Duplicate function declaration: " + name);
            System.exit(0);
        }
    }

    String typecheck(String var){
        String type = null;
        if(localvariable.containsKey(var)){
            type = localvariable.get(var);
        }else if(globalvariable.containsKey(var)){
            type = globalvariable.get(var);
        }else if(functionReturnType.containsKey(var)){
            type = functionReturnType.get(var);
            //System.out.println("got a function "+ var +" return type " + type);
        }else{
            System.err.println("Type checking error in file " + lexer.filename + " line "+ currentToken.getLineNum());
            System.err.println("Identifier not declared: " + var);
            System.exit(0);
        }
        //if(type.contains("[]")){
        //    type = type.replace("[]", "");
        //}
        return type;
    }

    String threeExper(String LHS, String RHS, String THS){
        String type = null;
        
        if(Arrays.asList(N).contains(LHS) && Arrays.asList(T).contains(RHS) && Arrays.asList(T).contains(THS)){
            if(RHS.equals(THS)){
                type = RHS;
            }else{
                typeError(RHS, THS);
            }

        }else{
            typeError("int, float, char or string", LHS + " and " + RHS + " and " + THS);
        }
        return type;
    }

    void inichalMaping() {
        ArrayList<String> temp1 = new ArrayList<>();
        temp1.add("int");
        ArrayList<String> temp2 = new ArrayList<>();
        temp2.add("float");
        ArrayList<String> temp3 = new ArrayList<>();
        temp3.add("char[]");
        
        function.put("putint", temp1);
        function.put("putfloat", temp2);
        function.put("putchar", temp1);
        function.put("putstring", temp3);
        //temp.clear();
        //temp.add("void");
        function.put("getint", new ArrayList<>());
        
        function.put("getfloat", new ArrayList<>());
        function.put("getchar", new ArrayList<>());
        function.put("getstring", new ArrayList<>());
        functionReturnType.put("putint", "void");
        functionReturnType.put("putfloat", "void");
        functionReturnType.put("putchar", "int");
        functionReturnType.put("putstring", "void");
        functionReturnType.put("getint", "int");
        functionReturnType.put("getfloat", "float");
        functionReturnType.put("getchar", "int");
        functionReturnType.put("getstring", "char[]");
    }

}
