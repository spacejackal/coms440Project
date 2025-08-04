
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * publishing phaze 5
 * @author Jacob
 */
public class CodeGen {
    BufferedWriter writer;
    String fileName;
    String methodVars;
    int varCount = 0;
    int stackCount = 0;
    HashMap<String, String> varTypes = new HashMap<String, String>();
    HashMap<String, Integer> varMap = new HashMap<String, Integer>();
    String buffer;
    String uniqeMethods = "putstring getint putint putfloat getfloat putchar getchar";
    Parser parser2;

    public CodeGen(String fileName) {
        this.fileName = fileName;
        String temp = fileName.substring(0, fileName.indexOf("."));
        temp += ".j";
        try {
            writer = new BufferedWriter(new FileWriter(temp));
        } catch (Exception ex) {
        }
        this.fileName = fileName.substring(0, fileName.indexOf("."));
        start();
    }


    public void start(){
        
        try {
            writer.write(".class public " + fileName + "\n");
            writer.write(".super java/lang/Object\n\n\n");
        } catch (Exception ex) {
        }
    }

    public void globalVar(String name, String type){

        buffer += ".field public static " + name + " " + type + "\n";

        //try {
        //    writer.write(".field public static " + name + " " + type + "\n");
        //} catch (Exception ex) {
        //}
    }

    public void localVar(String name, String type){
        buffer += ".var " + name + " " + type + "\n";
        //try {
        //    writer.write(".var " + name + " " + type + "\n");
        //} catch (Exception ex) {
        //}
    }

    String typeContracter(String type){
        if(type == null){
            return "";
        }
        if(type.equals("void")){
            return "V";
        }
        String temp = "";
        if(type.contains("[]")){
            temp += "[";
        }
        if(type.contains("int")){
            temp += "I";
        }else if(type.contains("float")){
            temp += "F";
        }else if(type.contains("double")){
            temp += "D";
        }else if(type.contains("char")){
            temp += "C";
        }else if(type.contains("byte")){
            temp += "B";
        }else if(type.contains("short")){
            temp += "S";
        }else if(type.contains("long")){
            temp += "J";
        }else if(type.contains("boolean")){
            temp += "Z";
        }
        return temp;
    }

    void methodStart(String name, String type){
        buffer += ".method public static " + name + " : (";
        buffer +=  "METHOVED)" + typeContracter(type) + "\n";
        buffer += ".code stack ##1 locals ##2\n";

        //try {
        //    writer.write(".method public static " + name + " : (");
        //    writer.write(methodVars + ")" + typeContracter(type) + "\n");
        //    writer.write(".code stack 1 locals 0\n");
        //} catch (Exception ex) {
        //}
        //System.out.println(methodVars);
        //methodVars = null;

    }

    void methodEnd(){
        buffer += ".end code\n";
        buffer += ".end method\n\n";
        //try {
        //    writer.write(".end code\n");
        //    writer.write(".end method\n");
        //} catch (Exception ex) {
        //}
    }
        

    void varCall(String name){
        if(varMap.containsKey(name)){
            String type = varTypes.get(name);
            type = lowerTypeContracter(type);
            buffer += type + "load_" + varMap.get(name) + "\n";
            //try {
            //    writer.write("aload_" + varMap.get(name) + "\n");
            //} catch (Exception ex) {
            //}
        }
    }

    void addToMethodVars(String type){
        if(methodVars == null){
            methodVars = typeContracter(type);
        }else{
            methodVars += typeContracter(type);
        }
    }

    String writeInt(String i){

        if(Integer.parseInt(i) < 5 && Integer.parseInt(i) > -5){
            buffer += "iconst_" + i + "\n";
            //try {
            //    writer.write("ldc " + i + "\n");
            //} catch (Exception ex) {
            //}
            return ("iconst_" + i+"\n");
        }else if(Integer.parseInt(i) < 127 && Integer.parseInt(i) > -128){
            buffer += "bipush " + i + "\n";
            //try {
            //    writer.write("bipush " + i + "\n");
            //} catch (Exception ex) {
            //}
            return ("bipush " + i+"\n");
        }else {
            buffer += "sipush " + i + "\n";
            //try {
            //    writer.write("sipush " + i + "\n");
            //} catch (Exception ex) {
            //}
            return ("sipush " + i+"\n");
        }
        //buffer += "iconst_" + i + "\n";
        //try {
        //    writer.write("iconst_" + i + "\n");
        //} catch (Exception ex) {
        //}
        //return ("iconst_" + i+"\n");
    }

    void assignVar(String name,String type, boolean isArray){
        //int v = varCount;
        stackCount++;
        varTypes.put(name, type);
        varMap.put(name, varCount);
        String temp = lowerTypeContracter(type);
        buffer += "dup\n";
        buffer += temp +"store_" + varCount + "\n";
        buffer += "pop\n";
        //System.out.println("name " + name + " varCount " + varCount);
        //try {
        //    writer.write("dup\n");
        //    writer.write("istore_" + varCount + "\n");
        //    writer.write("pop\n");
        //} catch (Exception ex) {
        //}
        varCount++;
    }

