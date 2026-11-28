package com.ecomatrix.service;
import com.ecomatrix.entity.Requirement;
import com.ecomatrix.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RequirementService {
    private final RequirementRepository requirementRepository;
    public RequirementService(RequirementRepository requirementRepository) { this.requirementRepository = requirementRepository; }
    public Requirement save(Requirement requirement) { return requirementRepository.save(requirement); }
    public List<Requirement> findAll() { return requirementRepository.findAllByOrderByCreatedAtDesc(); }
}
