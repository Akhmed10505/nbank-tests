package api.database;

import api.configs.Config;
import api.dao.AccountDao;
import api.dao.UserDao;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DBRequest {
    public enum RequestType {
        SELECT
    }

    public static DBRequestBuilder builder() {
        return new DBRequestBuilder();
    }

    public static class DBRequestBuilder {

        private RequestType requestType;
        private String table;
        private final List<Condition> conditions = new ArrayList<>();

        public DBRequestBuilder requestType(RequestType requestType) {
            this.requestType = requestType;
            return this;
        }

        public DBRequestBuilder table(String table) {
            this.table = table;
            return this;
        }

        public DBRequestBuilder where(Condition condition) {
            conditions.add(condition);
            return this;
        }

        public <T> T extractAs(Class<T> daoClass) {
            if (requestType != RequestType.SELECT) {
                throw new IllegalStateException("Set request type to SELECT");
            }

            String sql = "SELECT * FROM " + table;
            if (!conditions.isEmpty()) {
                sql += " WHERE " + conditions.stream()
                        .map(condition -> condition.column() + " " + condition.operator() + " ?")
                        .collect(Collectors.joining(" AND "));
            }

            try (var connection = DriverManager.getConnection(
                    Config.getProperty("db.url"),
                    Config.getProperty("db.username"),
                    Config.getProperty("db.password"));
                 var statement = connection.prepareStatement(sql)) {

                for (int i = 0; i < conditions.size(); i++) {
                    statement.setObject(i + 1, conditions.get(i).value());
                }

                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return null;
                    }

                    return daoClass.cast(mapRow(result, daoClass));
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Database query failed: " + sql, e);
            }
        }

        private Object mapRow(ResultSet result, Class<?> daoClass) throws SQLException {
            if (daoClass == UserDao.class) {
                return UserDao.builder()
                        .id(result.getLong("id"))
                        .username(result.getString("username"))
                        .password(result.getString("password"))
                        .role(result.getString("role"))
                        .name(result.getString("name"))
                        .build();
            }

            if (daoClass == AccountDao.class) {
                return AccountDao.builder()
                        .id(result.getLong("id"))
                        .accountNumber(result.getString("account_number"))
                        .balance(result.getDouble("balance"))
                        .customerId(result.getLong("customer_id"))
                        .build();
            }

            throw new IllegalArgumentException("Unsupported DAO: " + daoClass.getSimpleName());
        }
    }
}
