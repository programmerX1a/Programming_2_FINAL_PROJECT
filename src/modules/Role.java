/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;


import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 *
 * @author PC
 */
public class Role {
    private final Set<Permissions> permissions =EnumSet.noneOf(Permissions.class);
    private final String role;
    public Role(Permissions[] perms,String role){
        permissions.addAll(Arrays.asList(perms));
        this.role=role;
    }
    public boolean can(Permissions p){
        for(Permissions perm:permissions){
            if(perm==p)return true;
        }
        return false;
    }
    public String getRole(){
        return role;
    }
    
    
}
