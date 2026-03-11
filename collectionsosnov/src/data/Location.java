package data;

/**
 * @param x    Поле не может быть null
 * @param name Длина строки не должна быть больше 612, Поле не может быть null
 */
public record Location(Long x, double y, int z, String name) implements Comparable<Location> {
    public Location {
        assert x != null;
        assert name != null && name.length() < 612;
    }

    @Override
    public int compareTo(Location o) {
        int xCompare = x.compareTo(o.x);
        if (xCompare!= 0){
            return xCompare;
        }
        int yCompare = Double.compare(y,o.y);
        if (yCompare!= 0){
            return yCompare;
        }
        int zCompare = Integer.compare(z,o.z);
        if (zCompare!= 0){
            return zCompare;
        }
        return name.compareTo(o.name);

    }
}