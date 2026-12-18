/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author PC
 */
public class Writer {
     private static final String path="src/Data/";
     public static void write(ArrayList<Map<String,String>> info,String file) throws FileNotFoundException, IOException{
        BufferedReader reader=new BufferedReader(new FileReader(path+file));
        String keys_string=reader.readLine();
        String keys[]=keys_string.split(",");
        BufferedWriter writer=new BufferedWriter(new FileWriter(path+file,false));
        writer.write(keys_string);
        writer.newLine();
        for(Map<String,String> data:info){
            for(int i=0;i<keys.length;i++){
                if(i==keys.length-1){
                    writer.write(data.getOrDefault(keys[i],""));
                }
                else{
                    writer.write(data.getOrDefault(keys[i],"")+",");
                }
            }
            
            writer.newLine();
        }
        writer.close();               
     }
     public static void main(String args[]) throws IOException{
         ArrayList<Map<String,String>> info=new ArrayList<>();
         Map<String,String> info_data=new HashMap<>();
         info_data.put("id", "9");
         info_data.put("name","ahz");
         info_data.put("age","94");
         info_data.put("phone","4");
         info.add(info_data);
         Writer.write(info, "patients.txt");
     }
    
    
}
