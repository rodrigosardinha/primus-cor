package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Contato;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsContatos;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("contatoConverter")
public class ContatoConverter implements Converter {

    @Inject
    TodosOsContatos todosOsContatos;
    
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
        
        return (Contato) todosOsContatos.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {

    	if(o == null) {
    		return "";
    	}
    	
        if (!(o instanceof Contato)) {
            return null;
        }
        
        if (((Contato) o).getId() == null) {
            return null;
        }
        
        return ((Contato) o).getId().toString();
    }
    
}
