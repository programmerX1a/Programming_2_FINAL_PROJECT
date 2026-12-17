/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package FileUtil;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author PC
 * @param <T>
 */
public interface ReaderAdapter<T> {
    ArrayList<T> getEntities(String path);  
}
