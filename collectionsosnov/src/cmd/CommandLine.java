package cmd;

import data.*;
import storage.MovieCollection;

import java.util.*;

public class CommandLine implements Runnable {
    private static final MovieCollection collection = new MovieCollection();

    private static final List<Command> commands = new ArrayList<>() {{
        add(new Command(
                "help",
                x-> help(),
                "вывести справку по доступным командам"));
        add(new Command(
                "info",
                x -> System.out.println(collection.info()),
                "вывести в стандартный поток вывода информацию о коллекции"));
        add(new Command(
                "show",
                x -> {
                    List<Movie> movies = collection.show();
                    if (movies.isEmpty()) {
                        System.out.println("Коллекция пустая");
                    } else {
                        show(movies);
                    }
                },
                "вывести в стандартный поток вывода все элементы коллекции в строковом представлении"));
        add(new Command(
                "add",
                x -> collection.add(inputMovie()),
                "добавить новый элемент в коллекцию"));
        add(new Command(
                "clear",
                x -> collection.clear(),
                "очистить все элементы коллекции"));
        add(new Command(
                "update",
                CommandLine::update,
                "обновить значение элемента коллекции, id которого равен заданному"));
        add(new Command(
                "remove_by_id",
                CommandLine::removeById,
                "удалить элемент из коллекции по его id"));
        add(new Command(
                "head",
                x -> System.out.println(collection.head()),
                "вывести первый элемент коллекции"));
        add(new Command(
                "remove_head",
                x-> System.out.println(collection.removeHead()),
                "вывести первый элемент коллекции и удалить его"));
        add(new Command(
                "exit",
                x-> {throw new CommandLineExitException();},
                " завершить программу (без сохранения в файл)"));
        add(new Command(
                "remove_at",
                CommandLine::removeAt,
                "удалить элемент по индексу"));
        add(new Command(
                "sort",
                x->collection.sort(),
                "упорядочить коллекцию"));
        add(new Command(
                "sum_of_oscars_count",
                x-> System.out.println(collection.sumOfOscarsCount()),
                "вывести сумм значений поля Oscarscount"));
        add(new Command(
                "count_less_than_oscars_count",
                CommandLine::countLessThanOscarsCount,
                "вывести количество элементов, значение поля oscarsCount которых меньше заданного"));
        add(new Command(
                "print_field_ascending_oscars_count",
                x-> System.out.println(collection.printFieldAscendingOscarsCount()),
                "вывести значения поля oscarsCount всех элементов в порядке возрастания"));
        add(new Command(
                "save",
                x-> collection.save(),
                "сохранить коллекцию в файл"));
        add(new Command(
                "add_if_min",
                x-> collection.addIfMin(inputMovie()),
                "добавить новый элемент в коллекцию, если его значение меньше, чем у наименьшего элемента этой коллекции"));
    }};
    static {
        collection.load();
    }
    private static final Map<String, Command> commandMap = new HashMap<>() {{
        for (Command c : commands) put(c.name(), c);
    }};

    private static void help() {
        for (Command c : commands) {
            System.out.printf("- %s: %s\n", c.name(), c.description());
        }
    }

    private static final Scanner scanner = new Scanner(System.in);

    private static void removeById(List<String> args){
        int id = Integer.parseInt(args.get(0));
        collection.removeById(id);
    }

    private static void removeAt(List<String> args){
        int id = Integer.parseInt(args.get(0));
        collection.removeById(id);
    }

    private static void update(List<String> args){
        int id = Integer.parseInt(args.get(0));
        Movie m = inputMovie();
        collection.update(id, m);
    }
    private static void countLessThanOscarsCount(List<String> args){
        int oscars = Integer.parseInt(args.get(0));
        System.out.println(collection.countLessThanOscarsCount(oscars));
    }

    private static void show(List<Movie> movies) {
        movies.forEach(System.out::println);
    }

    private static Movie inputMovie() {
        System.out.print("Введите имя фильма: ");
        String name = scanner.nextLine().replace("\n", "");
        return new Movie(
                name,
                inputCoordinates(),
                inputOscarCount(),
                inputMovieGenre(),
                inputMpaaRating(),
                inputScreenwriter());
    }



    private static Color inputScreenwriterColor(String about) {
        System.out.println("Введите цвет " + about + " режиссера: ");
        printEnumDesc(Color.mapper);
        System.out.print("Цвет " + about + ": ");
        int i = scanner.nextInt();
        return Color.mapper.get(i);
    }

    private static Color inputScreenwriterHairColor() {
        return inputScreenwriterColor("волос");
    }

    private static Color inputScreenwriterEyeColor() {
        return inputScreenwriterColor("глаз");
    }


    private static int inputScreenwriterWeight() {
        while (true) {
            System.out.print("Введите вес режиссера: ");
            String input = scanner.nextLine().trim();
            if (isInteger(input)) {
                int weight = Integer.parseInt(input);
                if (weight > 0) return weight;
                System.out.println("Ошибка, вес должен быть больше нуля ");
            } else {
                System.out.println("Ошибка, введите целое число");
            }
        }
    }

