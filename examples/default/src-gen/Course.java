import java.util.ArrayList;
import java.util.List;

public class Course {

    private Classroom heldIn;
    private List<Assignment> hasAssignment = new ArrayList<>();

    public Course() {
    }

    public Classroom getHeldIn() {
        return this.heldIn;
    }

    public void setHeldIn(Classroom heldIn) {
        this.heldIn = heldIn;
    }

    public List<Assignment> getHasAssignment() {
        return this.hasAssignment;
    }

    public void addHasAssignment(Assignment item) {
        this.hasAssignment.add(item);
    }

    public void removeHasAssignment(Assignment item) {
        this.hasAssignment.remove(item);
    }

}
