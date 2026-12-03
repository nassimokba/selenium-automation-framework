package com.nassimokba.utils;

import java.util.Locale;

public class OSUtils {

    public static boolean isWindows() {
        String os = getOS();
        return os.contains("win");
    }

    public static boolean isMacOS() {
        String os = getOS();
        return os.contains("mac");
    }

    private static String getOS() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        return os;
    }
}
