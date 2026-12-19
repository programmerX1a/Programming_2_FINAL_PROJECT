package FileUtil;

import exception.BillingPersistenceException;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import modules.Payment;

public class PaymentReaderAdapter implements ReaderAdapter<Payment> {

    @Override
    public ArrayList<Payment> getEntities(String path) {
        try {
            ArrayList<Map<String, String>> rows = Reader.read(path);
            if (rows == null) {
                throw new BillingPersistenceException("Unable to read payment data from " + path);
            }
            ArrayList<Payment> payments = new ArrayList<>();
            for (Map<String, String> row : rows) {
                payments.add(new Payment(
                        row.get("payment_id"),
                        row.get("invoice_id"),
                        new BigDecimal(row.get("amount")),
                        row.get("method"),
                        row.get("reference"),
                        LocalDateTime.parse(row.get("paid_at"))
                ));
            }
            return payments;
        } catch (BillingPersistenceException ex) {
            throw ex;
        } catch (FileNotFoundException | RuntimeException ex) {
            throw new BillingPersistenceException("Failed to load payments from " + path + ": " + ex.getMessage(), ex);
        }
    }
}
