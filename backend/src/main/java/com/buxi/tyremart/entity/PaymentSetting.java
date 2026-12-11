package com.buxi.tyremart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "payment_settings")
public class PaymentSetting {
    @Id
    private Short id = 1;
    @Column(name = "upi_id")
    private String upiId;
    @Column(name = "payee_name")
    private String payeeName;
    private String instructions;
    private boolean active;
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public Short getId() { return id; }
    public void setId(Short id) { this.id = id; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
    public String getPayeeName() { return payeeName; }
    public void setPayeeName(String payeeName) { this.payeeName = payeeName; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
