package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Atividade;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("atividadeConverter")
public class AtividadeConverter implements Converter {

    @Inject
    TodasAsAtividades todasAsAtividades;
    
    @Override
    public Object getAsObject(FacesContext fc, UIComponent uic, String string) {
        
        try {
            Long.valueOf(string);
        } catch(Exception e) {
            return "";
        }//try
        
        return (Atividade) todasAsAtividades.obterPorId(Long.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
        if (!(o instanceof Atividade)) {
            return null;
        }
        
        return ((Atividade) o).getId().toString();
    }
    
}
