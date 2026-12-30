
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Objects;

abstract class Patient {
    private final String patientId;
    private final int token;
    private final String name;
    private final int age;

    Patient(String patientId, int token, String name, int age) {
        if (patientId == null || patientId.trim().isEmpty()
                || name == null || name.trim().isEmpty()
                || token <= 0 || age <= 0 || age > 120) {
            throw new IllegalArgumentException("Invalid patient details");
        }

        this.patientId = patientId;
        this.token = token;
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getToken() {
        return token;
    }

    public boolean isSenior() {
        return age >= 60;
    }

    public final int seniorBonus() {
        return isSenior() ? 25 : 0;
    }

    public abstract String getCategory();

    public abstract int calculatePriority();

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Patient)) {
            return false;
        }

        Patient p = (Patient) other;
        return patientId.equals(p.patientId);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(patientId);
    }
}

class WalkInPatient extends Patient {

    WalkInPatient(String id, int token, String name, int age) {
        super(id, token, name, age);
    }

    @Override
    public String getCategory() {
        return "WALK-IN";
    }

    @Override
    public int calculatePriority() {
        return 10 + seniorBonus();
    }
}

class AppointmentPatient extends Patient {

    AppointmentPatient(String id, int token, String name, int age) {
        super(id, token, name, age);
    }

    @Override
    public String getCategory() {
        return "APPOINTMENT";
    }

    @Override
    public int calculatePriority() {
        return 30 + seniorBonus();
    }
}

class EmergencyPatient extends Patient {

    private final int severity;

    EmergencyPatient(String id, int token, String name,
                     int age, int severity) {
        super(id, token, name, age);

        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("Severity must be 1 to 5");
        }

        this.severity = severity;
    }

    @Override
    public String getCategory() {
        return "EMERGENCY";
    }

    @Override
    public int calculatePriority() {
        return 100 + severity * 10;
    }
}

class Doctor {
    private final String name;
    private final BigDecimal consultationFee;

    Doctor(String name, BigDecimal consultationFee) {
        if (name == null || name.trim().isEmpty()
                || consultationFee == null
                || consultationFee.signum() < 0) {
            throw new IllegalArgumentException("Invalid doctor details");
        }

        this.name = name;
        this.consultationFee = consultationFee;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }
}

class Appointment {
    private final Patient patient;
    private final Doctor doctor;

    Appointment(Patient patient, Doctor doctor) {
        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("Invalid appointment");
        }

        this.patient = patient;
        this.doctor = doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }
}

class BillingService {

    // Overloaded method 1
    public BigDecimal calculateFee(Appointment appointment) {
        Patient patient = appointment.getPatient();

        if (patient instanceof EmergencyPatient) {
            return calculateFee(appointment, "EMERGENCY");
        } else if (patient.isSenior()) {
            return calculateFee(appointment, "SENIOR");
        }

        return calculateFee(appointment, "STANDARD");
    }

    // Overloaded method 2
    public BigDecimal calculateFee(Appointment appointment,
                                   String policy) {

        BigDecimal fee = appointment.getDoctor().getConsultationFee();

        if ("SENIOR".equalsIgnoreCase(policy)) {
            fee = fee.multiply(new BigDecimal("0.80"));
        } else if ("EMERGENCY".equalsIgnoreCase(policy)) {
            fee = fee.multiply(new BigDecimal("1.50"));
        }

        return fee.setScale(2, RoundingMode.HALF_UP);
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("COMMUNITY HEALTH CENTRE");
        System.out.println("-----------------------");

        // Runtime polymorphism using parent-type array
        Patient[] queue = {
            new WalkInPatient("P1", 1, "Ravi", 34),
            new WalkInPatient("P2", 2, "Lakshmi", 67),
            new AppointmentPatient("P3", 3, "Imran", 45),
            new AppointmentPatient("P4", 4, "Joseph", 72),
            new EmergencyPatient("P5", 5, "Divya", 29, 4)
        };

        System.out.println("\nPATIENT PRIORITY DETAILS");

        for (Patient p : queue) {
            System.out.println(
                p.getName() + " -> " + p.getCategory()
                + " -> Priority: " + p.calculatePriority()
            );
        }

        // Fee calculation and method overloading
        Doctor doctor = new Doctor(
            "Dr. Kumar", new BigDecimal("300.00"));

        Appointment appointment =
            new Appointment(queue[3], doctor);

        BillingService billing = new BillingService();

        System.out.println("\nBILL CALCULATION");

        System.out.println("Automatic Fee: Rs."
                + billing.calculateFee(appointment));

        System.out.println("Standard Fee: Rs."
                + billing.calculateFee(appointment, "STANDARD"));

        // equals() and hashCode()
        Patient copy = new WalkInPatient(
            "P1", 9, "Ravi Kumar", 34);

        System.out.println("\nOBJECT COMPARISON");

        System.out.println("Same object: " + (copy == queue[0]));
        System.out.println("Equal patients: " + copy.equals(queue[0]));
        System.out.println("Same hash code: "
                + (copy.hashCode() == queue[0].hashCode()));

        HashSet<Patient> patientSet = new HashSet<>();
        patientSet.add(queue[0]);
        patientSet.add(copy);

        System.out.println("HashSet size: " + patientSet.size());

        System.out.println("\nDynamic dispatch example:");
        System.out.println("Joseph is an AppointmentPatient.");
        System.out.println("Priority = 30 + 25 = "
                + queue[3].calculatePriority());
    }
}
