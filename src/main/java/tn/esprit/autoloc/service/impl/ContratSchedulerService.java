package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        List<Contrat> contrats = contratRepository.findByReservation_DateFinBetween(
                aujourdHui, aujourdHui.plusDays(2));

        contrats.forEach(contrat ->
                log.info("Le contrat {} arrive à échéance le {}",
                        contrat.getIdContrat(), contrat.getReservation().getDateFin()));
    }
}
