package com.br.granja.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CpfConstraintValidator implements ConstraintValidator<ValidCpf, String> {

    @Override
    public boolean isValid(String cpf, ConstraintValidatorContext context) {
        if (cpf == null || cpf.isBlank()) {
            return false;
        }

        // Normaliza CPF (somente números)
        String documento = cpf.replaceAll("\\D", "");

        // CPF precisa ter 11 dígitos e não pode ser sequência repetida
        if (documento.length() != 11 || documento.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += Character.getNumericValue(documento.charAt(i)) * (10 - i);
            }

            int resto = soma % 11;
            int digito1 = resto < 2 ? 0 : 11 - resto;

            soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += Character.getNumericValue(documento.charAt(i)) * (11 - i);
            }

            soma += digito1 * 2;
            resto = soma % 11;
            int digito2 = resto < 2 ? 0 : 11 - resto;

            return digito1 == Character.getNumericValue(documento.charAt(9)) &&
                   digito2 == Character.getNumericValue(documento.charAt(10));

        } catch (Exception e) {
            return false;
        }
    }
}
