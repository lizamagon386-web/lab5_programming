package data;

/**
 * @param name      Поле не может быть null, Строка не может быть пустой
 * @param weight    Значение поля должно быть больше 0
 * @param eyeColor  Поле не может быть null
 * @param hairColor Поле может быть null
 * @param location  Поле может быть null
 */
public record Person(String name, int weight, Color eyeColor, Color hairColor, Location location) implements Comparable<Person> {
    public Person {
        assert name != null;
        assert weight > 0;
        assert eyeColor != null;
    }

    @Override
    public int compareTo(Person o) {
        int nameCompare = name.compareTo(o.name);
        if (nameCompare!= 0){
            return nameCompare;
        }
        int weightCompare = Integer.compare(weight,o.weight);
        if (weightCompare!= 0){
            return weightCompare;
        }
        int eyeCompare = eyeColor.compareTo(o.eyeColor);
        if (eyeCompare!= 0){
            return eyeCompare;
        }
        int hairCompare = hairColor.compareTo(o.hairColor);
        if (hairCompare!= 0){
            return hairCompare;
        }
        return location.compareTo(o.location);
    }
}