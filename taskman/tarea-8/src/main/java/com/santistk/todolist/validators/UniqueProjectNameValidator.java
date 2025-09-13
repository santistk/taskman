    package com.santistk.todolist.validators;

import com.santistk.todolist.services.ProjectService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;
import jakarta.inject.Inject;

@FacesValidator("uniqueProjectNameValidator")
public class UniqueProjectNameValidator implements Validator<String> {
    
    @Inject
    private ProjectService projectService;
    
    @Override
    public void validate(FacesContext context, UIComponent component, String value) throws ValidatorException {
        if (value == null || value.trim().isEmpty()) {
            return; // Dejamos que el required validator maneje esto
        }
        
        // Obtener el ID del proyecto actual si estamos editando
        Object projectId = component.getAttributes().get("projectId");
        
        boolean isUnique;
        if (projectId != null) {
            // Editando proyecto existente
            isUnique = projectService.isNameUniqueExcludingId(value.trim(), (Long) projectId);
        } else {
            // Nuevo proyecto
            isUnique = projectService.isNameUnique(value.trim());
        }
        
        if (!isUnique) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nombre duplicado", "Ya existe un proyecto con este nombre");
            throw new ValidatorException(message);
        }
    }
}


