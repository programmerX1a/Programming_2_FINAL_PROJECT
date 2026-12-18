/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

/**
 *
 * @author PC
 */
public class Schedule {
    private Days day;
    private Hours hours;
    public Schedule(Days day,Hours hours){
        if (day == null || hours == null) 
            throw new IllegalArgumentException("Day and hours are required");
        this.day=day;
        this.hours=hours;
    }
    public Days getDay(){
        return day;
        
    }
    public Hours getHours(){
        return hours;
    }
    @Override
    public String toString(){
        return day.name()+" "+hours.toString();
    }
    
}
