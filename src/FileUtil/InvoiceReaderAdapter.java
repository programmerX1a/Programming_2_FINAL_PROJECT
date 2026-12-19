package FileUtil;

import exception.BillingPersistenceException;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import modules.DiscountStrategy;
import modules.Invoice;
import modules.InvoiceItem;

public class InvoiceReaderAdapter implements ReaderAdapter<Invoice> {

    @Override
    public ArrayList<Invoice> getEntities(String path) {
        try {
            ArrayList<Map<String, String>> rows = Reader.read(path);
            if (rows == null) {
                throw new BillingPersistenceException("Unable to read invoice data from " + path);
            }
            ArrayList<Invoice> invoices = new ArrayList<>();
            for (Map<String, String> row : rows) {
                String invoiceId = row.get("invoice_id");
                int patientId = Integer.parseInt(row.get("patient_id"));
                String patientName = row.get("patient_name");
                LocalDate issueDate = LocalDate.parse(row.get("issue_date"));
                DiscountStrategy discount = DiscountStrategy.deserialize(row.get("discount"));
                BigDecimal paidAmount = new BigDecimal(row.get("paid_amount"));
                List<InvoiceItem> items = parseItems(row.get("items"));

                invoices.add(new Invoice(invoiceId, patientId, patientName, issueDate, items, discount, paidAmount));
            }
            return invoices;
        } catch (BillingPersistenceException ex) {
            throw ex;
        } catch (FileNotFoundException | RuntimeException ex) {
            throw new BillingPersistenceException("Failed to load invoices from " + path + ": " + ex.getMessage(), ex);
        }
    }

    private List<InvoiceItem> parseItems(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BillingPersistenceException("Invoice row has no line items.");
        }
        List<InvoiceItem> items = new ArrayList<>();
        for (String token : raw.split("\\|")) {
            String[] parts = token.split(":");
            if (parts.length != 4) {
                throw new BillingPersistenceException("Malformed invoice item: " + token);
            }
            items.add(new InvoiceItem(
                    InvoiceItem.Type.valueOf(parts[0]),
                    parts[1],
                    Integer.parseInt(parts[2]),
                    new BigDecimal(parts[3])
            ));
        }
        return items;
    }
}
