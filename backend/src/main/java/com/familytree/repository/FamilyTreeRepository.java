package com.familytree.repository;

import com.familytree.domain.FamilyTree;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FamilyTreeRepository extends JpaRepository<FamilyTree, Long> {

    List<FamilyTree> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    Optional<FamilyTree> findByTreeShareKey(UUID treeShareKey);

    List<FamilyTree> findByIsPublicTrueOrderByCreatedAtDesc();
}
