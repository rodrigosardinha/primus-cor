/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package br.gov.rio.cor.primus.recursos.util;

import javax.faces.context.FacesContext;
import java.util.ResourceBundle;


public class MessageResource {
    
    private static MessageResource instance;
    
    private MessageResource() {
        
    }

    public static MessageResource getInstance() {
        if (instance != null) {
            return instance;
        } else {
            return new MessageResource();
        }//if
    }
    
    public String getMessage(String msg) {
        FacesContext context = FacesContext.getCurrentInstance();
        ResourceBundle bundle = context.getApplication().getResourceBundle(context, "messages");
        String message = bundle.getString(msg);
        return message;
    }
    
}
