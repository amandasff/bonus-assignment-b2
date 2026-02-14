import java.util.ArrayList;
import java.util.List;

public class Professor extends Person {

    private List<Course> teaches = new ArrayList<>();

    public Professor() {
        super();
    }

    public List<Course> getTeaches() {
        return this.teaches;
    }

    public void addTeaches(Course item) {
        this.teaches.add(item);
    }

    public void removeTeaches(Course item) {
        this.teaches.remove(item);
    }

}
