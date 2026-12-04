package com.bank.bankmanagementsystem.model;

import java.sql.Date;

public class Customer {
    private int customerId;
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String nidOrPassport;
    private String address;
    private Date dateOfBirth;

    public Customer() {}

    public Customer(int customerId, int userId, String fullName, String email, String phone,
                    String nidOrPassport, String address, Date dateOfBirth) {
        this.customerId = customerId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.nidOrPassport = nidOrPassport;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getNidOrPassport() { return nidOrPassport; }
    public void setNidOrPassport(String nidOrPassport) { this.nidOrPassport = nidOrPassport; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }
}
