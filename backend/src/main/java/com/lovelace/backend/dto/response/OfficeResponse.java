package com.lovelace.backend.dto.response;

/**
 * Data Transfer Object for Office response.
 *
 * @param id   the ID of the office
 * @param name the name of the office
 * @param city the city where the office is located
 */
public record OfficeResponse(Long id, String name, String city) {

}
