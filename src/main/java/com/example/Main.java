package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
        //Todo: Starting point for your code


    }

    private static void checkLoginToDatabase(Connection connection) throws SQLException, IOException {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Username: ");
        String user = br.readLine();
        System.out.println("Password: ");
        String pass = br.readLine();
        String query = "SELECT name, password FROM account WHERE name = ? AND password = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, user);
            preparedStatement.setString(2, pass);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    menuOptions(connection, br);
                }else  {
                    System.out.println("Invalid username or password");
                }
            }
        }
    }

    private static void menuOptions(Connection connection, BufferedReader br) throws SQLException, IOException {
        boolean runProgram = true;
        while (runProgram) {
            System.out.println("---------------------------");
            System.out.println("Menu");
            System.out.println("1) Show moon missions");
            System.out.println("2) Show moon mission by id");
            System.out.println("3) Show Missions by year");
            System.out.println("4) Create account");
            System.out.println("5) Update account password");
            System.out.println("6) Delete account");
            System.out.println("0) Exit");

            System.out.println("Choose option by number: ");
            String menuInput = br.readLine();
            int menuChoice;
            try{
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                System.out.println("Invalid input. Please enter a number");
                continue;
            }
            switch (menuChoice) {
                case 1 ->
                        showMoonMissions(connection);
                case 2 ->
                        showMoonMissionsById(connection, br);
                case 3 ->
                        countMoonMissionsByYear(connection, br);
                case 4 ->
                        createAccount(connection, br);
                case 5 ->
                        updateAccountPass(connection, br);
                case  6 ->
                        deleteAccount(connection, br);
                case  0 ->  {
                    System.out.println("Exit");
                    runProgram = false;
                }
                default ->
                        System.out.println("Invalid option");
            }
        }

    }

    private static void showMoonMissions(Connection connection) throws SQLException {
        String query = "SELECT spacecraft FROM moon_mission";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    System.out.println("Mission: " + resultSet.getString("spacecraft"));
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

    }

    private static void showMoonMissionsById(Connection connection, BufferedReader br) throws SQLException, IOException {
        String query = "SELECT spacecraft, launch_date, carrier_rocket, operator, mission_type, outcome FROM moon_mission WHERE mission_id = ?";
        System.out.println("Input moon mission id: ");
        String inputId = br.readLine();
        if (inputId == null) {
            System.out.println("ID cannot be null");
        } else if (inputId.isEmpty()) {
            System.out.println("ID cannot be empty");
        } else {
            int missionId;
            try {
                missionId = Integer.parseInt(inputId);
            } catch (NumberFormatException e){
                System.out.println("Invalid input. Please enter a number.");
                return;
            }
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setInt(1, missionId);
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
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void countMoonMissionsByYear(Connection connection, BufferedReader br) throws SQLException, IOException {
        String query = "SELECT count(*) as mission_count FROM moon_mission WHERE YEAR(launch_date) = ?";
        System.out.println("Input moon mission year: ");
        String inputYear = br.readLine();
        if (inputYear == null) {
            System.out.println("Year cannot be null");
        } else if (inputYear.isEmpty()) {
            System.out.println("Year cannot be empty");
        } else if (inputYear.length() < 4) {
            System.out.println("Year must be at least 4 digits");
        } else if (!inputYear.matches("\\d{4}")) {
            System.out.println("Year must be in the range of 4 digits");
        } else  {
            int yearID = 0;
            try {
                yearID = Integer.parseInt(inputYear);
            } catch (NumberFormatException e){
                System.out.println("Year must be valid number");
                return;
            }
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setInt(1, yearID);
                try (ResultSet resultSet = stmt.executeQuery()) {
                    if (resultSet.next()) {
                        System.out.println("Mission year: " + inputYear + " Mission count: " + resultSet.getInt("mission_count"));
                    }
                }
            }catch (SQLException e) {
                e.printStackTrace();
            }
        }

    }

    private static void createAccount(Connection connection, BufferedReader br) throws SQLException, IOException {
        System.out.println("Create account");
        System.out.println("Enter first name: ");
        String fName = br.readLine();
        System.out.println("Enter last name: ");
        String lName = br.readLine();
        System.out.println("Enter SSN: ");
        String ssn = br.readLine();
        System.out.println("Enter Password: ");
        String password = br.readLine();

        if(fName == null || fName.length() < 3) {
            System.out.println("Invalid first name. must be at least 3 characters");
            return;
        }
        if(lName == null || lName.length() < 3) {
            System.out.println("Invalid last name. must be at least 3 characters");
            return;
        }
        String userName = fName.substring(0,1).toUpperCase()
                + fName.substring(1,3)
                + lName.substring(0,1).toUpperCase()
                + lName.substring(1,3);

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
            System.out.println("New account created successfully");
        }catch (SQLException e) {
                connection.rollback();
            System.out.println("Failed to create account: "  + e.getMessage());
                e.printStackTrace();
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private static void updateAccountPass(Connection connection, BufferedReader br) throws SQLException, IOException {
        String query = "UPDATE account SET password = ? WHERE user_id = ?";

        System.out.println("Enter user id: ");
        String inputUserId = br.readLine();
        int userId = 0;
        try {
            userId = Integer.parseInt(inputUserId);
        } catch (NumberFormatException e){
            System.out.println("Invalid user id.");
            return;
        }
        String findUser = "SELECT * FROM account WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(findUser)) {
            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    System.out.println("New Password: ");
                    String password = br.readLine();
                    connection.setAutoCommit(false);
                    try (PreparedStatement stmnt = connection.prepareStatement(query)) {
                        stmnt.setString(1, password);
                        stmnt.setInt(2, userId);
                        stmnt.executeUpdate();
                        connection.commit();
                        System.out.println("Account password updated successfully");
                    }catch (SQLException e) {
                        connection.rollback();
                        System.out.println("Failed to update account: "  + e.getMessage());
                        e.printStackTrace();
                    }finally {
                        connection.setAutoCommit(true);
                    }
                }else  {
                    System.out.println("User with that id not found");
                }
            }catch (SQLException e) {
                e.printStackTrace();
            }
        }

    }

    private static void deleteAccount(Connection connection, BufferedReader br) throws SQLException, IOException {
        String query = "DELETE FROM account WHERE user_id = ?";
        System.out.println("Enter user id: ");
        String InputUserId = br.readLine();
        int userId = 0;

        try {
            userId = Integer.parseInt(InputUserId);
        } catch (NumberFormatException e){
            System.out.println("Invalid user id.");
            return;
        }

        connection.setAutoCommit(false);

        try (PreparedStatement stmnt = connection.prepareStatement(query)) {
            stmnt.setInt(1, userId);
            int rowsAffected = stmnt.executeUpdate();
            connection.commit();
            if(rowsAffected > 0) {
                System.out.println("Account deleted successfully");
            } else  {
                System.out.println("Failed to delete account. Account with id " + userId);
            }
        }catch (SQLException e) {
            connection.rollback();
            e.printStackTrace();
        }finally {
            connection.setAutoCommit(true);
        }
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
