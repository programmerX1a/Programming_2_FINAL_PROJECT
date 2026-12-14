package modules;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
public class Patient {
    private final int ID;
    private String name;
    private String phone;
    private DateOfBirth birth;
    private String address;
    private String emergencyContact;
    private static int count=0;
    public Patient(String name,String phone,DateOfBirth birth,String address,String emergencyContact){
        this.name=name;
        this.phone=phone;
        this.birth=birth;
        this.address=address;
        this.emergencyContact=emergencyContact;
        this.ID=count++;
    }
    public String getName(){
        return name;
    }
    public String getPhone(){
        return phone;
    }
    public String getEmergencyContact(){
        return emergencyContact;
    }
    public DateOfBirth getBirth(){
        return birth;
    }
    public String getAddress(){
        return address;
    }
    
    //Appointments,invoices,medical history to be added
    
    
    
    
    
    
    
}
