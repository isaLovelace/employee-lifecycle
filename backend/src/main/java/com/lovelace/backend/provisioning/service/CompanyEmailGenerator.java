package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.repository.EmployeeRepository;
import com.lovelace.backend.shared.util.StringNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyEmailGenerator {

    private static final String EMAIL_DOMAIN = "@company.com";

    private final EmployeeRepository employeeRepository;

    public String generateUniqueCompanyEmail(final Employee employee) {
        final String firstName = StringNormalizer.normalizeForEmail(employee.getFirstName());
        final String lastName = StringNormalizer.normalizeForEmail(employee.getLastName());
        final String baseEmail = firstName.charAt(0) + lastName;

        return ensureEmailUniqueness(baseEmail);
    }


    private String ensureEmailUniqueness(final String baseEmail) {
        final String plainEmail = baseEmail + EMAIL_DOMAIN;

        if (!employeeRepository.existsByEmail(plainEmail)) {
            return plainEmail;
        }

        final List<String> matchingEmails = fetchMatchingEmails(baseEmail);
        final int nextSuffix = evaluateNextSuffix(matchingEmails, baseEmail);
        return baseEmail + nextSuffix + EMAIL_DOMAIN;
    }

    private List<String> fetchMatchingEmails(final String baseEmail) {
        return employeeRepository.findByEmailStartingWith(baseEmail)
                .stream()
                .map(Employee::getEmail)
                .toList();
    }

    private int evaluateNextSuffix(final List<String> matchingEmails, final String baseEmail) {
        final int maxSuffix = matchingEmails.stream()
                .map(email -> email.substring(baseEmail.length(), email.indexOf('@')))
                .filter(suffix -> !suffix.isEmpty() && suffix.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return maxSuffix + 1;
    }
}
