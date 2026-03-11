package data;


import java.util.HashMap;
import java.util.Map;

public enum Color {
    BLACK,
    YELLOW,
    ORANGE,
    GREEN,
    RED,
    WHITE;

    public static final Map<Integer, Color> mapper = new HashMap<>() {{
        put(1, BLACK);
        put(2, YELLOW);
        put(3, ORANGE);
        put(4, GREEN);
        put(5, RED);
        put(6, WHITE);
    }};
}

