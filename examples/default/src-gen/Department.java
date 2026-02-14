import java.util.ArrayList;
import java.util.List;

public class Department {

    private List<Professor> hasProfessor = new ArrayList<>();
    private List<Course> offersCourse = new ArrayList<>();

    public Department() {
    }

    public List<Professor> getHasProfessor() {
        return this.hasProfessor;
    }

    public void addHasProfessor(Professor item) {
        this.hasProfessor.add(item);
    }

    public void removeHasProfessor(Professor item) {
        this.hasProfessor.remove(item);
    }

    public List<Course> getOffersCourse() {
        return this.offersCourse;
    }

    public void addOffersCourse(Course item) {
        this.offersCourse.add(item);
    }

    public void removeOffersCourse(Course item) {
        this.offersCourse.remove(item);
    }

}
