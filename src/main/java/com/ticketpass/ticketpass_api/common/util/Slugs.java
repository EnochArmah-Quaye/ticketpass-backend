package com.ticketpass.ticketpass_api.common.util;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Locale;

public class Slugs {

    private static final SecureRandom RND = new SecureRandom();
    private Slugs() {}

    public static String from(String title) {
        String base = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "") // strip accents
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.length() > 60) base = base.substring(0, 60).replaceAll("- $", "");
        if (base.isEmpty()) base = "event";
        return base + "-" + Integer.toString(RND.nextInt(36 * 36 * 36 * 36), 36); // 4-char suffix
    }
}
