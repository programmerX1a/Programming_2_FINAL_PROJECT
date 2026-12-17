/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

/**
 *
 * @author PC
 */
public class Session {
    private User user;
    public Session(){
        
      
    }
    public void login(User user){
        this.user=user;
        
    }
    public void logout(){
        this.user=null;
    }
    public User getUser(){
        return user;
    }
    public boolean can(Permissions p){
        return user.can(p);
    }
}
