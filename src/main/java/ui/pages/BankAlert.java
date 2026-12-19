package ui.pages;

import lombok.Getter;

@Getter
public enum BankAlert {
    USER_CREATED("✅ User created successfully!"),
    INVALID_USERNAME("Username must be between 3 and 15 characters"),
    ACCOUNT_CREATED("✅ New Account Created! Account Number: ");

    private final String message;

    BankAlert(String message) {
        this.message = message;
    }
}
