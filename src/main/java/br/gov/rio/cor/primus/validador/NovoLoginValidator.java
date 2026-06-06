package br.gov.rio.cor.primus.validador;

import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.inject.Inject;
import javax.inject.Named;

@Named("novoLoginValidator")
public class NovoLoginValidator implements Validator {

	@Inject
	TodosOsUsuarios todosOsUsuarios;
	
	@Override
	public void validate(FacesContext context, UIComponent component,
		Object value) throws ValidatorException {

	  String login = value.toString();
	  
	  /*Verificando se é uma inclusão*/
	  Integer usuarioId = (Integer) component.getAttributes().get("usuarioId");
	  Usuario usuario = todosOsUsuarios.obterPorLogin(login);

	  if(usuario != null && !usuario.getId().equals(usuarioId)){
		  throw new ValidatorException(new FacesMessage(
					"Login "+login+" já está sendo utilizado."));		  
	  }

	}

}
