import java.util.ArrayList;
import java.util.List;

public class Member {

    private List<Loan> hasLoan = new ArrayList<>();
    private List<Reservation> hasReservation = new ArrayList<>();

    public Member() {
    }

    public List<Loan> getHasLoan() {
        return this.hasLoan;
    }

    public void addHasLoan(Loan item) {
        this.hasLoan.add(item);
    }

    public void removeHasLoan(Loan item) {
        this.hasLoan.remove(item);
    }

    public List<Reservation> getHasReservation() {
        return this.hasReservation;
    }

    public void addHasReservation(Reservation item) {
        this.hasReservation.add(item);
    }

    public void removeHasReservation(Reservation item) {
        this.hasReservation.remove(item);
    }

}
