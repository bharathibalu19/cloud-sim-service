package com.bharathi.cloudsim;

import java.time.Instant;

/** Base class (abstraction + encapsulation) for every simulated cloud resource. */
public abstract class Resource {
    private final String id;
    private final String name;
    private final Instant createdAt = Instant.now();
    private ResourceState state = ResourceState.STOPPED;

    protected Resource(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.id = id;
        this.name = name.trim();
    }

    /** Resource type label, e.g. "vm" or "bucket" (polymorphism). */
    public abstract String type();

    /** Simulated cost per hour while the resource is running. */
    public abstract double hourlyCost();

    public synchronized void start() {
        if (state == ResourceState.RUNNING) {
            throw new IllegalStateException(id + " is already running");
        }
        state = ResourceState.RUNNING;
    }

    public synchronized void stop() {
        if (state == ResourceState.STOPPED) {
            throw new IllegalStateException(id + " is already stopped");
        }
        state = ResourceState.STOPPED;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public synchronized ResourceState getState() { return state; }
    public Instant getCreatedAt() { return createdAt; }

    protected String extraJson() { return ""; }

    public String toJson() {
        return "{\"id\":\"" + Json.escape(id) + "\",\"name\":\"" + Json.escape(name)
                + "\",\"type\":\"" + type() + "\",\"state\":\"" + getState()
                + "\",\"hourlyCost\":" + String.format("%.4f", hourlyCost())
                + extraJson() + "}";
    }
}
