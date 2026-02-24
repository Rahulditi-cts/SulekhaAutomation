package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Log {
    private Log() {}

    public static Logger get(Class<?> clazz) {

        return LogManager.getLogger(clazz);
    }
}