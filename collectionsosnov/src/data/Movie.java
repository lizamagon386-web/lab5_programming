package data;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Movie implements Comparable<Movie>{
    private final Integer id;
    private String name;
    private Coordinates coordinates;
    private final LocalDate creationDate;
    private Integer oscarsCount;
    private MovieGenre genre;
    private MpaaRating mpaaRating;
    private Person screenwriter;


    private static final Set<Integer> ids = new HashSet<>() {{
        add(0);
    }};

    private static Integer generateID() {
        int res = 0;
        while (ids.contains(res))
            res = (int) (Math.random() * Integer.MAX_VALUE);
        ids.add(res);
        return res;
    }

    // КОНСТРУКТОР 1: Для создания новых фильмов (через команду add)
    public Movie(String name, Coordinates coordinates, Integer oscarsCount, MovieGenre genre, MpaaRating mpaaRating, Person screenwriter) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Имя не может быть пустым");
        if (coordinates == null) throw new IllegalArgumentException("Координаты не могут быть null");
        if (genre == null) throw new IllegalArgumentException("Жанр не может быть null");
        if (mpaaRating == null) throw new IllegalArgumentException("Рейтинг не может быть null");

        this.id = generateID();
        this.creationDate = LocalDate.now();
        this.name = name;
        this.coordinates = coordinates;
        this.oscarsCount = oscarsCount;
        this.genre = genre;
        this.mpaaRating = mpaaRating;
        this.screenwriter = screenwriter;
    }


    public Movie(Integer id, String name, Coordinates coordinates, LocalDate creationDate, Integer oscarsCount, MovieGenre genre, MpaaRating mpaaRating, Person screenwriter) {
        this.id = id;
        this.creationDate = creationDate;
        this.name = name;
        this.coordinates = coordinates;
        this.oscarsCount = oscarsCount;
        this.genre = genre;
        this.mpaaRating = mpaaRating;
        this.screenwriter = screenwriter;

        ids.add(id);
    }

    @Override
    public String toString() {
        return "Movie {" +
                "\n\tid: " + id +
                "\n\tname: " + name +
                "\n\tcoordinates: " + coordinates +
                "\n\tcreationDate: " + creationDate +
                "\n\toscarsCount: " + oscarsCount +
                "\n\tgenre: " + genre +
                "\n\tmpaaRating: " + mpaaRating +
                "\n\tscreenwriter: " + screenwriter +
                "\n}";
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public Coordinates getCoordinates() { return coordinates; }
    public LocalDate getCreationDate() { return creationDate; }
    public Integer getOscarsCount() { return oscarsCount; }
    public MovieGenre getGenre() { return genre; }
    public MpaaRating getMpaaRating() { return mpaaRating; }
    public Person getScreenwriter() { return screenwriter; }

    public void setName(String name) { this.name = name; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    public void setOscarsCount(Integer oscarsCount) { this.oscarsCount = oscarsCount; }
    public void setGenre(MovieGenre genre) { this.genre = genre; }
    public void setMpaaRating(MpaaRating mpaaRating) { this.mpaaRating = mpaaRating; }
    public void setScreenwriter(Person screenwriter) { this.screenwriter = screenwriter; }

    @Override
    public int compareTo(Movie o) {
        if (this.name == null || o.name == null) return 0;
        int nameCompare = name.compareTo(o.name);
        if (nameCompare != 0) return nameCompare;
        return Integer.compare(this.id, o.id);}}