import java.util.ArrayList;
import java.util.List;

public class Student extends Person {

    private List<Course> enrollsIn = new ArrayList<>();
    private List<Grade> hasGrade = new ArrayList<>();
    private List<Enrollment> hasEnrollment = new ArrayList<>();

    public Student() {
        super();
    }

    public List<Course> getEnrollsIn() {
        return this.enrollsIn;
    }

    public void addEnrollsIn(Course item) {
        this.enrollsIn.add(item);
    }

    public void removeEnrollsIn(Course item) {
        this.enrollsIn.remove(item);
    }

    public List<Grade> getHasGrade() {
        return this.hasGrade;
    }

    public void addHasGrade(Grade item) {
        this.hasGrade.add(item);
    }

    public void removeHasGrade(Grade item) {
        this.hasGrade.remove(item);
    }

    public List<Enrollment> getHasEnrollment() {
        return this.hasEnrollment;
    }

    public void addHasEnrollment(Enrollment item) {
        this.hasEnrollment.add(item);
    }

    public void removeHasEnrollment(Enrollment item) {
        this.hasEnrollment.remove(item);
    }

}
