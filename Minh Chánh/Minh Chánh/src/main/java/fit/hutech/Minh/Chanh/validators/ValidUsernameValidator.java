package fit.hutech.Minh.Chanh.validators;

import fit.hutech.Minh.Chanh.services.UserService;
import fit.hutech.Minh.Chanh.validators.annotations.ValidUsername;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired; 

public class ValidUsernameValidator implements ConstraintValidator<ValidUsername, String> {

    @Autowired 
    private UserService userService; 

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (userService == null) {
            return true;
        }
        return userService.findByUsername(username).isEmpty();
    }
}