/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileUtil;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author PC
 */
public class Reader {
    private static final String path="src/Data/";
    public static ArrayList<Map<String,String>> read(String file) throws FileNotFoundException{
        
        try{
            BufferedReader reader=new BufferedReader(new FileReader(path+file));
            String line;
            ArrayList<Map<String,String>> info=new ArrayList<>();
            line=reader.readLine();
            String keys[]=line.split(",");
 
            while((line=reader.readLine())!=null){
                Map<String,String> attributes=new HashMap<>();
                String[] attribute=line.split(",");
                if(attribute.length!=keys.length){
                    throw new IllegalArgumentException("This row's attributes dont equal the number of keys");
                }
                for(int i=0;i<attribute.length;i++){
                    attributes.put(keys[i],attribute[i]);
                }
                info.add(attributes);
                
                
            }
            reader.close();
            return info;
            
        }
        catch(Exception exc){
            exc.printStackTrace();
            return null;
        }
        
    }
    public static void main(String args[]) throws FileNotFoundException{
        ArrayList<Map<String,String>> info=Reader.read("users.txt");
        
        for(int i=0;i<info.size();i++){
            System.out.println(info.get(i).get("username"));
            System.out.println(info.get(i).get("password"));
        
            
            
        }
    }
    
}
