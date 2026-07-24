package io.github.higur.restful_web_services.domain.user.validators;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import io.github.higur.restful_web_services.domain.shared.exceptions.FieldViolation;
import io.github.higur.restful_web_services.domain.shared.exceptions.ValidationException;
import io.github.higur.restful_web_services.domain.shared.i18n.MessageResolver;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class UserValidator {

    private static final int MINIMUM_AGE = 18;

    private final MessageResolver messageResolver;

    public UserValidator(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    public void validate(String name, String email, String phone, LocalDate birthDate) {
        List<FieldViolation> violations = new ArrayList<>();
        collectNameViolation(name, violations);
        collectEmailViolation(email, violations);
        collectPhoneViolation(phone, violations);
        collectBirthDateViolation(birthDate, violations);
        if (!violations.isEmpty()) {
            throw new ValidationException(messageResolver.resolve("validation.failed"), violations);
        }
    }

    private void collectNameViolation(String name, List<FieldViolation> violations) {
        if (name == null || name.isBlank()) {
            violations.add(new FieldViolation("name", messageResolver.resolve("user.name.required")));
            return;
        }
        if (name.length() < 2) {
            violations.add(new FieldViolation("name", messageResolver.resolve("user.name.min.length")));
        }
    }

    private void collectEmailViolation(String email, List<FieldViolation> violations) {
        if (email == null || email.isBlank()) {
            violations.add(new FieldViolation("email", messageResolver.resolve("user.email.required")));
            return;
        }
        if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            violations.add(new FieldViolation("email", messageResolver.resolve("user.email.invalid")));
        }
    }

    private void collectPhoneViolation(String phone, List<FieldViolation> violations) {
        if (phone == null || phone.isBlank()) return;
        try {
            // regionCode = null forces the phone string itself to carry the country code (E.164, e.g. "+5511912345678").
            // No external content (locale, request header, default region) is used to interpret the number.
            var parsedNumber = PhoneNumberUtil.getInstance().parse(phone, null);
            if (!PhoneNumberUtil.getInstance().isValidNumber(parsedNumber)) {
                violations.add(new FieldViolation("phone", messageResolver.resolve("user.phone.invalid")));
            }
        } catch (NumberParseException ex) {
            violations.add(new FieldViolation("phone", messageResolver.resolve("user.phone.invalid")));
        }

    }

    private void collectBirthDateViolation(LocalDate birthDate, List<FieldViolation> violations) {
        if (birthDate == null) {
            violations.add(new FieldViolation("birthDate", messageResolver.resolve("user.birthdate.required")));
            return;
        }
        if (birthDate.isAfter(LocalDate.now())) {
            violations.add(new FieldViolation("birthDate", messageResolver.resolve("user.birthdate.future")));
            return;
        }
        if (Period.between(birthDate, LocalDate.now()).getYears() < MINIMUM_AGE) {
            violations.add(new FieldViolation("birthDate", messageResolver.resolve("user.birthdate.min.age")));
        }
    }
}
