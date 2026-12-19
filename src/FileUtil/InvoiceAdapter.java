package FileUtil;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import modules.*;

public class InvoiceAdapter implements ReaderAdapter<Invoice> {
    private static final String ITEMS_FILE = "invoice_items.txt";
    private final ArrayList<Appointment> appointments;

    public InvoiceAdapter(ArrayList<Appointment> appointments) {
        this.appointments = appointments;
    }

    @Override
    public ArrayList<Invoice> getEntities(String path) {
        try {
            // 1. read all items, grouped by invoice id
            Map<Integer, ArrayList<BillItem>> itemsByInvoice = new HashMap<>();
            for (Map<String, String> row : Reader.read(ITEMS_FILE)) {
                int invoiceId = Integer.parseInt(row.get("invoice_id"));
                String desc = row.get("description");
                int qty = Integer.parseInt(row.get("quantity"));
                double price = Double.parseDouble(row.get("unit_price"));

                BillItem item;
                switch (row.get("type")) {
                    case "CONSULTATION": item = new ConsultationCharge(desc, price); break;
                    case "MEDICATION":   item = new MedicationCharge(desc, qty, price); break;
                    case "ADDITIONAL":   item = new AdditionalCharge(desc, qty, price); break;
                    default: throw new IllegalStateException(ITEMS_FILE + ": unknown item type " + row.get("type"));
                }
                itemsByInvoice.computeIfAbsent(invoiceId, k -> new ArrayList<>()).add(item);
            }

            // 2. read the invoices and attach their items
            ArrayList<Invoice> invoices = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                int id = Integer.parseInt(row.get("id"));
                int appointmentId = Integer.parseInt(row.get("appointment_id"));

                Appointment appointment = null;
                for (Appointment a : appointments) {
                    if (a.getID() == appointmentId) appointment = a;
                }
                if (appointment == null)
                    throw new IllegalStateException(path + ": invoice " + id + " has unknown appointment " + appointmentId);

                // missing in old files -> 0 (nothing paid yet)
                String paidText = row.get("paid_amount");
                double paid = (paidText == null || paidText.isBlank()) ? 0 : Double.parseDouble(paidText.trim());

                invoices.add(new Invoice(
                        id,
                        appointment,
                        LocalDate.parse(row.get("date")),
                        itemsByInvoice.getOrDefault(id, new ArrayList<>()),
                        Double.parseDouble(row.get("discount_percent")),
                        Double.parseDouble(row.get("tax_percent")),
                        paid));
            }
            return invoices;

        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Invoice file not found: " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Invoice files contain invalid data: " + ex.getMessage(), ex);
        }
    }
}
