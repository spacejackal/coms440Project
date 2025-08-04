public class Token {
    int type;
    int lineNum;
    String atribute;
    

    Token(){
        this.type = 0;
        this.lineNum = 0;
        this.atribute = "";
    }

    Token(int type, int lineNum){
        this.type = type;
        this.lineNum = lineNum;
        this.atribute = String.valueOf((char)type);
    }

    void setType(int typ){
        type = typ;
    }

    void setLineNum(int num){
        lineNum = num;
    }

    void setAtrabute(String atribute){
        this.atribute = atribute;
    }

    int getType(){
        return type;
    }

    int getLineNum(){
        return lineNum;
    }

    String getAtribute(){
        return atribute;
    }

    void concatAtr(char addedchar){
        atribute = atribute + String.valueOf(addedchar);
    }
    
}
