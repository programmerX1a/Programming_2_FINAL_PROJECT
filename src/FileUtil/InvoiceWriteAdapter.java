package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.*;

public class InvoiceWriteAdapter implements WriterAdapter<Invoice> {
    private static final String ITEMS_FILE = "invoice_items.txt";

    @Override
    public void writeEntities(ArrayList<Invoice> invoices, String file) {
        ArrayList<Map<String, String>> rows = new ArrayList<>();
        ArrayList<Map<String, String>> itemRows = new ArrayList<>();

        for (Invoice inv : invoices) {
            Map<String, String> r = new LinkedHashMap<>();       // keeps the column order
            r.put("id", Integer.toString(inv.getID()));
            r.put("appointment_id", Integer.toString(inv.getAppointment().getID()));
            r.put("date", inv.getDate().toString());
            r.put("discount_percent", Double.toString(inv.getDiscountPercent()));
            r.put("tax_percent", Double.toString(inv.getTaxPercent()));
            r.put("paid_amount", Double.toString(inv.getPaidAmount()));
            rows.add(r);

            for (BillItem item : inv.getItems()) {
                Map<String, String> i = new LinkedHashMap<>();
                i.put("invoice_id", Integer.toString(inv.getID()));

                if (item instanceof ConsultationCharge) {
                    ConsultationCharge c = (ConsultationCharge) item;
                    i.put("type", "CONSULTATION");
                    i.put("description", c.getDoctorName());
                    i.put("quantity", "1");
                    i.put("unit_price", Double.toString(c.getFee()));
                } else if (item instanceof MedicationCharge) {
                    MedicationCharge m = (MedicationCharge) item;
                    i.put("type", "MEDICATION");
                    i.put("description", m.getMedicineName());
                    i.put("quantity", Integer.toString(m.getQuantity()));
                    i.put("unit_price", Double.toString(m.getUnitPrice()));
                } else if (item instanceof AdditionalCharge) {
                    AdditionalCharge a = (AdditionalCharge) item;
                    i.put("type", "ADDITIONAL");
                    i.put("description", a.getDescription());
                    i.put("quantity", Integer.toString(a.getQuantity()));
                    i.put("unit_price", Double.toString(a.getUnitPrice()));
                } else {
                    continue;   // unknown item type: not saved
                }
                itemRows.add(i);
            }
        }

        try {
            Writer.write(rows, file);
            Writer.write(itemRows, ITEMS_FILE);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save invoices", ex);
        }
    }
}
