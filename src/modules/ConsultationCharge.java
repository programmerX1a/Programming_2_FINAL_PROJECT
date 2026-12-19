package modules;

public class ConsultationCharge implements BillItem {
    private final String doctorName;
    private final double fee;

    public ConsultationCharge(Doctor doctor) {
        this(doctor.getName(), doctor.getFee());
    }

    public ConsultationCharge(String doctorName, double fee) {
        if (doctorName == null || doctorName.isBlank())
            throw new IllegalArgumentException("Doctor is required");
        if (fee < 0)
            throw new IllegalArgumentException("Fee cannot be negative");
        this.doctorName = doctorName.trim();
        this.fee = fee;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public double getFee() {
        return fee;
    }

    @Override
    public double getTotal() {
        return fee;
    }

    @Override
    public String describe() {
        return String.format("Consultation - %-25s = %9.2f", doctorName, fee);
    }
}
