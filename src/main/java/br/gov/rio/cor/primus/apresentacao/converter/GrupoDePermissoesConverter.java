package br.gov.rio.cor.primus.apresentacao.converter;

import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsGruposDePermissoes;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Inject;
import javax.inject.Named;

@Named("grupoDePermissoesConverter")
public class GrupoDePermissoesConverter implements Converter {

    @Inject
    private TodosOsGruposDePermissoes todosOsGruposDePermissoes;

    @Override
    public Object getAsObject(FacesContext facesContext, UIComponent uiComponent, String s) {
        try {
            Long.valueOf(s);
        } catch (Exception e) {
            return "";
        }//try

        return (GrupoDePermissoes) todosOsGruposDePermissoes.obterPorId(Long.valueOf(s));
    }

    @Override
    public String getAsString(FacesContext facesContext, UIComponent uiComponent, Object o) {
        if (!(o instanceof GrupoDePermissoes)) {
            return null;
        }

        return ((GrupoDePermissoes) o).getId().toString();
    }
}
