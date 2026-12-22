package ru.netology.events;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class EventLog {

    private final ConcurrentLinkedQueue<Event> events = new ConcurrentLinkedQueue<>();
    private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

    public void record(Event event) {
        events.add(event);
        counts.merge(event.action(), 1, Integer::sum);
    }

    public List<Event> getEvents() {
        return List.copyOf(events);
    }

    public Map<String, Integer> getCounts() {
        return Map.copyOf(counts);
    }
}
