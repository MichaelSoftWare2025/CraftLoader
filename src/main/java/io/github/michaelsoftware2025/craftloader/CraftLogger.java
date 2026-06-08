package io.github.michaelsoftware2025.craftloader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CraftLogger {
    private static final Logger LOGGER = LogManager.getLogger("CraftLoader");

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warn(String message) {
        LOGGER.warn(message);
    }

    public static void error(String message) {
        LOGGER.error(message);
    }

    public static void error(String message, Throwable t) {
        LOGGER.error(message, t);
    }

    public static void debug(String message) {
        LOGGER.debug(message);
    }

    public static void trace(String message) {
        LOGGER.trace(message);
    }
}