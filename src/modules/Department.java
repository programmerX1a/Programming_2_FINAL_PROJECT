/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

/**
 *
 * @author PC
 */
public class Department {
    private final int ID;
    private static int count;
    private String name;
    public Department(int ID,String name){
        this.ID=ID;
        this.name=name;
        count++;
    }
    public Department(String name){
        this.name=name;
        this.ID=count++;
        
    }
    public String getName(){
        return name;
    }
    public int getID(){
        return ID;
    }
    public void setName(String name){
        this.name=name;
        
    }
    @Override
    public String toString(){
        return name;
        
    }
    
    
    
}
