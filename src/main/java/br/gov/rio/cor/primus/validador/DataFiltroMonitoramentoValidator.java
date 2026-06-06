package br.gov.rio.cor.primus.validador;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import java.util.Date;

@FacesValidator("dataFiltroMonitoramentoValidator")
public class DataFiltroMonitoramentoValidator implements Validator {

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        if (value == null) {
            return; // Let required="true" handle.
        }

        UIInput inicio = (UIInput) component.getAttributes().get("inicioComponent");

        if (!inicio.isValid()) {
            return; // Already invalidated. Don't care about it then.
        }

        Date startDate = (Date) inicio.getValue();

        if (startDate == null) {
            return; // Let required="true" handle.
        }

        Date endDate = (Date) value;

        if (startDate.after(endDate)) {
            inicio.setValid(false);
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Início não pode ser maior que o Fim.", null));
        }

        Long horas = (endDate.getTime() - startDate.getTime()) / (60 * 60 * 1000);
        if (horas > 47) {
            inicio.setValid(false);
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Período deve ser menor que 48 horas.", null));
        }

    }
}
