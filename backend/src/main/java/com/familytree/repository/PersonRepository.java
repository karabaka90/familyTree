package com.familytree.repository;

import com.familytree.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, UUID> {

    List<Person> findByTreeId(Long treeId);

    @Query("""
            SELECT p FROM Person p
            JOIN FETCH p.tree t
            JOIN FETCH t.owner
            JOIN FETCH p.createdBy
            WHERE p.id = :id
            """)
    Optional<Person> findByIdFetched(@Param("id") UUID id);

    @Query("""
            SELECT p FROM Person p
            JOIN FETCH p.tree t
            JOIN FETCH t.owner
            WHERE t.id <> :treeId
            """)
    List<Person> findAllFromOtherTreesFetched(@Param("treeId") Long treeId);
}
