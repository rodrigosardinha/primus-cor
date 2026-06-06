/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package br.gov.rio.cor.primus.recursos.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


public class DateUtil {
    
    public static String dataFormatada(Date data, String formato) {
        try {
            SimpleDateFormat formatterAgora = new SimpleDateFormat(formato);
            return formatterAgora.format(data);                
        } catch (Exception ex) {
            return "";
        }
    }
    
    public static String dataHoraFormatada(Date data) {
        String formato = "dd/MM/yyyy HH:mm:ss";
        return dataFormatada(data, formato);
    }
    
    public static String dataFormatada(Date data) {
        String formato = "dd/MM/yyyy";
        return dataFormatada(data, formato);
    }

    public static String horaFormatada(Date data) {
        String formato = "HH:mm:ss";
        return dataFormatada(data, formato);
    }
    
    public static Date ajustaHorarioDeVerao(Date data) {
        Calendar c = Calendar.getInstance(); 
        c.setTime(data); 
        int offset = c.get(Calendar.DST_OFFSET);
        if (offset == 0) {
            c.add(Calendar.HOUR , -3);
        } else {
            c.add(Calendar.HOUR , -2);
        }//if
        
        return c.getTime();
    }
    
    
    public static boolean isHorarioDeVerao() {
        Calendar c = Calendar.getInstance(); 
        c.setTime(new Date()); 
        int offset = c.get(Calendar.DST_OFFSET);
        return (offset != 0);
    }

    public static boolean isDataValida(String inDate, String formato) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(formato);
        dateFormat.setLenient(false);
        try {
          dateFormat.parse(inDate.trim());
        } catch (Exception e) {
          return false;
        }
        return true;
    }
    
}
