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
    private DateOfBirth birth;
    private String address;
    private String emergencyContact;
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
    public PatientBuilder setBirth(DateOfBirth birth){
        this.birth= birth;
        return this;
    }
    public PatientBuilder setAddress(String address){
        this.address= address;
        return this;      
    }
    public PatientBuilder setMonth(int month){
        this.birth.setMonth(month);
        return this;
        
    }
    public PatientBuilder setYear(int year){
        this.birth.setYear(year);
        return this;
        
    }
    public PatientBuilder setDay(int day){
        this.birth.setDay(day);
        return this;
        
    }
    
    public Patient build(){
        return new Patient(this.name,this.phone,this.birth,this.address,this.emergencyContact);
    }
    
    
    
    
    
    
    
}
