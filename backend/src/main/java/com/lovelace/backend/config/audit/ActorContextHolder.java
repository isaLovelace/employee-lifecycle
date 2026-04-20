package com.lovelace.backend.config.audit;

public final class ActorContextHolder {

    private static final ThreadLocal<String> ACTOR = new ThreadLocal<>();
    private ActorContextHolder() {}

    public static void setActor(String actor) {
        ACTOR.set(actor);
    }

    public static String getActor() {
        return ACTOR.get();
    }

    public static void clear() {
        ACTOR.remove();
    }
}
