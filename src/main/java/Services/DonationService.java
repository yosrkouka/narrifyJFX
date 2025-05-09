package Services;

import Models.Donation;
import Models.Event;
import Utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonationService implements ICrud<Donation> {
    private Connection con;
    private EventService eventService;

    public DonationService() {
        this.con = MyDb.getInstance().getConnection();
        this.eventService = new EventService();
    }

    @Override
    public void insert(Donation obj) throws SQLException {
        String sql = "INSERT INTO donation(event_id, type_don, montant, message, date_don) VALUES(?,?,?,?,?)";
        PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, obj.getEvent_id());
        ps.setString(2, obj.getType_don());
        ps.setDouble(3, obj.getMontant());
        ps.setString(4, obj.getMessage());
        ps.setTimestamp(5, Timestamp.valueOf(obj.getDate_don()));
        ps.executeUpdate();
        
        // Get the generated ID
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            obj.setId(rs.getInt(1));
        }
    }

    @Override
    public void update(Donation obj) throws SQLException {
        String sql = "UPDATE donation SET event_id=?, type_don=?, montant=?, message=?, date_don=? WHERE id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, obj.getEvent_id());
        ps.setString(2, obj.getType_don());
        ps.setDouble(3, obj.getMontant());
        ps.setString(4, obj.getMessage());
        ps.setTimestamp(5, Timestamp.valueOf(obj.getDate_don()));
        ps.setInt(6, obj.getId());
        ps.executeUpdate();
    }

    @Override
    public void delete(Donation obj) throws SQLException {
        String sql = "DELETE FROM donation WHERE id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, obj.getId());
        ps.executeUpdate();
    }

    @Override
    public List<Donation> findAll() throws SQLException {
        String sql = "SELECT * FROM donation";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        List<Donation> list = new ArrayList<>();
        while (rs.next()) {
            Donation donation = new Donation();
            donation.setId(rs.getInt("id"));
            donation.setEvent_id(rs.getInt("event_id"));
            donation.setType_don(rs.getString("type_don"));
            donation.setMontant(rs.getDouble("montant"));
            donation.setMessage(rs.getString("message"));
            donation.setDate_don(rs.getTimestamp("date_don").toLocalDateTime());
            
            // Load the associated event
            Event event = eventService.findById(donation.getEvent_id());
            donation.setEvent(event);
            
            list.add(donation);
        }
        return list;
    }
    
    public Donation findById(int id) throws SQLException {
        String sql = "SELECT * FROM donation WHERE id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            Donation donation = new Donation();
            donation.setId(rs.getInt("id"));
            donation.setEvent_id(rs.getInt("event_id"));
            donation.setType_don(rs.getString("type_don"));
            donation.setMontant(rs.getDouble("montant"));
            donation.setMessage(rs.getString("message"));
            donation.setDate_don(rs.getTimestamp("date_don").toLocalDateTime());
            
            // Load the associated event
            Event event = eventService.findById(donation.getEvent_id());
            donation.setEvent(event);
            
            return donation;
        }
        return null;
    }
    
    public List<Donation> findByEventId(int eventId) throws SQLException {
        String sql = "SELECT * FROM donation WHERE event_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, eventId);
        ResultSet rs = ps.executeQuery();
        List<Donation> list = new ArrayList<>();
        
        while (rs.next()) {
            Donation donation = new Donation();
            donation.setId(rs.getInt("id"));
            donation.setEvent_id(rs.getInt("event_id"));
            donation.setType_don(rs.getString("type_don"));
            donation.setMontant(rs.getDouble("montant"));
            donation.setMessage(rs.getString("message"));
            donation.setDate_don(rs.getTimestamp("date_don").toLocalDateTime());
            
            // Set the event reference
            Event event = eventService.findById(eventId);
            donation.setEvent(event);
            
            list.add(donation);
        }
        
        return list;
    }
    
    public double getTotalDonationsByEvent(int eventId) throws SQLException {
        String sql = "SELECT SUM(montant) as total FROM donation WHERE event_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, eventId);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            return rs.getDouble("total");
        }
        
        return 0;
    }

    public int countAll() throws SQLException {
        String query = "SELECT COUNT(*) FROM donation";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
} 