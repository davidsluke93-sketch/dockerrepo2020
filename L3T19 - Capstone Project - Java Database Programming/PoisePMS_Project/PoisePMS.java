import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

public class PoisePMS {

    // Database connection details
    private static final String DATABASE_URL = "jdbc:mariadb://localhost:3306/PoisePMS";
    private static final String DATABASE_USERNAME = "root";
    private static final String DATABASE_PASSWORD = "NewPassword123!";

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection connection = DriverManager.getConnection(
                DATABASE_URL,
                DATABASE_USERNAME,
                DATABASE_PASSWORD
        )) {
            System.out.println("Connected to the PoisePMS database successfully.");

            boolean programRunning = true;

            while (programRunning) {
                displayMenu();

                int choice = readInt("Choose an option: ");

                switch (choice) {
                    case 1:
                        addNewProject(connection);
                        break;
                    case 2:
                        viewAllProjects(connection);
                        break;
                    case 3:
                        updateProjectPayment(connection);
                        break;
                    case 4:
                        deleteProject(connection);
                        break;
                    case 5:
                        finaliseProject(connection);
                        break;
                    case 6:
                        viewIncompleteProjects(connection);
                        break;
                    case 7:
                        viewOverdueProjects(connection);
                        break;
                    case 8:
                        searchProject(connection);
                        break;
                    case 9:
                        programRunning = false;
                        System.out.println("Thank you for using PoisePMS. Goodbye.");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 9.");
                }
            }

        } catch (SQLException error) {
            System.out.println("Database connection failed.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void displayMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("          PoisePMS Main Menu");
        System.out.println("====================================");
        System.out.println("1. Capture new project");
        System.out.println("2. View all projects");
        System.out.println("3. Update existing project payment");
        System.out.println("4. Delete project");
        System.out.println("5. Finalise project");
        System.out.println("6. View projects not yet completed");
        System.out.println("7. View projects past the due date");
        System.out.println("8. Search project by number or name");
        System.out.println("9. Exit");
        System.out.println("====================================");
    }

    private static void addNewProject(Connection connection) {
        try {
            System.out.println();
            System.out.println("----- Capture New Project -----");

            String projectNumber = readString("Enter project number: ");
            String projectName = readString("Enter project name: ");
            String buildingType = readString("Enter building type, for example House or Apartment: ");
            String projectAddress = readString("Enter physical address of project: ");
            String erfNumber = readString("Enter ERF number: ");
            double totalFee = readDouble("Enter total fee: ");
            double totalPaid = readDouble("Enter total amount paid to date: ");
            String deadline = readString("Enter deadline in format YYYY-MM-DD: ");

            System.out.println();
            System.out.println("Now enter the Structural Engineer details.");
            int engineerId = addStructuralEngineer(connection);

            System.out.println();
            System.out.println("Now enter the Project Manager details.");
            int managerId = addProjectManager(connection);

            System.out.println();
            System.out.println("Now enter the Architect details.");
            int architectId = addArchitect(connection);

            System.out.println();
            System.out.println("Now enter the Customer details.");
            int customerId = addCustomer(connection);

            String insertProjectSql = """
                    INSERT INTO Project
                    (project_number, project_name, building_type, physical_address, erf_number,
                     total_fee, total_paid, deadline, is_finalised, completion_date,
                     engineer_id, manager_id, architect_id, customer_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, FALSE, NULL, ?, ?, ?, ?)
                    """;

            PreparedStatement preparedStatement = connection.prepareStatement(insertProjectSql);

            preparedStatement.setString(1, projectNumber);
            preparedStatement.setString(2, projectName);
            preparedStatement.setString(3, buildingType);
            preparedStatement.setString(4, projectAddress);
            preparedStatement.setString(5, erfNumber);
            preparedStatement.setDouble(6, totalFee);
            preparedStatement.setDouble(7, totalPaid);
            preparedStatement.setDate(8, Date.valueOf(deadline));
            preparedStatement.setInt(9, engineerId);
            preparedStatement.setInt(10, managerId);
            preparedStatement.setInt(11, architectId);
            preparedStatement.setInt(12, customerId);

            preparedStatement.executeUpdate();

            System.out.println("New project was added successfully.");

        } catch (SQLException error) {
            System.out.println("Could not add the project.");
            System.out.println("Error message: " + error.getMessage());
        } catch (IllegalArgumentException error) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
        }
    }

    private static int addStructuralEngineer(Connection connection) throws SQLException {
        String name = readString("Enter engineer name: ");
        String phone = readString("Enter engineer phone number: ");
        String email = readString("Enter engineer email address: ");
        String address = readString("Enter engineer physical address: ");

        String sql = """
                INSERT INTO StructuralEngineer
                (engineer_name, phone_number, email_address, physical_address)
                VALUES (?, ?, ?, ?)
                """;

        PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setString(1, name);
        preparedStatement.setString(2, phone);
        preparedStatement.setString(3, email);
        preparedStatement.setString(4, address);

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();

        if (generatedKeys.next()) {
            return generatedKeys.getInt(1);
        }

        throw new SQLException("Could not get the new engineer ID.");
    }

    private static int addProjectManager(Connection connection) throws SQLException {
        String name = readString("Enter project manager name: ");
        String phone = readString("Enter project manager phone number: ");
        String email = readString("Enter project manager email address: ");
        String address = readString("Enter project manager physical address: ");

        String sql = """
                INSERT INTO ProjectManager
                (manager_name, phone_number, email_address, physical_address)
                VALUES (?, ?, ?, ?)
                """;

        PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setString(1, name);
        preparedStatement.setString(2, phone);
        preparedStatement.setString(3, email);
        preparedStatement.setString(4, address);

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();

        if (generatedKeys.next()) {
            return generatedKeys.getInt(1);
        }

        throw new SQLException("Could not get the new project manager ID.");
    }

    private static int addArchitect(Connection connection) throws SQLException {
        String name = readString("Enter architect name: ");
        String phone = readString("Enter architect phone number: ");
        String email = readString("Enter architect email address: ");
        String address = readString("Enter architect physical address: ");

        String sql = """
                INSERT INTO Architect
                (architect_name, phone_number, email_address, physical_address)
                VALUES (?, ?, ?, ?)
                """;

        PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setString(1, name);
        preparedStatement.setString(2, phone);
        preparedStatement.setString(3, email);
        preparedStatement.setString(4, address);

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();

        if (generatedKeys.next()) {
            return generatedKeys.getInt(1);
        }

        throw new SQLException("Could not get the new architect ID.");
    }

    private static int addCustomer(Connection connection) throws SQLException {
        String name = readString("Enter customer name: ");
        String phone = readString("Enter customer phone number: ");
        String email = readString("Enter customer email address: ");
        String address = readString("Enter customer physical address: ");

        String sql = """
                INSERT INTO Customer
                (customer_name, phone_number, email_address, physical_address)
                VALUES (?, ?, ?, ?)
                """;

        PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setString(1, name);
        preparedStatement.setString(2, phone);
        preparedStatement.setString(3, email);
        preparedStatement.setString(4, address);

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();

        if (generatedKeys.next()) {
            return generatedKeys.getInt(1);
        }

        throw new SQLException("Could not get the new customer ID.");
    }

    private static void viewAllProjects(Connection connection) {
        String sql = """
                SELECT 
                    p.project_id,
                    p.project_number,
                    p.project_name,
                    p.building_type,
                    p.physical_address,
                    p.erf_number,
                    p.total_fee,
                    p.total_paid,
                    p.deadline,
                    p.is_finalised,
                    p.completion_date,
                    se.engineer_name,
                    pm.manager_name,
                    a.architect_name,
                    c.customer_name
                FROM Project p
                JOIN StructuralEngineer se ON p.engineer_id = se.engineer_id
                JOIN ProjectManager pm ON p.manager_id = pm.manager_id
                JOIN Architect a ON p.architect_id = a.architect_id
                JOIN Customer c ON p.customer_id = c.customer_id
                ORDER BY p.project_id
                """;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();

            System.out.println();
            System.out.println("----- All Projects -----");

            boolean foundProjects = false;

            while (resultSet.next()) {
                foundProjects = true;
                displayProject(resultSet);
            }

            if (!foundProjects) {
                System.out.println("No projects found.");
            }

        } catch (SQLException error) {
            System.out.println("Could not display projects.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void updateProjectPayment(Connection connection) {
        try {
            System.out.println();
            System.out.println("----- Update Project Payment -----");

            int projectId = readInt("Enter project ID to update: ");
            double newTotalPaid = readDouble("Enter new total amount paid: ");

            String sql = """
                    UPDATE Project
                    SET total_paid = ?
                    WHERE project_id = ?
                    """;

            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setDouble(1, newTotalPaid);
            preparedStatement.setInt(2, projectId);

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Project payment was updated successfully.");
            } else {
                System.out.println("No project found with that ID.");
            }

        } catch (SQLException error) {
            System.out.println("Could not update the project.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void deleteProject(Connection connection) {
        try {
            System.out.println();
            System.out.println("----- Delete Project -----");

            int projectId = readInt("Enter project ID to delete: ");

            String sql = """
                    DELETE FROM Project
                    WHERE project_id = ?
                    """;

            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, projectId);

            int rowsDeleted = preparedStatement.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("Project was deleted successfully.");
            } else {
                System.out.println("No project found with that ID.");
            }

        } catch (SQLException error) {
            System.out.println("Could not delete the project.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void finaliseProject(Connection connection) {
        try {
            System.out.println();
            System.out.println("----- Finalise Project -----");

            int projectId = readInt("Enter project ID to finalise: ");

            String sql = """
                    UPDATE Project
                    SET is_finalised = TRUE,
                        completion_date = ?
                    WHERE project_id = ?
                    """;

            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setDate(1, Date.valueOf(LocalDate.now()));
            preparedStatement.setInt(2, projectId);

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Project was finalised successfully.");
                System.out.println("Completion date added: " + LocalDate.now());
            } else {
                System.out.println("No project found with that ID.");
            }

        } catch (SQLException error) {
            System.out.println("Could not finalise the project.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void viewIncompleteProjects(Connection connection) {
        String sql = """
                SELECT 
                    p.project_id,
                    p.project_number,
                    p.project_name,
                    p.building_type,
                    p.physical_address,
                    p.erf_number,
                    p.total_fee,
                    p.total_paid,
                    p.deadline,
                    p.is_finalised,
                    p.completion_date,
                    se.engineer_name,
                    pm.manager_name,
                    a.architect_name,
                    c.customer_name
                FROM Project p
                JOIN StructuralEngineer se ON p.engineer_id = se.engineer_id
                JOIN ProjectManager pm ON p.manager_id = pm.manager_id
                JOIN Architect a ON p.architect_id = a.architect_id
                JOIN Customer c ON p.customer_id = c.customer_id
                WHERE p.is_finalised = FALSE
                ORDER BY p.deadline
                """;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();

            System.out.println();
            System.out.println("----- Projects Not Yet Completed -----");

            boolean foundProjects = false;

            while (resultSet.next()) {
                foundProjects = true;
                displayProject(resultSet);
            }

            if (!foundProjects) {
                System.out.println("There are no incomplete projects.");
            }

        } catch (SQLException error) {
            System.out.println("Could not display incomplete projects.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void viewOverdueProjects(Connection connection) {
        String sql = """
                SELECT 
                    p.project_id,
                    p.project_number,
                    p.project_name,
                    p.building_type,
                    p.physical_address,
                    p.erf_number,
                    p.total_fee,
                    p.total_paid,
                    p.deadline,
                    p.is_finalised,
                    p.completion_date,
                    se.engineer_name,
                    pm.manager_name,
                    a.architect_name,
                    c.customer_name
                FROM Project p
                JOIN StructuralEngineer se ON p.engineer_id = se.engineer_id
                JOIN ProjectManager pm ON p.manager_id = pm.manager_id
                JOIN Architect a ON p.architect_id = a.architect_id
                JOIN Customer c ON p.customer_id = c.customer_id
                WHERE p.deadline < CURDATE()
                AND p.is_finalised = FALSE
                ORDER BY p.deadline
                """;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();

            System.out.println();
            System.out.println("----- Projects Past Due Date -----");

            boolean foundProjects = false;

            while (resultSet.next()) {
                foundProjects = true;
                displayProject(resultSet);
            }

            if (!foundProjects) {
                System.out.println("There are no overdue projects.");
            }

        } catch (SQLException error) {
            System.out.println("Could not display overdue projects.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void searchProject(Connection connection) {
        try {
            System.out.println();
            System.out.println("----- Search Project -----");

            String searchValue = readString("Enter project number or project name: ");

            String sql = """
                    SELECT 
                        p.project_id,
                        p.project_number,
                        p.project_name,
                        p.building_type,
                        p.physical_address,
                        p.erf_number,
                        p.total_fee,
                        p.total_paid,
                        p.deadline,
                        p.is_finalised,
                        p.completion_date,
                        se.engineer_name,
                        pm.manager_name,
                        a.architect_name,
                        c.customer_name
                    FROM Project p
                    JOIN StructuralEngineer se ON p.engineer_id = se.engineer_id
                    JOIN ProjectManager pm ON p.manager_id = pm.manager_id
                    JOIN Architect a ON p.architect_id = a.architect_id
                    JOIN Customer c ON p.customer_id = c.customer_id
                    WHERE p.project_number = ?
                    OR p.project_name LIKE ?
                    """;

            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, searchValue);
            preparedStatement.setString(2, "%" + searchValue + "%");

            ResultSet resultSet = preparedStatement.executeQuery();

            boolean foundProject = false;

            while (resultSet.next()) {
                foundProject = true;
                displayProject(resultSet);
            }

            if (!foundProject) {
                System.out.println("No project found with that number or name.");
            }

        } catch (SQLException error) {
            System.out.println("Could not search for project.");
            System.out.println("Error message: " + error.getMessage());
        }
    }

    private static void displayProject(ResultSet resultSet) throws SQLException {
        System.out.println();
        System.out.println("------------------------------------");
        System.out.println("Project ID: " + resultSet.getInt("project_id"));
        System.out.println("Project Number: " + resultSet.getString("project_number"));
        System.out.println("Project Name: " + resultSet.getString("project_name"));
        System.out.println("Building Type: " + resultSet.getString("building_type"));
        System.out.println("Project Address: " + resultSet.getString("physical_address"));
        System.out.println("ERF Number: " + resultSet.getString("erf_number"));
        System.out.println("Total Fee: R" + resultSet.getDouble("total_fee"));
        System.out.println("Total Paid: R" + resultSet.getDouble("total_paid"));
        System.out.println("Deadline: " + resultSet.getDate("deadline"));
        System.out.println("Finalised: " + resultSet.getBoolean("is_finalised"));
        System.out.println("Completion Date: " + resultSet.getDate("completion_date"));
        System.out.println("Structural Engineer: " + resultSet.getString("engineer_name"));
        System.out.println("Project Manager: " + resultSet.getString("manager_name"));
        System.out.println("Architect: " + resultSet.getString("architect_name"));
        System.out.println("Customer: " + resultSet.getString("customer_name"));
        System.out.println("------------------------------------");
    }

    private static String readString(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                int number = Integer.parseInt(scanner.nextLine());
                return number;
            } catch (NumberFormatException error) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double number = Double.parseDouble(scanner.nextLine());
                return number;
            } catch (NumberFormatException error) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}