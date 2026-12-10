package org.example;

public interface Formatter {
    String format(Logger.LogLevel level, String name, String message);

    static String fillMessage(String message, Object... args) {
        if (message == null) return "null";
        if (args == null || args.length == 0) return message;

        StringBuilder out = new StringBuilder();
        int next = 0;
        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            if (c != '%') {
                out.append(c);
            } else if (i + 1 < message.length() && message.charAt(i + 1) == '%') {
                out.append('%');
                i++;
            } else if (next < args.length) {
                out.append(args[next++]);
            } else {
                out.append('%');
            }
        }
        return out.toString();
    }
}
