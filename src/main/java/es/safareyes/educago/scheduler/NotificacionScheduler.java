package es.safareyes.educago.scheduler;

import es.safareyes.educago.service.INotificacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificacionScheduler {

    private final INotificacionService notificacionService;

    @Scheduled(cron = "${app.scheduler.cron:0 */15 * * * *}")
    public void ejecutarTareasPeriodicas() {
        log.info("Ejecutando tareas programadas de EDUCAGO...");
        notificacionService.finalizarEventosTerminados();
        notificacionService.enviarRecordatorios24Horas();
        notificacionService.enviarRecordatorios1Hora();
    }
}