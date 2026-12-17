/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

/**
 *
 * @author PC
 */
public class User {
    private final String NAME;
    private final Role ROLE;
    public User(String name,Role role){
        this.NAME=name;
        this.ROLE=role;
    }
    public String getName(){
        return NAME;
    }
    public Role getRole(){
        return ROLE;
    }
    public boolean can(Permissions p){
        return this.getRole().can(p);
        
    }
    
    
}
