package br.gov.rio.cor.primus.apresentacao.converter;


import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.rio.cor.primus.dominio.TipoAtividade;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsTiposDeAtividades;

@Named("tipoAtividadeConverter")
public class TipoAtividadeConverter implements Converter {

    @Inject
    TodosOsTiposDeAtividades todosOsTiposDeAtividades;
    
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
        
        return (TipoAtividade) todosOsTiposDeAtividades.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
    	if(o == null) {
    		return "";
    	}
    	
        if (!(o instanceof Workspace)) {
            return null;
        }
        
        return ((TipoAtividade) o).getId().toString();
    }
    
}
