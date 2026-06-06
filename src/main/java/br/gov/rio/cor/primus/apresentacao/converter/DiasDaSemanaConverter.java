package br.gov.rio.cor.primus.apresentacao.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.EnumConverter;
import javax.faces.convert.FacesConverter;

import br.gov.rio.cor.primus.dominio.EnumDiasDaSemana;

@FacesConverter(value="diasDaSemanaConverter")
public class DiasDaSemanaConverter extends EnumConverter {

    public DiasDaSemanaConverter() {
    	
        super(EnumDiasDaSemana.class);
    }
    
    @Override
    public Object getAsObject(FacesContext context, UIComponent component,
    		String value) {
    	// TODO Auto-generated method stub
    	return super.getAsObject(context, component, value);
    }
    
    @Override
    public String getAsString(FacesContext context, UIComponent component,
    		Object value) {
    	// TODO Auto-generated method stub
    	return super.getAsString(context, component, value);
    }
    

}

