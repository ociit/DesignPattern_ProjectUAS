package autoreport.scheduler;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ReportScheduler {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Runnable exportJob;

    public ReportScheduler(Runnable exportJob) {
        this.exportJob = exportJob;
    }

    public void runPeriodic(int intervalSeconds, int maxCycles) {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger cycle = new AtomicInteger(0);

        System.out.printf("%n[SCHEDULER] Aktif: setiap %d detik (%d siklus).%n", intervalSeconds, maxCycles);
        executor.scheduleAtFixedRate(() -> {
            int current = cycle.incrementAndGet();
            System.out.printf("%n[SCHEDULER - %s] Siklus otomatis %d/%d%n",
                    LocalTime.now().format(TIME_FMT), current, maxCycles);
            exportJob.run();

            if (current >= maxCycles) {
                System.out.println("\n[SCHEDULER] Seluruh siklus otomatis selesai.");
                executor.shutdown();
                latch.countDown();
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);

        awaitCompletion(executor, latch);
    }

    public void runAtTime(LocalTime targetTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime target = LocalDateTime.of(LocalDate.now(), targetTime);
        if (!target.isAfter(now)) target = target.plusDays(1);

        long delaySeconds = Duration.between(now, target).getSeconds();
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        CountDownLatch latch = new CountDownLatch(1);

        System.out.printf("%n[SCHEDULER] Menunggu pukul %s (eksekusi dalam %d detik)...%n",
                targetTime.format(TIME_FMT), delaySeconds);
        executor.schedule(() -> {
            System.out.printf("%n[SCHEDULER - %s] Waktu target tercapai!%n", LocalTime.now().format(TIME_FMT));
            exportJob.run();
            executor.shutdown();
            latch.countDown();
        }, delaySeconds, TimeUnit.SECONDS);

        awaitCompletion(executor, latch);
    }

    private void awaitCompletion(ScheduledExecutorService executor, CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
    }
}