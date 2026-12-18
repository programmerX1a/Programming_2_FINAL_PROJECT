package modules;



/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
public class PatientBuilder {
    private String name;
    private String phone;
    private int age;
    private String address;
    private String emergencyContact;
    private Integer id;
    private boolean status;
    public PatientBuilder(){
      
    }
    
    public PatientBuilder setName(String name){
        this.name= name;
        return this;
    }
    public PatientBuilder setPhone(String phone){
        this.phone= phone;
        return this;
    }
    public PatientBuilder setEmergencyContact(String emergencyContact){
        this.emergencyContact= emergencyContact;
        return this;
    }
    public PatientBuilder setAge(int age){
        this.age= age;
        return this;
    }
    public PatientBuilder setAddress(String address){
        this.address= address;
        return this;      
    }
    public PatientBuilder setID(Integer id){
        this.id=id;
        return this;
    }
    public PatientBuilder setStatus(boolean status){
        this.status=status;
        return this;
    }
    
    
    public Patient build(){
        if(id==null)
            return new Patient(this.name,this.phone,this.age,this.address,this.emergencyContact,this.status);
        else
            return new Patient(this.id,this.name,this.phone,this.age,this.address,this.emergencyContact,this.status);
            
    }
  
    
    
    
    
    
    
    
}
