/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.gov.rio.cor.primus.recursos.util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author marcio
 */
public class JSONHelper {
    
    public static boolean isJSONValid(String test) {
        try {
            new JSONObject(test);
        } catch (JSONException ex) {
            try {
                new JSONArray(test);
            } catch (JSONException ex1) {
                return false;
            }
        }
        return true;
    }
    
    
    public static JSONArray ordenarJSONArray(JSONArray arrayOrigem, final String chaveOrdenacao) {
        
        JSONArray sortedJsonArray = new JSONArray();

        List<JSONObject> jsonValues = new ArrayList<JSONObject>();
        
        for (int i = 0; i < arrayOrigem.length(); i++) {
            jsonValues.add(arrayOrigem.getJSONObject(i));
        }//for
        
        Collections.sort(jsonValues, new Comparator<JSONObject>() {
            
            private final String KEY_NAME = chaveOrdenacao;

            @Override
            public int compare(JSONObject a, JSONObject b) {
                String valA = new String();
                String valB = new String();

                try {
                    valA = (String) a.get(KEY_NAME);
                    valB = (String) b.get(KEY_NAME);
                } 
                catch (JSONException e) {
                    //do something
                }

                return valA.compareTo(valB);
                //if you want to change the sort order, simply use the following:
                //return -valA.compareTo(valB);
            }
        });

        for (int i = 0; i < arrayOrigem.length(); i++) {
            sortedJsonArray.put(jsonValues.get(i));
        }//for
        
        return sortedJsonArray;
        
    }
    
    
}
