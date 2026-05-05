package com.lovelace.backend.contract.enums;

public enum ContractType {
    FIXED_TERM("Fixed-term") {
        @Override
        public String buildLabel(Integer durationMonths) {
            return label + "-" + durationMonths + "months";
        }
    },
    INTERNSHIP("Internship") {
        @Override
        public String buildLabel(Integer durationMonths) {
            return label;
        }
    },
    PERMANENT("Permanent") {
        @Override
        public String buildLabel(Integer durationMonths) {
            return label;
        }
    };

    protected final String label;

    ContractType(String label) {
        this.label = label;
    }

    public abstract String buildLabel(Integer durationMonths);

}
