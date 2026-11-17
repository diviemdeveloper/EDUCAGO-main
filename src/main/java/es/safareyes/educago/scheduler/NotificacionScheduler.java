package es.safareyes.educago.scheduler;

import es.safareyes.educago.service.IEventoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionScheduler {

    private final IEventoService eventoService;

    @Scheduled(cron = "${app.scheduler.eventos-cron:0 */15 * * * *}", zone = "Europe/Madrid")
    public void ejecutarTareasPeriodicas() {
        int finalizados = eventoService.procesarEventosFinalizados();
        int recordatorios = eventoService.enviarRecordatoriosProximos();
        log.info("Scheduler EDUCAGO ejecutado: eventosFinalizados={}, recordatoriosEnviados={}",
                finalizados, recordatorios);
    }
}