    void generateInitMethod() {
        try {
            writer.write(".method public <init>()V\n");
            writer.write(".code stack 1 locals 1\n");
            writer.write("aload_0\n");
            writer.write("invokespecial Method java/lang/Object <init> ()V\n");
            writer.write("return\n");
            writer.write(".end code\n");
            writer.write(".end method\n\n");
        } catch (Exception ex) {
        }
    }

    void generateClinitMethod() {
        try {
            writer.write(".method public static <clinit>()V\n");
            writer.write(".code stack 1 locals 0\n");
            // Add initialization code for static variables here
            writer.write("return\n");
            writer.write(".end code\n");
            writer.write(".end method\n\n");
        } catch (Exception ex) {
        }
    }

    void mainStart() {
        try {
            writer.write(".method public static main([Ljava/lang/String;)V\n");
            writer.write(".code stack 2 locals 1\n");
            writer.write("invokestatic Method " + fileName + " main ()I\n");
            writer.write("invokestatic Method java/lang/System exit (I)V\n");
            writer.write("return\n");
            writer.write(".end code\n");
            writer.write(".end method\n\n");
        } catch (Exception ex) {
        }
    }

    String writeString(String str){
        buffer += "ldc " + str + "\n";
        //try {
        //    writer.write("ldc \"" + str + "\"\n");
        //} catch (Exception ex) {
        //}
        return ("ldc " + str + "\n");
    }

    void writeAdd(String type){
        String temp =lowerTypeContracter(type);
        buffer += temp +"add\n";

        //try {
        //    writer.write(temp +"add\n");
        //} catch (Exception ex) {
        //}

    }

    void writemethodCall(String name, String returnType, ArrayList<String> args){

        if(uniqeMethods.contains(name)){
            writeUniqeOp(name);
            return;
        }
        
        buffer += "invokestatic Method " + fileName + " " + name + " (";
        for (String arg : args) {
            buffer += typeContracter(arg);
        }
        buffer += ")" + typeContracter(returnType) + "\n";
        //try {
        //    writer.write("invokestatic Method " + fileName + " " + name + " (");
        //    for (String arg : args) {
        //        writer.write(typeContracter(arg));
        //    }
        //    writer.write(")" + typeContracter(returnType) + "\n");
        //} catch (Exception ex) {
        //}
    }

    void writeReturn(String type){
        String temp ="";
        if(type.equals("int")){
            temp = "i";
        }else if(type.equals("float")){
            temp = "f";
        }else if(type.equals("double")){
            temp = "d";
        }else if(type.equals("char")){
            temp = "c";
        }
        buffer += temp+"return\n";
        //try {
        //    writer.write(temp+"return\n");
        //} catch (Exception ex) {
        //}
    }

    String lowerTypeContracter(String type){
        if(type == null){
            return "";
        }
        if(type.contains("[]")){
            return "a";
        }
        if(type.equals("int")){
            return "i";
        }else if(type.equals("float")){
            return "f";
        }else if(type.equals("double")){
            return "d";
        }else if(type.equals("char")){
            return "c";
        }else if(type.equals("byte")){
            return "b";
        }else if(type.equals("short")){
            return "s";
        }else if(type.equals("long")){
            return "j";
        }else if(type.equals("boolean")){
            return "z";
        }else{
            return type;
        }
    }

    void writeBuffer(){
        if(buffer == null){
            return;
        }
        if(buffer.contains("##1") && buffer.contains("##2")){
            buffer = buffer.replace("##1", Integer.toString(stackCount));
            buffer = buffer.replace("##2", Integer.toString(varCount));
            
        //varMap.clear();
        
        }
        if(buffer.contains("METHOVED")){
            if(methodVars == null){
                methodVars = "";
            }
            buffer = buffer.replace("METHOVED", methodVars);
            methodVars = null;
        }
        if(buffer.contains("null")){
            buffer = buffer.replace("null", "");
        }
        try {
            writer.write(buffer);
        } catch (Exception ex) {
        }
        buffer = "";
    }    

    void closeWriter(){
        try {
            writer.close();
        } catch (Exception ex) {
        }
    }

    String writeChar(String i){
        buffer += "bipush " + i + "\n";
        //try {
        //    writer.write("bipush " + i + "\n");
        //} catch (Exception ex) {
        //}
        return ("bipush " + i+"\n");
    }

    String writeFloat(String i){
        buffer += "ldc " + i + "\n";
        //try {
        //    writer.write("ldc " + i + "\n");
        //} catch (Exception ex) {
        //}
        return ("ldc " + i+"\n");
    }

