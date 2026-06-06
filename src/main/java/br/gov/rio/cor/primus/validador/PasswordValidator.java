package br.gov.rio.cor.primus.validador;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

@FacesValidator("passwordValidator")
public class PasswordValidator implements Validator {
	
	@Override
	public void validate(FacesContext context, UIComponent component,
		Object value) throws ValidatorException {

	  String password = value.toString();

	  UIInput uiInputConfirmPassword = (UIInput) component.getAttributes()
		.get("confirmPassword");
	  String confirmPassword = uiInputConfirmPassword.getSubmittedValue()
		.toString();
	  
	  /*Verificando se é uma inclusão*/
	  Integer usuarioId = (Integer) component.getAttributes().get("usuarioId");
	  if(usuarioId == null && (password == null || password.isEmpty())){
		  uiInputConfirmPassword.setValid(false);
		  throw new ValidatorException(new FacesMessage(
				"Favor digitar uma senha para inclusão do usuário."));
	  }

	  // Let required="true" do its job.
	  if ( (password == null || password.isEmpty()) && (confirmPassword == null
		|| confirmPassword.isEmpty())) {
			return;
	  }

	  if (!password.equals(confirmPassword)) {
		uiInputConfirmPassword.setValid(false);
		throw new ValidatorException(new FacesMessage(
			"Senha e a confirmação de senha devem ser idênticas."));
	  }

	}

}
