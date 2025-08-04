package com.example.ecommerce_csv_loader;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.opencsv.CSVReader;
import java.io.InputStream;





public class EcommerceDataLoader {
	
	static final String url = "jdbc:mySql://localhost:3307/ecommerce";
	static final String user = "root";
	static final String paswd = "12345";
	
	public static void main(String[] args) {
		try (Connection conn = DriverManager.getConnection(url, user, paswd)){
				loadUsers(conn, "users.csv");
				loadOrders(conn, "orders.csv");
				verifyData(conn);
		}catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}
				
	}
	
	static void loadUsers(Connection conn, String filepath) throws Exception {
		InputStream inputStream = EcommerceDataLoader.class.getClassLoader().getResourceAsStream(filepath);
		if (inputStream == null) {
			throw new FileNotFoundException("File Not found in Resources: " + filepath);
		}
		try(CSVReader reader = new CSVReader(new InputStreamReader(inputStream))){
			String[] nextLine;
			reader.readNext();
			String sql = "REPLACE INTO users (user_id, first_name, last_name, email, gender) VALUES(?,?,?,?,?)";
			PreparedStatement statement = conn.prepareStatement(sql);
			while ((nextLine = reader.readNext()) != null) {
				statement.setInt(1, Integer.parseInt(nextLine[0]));
				statement.setString(2,nextLine[1]);
				statement.setString(3,nextLine[2]);
				statement.setString(4,nextLine[3]);
				statement.setString(5,nextLine[4]);
				statement.executeUpdate();			
			}
		}
	}
	static void loadOrders(Connection conn, String filePath) throws Exception{
		try(CSVReader reader = new CSVReader(new FileReader(filePath))){
			String[] nextLine;
			reader.readNext();
			String sql = "INSERT INTO orders (order_id, user_id, product, amount, date) VALUES(?,?,?,?,?)";
			PreparedStatement statement = conn.prepareStatement(sql);
			while ((nextLine = reader.readNext()) != null) {
				statement.setInt(1, Integer.parseInt(nextLine[0]));
				statement.setInt(2,Integer.parseInt(nextLine[1]));
				statement.setString(3,nextLine[2]);
				statement.setDouble(4, Double.parseDouble(nextLine[3]));
				statement.setDate(5, Date.valueOf(nextLine[4]));
				statement.executeUpdate();
			}
	}
		
	}
	
	static void verifyData(Connection conn) throws SQLException {
		String query = "SELECT u.first_name, u.last_name, o.product, o.amount FROM users u JOIN orders o ON u.user_id";
		ResultSet rs = conn.createStatement().executeQuery(query);
		while(rs.next()) {
			System.out.println(rs.getString("first_name")+ "" +
					           rs.getString("last_name")+ "bought " +
					           rs.getString("product")+ " for $" +
					           rs.getDouble("amount"));
		}
	}

}


