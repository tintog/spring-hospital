package com.example.springhospital.dto;

import java.math.BigDecimal;

public class AppointmentRequest {

    private Long slotId;
    private BigDecimal payAmount;

    public Long getSlotId() {
        return slotId;
    }

    public void setSlotId(Long slotId) {
        this.slotId = slotId;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }
}
