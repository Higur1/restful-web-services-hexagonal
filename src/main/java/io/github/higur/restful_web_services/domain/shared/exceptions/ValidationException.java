package io.github.higur.restful_web_services.domain.shared.exceptions;

import java.util.List;

public class ValidationException extends DomainException{

    private final List<FieldViolation> violations;

    public ValidationException(String message, List<FieldViolation> violations){
        super(message);
        this.violations = violations;
    }

    public List<FieldViolation> getViolations(){
        return violations;
    }
}
