package hotel.model;

/**
 * Guest class – demonstrates Inheritance (extends Person).
 */
public class Guest extends Person {
    private String idProof;  // Aadhar / Passport / DL

    public Guest(int id, String name, String phone, String email, String idProof) {
        super(id, name, phone, email);
        this.idProof = idProof;
    }

    @Override
    public String getRole() { return "Guest"; }

    public String getIdProof() { return idProof; }
    public void   setIdProof(String idProof) { this.idProof = idProof; }

    @Override
    public String toString() {
        return super.toString() + " | ID-Proof: " + idProof;
    }
}
