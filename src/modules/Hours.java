/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;

/**
 *
 * @author PC
 */
public class Hours {
    int start;
    int end;
    public Hours(int start,int end){
        if (start < 0 || end > 24 || start >= end)
            throw new IllegalArgumentException("Invalid hours");
        this.start=start;
        this.end=end;
        
    }
    public void setStart(int start){
        if(start>=end){
            throw new IllegalArgumentException("Start must be less than end");
        }
        this.start=start;
    }
    public void setEnd(int end){
        if(start>=end){
            throw new IllegalArgumentException("End must be greater than start");
        }
        this.end=end;
    }
    public int getStart(){
        return start;
    }
    public int getEnd(){
        return end;
    }
    @Override
    public String toString(){
        return String.valueOf(start)+":"+String.valueOf(end);
    }
    
    
}
