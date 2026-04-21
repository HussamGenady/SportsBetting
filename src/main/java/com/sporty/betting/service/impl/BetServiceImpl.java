package com.sporty.betting.service.impl;

import com.sporty.betting.dto.BetRequest;
import com.sporty.betting.dto.BetResponse;
import com.sporty.betting.entity.Bet;
import com.sporty.betting.repository.BetRepository;
import com.sporty.betting.service.BetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BetServiceImpl implements BetService {

    private final BetRepository betRepository;

    @Override
    public BetResponse placeBet(BetRequest request) {
        Bet bet = Bet.builder()
                .userId(request.getUserId())
                .eventId(request.getEventId())
                .eventMarketId(request.getEventMarketId())
                .eventWinnerId(request.getEventWinnerId())
                .betAmount(request.getBetAmount())
                .build();

        Bet saved = betRepository.save(bet);
        log.info("🎲 New bet placed: betId={} userId={} eventId={}",
                saved.getBetId(), saved.getUserId(), saved.getEventId());
        return toResponse(saved);
    }

    @Override
    public List<BetResponse> getAllBets() {
        return betRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BetResponse getBetById(UUID betId) {
        Bet bet = betRepository.findById(betId)
                .orElseThrow(() -> new IllegalArgumentException("Bet not found: " + betId));
        return toResponse(bet);
    }

    private BetResponse toResponse(Bet bet) {
        return BetResponse.builder()
                .betId(bet.getBetId())
                .userId(bet.getUserId())
                .eventId(bet.getEventId())
                .eventMarketId(bet.getEventMarketId())
                .eventWinnerId(bet.getEventWinnerId())
                .betAmount(bet.getBetAmount())
                .status(bet.getStatus())
                .createdAt(bet.getCreatedAt())
                .settledAt(bet.getSettledAt())
                .build();
    }
}
