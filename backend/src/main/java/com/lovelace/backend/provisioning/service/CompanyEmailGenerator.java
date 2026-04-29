package com.lovelace.backend.provisioning.service;

import com.lovelace.backend.employee.entity.Employee;
import com.lovelace.backend.employee.repository.EmployeeRepository;
import com.lovelace.backend.shared.util.StringNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyEmailGenerator {

    private static final String EMAIL_DOMAIN = "@company.com";

    private final EmployeeRepository employeeRepository;

    String generateUniqueCompanyEmail(final Employee employee) {

        log.info("Generating company Email");

        final String firstName = StringNormalizer.normalizeForEmail(employee.getFirstName());
        final String lastName = StringNormalizer.normalizeForEmail(employee.getLastName());
        final String baseEmail = firstName.charAt(0) + lastName;
        final String companyEmail = ensureEmailUniqueness(baseEmail);

        log.info("Generated unique company email : {}", companyEmail);

        return companyEmail;
    }


    private String ensureEmailUniqueness(final String baseEmail) {
        final String plainEmail = baseEmail + EMAIL_DOMAIN;
        log.info("Ensuring generated email is unique : {}", plainEmail);
        final List<String> matchingEmails = fetchMatchingEmails(baseEmail);

        if (matchingEmails.isEmpty()) {
            log.info("Generated email is unique");
            return plainEmail;
        }

        log.info("Generated email is duplicated, regenerating the next available email");
        return baseEmail + evaluateNextSuffix(matchingEmails, baseEmail) + EMAIL_DOMAIN;
    }

    private List<String> fetchMatchingEmails(final String baseEmail) {
        log.info("Fetching Matching Emails");
        final List<String> matchingEmails = employeeRepository.findByEmailStartingWith(baseEmail)
                .stream()
                .map(Employee::getEmail)
                .toList();

        log.info("Matching emails are : {}", matchingEmails.isEmpty()? "no matching emails":matchingEmails);
        return matchingEmails;
    }

    private int evaluateNextSuffix(final List<String> matchingEmails, final String baseEmail) {
        log.info("Evaluating next suffix");
        final int maxSuffix = matchingEmails.stream()
                .map(email -> email.substring(baseEmail.length(), email.indexOf('@')))
                .filter(suffix -> !suffix.isEmpty() && suffix.chars().allMatch(Character::isDigit))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return maxSuffix + 1;
    }
}
