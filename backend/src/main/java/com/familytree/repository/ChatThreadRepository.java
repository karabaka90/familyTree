package com.familytree.repository;

import com.familytree.domain.ChatThread;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatThreadRepository extends JpaRepository<ChatThread, Long> {

    @Query("""
            SELECT t FROM ChatThread t
            JOIN FETCH t.user1
            JOIN FETCH t.user2
            WHERE (t.user1.id = :a AND t.user2.id = :b) OR (t.user1.id = :b AND t.user2.id = :a)
            """)
    Optional<ChatThread> findBetweenUsers(@Param("a") Long a, @Param("b") Long b);

    @Query("""
            SELECT t FROM ChatThread t
            JOIN FETCH t.user1
            JOIN FETCH t.user2
            WHERE t.user1.id = :uid OR t.user2.id = :uid
            ORDER BY t.id DESC
            """)
    List<ChatThread> findAllForUser(@Param("uid") Long uid);
}
