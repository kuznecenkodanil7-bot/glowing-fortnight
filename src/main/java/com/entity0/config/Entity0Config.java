package com.entity0.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class Entity0Config extends MidnightConfig {
    @Entry public static boolean enabled = true;
    @Entry public static boolean jumpscares = true;
    @Entry public static boolean worldCorruption = true;
    @Entry public static boolean lightning = true;
    @Entry public static boolean chatGlitches = true;
    @Entry public static boolean onlyOneWatcher = true;

    @Entry(min = 7, max = 15) public static int minRandomJumpscareMinutes = 7;
    @Entry(min = 7, max = 30) public static int maxRandomJumpscareMinutes = 15;
    @Entry(min = 1, max = 100) public static int corruptionRadius = 50;
}
