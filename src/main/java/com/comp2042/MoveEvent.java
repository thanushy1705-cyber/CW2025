package com.comp2042;

/**
 * Represents an action performed in the Tetris game, such as moving or rotating
 * the active brick. Stores both the type of event and the source that triggered it.
 */
public final class MoveEvent {
    private final EventType eventType;
    private final EventSource eventSource;

    /**
     * Creates a new movement event with the specified action type and event source.
     *
     * @param eventType   the type of movement or rotation event
     * @param eventSource the origin of the event (user input or thread)
     */
    public MoveEvent(EventType eventType, EventSource eventSource) {
        this.eventType = eventType;
        this.eventSource = eventSource;
    }

    /**
     * Returns the type of movement or rotation represented by this event.
     *
     * @return the event type
     */
    public EventType getEventType() {
        return eventType;
    }

    /**
     * Returns the origin of the event (e.g., USER or THREAD).
     *
     * @return the event source
     */
    public EventSource getEventSource() {
        return eventSource;
    }
}
