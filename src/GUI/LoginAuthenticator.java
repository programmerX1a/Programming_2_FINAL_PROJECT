/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GUI;


import FileUtil.*;
import exception.*;
import java.io.FileNotFoundException;
import java.util.*;
import modules.User;

/**
 *
 * @author PC
 */
public class LoginAuthenticator {
    public LoginAuthenticator(){
        
    }
    public static User authenticate(String username,String password){
        if(username.isBlank() || password.isBlank()){
            throw new LoginAuthenticationException("Username and Password fields cannot be empty");
        }
        try{
            ArrayList<Map<String,String>> info=Reader.read("users.txt");
            for(Map<String,String> user:info){
            if(user.get("username").equals(username)){
                if(user.get("password").equals(password)){
                    UserAdapter adapter=new UserAdapter();
                    ArrayList<User> users=adapter.getEntities("users.txt");
                    return adapter.getUser(username, users);
                }
                else{
                    throw new LoginAuthenticationException("Username/Password is incorrect");
                }
            }
        }
        throw new LoginAuthenticationException("Username/Password is incorrect");
        
        }
        catch(NullPointerException | FileNotFoundException exc ){
            throw new LoginAuthenticationException("Couldn't load users' data");
        }
        
        
    } 
    
}
