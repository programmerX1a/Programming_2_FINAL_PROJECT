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
    private int age;
    private String address;
    private String emergencyContact;
    private boolean active;
    private static int count=0;
    public Patient(String name,String phone,int age,String address,String emergencyContact,boolean active){
        this.name=name;
        this.phone=phone;
        this.age=age;
        this.address=address;
        this.emergencyContact=emergencyContact;
        this.ID=count++;
        this.active=active;
    }
    public Patient(int ID,String name,String phone,int age,String address,String emergencyContact,boolean active){
        this.name=name;
        this.phone=phone;
        this.age=age;
        this.address=address;
        this.emergencyContact=emergencyContact;
        this.ID=ID;
        count++;
        this.active=active;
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
    public int getAge(){
        return age;
    }
    public String getAddress(){
        return address;
    }
    public boolean getStatus(){
        return active;
    }
    
    public int getID(){
        return ID;
    }
    public void setActivity(boolean flag){
        this.active=flag;
    }
    
    
    
    
    
    
    
    
    
}
