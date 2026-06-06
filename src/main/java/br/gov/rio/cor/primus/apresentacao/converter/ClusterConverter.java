package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsRegioes;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("clusterConverter")
public class ClusterConverter implements Converter {

    @Inject
    TodasAsRegioes todasAsRegioes;
    
    @Override
    public Object getAsObject(FacesContext fc, UIComponent uic, String string) {

    	if(string == null || string.isEmpty()){
    		return null;
    	}
    	
        try {
            Long.valueOf(string);
        } catch(Exception e) {
            return "";
        }//try
        
        return (Regiao) todasAsRegioes.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {

    	if(o == null) {
    		return "";
    	}
    	
        if (!(o instanceof Regiao)) {
            return null;
        }
        
        return ((Regiao) o).getId().toString();
    }
    
}
