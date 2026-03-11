package storage;

public record CollectionInfo(java.time.LocalDate creationDate, int elementsCount) {
    @Override
    public String toString() {
        return "CollectionInfo {" +
                "\n\tcreationDate: " + creationDate +
                "\n\tsize: " + elementsCount +
                "\n}";
    }
}
