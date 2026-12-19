package FileUtil;

import exception.BillingPersistenceException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import modules.Invoice;
import modules.InvoiceItem;

public class InvoiceWriteAdapter implements WriterAdapter<Invoice> {

    @Override
    public void writeEntities(ArrayList<Invoice> invoices, String path) {
        ArrayList<Map<String, String>> rows = new ArrayList<>();
        for (Invoice inv : invoices) {
            Map<String, String> row = new HashMap<>();
            row.put("invoice_id", inv.getInvoiceId());
            row.put("patient_id", Integer.toString(inv.getPatientId()));
            row.put("patient_name", inv.getPatientName());
            row.put("issue_date", inv.getIssueDate().toString());
            row.put("discount", inv.getDiscountStrategy().serialize());
            row.put("paid_amount", inv.getPaidAmount().toPlainString());
            row.put("items", serializeItems(inv));
            rows.add(row);
        }
        try {
            Writer.write(rows, path);
        } catch (IOException ex) {
            throw new BillingPersistenceException("Failed to save invoices to " + path + ": " + ex.getMessage(), ex);
        }
    }

    private String serializeItems(Invoice inv) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < inv.getItems().size(); i++) {
            InvoiceItem item = inv.getItems().get(i);
            if (i > 0) {
                sb.append('|');
            }
            sb.append(item.getType().name())
              .append(':')
              .append(item.getDescription())
              .append(':')
              .append(item.getQuantity())
              .append(':')
              .append(item.getUnitPrice().toPlainString());
        }
        return sb.toString();
    }
}
