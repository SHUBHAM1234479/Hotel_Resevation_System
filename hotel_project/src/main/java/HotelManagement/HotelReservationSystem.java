package HotelManagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class HotelReservationSystem {

	private static final String url = "jdbc:postgresql://localhost:5432/hotel_db";
	private static final String user = "postgres";
	private static final String pass = "root";

	public static void main(String[] args) {

		try {
			Class.forName("org.postgresql.Driver");
			System.out.println("Driver loaded successfully");

		} catch (ClassNotFoundException e) {
			System.out.println(e.getMessage());
		}

		try {

			Connection con = DriverManager.getConnection(url, user, pass);
			System.out.println("Connection established");

			while (true) {
				System.out.println();
				Scanner sc = new Scanner(System.in);

				System.out.println("------------Hotel Reservation System------------- ");
				System.out.println("1. Reserve a Room");
				System.out.println("2. View Reservations");
				System.out.println("3. Get room no ");
				System.out.println("4. Update Reservations");
				System.out.println("5. Delete Reservations ");
				System.out.println("6. Exit");
				System.out.println("Choose an option");
				int ip = sc.nextInt();

				switch (ip) {
				case 1:
					reserveRoom(con, sc);
					break;
				case 2:
					viewReservations(con);
					break;
				case 3:
					getRoomNumber(con, sc);
					break;
				case 4:
					updateReservation(con, sc);
					break;
				case 5:
					deleteReservation(con, sc);
					break;
				case 6:
					exit() ;
					sc.close();
					return;
				default:
					System.out.println("Invalid choice. Try again!");
				}

			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		catch(InterruptedException e) {
			System.out.println(e.getMessage());
		}
	}

	private static void reserveRoom(Connection con, Scanner sc) {
		try {
			System.out.println("Enter the reservation id");
			int rid = sc.nextInt();

			System.out.println("Enter guest name");
			String gname = sc.next();
			sc.nextLine();

			System.out.println("Enter room no");
			int rno = sc.nextInt();
			System.out.println("Enter contact no ");
			String contactNo = sc.next();

			System.out.println("Enter the date");
			String date = sc.next();

			String query = "INSERT INTO reservations (reservation_id, guest_name, room_no, contact_no, reservation_date) "
					+ "VALUES ('" + rid + "', '" + gname + "', '" + rno + "', '" + contactNo + "', '" + date + "')";

			try (Statement st = con.createStatement()) {

				int rowsaffected = st.executeUpdate(query);

				if (rowsaffected > 0)
					System.out.println("Reservation successfull");
				else
					System.out.println("Reservation failed");

			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private static void viewReservations(Connection con) {

		String query = "Select * from reservations";

		try (Statement st = con.createStatement()) {
			ResultSet rs = st.executeQuery(query);

			System.out.println("Current Reservations");
			System.out.println("+----------------+-----------+--------------+---------------+------------+");
			System.out.println("| Reservation Id |   Guest   |  Room Number |  Contact No   |    Date    | ");
			System.out.println("+----------------+-----------+--------------+---------------+------------+");

			while (rs.next()) {

				int rid = rs.getInt("reservation_id");
				String gname = rs.getString("guest_name");
				int rno = rs.getInt("room_no");
				String contact = rs.getString("contact_no");
				String date = rs.getString("reservation_date");

				System.out.printf("| %-14d | %-9s | %-11d  |%-13s  | %-19s \n", rid, gname, rno, contact, date);
				System.out.println("+----------------+-----------+--------------+---------------+------------+");
				;

			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	private static void getRoomNumber(Connection con, Scanner sc) {

		System.out.println("Enter the reservation id");
		int id = sc.nextInt();
		System.out.println("Enter the guest name");
		String gname = sc.next();

		String query = "SELECT room_no FROM reservations " + "WHERE reservation_id = " + id + " AND guest_name = '"
				+ gname + "'";

		try (Statement st = con.createStatement()) {
			ResultSet rs = st.executeQuery(query);

			if (rs.next()) {
				int room_no = rs.getInt("room_no");
				System.out
						.println("Room no for the reservation id: " + id + " and guest : " + gname + " is: " + room_no);

			} else
				System.out.println("Room not found for the given reservation id and name");
		} catch (SQLException e) {
			System.out.println(e.getMessage());

		}
	}

	private static void updateReservation(Connection con, Scanner sc) {
		try {

			System.out.println("Enter the reservation id to update");
			int id = sc.nextInt();
			sc.nextLine();

			if (!reservationExist(con, id)) {

				System.out.println("Reservation not found for the given id!");
				return;
			}

			System.out.println("Enter the guest name: ");
			String gname = sc.next();

			System.out.println("Enter the room no: ");
			int rno = sc.nextInt();

			System.out.println("Enter the contact no: ");
			String contact = sc.next();

			String query = "UPDATE reservations set guest_name = '" + gname + "'," + "room_no=" + rno + ","
					+ "Contact_no ='" + contact + "'" + "where reservation_id=" + id;

			try (Statement st = con.createStatement()) {
				int affectedrows = st.executeUpdate(query);

				if (affectedrows > 0)
					System.out.println("Reservation updated successfully");
				else
					System.out.println("Reservation update failed");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	private static boolean reservationExist(Connection con, int rid) {

		try {
			String query = "Select reservation_id From reservations where reservation_id = " + rid;

			try (Statement st = con.createStatement()) {
				ResultSet rs = st.executeQuery(query);

				return rs.next();
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	private static void deleteReservation(Connection con, Scanner sc) {

		try {
			System.out.println("Enter reservation id to delete the reservation ");
			int id = sc.nextInt();

			if (!reservationExist(con, id)) {
				System.out.println("Reservation not found for the given id");
				return;
			}

			String query = "Delete from reservations where reservation_id = " + id;

			try (Statement st = con.createStatement()) {
				int rowsaffected = st.executeUpdate(query);

				if (rowsaffected > 0)
					System.out.println("Reservation deleted successfully");
				else
					System.out.println("Reservaion deletion failed");
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}

	}
	
	private static void exit() throws InterruptedException
	{
		System.out.print("Exiting System");
		int i = 5 ;
		while(i!=0) {
			System.out.print(".");
			
			Thread.sleep(450);
			i--;
		}
		System.out.println();
		System.out.println("----------Thank you for using Hotel Reservation System--------------");
	}

}
