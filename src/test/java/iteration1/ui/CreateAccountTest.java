package iteration1.ui;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.models.CreateAccountResponse;
import api.requests.steps.DataBaseSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;

import ui.pages.BankAlert;
import ui.pages.UserDashboard;


import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateAccountTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanCreateAccountTest() {
        String alertText = new UserDashboard()
                .open()
                .createNewAccount()
                .readAlertAndAccept();

        List<CreateAccountResponse> createdAccounts =
                SessionStorage.getSteps().getAllAccounts();

        assertThat(createdAccounts).hasSize(1);

        CreateAccountResponse account = createdAccounts.getFirst();
        assertThat(alertText).contains(
                BankAlert.ACCOUNT_CREATED.getMessage() + account.getAccountNumber());
        assertThat(account.getBalance()).isZero();

        AccountDao accountDao = DataBaseSteps.getAccountByAccountNumber(account.getAccountNumber());
        DaoAndModelAssertions.assertThat(account, accountDao).match();
    }
}
