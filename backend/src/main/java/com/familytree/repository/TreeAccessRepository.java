package com.familytree.repository;

import com.familytree.domain.TreeAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TreeAccessRepository extends JpaRepository<TreeAccess, Long> {

    Optional<TreeAccess> findByTreeIdAndUserId(Long treeId, Long userId);

    @Query("""
            SELECT ta FROM TreeAccess ta
            JOIN FETCH ta.tree
            WHERE ta.user.id = :userId
            """)
    List<TreeAccess> findByUserId(@Param("userId") Long userId);
}
