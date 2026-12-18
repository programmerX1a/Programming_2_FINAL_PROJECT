/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import modules.Patient;

/**
 *
 * @author PC
 */
public class PatientWriteAdapter implements WriterAdapter<Patient> {
    public PatientWriteAdapter(){
        
    }
    @Override
    public void writeEntities(ArrayList<Patient> patients,String file){
        ArrayList<Map<String,String>> info=new ArrayList<>();
        for(Patient patient:patients){
            Map<String,String> data=new HashMap<>();
            data.put("id", Integer.toString(patient.getID()));
            data.put("age", Integer.toString(patient.getAge()));
            data.put("status", Boolean.toString(patient.getStatus()));
            data.put("name",patient.getName());
            data.put("phone",patient.getPhone());
            data.put("emergency_contact",patient.getEmergencyContact());
            data.put("address",patient.getAddress());
            info.add(data);
            
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            System.getLogger(PatientWriteAdapter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    public static void main(String args[]){
        WriterAdapter adap=new PatientWriteAdapter();
        Patient p=new Patient(1,"A","092",9,"AIS","0392",true);
        Patient p2=new Patient(1,"A","092",9,"AIS","0392",true);
        ArrayList<Patient> p_s=new ArrayList<>(Arrays.asList(p,p2));
        adap.writeEntities(p_s, "patients.txt");
       
        
        
    }
    
    
}
