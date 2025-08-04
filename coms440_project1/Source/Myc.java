
import java.io.FileNotFoundException;



/**
 *
 * @author Jacob Leary
 * @class  Coms 4400
 */


public class Myc {

    @SuppressWarnings("UnnecessaryReturnStatement")
    public static void main(String[] args){
        if(args.length <= 0){
            noArgCall();
            return;
        }
        else if(args[0].equals("-0")){
            autherInfo();
        }else if(args[0].equals("-1")){
            lex(args[1]);
        }else if(args[0].equals("-2")){
            parse(args[1]);
        } else if(args[0].equals("-3")){
            typeCheck(args[1]);
        }else if(args[0].equals("-4")){
            codeGen(args[1]);
        }else if(args[0].equals("-5")){
            codeGen(args[1]);
        }
    
    }
    static void autherInfo(){
        System.err.println("My own C compiler for COMS 4400, Spring");
        System.err.println("Written by Mr.Leary (jackal@iastate.edu)");
        System.err.println("Version 1.3, released 28 March, 2025");
    }
    static void noArgCall(){
        System.err.println("\nValide modes:");
        System.err.println("             -0: version information only");
        System.err.println("             -1: run the lexer on a given file");
        System.err.println("             -2: run the parser on a given file");
        System.err.println("             -3: run the type checker on a given file");
        System.err.println("             -4: run the code generator on a given file");
    }

    static void lex(String file){
        Lexer lexer = null;
        try {
            lexer = new Lexer(file);
        } catch (FileNotFoundException ex) {
        }
        lexer.normLex();

    }

    static void parse(String file){
        Parser parser = null;
        Lexer lexer = null;
        try {
            lexer = new Lexer(file);
        } catch (FileNotFoundException ex) {
        }
        
        lexer.normLex();
        parser = new Parser(lexer);
        parser.parse();
        
    }

    static void typeCheck(String file){
        Parser parser = null;
        Lexer lexer = null;
        try {
            lexer = new Lexer(file);
        } catch (FileNotFoundException ex) {
        }
        
        lexer.normLex();
        parser = new Parser(lexer);
        parser.parse();
    }

    private static void codeGen(String file) {
        Parser parser = null;
        Lexer lexer = null; 
        CodeGen codeGen = null;
        try {
            lexer = new Lexer(file);
        } catch (FileNotFoundException ex) {
        }
        
        lexer.normLex();
        parser = new Parser(lexer);
        codeGen = new CodeGen(file);
        parser.codeGen = codeGen;
        codeGen.parser2 = parser;
        parser.parse();
        //System.out.println("return types: " + parser.functionReturnType);
        codeGen.generateInitMethod();
        codeGen.mainStart();
        codeGen.closeWriter();

        
    }

}
