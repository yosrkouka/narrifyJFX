package services;

import models.User;
import utils.MyDb;
import utils.AuthenticatorUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService implements Crud<User> {

    private Connection conn;

    public UserService() {
        this.conn = MyDb.getInstance().getConnection();
        checkTableStructure();
        createAdminAccount();
    }

    private void createAdminAccount() {
        try {
            // Check if admin account exists
            User admin = findByUsername("admin");
            if (admin == null) {
                // Create admin account
                User newAdmin = new User();
                newAdmin.setNom("admin");
                newAdmin.setLastname("admin");
                newAdmin.setMdp("admin");
                newAdmin.setNumTel("12345678");
                newAdmin.setAdr("Admin Address");
                newAdmin.setPdp("default.png");
                newAdmin.setSecretKey(AuthenticatorUtil.generateSecretKey());
                newAdmin.setRole("admin");

                create(newAdmin);
                System.out.println("Admin account created successfully");
            }
        } catch (Exception e) {
            System.err.println("Error creating admin account: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void create(User user) throws Exception {
        String sql = "INSERT INTO user (nom, lastname, mdp, num_tel, adr, pdp, secret_key, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        System.out.println("Attempting to create user with data:");
        System.out.println("Nom: " + user.getNom());
        System.out.println("Lastname: " + user.getLastname());
        System.out.println("Password: " + user.getMdp());
        System.out.println("Phone: " + user.getNumTel());
        System.out.println("Address: " + user.getAdr());
        System.out.println("Photo: " + user.getPdp());
        System.out.println("Secret Key: " + user.getSecretKey());
        System.out.println("Role: " + user.getRole());

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getMdp());
            stmt.setString(4, user.getNumTel());
            stmt.setString(5, user.getAdr());
            stmt.setString(6, user.getPdp());
            stmt.setString(7, user.getSecretKey());
            stmt.setString(8, user.getRole());

            int rowsAffected = stmt.executeUpdate();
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
        String sql = "UPDATE user SET nom = ?, Lastname = ?, mdp = ?, num_tel = ?, adr = ?, pdp = ?, role = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getMdp());
            stmt.setString(4, user.getNumTel());
            stmt.setString(5, user.getAdr());
            stmt.setString(6, user.getPdp());
            stmt.setString(7, user.getRole());
            stmt.setInt(8, user.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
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
        String sql = "SELECT * FROM user";
        List<User> users = new ArrayList<>();

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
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
                user.setRole(rs.getString("role"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new Exception("Error occurred while fetching users.", e);
        }

        return users;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE nom = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setNom(rs.getString("nom"));
                user.setLastname(rs.getString("Lastname"));
                user.setMdp(rs.getString("mdp"));
                user.setNumTel(rs.getString("num_tel"));
                user.setAdr(rs.getString("adr"));
                user.setPdp(rs.getString("pdp"));
                user.setSecretKey(rs.getString("secret_key"));
                user.setRole(rs.getString("role"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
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

            // Check if role column exists
            boolean hasRole = false;
            columns.beforeFirst();
            while (columns.next()) {
                if ("role".equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    hasRole = true;
                    break;
                }
            }

            if (!hasRole) {
                System.out.println("Adding role column to user table...");
                String alterSql = "ALTER TABLE user ADD COLUMN role VARCHAR(20) DEFAULT 'reader'";
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(alterSql);
                    System.out.println("role column added successfully");
                } catch (SQLException e) {
                    System.err.println("Error adding role column: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking table structure: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
