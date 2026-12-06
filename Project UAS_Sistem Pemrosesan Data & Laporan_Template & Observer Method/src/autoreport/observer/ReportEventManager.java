package autoreport.observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Publisher / Event Manager yang mengelola daftar subscriber berdasarkan jenis
 * format laporan (misalnya "CSV", "JSON", "TXT") dan menyalurkan notifikasi
 * hanya ke subscriber yang relevan.
 */
public class ReportEventManager {

    private final Map<String, List<ReportSubscriber>> listeners = new HashMap<>();

    public ReportEventManager(String... eventTypes) {
        for (String eventType : eventTypes) {
            listeners.put(normalizeEvent(eventType), new ArrayList<>());
        }
    }

    public void subscribe(String eventType, ReportSubscriber subscriber) {
        if (eventType == null || subscriber == null) {
            return;
        }
        String key = normalizeEvent(eventType);
        List<ReportSubscriber> users = listeners.computeIfAbsent(key, k -> new ArrayList<>());
        if (!users.contains(subscriber)) {
            users.add(subscriber);
        }
    }

    public void unsubscribe(String eventType, ReportSubscriber subscriber) {
        if (eventType == null || subscriber == null) {
            return;
        }
        List<ReportSubscriber> users = listeners.get(normalizeEvent(eventType));
        if (users != null) {
            users.remove(subscriber);
        }
    }

    public void notifySubscribers(String eventType, String reportTitle, String format,
            String filePath, boolean isSuccess, String message) {
        if (eventType == null) {
            return;
        }
        List<ReportSubscriber> users = listeners.get(normalizeEvent(eventType));
        if (users == null || users.isEmpty()) {
            return;
        }

        for (ReportSubscriber subscriber : new ArrayList<>(users)) {
            subscriber.update(reportTitle, format, filePath, isSuccess, message);
        }
    }

    private String normalizeEvent(String eventType) {
        return eventType.trim().toUpperCase();
    }
}
