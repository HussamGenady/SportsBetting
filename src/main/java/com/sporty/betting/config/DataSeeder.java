package com.sporty.betting.config;

import com.sporty.betting.entity.Bet;
import com.sporty.betting.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final BetRepository betRepository;

    @Override
    public void run(String... args) {
        List<Bet> seedBets = List.of(
                // EVT-001: Man City vs Arsenal
                Bet.builder()
                        .userId("user-001")
                        .eventId("EVT-001")
                        .eventMarketId("MKT-MATCH-WINNER")
                        .eventWinnerId("TEAM-MCI")
                        .betAmount(new BigDecimal("100.00"))
                        .build(),
                Bet.builder()
                        .userId("user-002")
                        .eventId("EVT-001")
                        .eventMarketId("MKT-MATCH-WINNER")
                        .eventWinnerId("TEAM-ARS")
                        .betAmount(new BigDecimal("50.00"))
                        .build(),
                Bet.builder()
                        .userId("user-003")
                        .eventId("EVT-001")
                        .eventMarketId("MKT-MATCH-WINNER")
                        .eventWinnerId("TEAM-MCI")
                        .betAmount(new BigDecimal("200.00"))
                        .build(),

                // EVT-002: Djokovic vs Alcaraz
                Bet.builder()
                        .userId("user-004")
                        .eventId("EVT-002")
                        .eventMarketId("MKT-MATCH-WINNER")
                        .eventWinnerId("PLAYER-DJK")
                        .betAmount(new BigDecimal("75.00"))
                        .build(),
                Bet.builder()
                        .userId("user-005")
                        .eventId("EVT-002")
                        .eventMarketId("MKT-MATCH-WINNER")
                        .eventWinnerId("PLAYER-ALC")
                        .betAmount(new BigDecimal("120.00"))
                        .build()
        );

        betRepository.saveAll(seedBets);
        log.info("✅  DataSeeder: {} sample bets loaded into H2.", seedBets.size());
    }
}
