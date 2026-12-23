package org.normik.descriptive;

public final class Descriptive {
    public static final String MOD_ID = "descriptive";
    public static final String MOD_NAME = "Descriptive";
    public static final Logger LOGGER = new Logger();

    private Descriptive() {}

    public static final class Logger {
        private final System.Logger delegate = System.getLogger(MOD_NAME);

        public void info(String message, Object... args) { log(System.Logger.Level.INFO, message, args); }
        public void warn(String message, Object... args) { log(System.Logger.Level.WARNING, message, args); }
        public void error(String message, Object... args) { log(System.Logger.Level.ERROR, message, args); }

        private void log(System.Logger.Level level, String message, Object... args) {
            Throwable cause = args.length > 0 && args[args.length - 1] instanceof Throwable t ? t : null;
            int valueCount = cause == null ? args.length : args.length - 1;
            String formatted = formatMessage(message, args, valueCount);
            if (cause != null) delegate.log(level, formatted, cause);
            else delegate.log(level, formatted);
        }

        private static String formatMessage(String message, Object[] args, int valueCount) {
            if (valueCount <= 0 || message == null || !message.contains("{}")) return String.valueOf(message);
            StringBuilder sb = new StringBuilder(message.length() + valueCount * 8);
            int argIndex = 0;
            int cursor = 0;
            int placeholder;
            while (argIndex < valueCount && (placeholder = message.indexOf("{}", cursor)) != -1) {
                sb.append(message, cursor, placeholder);
                sb.append(args[argIndex++]);
                cursor = placeholder + 2;
            }
            sb.append(message, cursor, message.length());
            return sb.toString();
        }
    }
}
