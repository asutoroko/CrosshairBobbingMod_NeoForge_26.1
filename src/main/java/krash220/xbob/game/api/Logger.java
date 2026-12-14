package krash220.xbob.game.api;

import com.mojang.logging.LogUtils;

public class Logger {

    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    public static void info(String message, Object... args) {
        LOGGER.info(message, args);
    }

    public static void warn(String message, Object... args) {
        LOGGER.warn(message, args);
    }

    public static void error(String message, Object... args) {
        LOGGER.error(message, args);
    }
}
