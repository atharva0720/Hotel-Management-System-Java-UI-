package hotel.model;

/**
 * Staff class – also extends Person (second child in inheritance hierarchy).
 */
public class Staff extends Person {
    private String designation;
    private double salary;

    public Staff(int id, String name, String phone, String email,
                 String designation, double salary) {
        super(id, name, phone, email);
        this.designation = designation;
        this.salary      = salary;
    }

    @Override
    public String getRole() { return "Staff"; }

    public String getDesignation() { return designation; }
    public double getSalary()      { return salary; }

    public void setDesignation(String d) { this.designation = d; }
    public void setSalary(double s)      { this.salary = s; }

    @Override
    public String toString() {
        return super.toString() + " | " + designation + " | Salary: ₹" + salary;
    }
}
