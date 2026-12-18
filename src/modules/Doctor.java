/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

import java.util.ArrayList;

/**
 *
 * @author PC
 */
public class Doctor {
    private Department department;
    private String name;
    private double consultation_fee;
    private ArrayList<Schedule> schedule;
    private static int count;
    private final int ID;
    public Doctor(Department department,String name,double consultation_fee,ArrayList<Schedule> schedule){
        this.department=department;
        this.name=name;
        this.consultation_fee=consultation_fee;
        this.schedule=schedule;
        this.ID=count++;
    }
    
    public Doctor(int ID,Department department,String name,double consultation_fee,ArrayList<Schedule> schedule){
        this.department=department;
        this.name=name;
        this.consultation_fee=consultation_fee;
        this.schedule=schedule;
        this.ID=ID;
        count++;
    }
    public Department getDepartment(){
        return department;
    }
    public String getName(){
        return name;
    }
    public double getFee(){
        return consultation_fee;
    }
    public ArrayList<Schedule> getSchedule(){
        return schedule;
    }
    public int getID(){
        return ID;
    }
    public void addSchedule(Schedule s) {
        for (Schedule existing : schedule)
            if (existing.getDay() == s.getDay() && ( s.getHours().getStart()<=existing.getHours().getEnd() && s.getHours().getEnd()>=existing.getHours().getStart() ))
                throw new IllegalArgumentException(name + " already has hours on " + s.getDay());
        schedule.add(s);
    }

    public void removeSchedule(Days day) {
        schedule.removeIf(s -> s.getDay() == day);
    } 
    
    
}
