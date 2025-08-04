import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;


public class Lexer {
    Token current;
    ArrayList<Token> tokenList = new ArrayList<Token>();

    File infile;
    BufferedWriter writer;
    File outFile;

    int lineNum;
    boolean isQuote;
    String filename;

    HashMap keywords = new HashMap();
    HashMap duelmap = new HashMap();

    String[] keys = {"const", "struct", "for", "while", "do", "if", "else", "break", "continue", "return", "switch", "case", "default"};
    String[] eqlOpsKeys={"==","!=",">=","<=","++","--", "||", "&&", "-=" , "+=", "*=","/="};
    String[] types= {"int","char","void","float" };

    Lexer(String fileName) throws FileNotFoundException{
        current = new Token();
        this.filename = fileName;
        lineNum = 1;
        infile = new File(filename);
        fillMap();
        String temp = fileName.substring(0, fileName.indexOf("."));
        temp = temp+".lexer";
        try {
            outFile = new File(temp);
            writer = new BufferedWriter(new FileWriter(temp));
        } catch (Exception ex) {
        }
    }
    
    void setCurrent(Token current) {
        this.current = current;
    }

    ArrayList<Token> getTokenList(){
        return tokenList;
    }

    Token getCurrent(){
        return current;
    }

    void setLineNum(int lineNum){
        this.lineNum = lineNum;
    }
    
    int getLineNum(){
        return lineNum;
    }

    void setFilename(String filename){
        this.filename = filename;
    }

    String getFinename(){
        return filename;
    }

    
    void printToken(Token token){
        tokenList.add(token);
        try {
            writer.write("File " + filename + " Line "+ token.lineNum + " Token "+ token.getType() + " Text " + token.atribute + "\n");
        } catch (IOException ex) {
        }
        //System.out.println("File " + filename + " line "+ token.lineNum + " Token "+ token.getType() + " Text " + token.atribute);
    }

    void fillMap(){
        int counter = 0;
        for(int i = 401; i<414;i++){
            keywords.put(keys[counter], i);
            counter++;
        }
        counter = 0;
        for(int k =351; k<=358;k++ ){
            duelmap.put(eqlOpsKeys[counter], k);
            counter++;
        }
        duelmap.put("+=", 361);
        duelmap.put("-=", 362);
        duelmap.put("*=", 363);
        duelmap.put("/=", 364);

    }

