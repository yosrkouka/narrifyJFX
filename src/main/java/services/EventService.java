package services;

import models.Donation;
import models.Event;
import utils.MyDb;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventService implements ICrud<Event> {
    private Connection conn;

    public EventService() {
        this.conn = MyDb.getInstance().getConn();
        if (this.conn == null) {
            throw new IllegalStateException("Database connection failed. Please check MyDb configuration.");
        }
    }

    @Override
    public void insert(Event obj) throws SQLException {
        String sql = "INSERT INTO event(titre, type_evenement, description, date, lieu, nbr_participant, collect_objectif) VALUES(?,?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, obj.getTitre());
        ps.setString(2, obj.getType_evenement());
        ps.setString(3, obj.getDescription());
        ps.setTimestamp(4, Timestamp.valueOf(obj.getDate()));
        ps.setString(5, obj.getLieu());
        ps.setInt(6, obj.getNbr_participant());
        ps.setDouble(7, obj.getCollect_objectif());
        ps.executeUpdate();
        
        // Get the generated ID
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            obj.setId(rs.getInt(1));
        }
    }

    @Override
    public void update(Event obj) throws SQLException {
        String sql = "UPDATE event SET titre=?, type_evenement=?, description=?, date=?, lieu=?, nbr_participant=?, collect_objectif=? WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, obj.getTitre());
        ps.setString(2, obj.getType_evenement());
        ps.setString(3, obj.getDescription());
        ps.setTimestamp(4, Timestamp.valueOf(obj.getDate()));
        ps.setString(5, obj.getLieu());
        ps.setInt(6, obj.getNbr_participant());
        ps.setDouble(7, obj.getCollect_objectif());
        ps.setInt(8, obj.getId());
        ps.executeUpdate();
    }

    @Override
    public void delete(Event obj) throws SQLException {
        // First delete all related donations (cascade delete)
        String deleteDonations = "DELETE FROM donation WHERE event_id=?";
        PreparedStatement psDonations = conn.prepareStatement(deleteDonations);
        psDonations.setInt(1, obj.getId());
        psDonations.executeUpdate();
        
        // Then delete the event
        String sql = "DELETE FROM event WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, obj.getId());
        ps.executeUpdate();
    }

    public void loadDonationsForEvent(Event event) throws SQLException {
        String sql = "SELECT * FROM donation WHERE event_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, event.getId());
        ResultSet rs = ps.executeQuery();
        
        List<Donation> donations = new ArrayList<>();
        while (rs.next()) {
            Donation donation = new Donation();
            donation.setId(rs.getInt("id"));
            donation.setEvent_id(rs.getInt("event_id"));
            donation.setType_don(rs.getString("type_don"));
            donation.setMontant(rs.getDouble("montant"));
            donation.setMessage(rs.getString("message"));
            donation.setDate_don(rs.getTimestamp("date_don").toLocalDateTime());
            donation.setEvent(event);
            
            donations.add(donation);
        }
        
        event.setDonations(donations);
    }
    
    public double getCollectionProgress(int eventId) throws SQLException {
        String sql = "SELECT SUM(montant) as total FROM donation WHERE event_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, eventId);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            return rs.getDouble("total");
        }
        
        return 0;
    }
    
    public double getCollectionProgressPercentage(int eventId) throws SQLException {
        Event event = findById(eventId);
        if (event == null) {
            return 0;
        }
        
        double collected = getCollectionProgress(eventId);
        double objective = event.getCollect_objectif();
        
        if (objective <= 0) {
            return 0;
        }
        
        return (collected / objective) * 100;
    }
    
    @Override
    public List<Event> findAll() throws SQLException {
        String sql = "SELECT * FROM event";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        List<Event> list = new ArrayList<>();
        while (rs.next()) {
            Event event = new Event();
            event.setId(rs.getInt("id"));
            event.setTitre(rs.getString("titre"));
            event.setType_evenement(rs.getString("type_evenement"));
            event.setDescription(rs.getString("description"));
            event.setDate(rs.getTimestamp("date").toLocalDateTime());
            event.setLieu(rs.getString("lieu"));
            event.setNbr_participant(rs.getInt("nbr_participant"));
            event.setCollect_objectif(rs.getDouble("collect_objectif"));
            
            // Load donations for this event
            loadDonationsForEvent(event);
            
            list.add(event);
        }
        return list;
    }
    

    public Event findById(int id) throws SQLException {
        String sql = "SELECT * FROM event WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            Event event = new Event();
            event.setId(rs.getInt("id"));
            event.setTitre(rs.getString("titre"));
            event.setType_evenement(rs.getString("type_evenement"));
            event.setDescription(rs.getString("description"));
            event.setDate(rs.getTimestamp("date").toLocalDateTime());
            event.setLieu(rs.getString("lieu"));
            event.setNbr_participant(rs.getInt("nbr_participant"));
            event.setCollect_objectif(rs.getDouble("collect_objectif"));
            
            // Load donations for this event
            loadDonationsForEvent(event);
            
            return event;
        }
        return null;
    }

    public int countAll() throws SQLException {
        String query = "SELECT COUNT(*) FROM event";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
} 