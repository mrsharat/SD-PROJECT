package com.vetclinic.dao;

import com.vetclinic.config.DBConnection;
import com.vetclinic.model.Treatment;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for the 'treatments' table.
 */
public class TreatmentDAO {

    private static final String BASE_SELECT =
            "SELECT t.treatment_id, t.pet_id, p.pet_name, o.full_name AS owner_name, "
                    + "t.treatment_date, t.vet_name, t.diagnosis, t.treatment_description, "
                    + "t.medication, t.cost, t.follow_up_date, t.status, t.created_at "
                    + "FROM treatments t "
                    + "JOIN patients_pets p ON t.pet_id = p.pet_id "
                    + "JOIN owners o ON p.owner_id = o.owner_id ";

    public int addTreatment(Treatment treatment) throws SQLException {
        String sql = "INSERT INTO treatments "
                + "(pet_id, treatment_date, vet_name, diagnosis, treatment_description, "
                + "medication, cost, follow_up_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindTreatmentFields(ps, treatment);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    treatment.setTreatmentId(id);
                    return id;
                }
            }
            return -1;
        }
    }

    public List<Treatment> getAllTreatments() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY t.treatment_date DESC, t.treatment_id DESC";
        List<Treatment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Treatment getTreatmentById(int treatmentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, treatmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Treatment> getTreatmentsByPet(int petId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.pet_id = ? ORDER BY t.treatment_date DESC, t.treatment_id DESC";
        List<Treatment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, petId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Treatment> getTreatmentsByStatus(String status) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.status = ? ORDER BY t.treatment_date DESC, t.treatment_id DESC";
        List<Treatment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Treatment> getUpcomingFollowUps() throws SQLException {
        String sql = BASE_SELECT
                + "WHERE t.follow_up_date IS NOT NULL AND t.follow_up_date >= CURDATE() "
                + "AND t.status <> 'Cancelled' "
                + "ORDER BY t.follow_up_date ASC";
        List<Treatment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateTreatment(Treatment treatment) throws SQLException {
        String sql = "UPDATE treatments SET "
                + "pet_id = ?, treatment_date = ?, vet_name = ?, diagnosis = ?, "
                + "treatment_description = ?, medication = ?, cost = ?, follow_up_date = ?, status = ? "
                + "WHERE treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindTreatmentFields(ps, treatment);
            ps.setInt(10, treatment.getTreatmentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int treatmentId, String newStatus) throws SQLException {
        String sql = "UPDATE treatments SET status = ? WHERE treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, treatmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTreatment(int treatmentId) throws SQLException {
        String sql = "DELETE FROM treatments WHERE treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, treatmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countTreatments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM treatments";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal getTotalRevenueCompleted() throws SQLException {
        String sql = "SELECT COALESCE(SUM(cost), 0.00) FROM treatments WHERE status = 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    /**
     * Returns status -> [count, totalCost] summary rows for reporting.
     */
    public Map<String, Object[]> getSummaryByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS cnt, COALESCE(SUM(cost), 0.00) AS total_cost "
                + "FROM treatments GROUP BY status ORDER BY status";
        Map<String, Object[]> summary = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                summary.put(
                        rs.getString("status"),
                        new Object[]{rs.getInt("cnt"), rs.getBigDecimal("total_cost")}
                );
            }
        }
        return summary;
    }

    private void bindTreatmentFields(PreparedStatement ps, Treatment t) throws SQLException {
        ps.setInt(1, t.getPetId());
        ps.setDate(2, t.getTreatmentDate());
        ps.setString(3, t.getVetName());
        ps.setString(4, t.getDiagnosis());
        setNullableString(ps, 5, t.getTreatmentDescription());
        setNullableString(ps, 6, t.getMedication());
        ps.setBigDecimal(7, t.getCost() == null ? BigDecimal.ZERO : t.getCost());
        if (t.getFollowUpDate() == null) {
            ps.setNull(8, Types.DATE);
        } else {
            ps.setDate(8, t.getFollowUpDate());
        }
        ps.setString(9, t.getStatus());
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private Treatment mapRow(ResultSet rs) throws SQLException {
        Treatment t = new Treatment();
        t.setTreatmentId(rs.getInt("treatment_id"));
        t.setPetId(rs.getInt("pet_id"));
        t.setPetName(rs.getString("pet_name"));
        t.setOwnerName(rs.getString("owner_name"));
        t.setTreatmentDate(rs.getDate("treatment_date"));
        t.setVetName(rs.getString("vet_name"));
        t.setDiagnosis(rs.getString("diagnosis"));
        t.setTreatmentDescription(rs.getString("treatment_description"));
        t.setMedication(rs.getString("medication"));
        t.setCost(rs.getBigDecimal("cost"));
        t.setFollowUpDate(rs.getDate("follow_up_date"));
        t.setStatus(rs.getString("status"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}
