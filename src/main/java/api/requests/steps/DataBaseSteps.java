package api.requests.steps;

import api.dao.AccountDao;
import api.dao.UserDao;
import api.database.Condition;
import api.database.DBRequest;
import common.helpers.StepLogger;

import static api.database.DBRequest.RequestType.SELECT;

public class DataBaseSteps {

    public static UserDao getUserByUsername(String username) {
        return StepLogger.log("Get user by username: " + username, () ->
                DBRequest.builder()
                        .requestType(SELECT)
                        .table("customers")
                        .where(Condition.equalTo("username", username))
                        .extractAs(UserDao.class));
    }

    public static UserDao getUserById(Long id) {
        return StepLogger.log("Get user by ID: " + id, () ->
                DBRequest.builder()
                        .requestType(SELECT)
                        .table("customers")
                        .where(Condition.equalTo("id", id))
                        .extractAs(UserDao.class));
    }

    public static AccountDao getAccountByAccountNumber(String accountNumber) {
        return StepLogger.log("Get account by number: " + accountNumber, () ->
                DBRequest.builder()
                        .requestType(SELECT)
                        .table("accounts")
                        .where(Condition.equalTo("account_number", accountNumber))
                        .extractAs(AccountDao.class));
    }

    public static AccountDao getAccountById(Long id) {
        return StepLogger.log("Get account by ID: " + id, () ->
                DBRequest.builder()
                        .requestType(SELECT)
                        .table("accounts")
                        .where(Condition.equalTo("id", id))
                        .extractAs(AccountDao.class));
    }

    public static AccountDao getAccountByCustomerId(Long customerId) {
        return StepLogger.log("Get account by customer ID: " + customerId, () ->
                DBRequest.builder()
                        .requestType(SELECT)
                        .table("accounts")
                        .where(Condition.equalTo("customer_id", customerId))
                        .extractAs(AccountDao.class));
    }
}
