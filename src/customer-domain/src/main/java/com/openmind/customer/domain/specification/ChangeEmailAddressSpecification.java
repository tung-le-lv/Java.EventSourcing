package com.openmind.customer.domain.specification;

/**
 * State here is simply the customer's current email address; satisfied unless the
 * requested new email is the same as the current one.
 */
public class ChangeEmailAddressSpecification extends Specification<String, String> {

    private final String newEmail;

    public ChangeEmailAddressSpecification(String newEmail) {
        this.newEmail = newEmail;
    }

    @Override
    protected String isNotSatisfiedBecause(String currentEmail) {
        if (currentEmail != null && currentEmail.equals(newEmail)) {
            return "New email must be different from the current email.";
        }

        return null;
    }
}
