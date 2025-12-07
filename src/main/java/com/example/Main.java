package com.example;

import java.sql.*;
import java.util.Arrays;

public class Main {

    static void main(String[] args) {
        if (isDevMode(args)) {
            DevDatabaseInitializer.start();
        }
        new Main().run();
    }

    public void run() {
        // Resolve DB settings with precedence: System properties -> Environment variables
        String jdbcUrl = resolveConfig("APP_JDBC_URL", "APP_JDBC_URL");
        String dbUser = resolveConfig("APP_DB_USER", "APP_DB_USER");
        String dbPass = resolveConfig("APP_DB_PASS", "APP_DB_PASS");

        if (jdbcUrl == null || dbUser == null || dbPass == null) {
            throw new IllegalStateException(
                    "Missing DB configuration. Provide APP_JDBC_URL, APP_DB_USER, APP_DB_PASS " +
                            "as system properties (-Dkey=value) or environment variables.");
        }

        try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
            checkLoginToDatabase(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        //Todo: Starting point for your code


    }

    private static void checkLoginToDatabase(Connection connection) throws SQLException {
        //String user = IO.readln("Input username: ").trim();
        //String pass = IO.readln("Input Password: ").trim();
        String user = "AngFra";
        String pass = "MB=V4cbAqPz4vqmQ";
        String query = "SELECT account.name, account.password FROM account WHERE name = ? AND password = ?";
        boolean loginValid = false;

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, user);
            preparedStatement.setString(2, pass);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    loginValid = true;
                }else  {
                    System.out.println("Failed");
                }
            }
        }
        if (loginValid) {
            menuOptions(connection);
        }else  {
            connection.close();
        }
    }

    private static void menuOptions(Connection connection) throws SQLException {
        System.out.println("---------------------------");
        System.out.println("Menu");
        System.out.println("1) Show moon missions");
        System.out.println("2) Show moon mission by id");
        System.out.println("3) Show Missions by year");
        System.out.println("4) Create account");
        System.out.println("5) Update account password");
        System.out.println("6) Delete account");
        System.out.println("0) Exit");

        int menuChoice = Integer.parseInt(IO.readln("Choose option by number: "));
        switch (menuChoice) {
                case 1 ->
                    showMoonMissions(connection);
                case 2 ->
                    showMoonMissionsById(connection);
                case 3 ->
                    countMoonMissionsByYear(connection);
                case 4 ->
                    createAccount(connection);
                case 5 ->
                    updateAccountPass(connection);
                case  6 ->
                    deleteAccount(connection);
                case  0 ->  {
                    System.out.println("Exit");
                    connection.close();
                }
                default ->
                    System.out.println("Invalid option");
        }
    }

    private static void showMoonMissions(Connection connection) throws SQLException {
        String query = "SELECT spacecraft FROM moon_mission";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    System.out.println("Mission: " + resultSet.getString("spacecraft"));
                }
            }catch (SQLException e){
                e.printStackTrace();
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        menuOptions(connection);
    }

    private static void showMoonMissionsById(Connection connection) throws SQLException {
        String query = "SELECT spacecraft, launch_date, carrier_rocket, operator, mission_type, outcome FROM moon_mission WHERE mission_id = ?";
        String inputId = IO.readln("Input moon mission id: ");
        if (inputId == null) {
            System.out.println("ID cannot be null");
        } else if (inputId.isEmpty()) {
            System.out.println("ID cannot be empty");
        } else {
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setInt(1, Integer.parseInt(inputId));
                try (ResultSet resultSet = stmt.executeQuery()) {
                    if (resultSet.next()) {
                        System.out.println("Mission: " + resultSet.getString("spacecraft"));
                        System.out.println("Launch date: " + resultSet.getString("launch_date"));
                        System.out.println("Carrier rocket: " + resultSet.getString("carrier_rocket"));
                        System.out.println("Operator: " + resultSet.getString("operator"));
                        System.out.println("Mission type: " + resultSet.getString("mission_type"));
                        System.out.println("Outcome: " + resultSet.getString("outcome"));
                    } else {
                        System.out.println("Mission  with that id not found");
                        showMoonMissionsById(connection);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
            menuOptions(connection);
        }
    }

    private static void countMoonMissionsByYear(Connection connection) throws SQLException {
        String query = "SELECT * FROM moon_mission WHERE YEAR(launch_date) = ?";
        String inputYear = IO.readln("Input year: ");
        int size = 0;
        if (inputYear == null) {
            System.out.println("Year cannot be null");
        } else if (inputYear.isEmpty()) {
            System.out.println("Year cannot be empty");
        } else if (inputYear.length() < 4) {
            System.out.println("Year must be at least 4 digits");
        } else  {
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setString(1, inputYear);
                try (ResultSet resultSet = stmt.executeQuery()) {
                        while(resultSet.next()) {
                            size++;
                        }
                        System.out.println("Mission count: " + size);
                }catch (SQLException e){
                    e.printStackTrace();
                }
            }catch (SQLException e) {
                e.printStackTrace();
            }
        }
        menuOptions(connection);
    }

    private static void createAccount(Connection connection) throws SQLException {
        System.out.println("Create account");
        String fName = IO.readln("Enter first name: ");
        String lName = IO.readln("Enter last name: ");
        String ssn = IO.readln("Enter SSN: ");
        String password = IO.readln("Enter password: ");

        String userName = fName.substring(0,1).toUpperCase()
                + fName.substring(1,3)
                + lName.substring(0,1).toUpperCase()
                + lName.substring(1,3);
        System.out.println(userName);
        connection.setAutoCommit(false);
        String query = "INSERT INTO account (name, password, first_name, last_name, ssn) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, userName);
            preparedStatement.setString(2, password);
            preparedStatement.setString(3, fName);
            preparedStatement.setString(4, lName);
            preparedStatement.setString(5, ssn);
            preparedStatement.executeUpdate();
            connection.commit();
            //todo fix and test method
        }catch (SQLException e) {
                connection.rollback();
                e.printStackTrace();
        } finally {
            connection.setAutoCommit(true);
            System.out.println("New account added successfully");
        }
        menuOptions(connection);
    }

    private static void updateAccountPass(Connection connection) throws SQLException {
        String query = "UPDATE account SET password = ? WHERE user_id = ?";
        int userId = Integer.parseInt(IO.readln("Enter user id: "));


        String findUser = "SELECT * FROM account WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(findUser)) {
            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String password = IO.readln("Enter new password: ");
                    connection.setAutoCommit(false);
                    try (PreparedStatement stmnt = connection.prepareStatement(query)) {
                        stmnt.setString(1, password);
                        stmnt.setInt(2, userId);
                        stmnt.executeUpdate();
                        connection.commit();
                    }catch (SQLException e) {
                        connection.rollback();
                        e.printStackTrace();
                    }finally {
                        connection.setAutoCommit(true);
                        System.out.println("Account password updated successfully");
                    }
                }else  {
                    System.out.println("User with that id not found");
                }
            }catch (SQLException e) {
                e.printStackTrace();
            }
        }
        menuOptions(connection);
    }

    private static void deleteAccount(Connection connection) throws SQLException {
        String query = "DELETE FROM account WHERE user_id = ?";
        int userId = Integer.parseInt(IO.readln("Enter user id: "));

        connection.setAutoCommit(false);

        try (PreparedStatement stmnt = connection.prepareStatement(query)) {
            stmnt.setInt(1, userId);
            stmnt.executeUpdate();
            connection.commit();
        }catch (SQLException e) {
            connection.rollback();
            e.printStackTrace();
        }finally {
            connection.setAutoCommit(true);
            System.out.println("Account deleted successfully");
        }
        menuOptions(connection);
    }

    /**
     * Determines if the application is running in development mode based on system properties,
     * environment variables, or command-line arguments.
     *
     * @param args an array of command-line arguments
     * @return {@code true} if the application is in development mode; {@code false} otherwise
     */
    private static boolean isDevMode(String[] args) {
        if (Boolean.getBoolean("devMode"))  //Add VM option -DdevMode=true
            return true;
        if ("true".equalsIgnoreCase(System.getenv("DEV_MODE")))  //Environment variable DEV_MODE=true
            return true;
        return Arrays.asList(args).contains("--dev"); //Argument --dev
    }

    /**
     * Reads configuration with precedence: Java system property first, then environment variable.
     * Returns trimmed value or null if neither source provides a non-empty value.
     */
    private static String resolveConfig(String propertyKey, String envKey) {
        String v = System.getProperty(propertyKey);
        if (v == null || v.trim().isEmpty()) {
            v = System.getenv(envKey);
        }
        return (v == null || v.trim().isEmpty()) ? null : v.trim();
    }
}
