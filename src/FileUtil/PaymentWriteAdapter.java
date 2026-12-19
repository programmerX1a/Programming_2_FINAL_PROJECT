package FileUtil;

import exception.BillingPersistenceException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import modules.Payment;

public class PaymentWriteAdapter implements WriterAdapter<Payment> {

    @Override
    public void writeEntities(ArrayList<Payment> payments, String path) {
        ArrayList<Map<String, String>> rows = new ArrayList<>();
        for (Payment p : payments) {
            Map<String, String> row = new HashMap<>();
            row.put("payment_id", p.getPaymentId());
            row.put("invoice_id", p.getInvoiceId());
            row.put("amount", p.getAmount().toPlainString());
            row.put("method", p.getMethodName());
            row.put("reference", p.getReference());
            row.put("paid_at", p.getPaidAt().toString());
            rows.add(row);
        }
        try {
            Writer.write(rows, path);
        } catch (IOException ex) {
            throw new BillingPersistenceException("Failed to save payments to " + path + ": " + ex.getMessage(), ex);
        }
    }
}
