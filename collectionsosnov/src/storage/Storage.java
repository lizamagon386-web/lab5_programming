package storage;

import data.Movie;

import java.util.List;

public interface Storage {
    CollectionInfo info();
    List<Movie> show();
    void add(Movie m);
    void update(int id, Movie m);
    void removeById(int id);
    void clear();
    Movie head();
    Movie removeHead();
    void save();
    void removeAt(int i);
    void addIfMin(Movie m);
    void sort();
    Long sumOfOscarsCount();
    int countLessThanOscarsCount(int oscars);
    List<Integer> printFieldAscendingOscarsCount();
    void load();

}


