package hotel.model;

import java.io.Serializable;

/**
 * Abstract base class demonstrating Inheritance & Abstraction.
 * Implements Serializable for File I/O (object serialization).
 */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    protected int id;
    protected String name;
    protected String phone;
    protected String email;

    public Person(int id, String name, String phone, String email) {
        this.id    = id;
        this.name  = name;
        this.phone = phone;
        this.email = email;
    }

    // Abstract method – subclasses must implement their own role description
    public abstract String getRole();

    // Getters & Setters
    public int    getId()    { return id; }
    public String getName()  { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    public void setName(String name)   { this.name  = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return String.format("[%s] ID:%d | %s | %s | %s",
                getRole(), id, name, phone, email);
    }
}
