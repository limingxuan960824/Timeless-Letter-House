package com.timeletter.repository;

import com.timeletter.domain.LetterStatus;
import com.timeletter.entity.Letter;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LetterRepository extends JpaRepository<Letter, Long> {

    boolean existsBySealCode(String sealCode);

    List<Letter> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Letter> findByUserIdAndStatusAndSealTimeBetweenOrderBySealTimeAsc(
            Long userId, LetterStatus status, Instant from, Instant to);

    @Query(
            "SELECT l FROM Letter l WHERE l.status = 'SEALED' AND l.sealTime BETWEEN :from AND :to")
    List<Letter> findSealedExpiringBetween(@Param("from") Instant from, @Param("to") Instant to);
}
