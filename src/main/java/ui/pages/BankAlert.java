package ui.pages;

import lombok.Getter;

@Getter
public enum BankAlert {
    USER_CREATED("✅ User created successfully!"),
    INVALID_USERNAME("Username must be between 3 and 15 characters"),
    ACCOUNT_CREATED("✅ New Account Created! Account Number: "),
    DEPOSIT_SUCCEEDED("✅ Successfully deposited $%s to account %s!"),
    DEPOSIT_LIMIT_EXCEEDED("❌ Please deposit less or equal to 5000$."),
    TRANSFER_SUCCEEDED("✅ Successfully transferred $%s to account %s!"),
    TRANSFER_LIMIT_EXCEEDED("❌ Error: Transfer amount cannot exceed 10000"),
    TRANSFER_NOT_CONFIRMED("❌ Please fill all fields and confirm."),
    NAME_UPDATED("✅ Name updated successfully!"),
    INVALID_NAME("Name must contain two words with letters only");

    private final String message;

    BankAlert(String message) {
        this.message = message;
    }
}
