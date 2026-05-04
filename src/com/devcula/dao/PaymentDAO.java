package com.devcula.dao;
import com.devcula.bean.Payment;
import com.devcula.entity.PaymentEntity;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.List;
public class PaymentDAO {
    public String performPayment(Payment payment) throws Exception {
        List<PaymentEntity> all = JsonStore.readAll(JsonStore.PAYMENTS, new TypeToken<List<PaymentEntity>>(){}.getType());
        PaymentEntity pe = null;
        for (PaymentEntity p : all) {
            if (p.getCardNumber().equals(payment.getCardNumber())) { pe = p; break; }
        }
        if (pe == null) throw new Exception("Payment.WRONG_CARDNUMBER");
        if (pe.getAmount() < payment.getAmount()) throw new Exception("Payment.INSUFFICIENT_FUNDS");
        if (!pe.getCardExpiryDate().equals(payment.getCardExpiryDate())) throw new Exception("Payment.WRONG_EXPIRYDATE");
        if (!pe.getCardholderName().toLowerCase().equals(payment.getCardholderName().toLowerCase())) throw new Exception("Payment.WRONG_CARDHOLDERNAME");
        if (!pe.getCardType().equals(payment.getCardType())) throw new Exception("Payment.WRONG_CARDTYPE");
        if (!pe.getCvv().equals(payment.getCvv())) throw new Exception("Payment.WRONG_CVV");
        pe.setAmount(pe.getAmount() - payment.getAmount());
        JsonStore.writeAll(JsonStore.PAYMENTS, all);
        return "success";
    }

    public String addCard(Payment payment) throws Exception {
        List<PaymentEntity> all = JsonStore.readAll(JsonStore.PAYMENTS, new TypeToken<List<PaymentEntity>>(){}.getType());
        for (PaymentEntity p : all) {
            if (p.getCardNumber().equals(payment.getCardNumber())) {
                throw new Exception("Payment.CARD_ALREADY_EXISTS");
            }
        }
        PaymentEntity newCard = new PaymentEntity();
        newCard.setCardholderName(payment.getCardholderName());
        newCard.setCardNumber(payment.getCardNumber());
        newCard.setCvv(payment.getCvv());
        newCard.setCardExpiryDate(payment.getCardExpiryDate());
        newCard.setCardType(payment.getCardType());
        newCard.setAmount(100000.0);
        all.add(newCard);
        JsonStore.writeAll(JsonStore.PAYMENTS, all);
        return "success";
    }
}
