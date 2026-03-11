package storage;

import data.*;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MovieCollection implements Storage {
    private final Stack<Movie> stack;
    private final LocalDate creationDate;

    private final String envVariableName = "MOVIE_DATA_PATH";
    private final String defaultPath = "datata.xml";

    public MovieCollection() {
        this.stack = new Stack<>();
        this.creationDate = LocalDate.now();
    }


    private String getFilePath() {
        String path = System.getenv(envVariableName);
        if (path == null || path.isEmpty()) {
            return defaultPath;
        }
        return path;
    }

    @Override
    public CollectionInfo info() {
        return new CollectionInfo(creationDate, stack.size());
    }

    @Override
    public List<Movie> show() {
        return new ArrayList<>(stack);
    }

    @Override
    public void add(Movie m) {
        stack.push(m);
    }

    @Override
    public void update(int id, Movie m) {
        for (Movie movie : stack) {
            if (movie.getId() == id) {
                movie.setName(m.getName());
                movie.setCoordinates(m.getCoordinates());
                movie.setGenre(m.getGenre());
                movie.setScreenwriter(m.getScreenwriter());
                movie.setMpaaRating(m.getMpaaRating());
                movie.setOscarsCount(m.getOscarsCount());
                return;
            }
        }
    }

    @Override
    public void save() {
        String fileName = getFilePath();

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("collection");
            doc.appendChild(root);

            for (Movie movie : stack) {
                Element movieEl = doc.createElement("movie");
                movieEl.setAttribute("id", String.valueOf(movie.getId()));
                movieEl.setAttribute("creationDate", movie.getCreationDate().toString());

                addChild(doc, movieEl, "name", movie.getName());

                Element coords = doc.createElement("coordinates");
                coords.setAttribute("x", String.valueOf(movie.getCoordinates().x()));
                coords.setAttribute("y", String.valueOf(movie.getCoordinates().y()));
                movieEl.appendChild(coords);

                if (movie.getOscarsCount() != null)
                    addChild(doc, movieEl, "oscarsCount", String.valueOf(movie.getOscarsCount()));

                addChild(doc, movieEl, "genre", movie.getGenre().toString());
                addChild(doc, movieEl, "mpaaRating", movie.getMpaaRating().toString());

                if (movie.getScreenwriter() != null) {
                    Element sw = doc.createElement("screenwriter");
                    Person p = movie.getScreenwriter();
                    addChild(doc, sw, "name", p.name());
                    addChild(doc, sw, "weight", String.valueOf(p.weight()));
                    addChild(doc, sw, "eyeColor", p.eyeColor().toString());
                    addChild(doc, sw, "hairColor", p.hairColor().toString());

                    if (p.location() != null) {
                        Element loc = doc.createElement("location");
                        loc.setAttribute("x", String.valueOf(p.location().x()));
                        loc.setAttribute("y", String.valueOf(p.location().y()));
                        loc.setAttribute("z", String.valueOf(p.location().z()));
                        addChild(doc, loc, "name", p.location().name());
                        sw.appendChild(loc);
                    }
                    movieEl.appendChild(sw);
                }
                root.appendChild(movieEl);
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            System.out.println("Коллекция успешно сохранена в" + fileName);
        } catch (Exception e) {
            System.err.println("Ошибка при сохранении: " + e.getMessage());
        }
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element child = doc.createElement(name);
        child.appendChild(doc.createTextNode(value != null ? value : ""));
        parent.appendChild(child);
    }

    public void load() {
        String fileName = getFilePath();
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Файл не найден будет создана пустая коллекция.");
            return;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);
            NodeList movieList = doc.getElementsByTagName("movie");

            stack.clear();

            for (int i = 0; i < movieList.getLength(); i++) {
                Element movieEl = (Element) movieList.item(i);

                int id = Integer.parseInt(movieEl.getAttribute("id"));
                LocalDate creationDate = LocalDate.parse(movieEl.getAttribute("creationDate"));
                String name = movieEl.getElementsByTagName("name").item(0).getTextContent();

                Element coordEl = (Element) movieEl.getElementsByTagName("coordinates").item(0);
                Coordinates coords = new Coordinates(
                        (int) Double.parseDouble(coordEl.getAttribute("x")),
                        Double.parseDouble(coordEl.getAttribute("y"))
                );

                Integer oscars = null;
                NodeList oscarsTags = movieEl.getElementsByTagName("oscarsCount");
                if (oscarsTags.getLength() > 0) {
                    oscars = Integer.parseInt(oscarsTags.item(0).getTextContent());
                }

                MovieGenre genre = MovieGenre.valueOf(movieEl.getElementsByTagName("genre").item(0).getTextContent());
                MpaaRating rating = MpaaRating.valueOf(movieEl.getElementsByTagName("mpaaRating").item(0).getTextContent());

                Person screenwriter = null;
                NodeList swTags = movieEl.getElementsByTagName("screenwriter");
                if (swTags.getLength() > 0) {
                    Element swEl = (Element) swTags.item(0);
                    String pName = swEl.getElementsByTagName("name").item(0).getTextContent();
                    int weight = (int) Double.parseDouble(swEl.getElementsByTagName("weight").item(0).getTextContent());
                    Color eyes = Color.valueOf(swEl.getElementsByTagName("eyeColor").item(0).getTextContent());
                    Color hair = Color.valueOf(swEl.getElementsByTagName("hairColor").item(0).getTextContent());

                    Location loc = null;
                    NodeList locTags = swEl.getElementsByTagName("location");
                    if (locTags.getLength() > 0) {
                        Element locEl = (Element) locTags.item(0);
                        loc = new Location(
                                Long.parseLong(locEl.getAttribute("x")),
                                Double.parseDouble(locEl.getAttribute("y")),
                                Integer.parseInt(locEl.getAttribute("z")),
                                locEl.getElementsByTagName("name").item(0).getTextContent()
                        );
                    }
                    screenwriter = new Person(pName, weight, eyes, hair, loc);
                }


                Movie movie = new Movie(id, name, coords, creationDate, oscars, genre, rating, screenwriter);
                stack.push(movie);
            }
            System.out.println("Коллекция успешно загружена, элементов: " + stack.size());
        } catch (Exception e) {
            System.err.println("Ошибка при загрузке: " + e.getMessage());
        }
    }


    @Override public void removeById(int id) { stack.removeIf(m -> m.getId() == id); }
    @Override public void clear() { stack.clear(); }
    @Override public Movie head() { return stack.isEmpty() ? null : stack.firstElement(); }
    @Override public Movie removeHead() { return stack.isEmpty() ? null : stack.remove(0); }
    @Override public void removeAt(int i) { if (i >= 0 && i < stack.size()) stack.remove(i); }
    @Override public Long sumOfOscarsCount() { return stack.stream().mapToLong(m -> m.getOscarsCount() == null ? 0 : m.getOscarsCount()).sum(); }
    @Override public int countLessThanOscarsCount(int oscars) { return (int) stack.stream().filter(m -> m.getOscarsCount() != null && m.getOscarsCount() < oscars).count(); }
    @Override public void addIfMin(Movie m) { if (stack.isEmpty() || m.compareTo(Collections.min(stack)) < 0) stack.add(m); }
    @Override public void sort() { Collections.sort(stack); }
    @Override public List<Integer> printFieldAscendingOscarsCount() { return stack.stream().map(Movie::getOscarsCount).filter(Objects::nonNull).sorted().collect(Collectors.toList()); }
}