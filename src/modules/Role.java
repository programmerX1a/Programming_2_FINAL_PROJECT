/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modules;


import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 *
 * @author PC
 */
public class Role {
    private final Set<Permissions> permissions =EnumSet.noneOf(Permissions.class);
    private final String role;
    public Role(Permissions[] perms,String role){
        permissions.addAll(Arrays.asList(perms));
        this.role=role;
    }
    public static final String[] NAMES = { "ADMIN", "RECEPTIONIST", "DOCTOR", "PHARMACIST", "ACCOUNTANT" };

    public static Role byName(String name) {
        if (name == null) throw new IllegalArgumentException("Role is required");
        switch (name.trim().toUpperCase()) {
            case "ADMIN": return new Role(new Permissions[]{
                    Permissions.MANAGE_USERS, Permissions.MANAGE_DEPARTMENTS, Permissions.MANAGE_DOCTORS,
                    Permissions.MANAGE_STAFF, Permissions.MANAGE_PERMISSIONS, Permissions.MANAGE_CONFIGURATIONS,
                    Permissions.MANAGE_REPORTS }, "ADMIN");
            case "RECEPTIONIST": return new Role(new Permissions[]{
                    Permissions.REGISTER_PATIENTS, Permissions.UPDATE_PATIENTS,
                    Permissions.MANAGE_APPOINTMENTS, Permissions.MANAGE_QUEUE, Permissions.VIEW_PATIENTS }, "RECEPTIONIST");
            case "DOCTOR": return new Role(new Permissions[]{
                    Permissions.VIEW_SCHEDULES, Permissions.VIEW_MEDICAL_HISTORY, Permissions.EXAMINE_PATIENTS,
                    Permissions.RECORD_DIAGNOSES, Permissions.RECORD_NOTES, Permissions.REQUEST_TESTS,
                    Permissions.PRESCRIBE_MEDICINE, Permissions.COMPLETE_CONSULTATIONS }, "DOCTOR");
            case "PHARMACIST": return new Role(new Permissions[]{
                    Permissions.REVIEW_PRESCRIPTIONS, Permissions.CHECK_STOCK, Permissions.DISPENSE_MEDICATION,
                    Permissions.MANAGE_INVENTORY, Permissions.RECORD_DISPENSING }, "PHARMACIST");
            case "ACCOUNTANT": return new Role(new Permissions[]{
                    Permissions.GENERATE_INVOICES, Permissions.RECORD_PAYMENTS,
                    Permissions.MANAGE_UNPAID_BALANCES, Permissions.VIEW_BILLING_REPORTS }, "ACCOUNTANT");
            default: throw new IllegalArgumentException("Unknown role: " + name);
        }
    }
    public boolean can(Permissions p){
        for(Permissions perm:permissions){
            if(perm==p)return true;
        }
        return false;
    }
    public String getRole(){
        return role;
    }
    
    
}
