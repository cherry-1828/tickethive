package com.tickethive.show.cache;

import java.util.UUID;

public final class CacheKeys {

    private CacheKeys() {
    }

    public static String movies() {
        return "tickethive:movies";
    }

    public static String movieShows(UUID movieId) {
        return "tickethive:movie:" + movieId + ":shows";
    }

    public static String show(UUID showId) {
        return "tickethive:show:" + showId;
    }

    public static String seats(UUID showId) {
        return "tickethive:show:" + showId + ":seats";
    }
}
