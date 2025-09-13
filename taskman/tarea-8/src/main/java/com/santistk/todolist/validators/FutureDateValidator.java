package com.santistk.todolist.validators;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

import java.time.LocalDate;

@FacesValidator("futureDateValidator")
public class FutureDateValidator implements Validator<LocalDate> {
    
    @Override
    public void validate(FacesContext context, UIComponent component, LocalDate value) throws ValidatorException {
        if (value == null) {
            return; // Dejamos que el required validator maneje esto si es necesario
        }
        
        LocalDate today = LocalDate.now();
        
        if (value.isBefore(today)) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Fecha inválida", "La fecha de vencimiento no puede ser anterior a hoy");
            throw new ValidatorException(message);
        }
    }
}


