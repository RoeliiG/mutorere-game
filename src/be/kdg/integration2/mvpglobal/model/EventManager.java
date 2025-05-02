package be.kdg.integration2.mvpglobal.model;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;

/**
 * Handles event communication between model and view components.
 * Implements a simple observer pattern for triggering events.
 */
public class EventManager {
    public static final EventType<Event> TRIGGER_EVENT = new EventType<>("TRIGGER");
    private static EventHandler<Event> handler;

    public static void setOnTrigger(EventHandler<Event> handler) {
        EventManager.handler = handler;
    }

    public static void trigger() {
        if (handler != null) {
            handler.handle(new Event(TRIGGER_EVENT));
        }
    }
}