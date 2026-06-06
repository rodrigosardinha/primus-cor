package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("usuarioConverter")
public class UsuarioConverter implements Converter {

    @Inject
    TodosOsUsuarios todosOsUsuarios;
    
    @Override
    public Object getAsObject(FacesContext fc, UIComponent uic, String string) {
        
        try {
            Long.valueOf(string);
        } catch(Exception e) {
            return "";
        }//try
        
        return (Usuario) todosOsUsuarios.obterPorId(Integer.valueOf(string));
        
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent uic, Object o) {
        if (!(o instanceof Usuario)) {
            return null;
        }
        
        return ((Usuario) o).getId().toString();
    }
    
}
