package br.com.stockguard.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CnpjValidator implements ConstraintValidator<ValidCnpj, String> {

    private static final int[] FIRST_WEIGHTS = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank handles null/blank separately
        }
        return isValidCnpj(value);
    }

    public static String normalize(String cnpj) {
        if (cnpj == null) {
            return null;
        }
        return cnpj.replaceAll("\\D", "");
    }

    public static boolean isValidCnpj(String rawCnpj) {
        if (rawCnpj == null) {
            return false;
        }
        String digits = normalize(rawCnpj);
        if (digits.length() != 14) {
            return false;
        }
        if (digits.chars().distinct().count() == 1) {
            return false;
        }
        int firstDigit = calculateDigit(digits, FIRST_WEIGHTS);
        int secondDigit = calculateDigit(digits, SECOND_WEIGHTS);
        return (digits.charAt(12) - '0') == firstDigit
                && (digits.charAt(13) - '0') == secondDigit;
    }

    private static int calculateDigit(String digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (digits.charAt(i) - '0') * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
