import java.util.ArrayList;
import java.util.List;

public class Building {

    private List<Classroom> hasClassroom = new ArrayList<>();

    public Building() {
    }

    public List<Classroom> getHasClassroom() {
        return this.hasClassroom;
    }

    public void addHasClassroom(Classroom item) {
        this.hasClassroom.add(item);
    }

    public void removeHasClassroom(Classroom item) {
        this.hasClassroom.remove(item);
    }

}
