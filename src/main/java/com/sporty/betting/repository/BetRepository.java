package com.sporty.betting.repository;

import com.sporty.betting.entity.Bet;
import com.sporty.betting.enums.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BetRepository extends JpaRepository<Bet, UUID> {

    /**
     * Find all bets for a given event, regardless of status.
     */
    List<Bet> findByEventId(String eventId);

    /**
     * Find only PENDING bets for a given event — these are the ones to settle.
     */
    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);
}
