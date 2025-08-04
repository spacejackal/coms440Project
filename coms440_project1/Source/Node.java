/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Jacob
 */
public class Node {
    String type;
    int value;
    Node left;
    Node right;
    String ops;
    String code;

    public Node() {
    }
    
    public Node(String type, int value) {
        this.type = type;
        this.value = value;
        this.left = null;
        this.right = null;
    }

    public String getName() {
        return type;
    }

    public int getValue() {
        return value;
    }

    public Node getLeft() {
        return left;
    }

    public Node getRight() {
        return right;
    }

    public void setLeft(Node left) {
        this.left = left;
    }

    public void setRight(Node right) {
        this.right = right;
    }
    public void setName(String type) {
        this.type = type;
    }
    public void setValue(int value) {
        this.value = value;
    }
    

}
