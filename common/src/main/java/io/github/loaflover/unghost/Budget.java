package io.github.loaflover.unghost;

/** A token bucket: allows short bursts, but only so much per second over time. */
final class Budget {
    private final double capacity;
    private final double perNano;
    private double tokens;
    private long last;

    Budget(double capacity, double perSecond, long now) {
        this.capacity = capacity;
        this.perNano = perSecond / 1e9;
        this.tokens = capacity;
        this.last = now;
    }

    boolean take(double cost, long now) {
        tokens = Math.min(capacity, tokens + (now - last) * perNano);
        last = now;
        if (tokens < cost) return false;
        tokens -= cost;
        return true;
    }
}
