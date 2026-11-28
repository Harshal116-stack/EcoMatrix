package com.ecomatrix.repository;
import com.ecomatrix.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {
    List<Requirement> findAllByOrderByCreatedAtDesc();
}
