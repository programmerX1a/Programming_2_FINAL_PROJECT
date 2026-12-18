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
import modules.Patient;
import modules.PatientBuilder;
import modules.Permissions;
import modules.Permissions.*;
import modules.Role;
import modules.User;

/**
 *
 * @author PC
 */
public class PatientAdapter implements ReaderAdapter{
    public PatientAdapter(){
        
    }

   @Override
   public ArrayList<Patient> getEntities(String path){
       
        try {
            ArrayList<Map<String,String>> info=Reader.read(path);
            ArrayList<Patient> patients=new ArrayList<>();
            for(Map<String,String> patient:info){            
                String name=patient.get("name");
                String phone=patient.get("phone");
                String emergency_contact=patient.get("emergency_contact");
                String address=patient.get("address");        
                Integer id=Integer.parseInt(patient.get("id"));
                Integer age=Integer.parseInt(patient.get("age"));
                Boolean status=Boolean.parseBoolean(patient.get("status"));
                PatientBuilder builder=new PatientBuilder();
                Patient p=builder.setName(name).setPhone(phone).setEmergencyContact(emergency_contact).setAddress(address).setID(id).setAge(age).setStatus(status).build();
                patients.add(p);
        
            }
            
          return patients;
        } catch (FileNotFoundException ex) {
            System.getLogger(PatientAdapter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
        
        
    }
   public Patient getPatient(String name,ArrayList<Patient> patients){
       for(Patient patient:patients){
           if(patient.getName().equals(name))return patient;
       }
       return null;
   }
   
   
   public static void main(String args[]){
       ReaderAdapter adap=new PatientAdapter();
       ArrayList<Patient> patients=adap.getEntities("patients.txt");
       for(Patient patient:patients){
           System.out.println(patient.getStatus());
       }
       
   }
    
    
}
