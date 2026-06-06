package br.gov.rio.cor.primus.apresentacao.converter;


import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.rio.cor.primus.dominio.TipoContato;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsTiposContato;

@Named("tipoContatoConverter")
public class TipoContatoConverter implements Converter {

    @Inject
    TodosOsTiposContato todosOsTiposContato;
    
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
        
        return (TipoContato) todosOsTiposContato.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
    	if(o == null) {
    		return "";
    	}
    	
        if (!(o instanceof TipoContato)) {
            return null;
        }
        
        return ((TipoContato) o).getId().toString();
    }
    
}
