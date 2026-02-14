import java.util.ArrayList;
import java.util.List;

public class Library {

    private List<LibraryItem> hasItem = new ArrayList<>();
    private List<Shelf> hasShelf = new ArrayList<>();
    private List<Member> hasMember = new ArrayList<>();

    public Library() {
    }

    public List<LibraryItem> getHasItem() {
        return this.hasItem;
    }

    public void addHasItem(LibraryItem item) {
        this.hasItem.add(item);
    }

    public void removeHasItem(LibraryItem item) {
        this.hasItem.remove(item);
    }

    public List<Shelf> getHasShelf() {
        return this.hasShelf;
    }

    public void addHasShelf(Shelf item) {
        this.hasShelf.add(item);
    }

    public void removeHasShelf(Shelf item) {
        this.hasShelf.remove(item);
    }

    public List<Member> getHasMember() {
        return this.hasMember;
    }

    public void addHasMember(Member item) {
        this.hasMember.add(item);
    }

    public void removeHasMember(Member item) {
        this.hasMember.remove(item);
    }

}
