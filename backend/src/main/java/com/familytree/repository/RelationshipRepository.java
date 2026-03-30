package com.familytree.repository;

import com.familytree.domain.Relationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RelationshipRepository extends JpaRepository<Relationship, Long> {

    @Query("""
            SELECT r FROM Relationship r
            WHERE r.person1.id = :pid OR r.person2.id = :pid
            """)
    List<Relationship> findAllForPerson(@Param("pid") UUID personId);

    @Query("""
            SELECT r FROM Relationship r
            WHERE r.person1.tree.id = :treeId AND r.person2.tree.id = :treeId
            """)
    List<Relationship> findByTreeId(@Param("treeId") Long treeId);

    @Modifying
    @Query("DELETE FROM Relationship r WHERE r.person1.id = :pid OR r.person2.id = :pid")
    void deleteAllInvolvingPerson(@Param("pid") UUID personId);
}
