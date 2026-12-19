/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author PC
 */
public class Session {
    private User user;
    public Session(){
        
      
    }
    private final ArrayList<Log> logs = new ArrayList<>();

    public void log(String description) {
        String who = (getUser() == null) ? "system" : getUser().getName();
        logs.add(new Log(who + ": " + description));
    }

    public List<Log> getLogs() {
        return Collections.unmodifiableList(logs);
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
    public void can(Permissions p){
        if(!user.can(p)){
            throw new UnauthorizedAccessException("You cannot perform this action");
        }
    }
}
