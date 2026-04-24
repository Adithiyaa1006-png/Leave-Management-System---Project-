import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;



class User {
    String username;
    String password;
    String role; // ADMIN or EMPLOYEE
    Employee employee;

    public User(String username, String password, String role, Employee employee) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.employee = employee;
    }
}

class Employee {
    String id;
    String name;
    Map<String, Integer> balances = new HashMap<>();

    public Employee(String id, String name) {
        this.id = id;
        this.name = name;
        balances.put("VACATION", 15);
        balances.put("SICK", 10);
    }
}

class LeaveRequest {
    String empId;
    String empName;
    String type;
    LocalDate start;
    LocalDate end;
    String status;

    public LeaveRequest(String empId, String empName, String type,
                        LocalDate start, LocalDate end) {
        this.empId = empId;
        this.empName = empName;
        this.type = type;
        this.start = start;
        this.end = end;
        this.status = "APPROVED";
    }

    public long getDuration() {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }
}



public class LeaveManagementSystem {

    private static final Scanner sc = new Scanner(System.in);
    private static final Map<String, User> users = new HashMap<>();
    private static final List<LeaveRequest> leaveHistory = new ArrayList<>();
    private static User currentUser = null;

    public static void main(String[] args) {
        seedEmployees();
        System.out.println("=== Employee Leave Management System ===");

        while (true) {
            if (currentUser == null) {
                login();
            } else {
                showMenu();
            }
        }
    }

  

    private static void seedEmployees() {

        Employee e1 = new Employee("E001", "Adithiyaa");
        Employee e2 = new Employee("E002", "Anup");
        Employee e3 = new Employee("E003", "Taneev");
        Employee e4 = new Employee("E004", "Saiyam");
        Employee e5 = new Employee("E005", "Vishruth");
        Employee e6 = new Employee("E006", "Varshith");

        users.put("adithiyaa", new User("adithiyaa", "admin123", "ADMIN", e1));
        users.put("anup", new User("anup", "anup123", "EMPLOYEE", e2));
        users.put("taneev", new User("taneev", "taneev123", "EMPLOYEE", e3));
        users.put("saiyam", new User("saiyam", "saiyam123", "EMPLOYEE", e4));
        users.put("vishruth", new User("vishruth", "vishruth123", "EMPLOYEE", e5));
        users.put("varshith", new User("varshith", "varshith123", "EMPLOYEE", e6));
    }

    

    private static void login() {
        System.out.print("\nUsername: ");
        String u = sc.next();
        System.out.print("Password: ");
        String p = sc.next();

        User user = users.get(u);
        if (user != null && user.password.equals(p)) {
            currentUser = user;
            System.out.println("Login successful! Welcome " + currentUser.employee.name);
        } else {
            System.out.println("Invalid credentials.");
        }
    }

   

    private static void showMenu() {
        if (currentUser.role.equals("ADMIN")) {
            showAdminMenu();
        } else {
            showEmployeeMenu();
        }
    }

    private static void showEmployeeMenu() {
        System.out.println("\n--- Employee Menu (" + currentUser.employee.name + ") ---");
        System.out.println("1. View Leave Balance");
        System.out.println("2. Apply for Leave");
        System.out.println("3. Logout");
        System.out.print("Choice: ");

        int choice = sc.nextInt();
        switch (choice) {
            case 1 -> viewBalance();
            case 2 -> applyLeave();
            case 3 -> currentUser = null;
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n--- Admin Menu (Adithiyaa) ---");
        System.out.println("1. View Leave Balance");
        System.out.println("2. Apply for Leave");
        System.out.println("3. View All Employees Leave");
        System.out.println("4. Logout");
        System.out.print("Choice: ");

        int choice = sc.nextInt();
        switch (choice) {
            case 1 -> viewBalance();
            case 2 -> applyLeave();
            case 3 -> viewAllLeaves();
            case 4 -> currentUser = null;
            default -> System.out.println("Invalid choice.");
        }
    }

   

    private static void viewBalance() {
        System.out.println("\nLeave Balance for " + currentUser.employee.name);
        currentUser.employee.balances
                .forEach((k, v) -> System.out.println(k + ": " + v + " days"));
    }

    private static void applyLeave() {
        try {
            System.out.print("Leave Type (VACATION/SICK): ");
            String type = sc.next().toUpperCase();

            if (!type.equals("VACATION") && !type.equals("SICK")) {
                System.out.println("Invalid leave type.");
                return;
            }

            System.out.print("Start Date (YYYY-MM-DD): ");
            LocalDate start = LocalDate.parse(sc.next());
            System.out.print("End Date (YYYY-MM-DD): ");
            LocalDate end = LocalDate.parse(sc.next());

            if (end.isBefore(start)) {
                System.out.println("End date cannot be before start date.");
                return;
            }

            long duration = ChronoUnit.DAYS.between(start, end) + 1;
            int balance = currentUser.employee.balances.get(type);

            if (duration > balance) {
                System.out.println("Insufficient leave balance.");
                return;
            }

            currentUser.employee.balances.put(type, balance - (int) duration);

            LeaveRequest req = new LeaveRequest(
                    currentUser.employee.id,
                    currentUser.employee.name,
                    type,
                    start,
                    end
            );

            leaveHistory.add(req);
            System.out.println("Leave approved for " + duration + " days.");

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format.");
        }
    }

    private static void viewAllLeaves() {
        System.out.println("\n--- All Employees Leave Records ---");
        for (LeaveRequest r : leaveHistory) {
            System.out.println(
                    r.empName + " (" + r.empId + ") | " +
                    r.type + " | " +
                    r.start + " to " + r.end +
                    " | " + r.getDuration() + " days"
            );
        }
    }
}
