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
    private  String NAME;
    private  Role ROLE;
    private  String password;
    public User(String name,Role role){
        this.NAME=name;
        this.ROLE=role;
    }

    public User(String name, String password, Role role) {
        this.NAME=name;
        this.password=password;
        this.ROLE=role;
    }

    public String getPassword() { return password; }

    public void setPassword(String password) {
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters");
        this.password = password;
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
    public void setName(String name){
        this.NAME=name;
    }
    public void setRole(Role role){
        this.ROLE=role;
    }
    
    
    
    
}
