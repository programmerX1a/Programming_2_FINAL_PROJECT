package modules;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
public class DateOfBirth {
    private int month;
    private int year;
    private int day;
    public DateOfBirth(int day,int month,int year){
        this.day=day;
        this.month=month;
        this.year=year;
        
    }
    public String getBirthDate(){ //Printing
        return day+"/"+month+"/"+year;
    }
    public int getDay(){
        return day;
    }
    public int getMonth(){
        return month;
    }
    public int getYear(){
        return year;
    }
    public void setYear(int year){
        if(year<1900 || year>2027){
            throw new IllegalArgumentException("Invalid Year");
            
        }
        this.year=year;
    }
    
    public void setMonth(int month){
        if(month<1 || month>12){
            throw new IllegalArgumentException("Invalid Month");
            
        }
        this.month=month;
    }
    public void setDay(int day){
        if(day<1 || day>31){
            throw new IllegalArgumentException("Invalid Day");
            
        }
        this.day=day;
    }
    
    
    
}
