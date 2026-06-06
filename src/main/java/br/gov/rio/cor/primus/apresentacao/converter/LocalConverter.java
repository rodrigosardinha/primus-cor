package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Local;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsLocais;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("localConverter")
public class LocalConverter implements Converter {

    @Inject
    TodosOsLocais todosOsLocais;
    
    @Override
    public Object getAsObject(FacesContext fc, UIComponent uic, String string) {
        
        try {
            Long.valueOf(string);
        } catch(Exception e) {
            return "";
        }//try
        
        return (Local) todosOsLocais.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
        if (!(o instanceof Local)) {
            return null;
        }
        
        return ((Local) o).getId().toString();
    }
    
}
