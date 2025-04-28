package services;

import models.User;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService implements Crud<User> {

    private Connection conn;

    public UserService() {
        this.conn = MyDb.getInstance().getConnection();
        checkTableStructure();
    }

    @Override
    public void create(User user) throws Exception {
        // Define the SQL insert statement to insert a new user into the database
        String sql = "INSERT INTO user (nom, lastname, mdp, num_tel, adr, pdp, secret_key) VALUES (?, ?, ?, ?, ?, ?, ?)";

        System.out.println("Attempting to create user with data:");
        System.out.println("Nom: " + user.getNom());
        System.out.println("Lastname: " + user.getLastname());
        System.out.println("Password: " + user.getMdp());
        System.out.println("Phone: " + user.getNumTel());
        System.out.println("Address: " + user.getAdr());
        System.out.println("Photo: " + user.getPdp());
        System.out.println("Secret Key: " + user.getSecretKey());

        // Prepare the statement to prevent SQL injection
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getMdp());
            stmt.setString(4, user.getNumTel());
            stmt.setString(5, user.getAdr());
            stmt.setString(6, user.getPdp());
            stmt.setString(7, user.getSecretKey());

            // Execute the query
            int rowsAffected;
            rowsAffected = stmt.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);

            if (rowsAffected == 0) {
                throw new Exception("No rows were affected by the insert operation");
            }
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            throw new Exception("Error occurred while creating user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(User user) throws Exception {
        // Define the SQL update statement
        String sql = "UPDATE user SET nom = ?, Lastname = ?, mdp = ?, num_tel = ?, adr = ?, pdp = ? WHERE id = ?";

        // Prepare the statement to prevent SQL injection
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getMdp());
            stmt.setString(4, user.getNumTel());
            stmt.setString(5, user.getAdr());
            stmt.setString(6, user.getPdp());
            stmt.setInt(7, user.getId());

            // Execute the update
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;  // Return true if the update was successful
        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("Error occurred while updating user.", e);
        }
    }

    @Override
    public boolean delete(User user) throws Exception {
        // Define the SQL delete statement
        String sql = "DELETE FROM user WHERE id = ?";

        // Prepare the statement to prevent SQL injection
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, user.getId());

            // Execute the delete
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;  // Return true if the deletion was successful
        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("Error occurred while deleting user.", e);
        }
    }

    @Override
    public List<User> getAll() throws Exception {
        // Define the SQL select statement to get all users from the database
        String sql = "SELECT * FROM user";

        List<User> users = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            // Iterate through the result set and populate the list of users
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setNom(rs.getString("nom"));
                user.setLastname(rs.getString("Lastname"));
                user.setMdp(rs.getString("mdp"));
                user.setNumTel(rs.getString("num_tel"));
                user.setAdr(rs.getString("adr"));
                user.setPdp(rs.getString("pdp"));
                user.setSecretKey(rs.getString("secret_key"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("Error occurred while fetching users.", e);
        }

        // Return the list of users
        return users;
    }
    public User findByUsername(String username) {
        String sql = " SELECT * FROM users WHERE nom = ? AND mdp = ?";
        if (username.equals("admin")) {
            User user = new User();
            user.setNom("admin");
            user.setMdp("123456");
            return user;
        }
        return null;
    }

    public void checkTableStructure() {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, "user", null);

            System.out.println("Table structure for 'user':");
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String columnType = columns.getString("TYPE_NAME");
                System.out.println("Column: " + columnName + " Type: " + columnType);
            }

            // Check if secret_key column exists
            boolean hasSecretKey = false;
            columns.beforeFirst();
            while (columns.next()) {
                if ("secret_key".equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    hasSecretKey = true;
                    break;
                }
            }

            if (!hasSecretKey) {
                System.out.println("Adding secret_key column to user table...");
                // Add the secret_key column
                String alterSql = "ALTER TABLE user ADD COLUMN secret_key VARCHAR(255)";
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(alterSql);
                    System.out.println("secret_key column added successfully");
                } catch (SQLException e) {
                    System.err.println("Error adding secret_key column: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking table structure: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
