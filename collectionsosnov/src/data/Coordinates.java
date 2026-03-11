package data;

/**
 * @param x Значение поля должно быть больше -93
 */
public record Coordinates(int x, double y) implements Comparable<Coordinates>{
    public Coordinates {
        assert x > -93;
    }

    @Override
    public int compareTo(Coordinates o) {
        if (x == o.x){
            return Double.compare(y,o.y);
        }
        return Integer.compare(x,o.x);
    }
}