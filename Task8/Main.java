
import java.math.BigDecimal;
import java.math.RoundingMode;

// Interface 1
interface QueueEligible {

    int SENIOR_AGE = 60;

    int calculatePriority();

    int getToken();

    static boolean isSeniorAge(int age) {
        return age >= SENIOR_AGE;
    }
}

// Interface 2
interface Notifiable {

    String getContact();

    default String buildNotification(String message) {
        return "SMS to " + getContact() + ": " + message;
    }
}

// Interface 3
interface Payable {

    BigDecimal getAmountDue();

    void markPaid();

    default boolean isSettled() {
        return getAmountDue().signum() == 0;
    }
}

// Abstract class implementing multiple interfaces
abstract class Patient implements QueueEligible, Notifiable {

    private final String patientId;
    private final int token;
    private final String name;
    private final int age;
    private final String contact;

    Patient(String patientId, int token, String name,
            int age, String contact) {

        if (patientId == null || patientId.trim().isEmpty()
                || name == null || name.trim().isEmpty()
                || token <= 0 || age <= 0 || age > 120
                || contact == null || !contact.matches("\\d{10}")) {
            throw new IllegalArgumentException("Invalid patient details");
        }

        this.patientId = patientId;
        this.token = token;
        this.name = name;
        this.age = age;
        this.contact = contact;
    }

    public String getName() {
        return name;
    }

    public String getPatientId() {
        return patientId;
    }

    @Override
    public int getToken() {
        return token;
    }

    @Override
    public String getContact() {
        return contact;
    }

    public boolean isSenior() {
        return QueueEligible.isSeniorAge(age);
    }

    protected final int seniorBonus() {
        return isSenior() ? 25 : 0;
    }

    public abstract String getCategory();

    @Override
    public abstract int calculatePriority();
}

// Child class 1
class WalkInPatient extends Patient {

    WalkInPatient(String id, int token, String name,
                  int age, String contact) {
        super(id, token, name, age, contact);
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

// Child class 2
class AppointmentPatient extends Patient {

    AppointmentPatient(String id, int token, String name,
                       int age, String contact) {
        super(id, token, name, age, contact);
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

// Child class 3
class EmergencyPatient extends Patient {

    private final int severity;

    EmergencyPatient(String id, int token, String name,
                     int age, String contact, int severity) {
        super(id, token, name, age, contact);

        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("Invalid severity");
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

    private final String doctorName;
    private final BigDecimal consultationFee;

    Doctor(String doctorName, BigDecimal consultationFee) {
        if (doctorName == null || doctorName.trim().isEmpty()
                || consultationFee == null
                || consultationFee.signum() < 0) {
            throw new IllegalArgumentException("Invalid doctor details");
        }

        this.doctorName = doctorName;
        this.consultationFee = consultationFee;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public String getDoctorName() {
        return doctorName;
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

// Interface 4: Fee policy
interface FeePolicy {

    BigDecimal apply(BigDecimal baseFee, Patient patient);

    String name();

    static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}

// Standard fee policy
class StandardFeePolicy implements FeePolicy {

    @Override
    public BigDecimal apply(BigDecimal baseFee, Patient patient) {
        return FeePolicy.money(baseFee);
    }

    @Override
    public String name() {
        return "STANDARD";
    }
}

// Senior citizen concession
class SeniorConcessionPolicy implements FeePolicy {

    @Override
    public BigDecimal apply(BigDecimal baseFee, Patient patient) {
        return FeePolicy.money(
            baseFee.multiply(new BigDecimal("0.80"))
        );
    }

    @Override
    public String name() {
        return "SENIOR - 20% CONCESSION";
    }
}

// Emergency fee policy
class EmergencyFeePolicy implements FeePolicy {

    @Override
    public BigDecimal apply(BigDecimal baseFee, Patient patient) {
        return FeePolicy.money(
            baseFee.multiply(new BigDecimal("1.50"))
        );
    }

    @Override
    public String name() {
        return "EMERGENCY - 50% ADDITION";
    }
}

// Bill implements Payable
class Bill implements Payable {

    private final String billNumber;
    private final BigDecimal netAmount;
    private final String policyName;
    private boolean paid = false;

    Bill(String billNumber, BigDecimal netAmount, String policyName) {

        if (billNumber == null || billNumber.trim().isEmpty()
                || netAmount == null || netAmount.signum() < 0
                || policyName == null || policyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid bill details");
        }

        this.billNumber = billNumber;
        this.netAmount = netAmount;
        this.policyName = policyName;
    }

    @Override
    public BigDecimal getAmountDue() {
        return paid ? BigDecimal.ZERO : netAmount;
    }

    @Override
    public void markPaid() {
        if (paid) {
            throw new IllegalStateException("Bill already paid");
        }

        paid = true;
    }

    public void displayBill() {
        System.out.println("Bill Number: " + billNumber);
        System.out.println("Fee Policy: " + policyName);
        System.out.println("Net Amount: Rs." + netAmount);
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("COMMUNITY HEALTH CENTRE");
        System.out.println("-----------------------");

        // Patient object
        Patient patient = new WalkInPatient(
            "P1", 1, "Ravi", 34, "9000000001"
        );

        // Multiple interface references
        QueueEligible queue = patient;
        Notifiable notification = patient;

        System.out.println("\nPATIENT DETAILS");
        System.out.println("Patient Name: " + patient.getName());
        System.out.println("Category: " + patient.getCategory());

        System.out.println("\nQUEUE INTERFACE");
        System.out.println("Token: " + queue.getToken());
        System.out.println("Priority: " + queue.calculatePriority());

        System.out.println("\nNOTIFICATION INTERFACE");
        System.out.println(
            notification.buildNotification("Your token is next")
        );

        System.out.println("\nSTATIC INTERFACE METHOD");
        System.out.println(
            "Is age 60 senior? " + QueueEligible.isSeniorAge(60)
        );

        // Doctor and appointment
        Doctor doctor = new Doctor(
            "Dr. Kumar", new BigDecimal("300.00")
        );

        Appointment appointment = new Appointment(patient, doctor);

        // Fee policy
        FeePolicy policy = new StandardFeePolicy();

        BigDecimal fee = policy.apply(
            doctor.getConsultationFee(), patient
        );

        System.out.println("\nBILLING DETAILS");

        Bill bill = new Bill("B001", fee, policy.name());

        // Payable interface reference
        Payable payable = bill;

        bill.displayBill();

        System.out.println("Amount Due: Rs." + payable.getAmountDue());
        System.out.println("Settled: " + payable.isSettled());

        // Payment completed
        payable.markPaid();

        System.out.println("\nAFTER PAYMENT");
        System.out.println("Amount Due: Rs." + payable.getAmountDue());
        System.out.println("Settled: " + payable.isSettled());

        // Demonstrate senior fee policy
        Patient senior = new AppointmentPatient(
            "P2", 2, "Lakshmi", 67, "9000000002"
        );

        FeePolicy seniorPolicy = new SeniorConcessionPolicy();

        System.out.println("\nSENIOR CITIZEN FEE");
        System.out.println("Policy: " + seniorPolicy.name());
        System.out.println("Fee: Rs."
                + seniorPolicy.apply(
                    doctor.getConsultationFee(), senior
                ));
    }
}
