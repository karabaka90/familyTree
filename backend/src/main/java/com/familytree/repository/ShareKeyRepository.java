package com.familytree.repository;

import com.familytree.domain.ShareKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ShareKeyRepository extends JpaRepository<ShareKey, Long> {

    Optional<ShareKey> findByKeyAndEnabledIsTrue(UUID key);

    @Query("""
            SELECT sk FROM ShareKey sk
            JOIN FETCH sk.person p
            JOIN FETCH p.tree
            WHERE sk.key = :key AND sk.enabled = true
            """)
    Optional<ShareKey> findActiveByKeyFetched(@Param("key") UUID key);

    @Modifying
    @Query("DELETE FROM ShareKey sk WHERE sk.person.id = :personId")
    void deleteByPersonId(@Param("personId") UUID personId);
}
