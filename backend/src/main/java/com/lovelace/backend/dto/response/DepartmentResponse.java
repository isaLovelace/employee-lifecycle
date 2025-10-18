package com.lovelace.backend.dto.response;

/**
 * Data Transfer Object for Department response.
 *
 * @param id   the ID of the department
 * @param name the name of the department
 */
public record DepartmentResponse(Long id, String name) {

}
