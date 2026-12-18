/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileUtil;

import java.io.FileNotFoundException;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import modules.Permissions;
import modules.Permissions.*;
import modules.Role;
import modules.User;

/**
 *
 * @author PC
 */
public class UserAdapter implements ReaderAdapter{
    public UserAdapter(){
        
    }

   @Override
   public ArrayList<User> getEntities(String path){
       
        try {
            ArrayList<Map<String,String>> info=Reader.read(path);
            ArrayList<User> users=new ArrayList<>();
            for(Map<String,String> user:info){
                String username=user.get("username");
                String role=user.get("role");
                if(username==null)continue;    
                
                if (role.equals("ADMIN")) {  //There wont be any extension so Open-Closed isnt implemented only those 5 users have access to the system
                    users.add(new User(username, new Role(new Permissions[]{
                        Permissions.MANAGE_USERS, Permissions.MANAGE_DEPARTMENTS, Permissions.MANAGE_DOCTORS,
                        Permissions.MANAGE_STAFF, Permissions.MANAGE_PERMISSIONS, Permissions.MANAGE_CONFIGURATIONS,
                        Permissions.MANAGE_REPORTS,
                    },"ADMIN")));
                }
                else if (role.equals("RECEPTIONIST")) {
                    users.add(new User(username, new Role(new Permissions[]{
                        Permissions.REGISTER_PATIENTS, Permissions.UPDATE_PATIENTS,
                        Permissions.MANAGE_APPOINTMENTS, Permissions.MANAGE_QUEUE,Permissions.VIEW_PATIENTS
                    },"RECEPTIONIST")));
                }
                else if (role.equals("DOCTOR")) {
                    users.add(new User(username, new Role(new Permissions[]{
                        Permissions.VIEW_SCHEDULES, Permissions.VIEW_MEDICAL_HISTORY, Permissions.EXAMINE_PATIENTS,
                        Permissions.RECORD_DIAGNOSES, Permissions.RECORD_NOTES, Permissions.REQUEST_TESTS,
                        Permissions.PRESCRIBE_MEDICINE, Permissions.COMPLETE_CONSULTATIONS
                    },"DOCTOR")));
                }
                else if (role.equals("PHARMACIST")) {
                    users.add(new User(username, new Role(new Permissions[]{
                        Permissions.REVIEW_PRESCRIPTIONS, Permissions.CHECK_STOCK, Permissions.DISPENSE_MEDICATION,
                        Permissions.MANAGE_INVENTORY, Permissions.RECORD_DISPENSING
                    },"PHARMACIST")));
                }
                else if (role.equals("ACCOUNTANT")) {
                    users.add(new User(username, new Role(new Permissions[]{
                        Permissions.GENERATE_INVOICES, Permissions.RECORD_PAYMENTS,
                        Permissions.MANAGE_UNPAID_BALANCES, Permissions.VIEW_BILLING_REPORTS
                    },"ACCOUNTANT")));
                }

                
                
            }
            
          return users;
        } catch (FileNotFoundException ex) {
            System.getLogger(UserAdapter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
        
        
    }
   public User getUser(String name,ArrayList<User> users){
       for(User user:users){
           if(user.getName().equals(name))return user;
       }
       return null;
   }
   
   public static void main(String args[]){
       ReaderAdapter adap=new UserAdapter();
       ArrayList<User> users=adap.getEntities("users.txt");
       for(User user:users){
           System.out.println(user.can(Permissions.CHECK_STOCK));
       }
       
   }
    
    
}