    private static Person inputScreenwriter() {
        while (true) {
            System.out.print("Хотите указать режиссера? (y/n): ");
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.equals("y")) {
                return new Person(
                        inputScreenwriterName(),
                        inputScreenwriterWeight(),
                        inputScreenwriterEyeColor(),
                        inputScreenwriterHairColor(),
                        inputLocation());
            } else if (ans.equals("n")) {
                return null;
            }
            System.out.println(" введите 'y/n'");
        }
    }
    private static String inputScreenwriterName() {
        while (true) {
            System.out.print("Введите имя режиссера: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Ошибка, имя не может быть пустым");
        }
    }

    private static Integer inputOscarCount() {
        while (true) {
            System.out.print("Введите количество оскаров у фильма, если хотите пропустить, то введите отрицательное число: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return null;

            if (isInteger(input)) {
                int res = Integer.parseInt(input);
                return res >= 0 ? res : null;
            }
            System.out.println("Ошибк, это не целое число");
        }
    }

    private static Location inputLocation() {
        System.out.print("Хотите указать место рождения режиссера? Y/n: ");
        String ans = scanner.nextLine().trim().toLowerCase();

        if (ans.equals("y")) {
            long x;
            double y;
            int z;
            String name;

            while (true) {
                System.out.print("Введите x: ");
                String input = scanner.nextLine().trim();

                try {
                    x = Long.parseLong(input);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка, x должен быть целым число.");
                }
            }


            while (true) {
                System.out.print("Введите y локации (число с точкой): ");
                String input = scanner.nextLine().trim();
                if (isDouble(input)) {
                    y = Double.parseDouble(input.replace(",", "."));
                    break;
                }
                System.out.println("Ошибка, y должен быть числом");
            }


            while (true) {
                System.out.print("Введите z: ");
                String input = scanner.nextLine().trim();
                if (isInteger(input)) {
                    z = Integer.parseInt(input);
                    break;
                }
                System.out.println("Ошибка, z должен быть целым числом");
            }


            while (true) {
                System.out.print("Введите имя локации: ");
                name = scanner.nextLine().trim();
                if (!name.isEmpty()) break;
                System.out.println("Ошибка, имя локации не может быть пустым");
            }

            return new Location(x, y, z, name);
        }
        return null;
    }

    private static Coordinates inputCoordinates() {
        System.out.println("Введите координаты:");
        String xStr, yStr;

        while (true) {
            System.out.print("x = ");
            xStr = scanner.nextLine().trim();
            if (isInteger(xStr)) break;
            System.out.println("Ошибка, это не число");
        }

        while (true) {
            System.out.print("y = ");
            yStr = scanner.nextLine().trim();
            if (isDouble(yStr)) break;
            System.out.println("Ошибка, это не число");
        }

        int x = Integer.parseInt(xStr);
        double y = Double.parseDouble(yStr.replace(",", "."));

        return new Coordinates(x, y);
    }

    private static <T> void printEnumDesc(Map<Integer, T> map) {
        map.forEach((i, e) -> System.out.printf("- %d: %s\n", i, e));
    }

    private static MovieGenre inputMovieGenre() {
        while (true) {
            System.out.println("Введите жанр:");
            printEnumDesc(MovieGenre.mapper);
            System.out.print("Жанр: ");
            String input = scanner.nextLine().trim();

            if (isInteger(input)) {
                int i = Integer.parseInt(input);
                if (MovieGenre.mapper.containsKey(i)) {
                    return MovieGenre.mapper.get(i);
                }
            }
            System.out.println("Ошибка, выберите число из списка");
        }
    }

    private static MpaaRating inputMpaaRating() {
        while (true) {
            System.out.println("Введите рейтинг:");
            printEnumDesc(MpaaRating.mapper);
            System.out.print("Рейтинг: ");
            String input = scanner.nextLine().trim();

            if (isInteger(input)) {
                int i = Integer.parseInt(input);
                if (MpaaRating.mapper.containsKey(i)) {
                    return MpaaRating.mapper.get(i);
                }
            }
            System.out.println("Ошибка, выберите число из списка");
        }
    }

    @Override
    public void run() {
        Scanner lineScanner;
        List<String> args = new ArrayList<>();

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();
            if (line.isEmpty()) continue;
            lineScanner = new Scanner(line);

            String command = lineScanner.next();
            args.clear();
            while (lineScanner.hasNext()) args.add(lineScanner.next());

            if (commandMap.containsKey(command)) {
                try {
                    commandMap.get(command).exec().accept(args);
                } catch (CommandLineExitException e){
                    return;
                }
            } else {
                System.out.println("Такой команды н существует");
                System.out.println("Посмотреть все команды можно при помощи help");
            }
        }
    }

    private static boolean isInteger(String str) {
        if (str == null || str.isEmpty()) return false;
        return str.matches("-?\\d+");
    }

    private static boolean isDouble(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            Double.parseDouble(str.replace(",", "."));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