    void writeBinaryOperation(String type, String op,String varName){ 
        boolean isArray = false;
        if(type == null){
            String vartemp = parser2.localvariable.get(varName);
            if(vartemp != null){
                type = vartemp;
            }else if (parser2.globalvariable.get(varName) != null){
                type = parser2.globalvariable.get(varName);
            }

        }
        String temp = lowerTypeContracter(type);
        if(type.contains("[]")){
            isArray = true;
            
        }


        if(op.equals("+")){
            buffer += temp +"add\n";
        }else if(op.equals("-")){
            buffer += temp +"sub\n";
        }else if(op.equals("*")){
            buffer += temp +"mul\n";
        }else if(op.equals("/")){
            buffer += temp +"div\n";
        }else if(op.equals("%")){
            buffer += temp +"rem\n";
        }else if(op.equals("=")){
            assignVar(temp, type,isArray);
        }else if(op.equals("+=")){
            buffer += temp +"add\n";
            buffer += "dup\n";
            buffer += temp +"store_" + varMap.get(varName) + "\n";
            buffer += "pop\n";
        }else if(op.equals("-=")){
            buffer += temp +"sub\n";
            buffer += "dup\n";
            buffer += temp +"store_" + varMap.get(varName) + "\n";
            buffer += "pop\n";
        }else if(op.equals("*=")){
            buffer += temp +"mul\n";
            buffer += "dup\n";
            buffer += temp +"store_" + varMap.get(varName) + "\n";
            buffer += "pop\n";
        }else if(op.equals("/=")){
            buffer += temp +"div\n";
            buffer += "dup\n";
            buffer += temp +"store_" + varMap.get(varName) + "\n";
            buffer += "pop\n";
        }
    }

    void writeUnaryOperation(String type, String op){
        String temp = lowerTypeContracter(type);
        if(op.equals("-")){
            buffer += temp +"neg\n";
        }else if(op.equals("++")){
            buffer += temp +"inc\n";
        }else if(op.equals("--")){
            buffer += temp +"dec\n";
        }
    }

    void writeUniqeOp(String name){
        if(name.equals("putint")){
            buffer += "invokestatic Method lib440 putint (I)V\n";
        }else if(name.equals("putfloat")){
            buffer += "invokestatic Method lib440 putfloat (F)V\n";
        }else if(name.equals("putchar")){
            buffer += "invokestatic Method lib440 putchar (I)I\n";
            buffer += "pop\n";
        }else if(name.equals("getchar")){
            buffer += "invokestatic Method lib440 getchar ()C\n";
        }else if(name.equals("getfloat")){
            buffer += "invokestatic Method lib440 getfloat ()F\n";
        }else if(name.equals("getint")){
            buffer += "invokestatic Method lib440 getint ()I\n";
        }else if(name.equals("putstring")){
            buffer += "invokestatic Method lib440 java2c (Ljava/lang/String;)[C\n";
            buffer += "invokestatic Method lib440 putstring ([C)V\n";
        }else if(name.equals("getstring")){
            buffer += "invokestatic Method lib440 getstring ()Ljava/lang/String;\n";
        }
    }

   void writeCast(String type, String type2){
        String temp = lowerTypeContracter(type);
        String temp2 = lowerTypeContracter(type2);
        if(temp.equals("i") && temp2.equals("f")){
            buffer += "i2f\n";
        }else if(temp.equals("f") && temp2.equals("i")){
            buffer += "f2i\n";
        }else if(temp.equals("i") && temp2.equals("d")){
            buffer += "i2d\n";
        }else if(temp.equals("d") && temp2.equals("i")){
            buffer += "d2i\n";
        }else if(temp.equals("f") && temp2.equals("d")){
            buffer += "f2d\n";
        }else if(temp.equals("d") && temp2.equals("f")){
            buffer += "d2f\n";
        }else if(temp.equals("i") && temp2.equals("c")){
            buffer += "i2c\n";
        }else if(temp.equals("c") && temp2.equals("i")){
            buffer += "c2i\n";
        }
    }

    void writeArray(String name, String type){
        //String temp = type.substring(0, type.indexOf("["));
        if(type.contains("[]")){
            type.replace("[]", "");
        }

        buffer += "newarray " + type + "\n";
        buffer += "dup\n";
        buffer += "astore_" + varCount + "\n";
        buffer += "pop\n";
        varMap.put(name, varCount);

        varTypes.put(name, type);
        varCount++;
    }

    void getArray(String name, String type){
        if(type == null){
            String vartemp = parser2.localvariable.get(name);
            if(vartemp != null){
                type = vartemp;
            }else if (parser2.globalvariable.get(name) != null){
                type = parser2.globalvariable.get(name);
            }

        }
        String temp = lowerTypeContracter(type);
        buffer +=  "aload_" + varMap.get(name) + "\n";

        stackCount++;
    }

    void getArray2(String name, String type){
        if(type == null){
            String vartemp = parser2.localvariable.get(name);
            if(vartemp != null){
                type = vartemp;
            }else if (parser2.globalvariable.get(name) != null){
                type = parser2.globalvariable.get(name);
            }

        }
        String temp = lowerTypeContracter(type);
        buffer += temp + "astore_" + varMap.get(name) + "\n";
    }

}



