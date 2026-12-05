package ru.skypro.homework.constant;

/**
 * Утилитарный класс с общими константами приложения и ограничениями валидации.
 */
public final class AppConstants {

    public static final String FRONTEND_URL = "http://localhost:3000";
    public static final String ROLE_PREFIX = "ROLE_";

    public static final int USERNAME_MIN = 4;
    public static final int USERNAME_MAX = 32;

    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 16;

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 16;

    public static final int UPDATE_NAME_MIN = 3;
    public static final int UPDATE_NAME_MAX = 10;

    public static final int TITLE_MIN = 4;
    public static final int TITLE_MAX = 32;

    public static final int DESCRIPTION_MIN = 8;
    public static final int DESCRIPTION_MAX = 64;

    public static final int COMMENT_MIN = 8;
    public static final int COMMENT_MAX = 64;

    public static final int PRICE_MIN = 0;
    public static final int PRICE_MAX = 10_000_000;
    public static final String PRICE_MIN_STR = "0";
    public static final String PRICE_MAX_STR = "10000000";

    public static final String PHONE_PATTERN = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}";

    private AppConstants() {
    }
}
