package Event_Management_System;

import java.sql.*;
import java.util.Scanner;

public class EventManagementSystem_UITest {

	    static final String URL = "jdbc:mysql://localhost:3306/event_management_db";
	    static final String USER = "root";  // your MySQL username
	    static final String PASSWORD = "root";  // your MySQL password

	    static Connection conn;
	    static Scanner sc = new Scanner(System.in);

	    public static void main(String[] args) {
	        try {
	            // Load driver and connect
	            Class.forName("com.mysql.cj.jdbc.Driver");
	            conn = DriverManager.getConnection(URL, USER, PASSWORD);
	            System.out.println("✅ Connected to Event Management Database!");

	            while (true) {
	                System.out.println("\n===== EVENT MANAGEMENT SYSTEM =====");
	                System.out.println("1. Create Event");
	                System.out.println("2. View All Events");
	                System.out.println("3. Register Participant");
	                System.out.println("4. Assign Participant to Event");
	                System.out.println("5. View Event Registrations");
	                System.out.println("6. Exit");
	                System.out.print("Enter choice: ");

	                int choice = sc.nextInt();
	                switch (choice) {
	                    case 1 -> createEvent();
	                    case 2 -> viewEvents();
	                    case 3 -> registerParticipant();
	                    case 4 -> assignParticipantToEvent();
	                    case 5 -> viewEventRegistrations();
	                    case 6 -> {
	                        System.out.println("👋 Exiting system. Goodbye!");
	                        conn.close();
	                        System.exit(0);
	                    }
	                    default -> System.out.println("❌ Invalid choice! Try again.");
	                }
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 1️⃣ Create Event
	    static void createEvent() {
	        try {
	            sc.nextLine(); // clear buffer
	            System.out.print("Enter event name: ");
	            String name = sc.nextLine();
	            System.out.print("Enter event date (YYYY-MM-DD): ");
	            String date = sc.nextLine();
	            System.out.print("Enter venue: ");
	            String venue = sc.nextLine();
	            System.out.print("Enter capacity: ");
	            int capacity = sc.nextInt();

	            String query = "INSERT INTO events(event_name, event_date, venue, capacity) VALUES (?, ?, ?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, name);
	            pst.setString(2, date);
	            pst.setString(3, venue);
	            pst.setInt(4, capacity);
	            pst.executeUpdate();

	            System.out.println("🎉 Event created successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 2️⃣ View All Events
	    static void viewEvents() {
	        try {
	            String query = "SELECT * FROM events";
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Event List ---");
	            while (rs.next()) {
	                System.out.println("ID: " + rs.getInt("event_id") +
	                        " | Name: " + rs.getString("event_name") +
	                        " | Date: " + rs.getDate("event_date") +
	                        " | Venue: " + rs.getString("venue") +
	                        " | Capacity: " + rs.getInt("capacity"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 3️⃣ Register Participant
	    static void registerParticipant() {
	        try {
	            sc.nextLine();
	            System.out.print("Enter participant name: ");
	            String name = sc.nextLine();
	            System.out.print("Enter participant email: ");
	            String email = sc.nextLine();

	            String query = "INSERT INTO participants(name, email) VALUES(?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, name);
	            pst.setString(2, email);
	            pst.executeUpdate();

	            System.out.println("🙋 Participant registered successfully!");
	        } catch (SQLIntegrityConstraintViolationException e) {
	            System.out.println("⚠️ Email already exists! Use another one.");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 4️⃣ Assign Participant to Event
	    static void assignParticipantToEvent() {
	        try {
	            System.out.print("Enter participant ID: ");
	            int participantId = sc.nextInt();
	            System.out.print("Enter event ID: ");
	            int eventId = sc.nextInt();

	            // Check event capacity
	            String capQuery = """
	                SELECT e.capacity, COUNT(r.registration_id) AS registered
	                FROM events e
	                LEFT JOIN registrations r ON e.event_id = r.event_id
	                WHERE e.event_id = ?
	                GROUP BY e.event_id
	            """;
	            PreparedStatement capPst = conn.prepareStatement(capQuery);
	            capPst.setInt(1, eventId);
	            ResultSet rs = capPst.executeQuery();

	            if (rs.next()) {
	                int capacity = rs.getInt("capacity");
	                int registered = rs.getInt("registered");

	                if (registered < capacity) {
	                    String regQuery = "INSERT INTO registrations(participant_id, event_id) VALUES (?, ?)";
	                    PreparedStatement regPst = conn.prepareStatement(regQuery);
	                    regPst.setInt(1, participantId);
	                    regPst.setInt(2, eventId);
	                    regPst.executeUpdate();
	                    System.out.println("✅ Participant successfully registered for the event!");
	                } else {
	                    System.out.println("⚠️ Event is full. Cannot register more participants.");
	                }
	            } else {
	                System.out.println("❌ Event not found!");
	            }
	        } catch (SQLIntegrityConstraintViolationException e) {
	            System.out.println("⚠️ Invalid participant or event ID!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 5️⃣ View Event Registrations
	    static void viewEventRegistrations() {
	        try {
	            String query = """
	                SELECT e.event_name, e.event_date, e.venue, p.name AS participant, p.email, r.registration_date
	                FROM registrations r
	                JOIN events e ON r.event_id = e.event_id
	                JOIN participants p ON r.participant_id = p.participant_id
	                ORDER BY e.event_date, r.registration_date
	            """;
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Event Registrations ---");
	            while (rs.next()) {
	                System.out.println("Event: " + rs.getString("event_name") +
	                        " | Date: " + rs.getDate("event_date") +
	                        " | Venue: " + rs.getString("venue") +
	                        " | Participant: " + rs.getString("participant") +
	                        " (" + rs.getString("email") + ")" +
	                        " | Registered On: " + rs.getTimestamp("registration_date"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}