    void normLex(){
        String line;
        int pos = 0;
        boolean isComment = false;
        boolean isQuote = false;
        
        try {
            Scanner lineScanner = new Scanner(infile);
            while(lineScanner.hasNextLine()){
                isQuote = false;
                line = lineScanner.nextLine();
                line = line.concat(" ");

                while(pos < line.length()-1 && line.length()> 0){

                    if(isSingle((int) line.charAt(pos))){
                        setToken(line.charAt(pos));
                        printToken(current);
                    }else if( isLetter(line.charAt(pos)) ){
                        while(isLetter(line.charAt(pos)) && pos <= line.length()-1 ||isNumber(line.charAt(pos)) &&pos <= line.length()-1){
                            current.concatAtr(line.charAt(pos));
                            pos ++;
                        }
                        current.setType(306);
                        current.setLineNum(lineNum);
                        if(isKeyword(current)){
                            int typ = (int)keywords.get(current.getAtribute());
                            current.setType(typ);
                        }
                        if(isType(current)){
                            current.setType(301);
                        }
                        if(current.getAtribute().length() > 48){
                            throw new Exception("identifier too long Error");
                        }
                        printToken(current);
                        pos --;

                    }else if(isNumber(line.charAt(pos))){
                        current.setType(303);
                        current.setLineNum(lineNum);
                        while( pos <= line.length() -1){
                            if(isNumber(line.charAt(pos))){
                                current.concatAtr(line.charAt(pos));
                                pos++;
                            }
                            else if(line.charAt(pos) == 69){
                                current.setType(304);
                                current.concatAtr(line.charAt(pos));
                                pos++;
                                while(isNumber(line.charAt(pos)) && pos != line.length()-1){
                                    current.concatAtr(line.charAt(pos));
                                    pos++;
                                }
                            }else if(line.charAt(pos) == 46){
                                current.setType(304);
                                current.concatAtr(line.charAt(pos));
                                pos++;
                                while(isNumber(line.charAt(pos)) && pos != line.length()-1){
                                    current.concatAtr(line.charAt(pos));
                                    pos++;
                                }
                                break;
                            }else{
                                break;
                            }
                        }
                        
                        if(current.getAtribute().length() > 48){
                            throw new Exception("Number too long Error");
                        }

                        current.setLineNum(lineNum);
                        printToken(current);
                        pos--;

                    } else if(isDuelOps(line.charAt(pos))){
                        setToken(line.charAt(pos));
                        String temp= String.valueOf(line.charAt(pos));
                        pos ++;
                        if(pos != line.length()){
                            temp += String.valueOf(line.charAt(pos));
                        }
                        if(isDuel(temp)){
                            current.concatAtr(line.charAt(pos));
                            int typ = (int)duelmap.get(current.getAtribute());
                            current.setType(typ);
                        }else if(temp.equals("//")){                   
                            pos = line.length();
                            current = new Token();
                            continue;
                        }else if(temp.equals("/*")){
                            isComment = true;
                            while(lineScanner.hasNextLine()){
                                if(line.contains("*/")){
                                    pos = line.indexOf("*/")+2;
                                    break;
                                }else{
                                    lineNum ++;
                                    line = lineScanner.nextLine();
                                    line= line.concat(" ");
                                    pos = 0;
                                    
                                }
                            }
                            current = new Token();
                            isComment = false;
                            continue;
                        }
                        else{
                            pos --;
                        }
                        if(current.getLineNum() != 0){
                            printToken(current); // print the token if it has a line number and type set.
                        }

                    }else if(line.charAt(pos) == 34 ){
                        current.concatAtr(line.charAt(pos));
                        pos++;
                        isQuote = true;
                        while( isQuote && pos <= line.length()){
                            while(pos <= line.length() && isQuote){
                                current.concatAtr(line.charAt(pos));
                                if(line.charAt(pos) == 34){
                                    isQuote = false;
                                    
                                }
                                pos++;
                                
                            }
                            if(pos == line.length()){
                                lineNum++;
                                line = lineScanner.next();
                                line = line.concat(" ");
                                pos = 0;
                            }
                        }

                        current.setLineNum(lineNum);
                        current.setType(305);
                        isQuote = false;
                        printToken(current);
                        pos--;
                        //pos++;
                        //current = new Token();
                    }else if(line.charAt(pos) == 39){
                        current.concatAtr(line.charAt(pos));
                        pos++;
                        current.concatAtr(line.charAt(pos));
                        pos++;
                        if(line.charAt(pos) == 39){
                            current.concatAtr(line.charAt(pos));
                            

                        }else{
                            throw new Exception("Invalid Char");
                        }
                        current.setLineNum(lineNum);
                        current.setType(302);
                        printToken(current);
                    }
                    pos ++;
                    current = new Token();
                }
                pos = 0;
                lineNum++;
                current = new Token();
                

            }
            writer.close();

        } catch (Exception ex) {
            System.err.println("Lexer error in file " + filename + " on line " + lineNum + " at lexeme " + current.getAtribute());
            System.err.println(ex);
            outFile.delete();
        }
        
    }

    boolean isNumber(int tok){
        return((tok >= 48 && tok <= 57));
    }

    boolean isSingle(int tok){
        return((tok == 37 || tok == 40 || tok == 41||tok == 44 ||tok == 46|| tok == 58 || tok == 59 || tok ==63 || tok == 91 || tok == 93 ||tok == 123 || tok == 125 || tok == 126));
    }

    boolean isDuelOps(int tok){
        return((tok == 33 || tok ==38 || tok == 42 || tok == 43 || tok ==45 ||tok == 47 ||tok == 60 || tok == 61 || tok == 62 || tok == 124));
    }
    boolean isLetter(int tok){
        return(tok >= 97 && tok <=122 || tok >= 65 && tok <=90 || tok == 95);
    }

    void setToken(int tok){
        current.concatAtr((char)tok);
        current.setLineNum(lineNum);
        current.setType(tok);
    }

    boolean isKeyword(Token tok){
        return (keywords.containsKey(tok.getAtribute()));
    }
    boolean isDuel(String tok){
        return (duelmap.containsKey(tok));
    }
    boolean isType(Token tok){
        for(int i = 0; i<4; i++){
            if(tok.atribute.equals(types[i])){
                return true;
            }
        }
        return false;
    }
    
}
