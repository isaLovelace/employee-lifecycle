package com.lovelace.backend.repository;

import com.lovelace.backend.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Office entity operations.
 */
@Repository
public interface OfficeRepository extends JpaRepository<Office,Long> {

}
