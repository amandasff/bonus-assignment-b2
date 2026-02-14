import java.util.ArrayList;
import java.util.List;

public class Book extends LibraryItem {

    private List<Author> writtenBy = new ArrayList<>();
    private List<Genre> hasGenre = new ArrayList<>();

    public Book() {
        super();
    }

    public List<Author> getWrittenBy() {
        return this.writtenBy;
    }

    public void addWrittenBy(Author item) {
        this.writtenBy.add(item);
    }

    public void removeWrittenBy(Author item) {
        this.writtenBy.remove(item);
    }

    public List<Genre> getHasGenre() {
        return this.hasGenre;
    }

    public void addHasGenre(Genre item) {
        this.hasGenre.add(item);
    }

    public void removeHasGenre(Genre item) {
        this.hasGenre.remove(item);
    }

}
