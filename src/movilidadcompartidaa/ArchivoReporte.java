/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package movilidadcompartidaa;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author erika
 */
public class ArchivoReporte {
    public void guardar(String contenido, String ruta) throws IOException{
    //Comprobamos que recibimos el reporte y una ruta.
    
    if(contenido == null || ruta == null || ruta.equals("")){
        throw new IllegalArgumentException("El contenido y la ruta son obligatorios.");
    }
    
    //Abrimos el archivo para escribir el reporte, si existe, se reemplaza su contenido anterior. 
    //Al terminar el try, los recursos se cierran automáticamente.
    
    try (FileWriter fw = new FileWriter(ruta); 
         BufferedWriter bw = new BufferedWriter(fw)){
        
        bw.write(contenido);
    }
   }
}
