package com.digitalbanking.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CA")
public class CurrentAccount extends BankAccount {
    private double overDraft;

    public double getOverDraft() { return overDraft; }
    public void setOverDraft(double overDraft) { this.overDraft = overDraft; }

    @Override
    public double minimumBalance() { return -overDraft; }
}
