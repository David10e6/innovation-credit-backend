package com.daiwenhao.innovationcreditbackend.entity.dto;

import java.util.List;

public class ClassCreditStatsDTO {
    private List<String> classNames;
    private List<Integer> passRates;

    public List<String> getClassNames() {
        return classNames;
    }

    public void setClassNames(List<String> classNames) {
        this.classNames = classNames;
    }

    public List<Integer> getPassRates() {
        return passRates;
    }

    public void setPassRates(List<Integer> passRates) {
        this.passRates = passRates;
    }
}