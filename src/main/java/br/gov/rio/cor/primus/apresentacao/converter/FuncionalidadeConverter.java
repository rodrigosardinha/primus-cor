package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Funcionalidade;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsFuncionalidades;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("funcionalidadeConverter")
public class FuncionalidadeConverter implements Converter {

    @Inject
    TodasAsFuncionalidades todasAsFuncionalidades;
    
    @Override
    public Object getAsObject(FacesContext fc, UIComponent uic, String string) {
        try {
            Long.valueOf(string);
        } catch(Exception e) {
            return "";
        }//try
        
        return (Funcionalidade) todasAsFuncionalidades.obterPorId(Long.valueOf(string));
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
        if (!(o instanceof Funcionalidade)) {
            return null;
        }
        
        return ((Funcionalidade) o).getId().toString();
    }
    
}
