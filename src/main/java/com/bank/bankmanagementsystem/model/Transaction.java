package com.bank.bankmanagementsystem.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private int transactionId;
    private Integer senderAccountId;
    private Integer receiverAccountId;
    private String transactionType;
    private BigDecimal amount;
    private String referenceNote;
    private Timestamp createdAt;

    public Transaction() {}

    public Transaction(int transactionId, Integer senderAccountId, Integer receiverAccountId,
                       String transactionType, BigDecimal amount, String referenceNote, Timestamp createdAt) {
        this.transactionId = transactionId;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.referenceNote = referenceNote;
        this.createdAt = createdAt;
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public Integer getSenderAccountId() { return senderAccountId; }
    public void setSenderAccountId(Integer senderAccountId) { this.senderAccountId = senderAccountId; }

    public Integer getReceiverAccountId() { return receiverAccountId; }
    public void setReceiverAccountId(Integer receiverAccountId) { this.receiverAccountId = receiverAccountId; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getReferenceNote() { return referenceNote; }
    public void setReferenceNote(String referenceNote) { this.referenceNote = referenceNote; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
