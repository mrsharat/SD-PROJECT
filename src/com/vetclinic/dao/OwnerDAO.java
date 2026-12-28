package com.vetclinic.dao;

import com.vetclinic.config.DBConnection;
import com.vetclinic.model.Owner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the 'owners' table.
 */
public class OwnerDAO {

    public int addOwner(Owner owner) throws SQLException {
        String sql = "INSERT INTO owners (full_name, phone, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, owner.getFullName());
            ps.setString(2, owner.getPhone());
            if (owner.getEmail() == null || owner.getEmail().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, owner.getEmail());
            }
            if (owner.getAddress() == null || owner.getAddress().isBlank()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, owner.getAddress());
            }

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    owner.setOwnerId(id);
                    return id;
                }
            }
            return -1;
        }
    }

    public List<Owner> getAllOwners() throws SQLException {
        String sql = "SELECT owner_id, full_name, phone, email, address, created_at "
                + "FROM owners ORDER BY owner_id";
        List<Owner> owners = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                owners.add(mapRow(rs));
            }
        }
        return owners;
    }

    public Owner getOwnerById(int ownerId) throws SQLException {
        String sql = "SELECT owner_id, full_name, phone, email, address, created_at "
                + "FROM owners WHERE owner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Owner> searchOwners(String keyword) throws SQLException {
        String sql = "SELECT owner_id, full_name, phone, email, address, created_at "
                + "FROM owners "
                + "WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ? "
                + "ORDER BY full_name";
        String pattern = "%" + keyword + "%";
        List<Owner> owners = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    owners.add(mapRow(rs));
                }
            }
        }
        return owners;
    }

    public boolean updateOwner(Owner owner) throws SQLException {
        String sql = "UPDATE owners SET full_name = ?, phone = ?, email = ?, address = ? WHERE owner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, owner.getFullName());
            ps.setString(2, owner.getPhone());
            if (owner.getEmail() == null || owner.getEmail().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, owner.getEmail());
            }
            if (owner.getAddress() == null || owner.getAddress().isBlank()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, owner.getAddress());
            }
            ps.setInt(5, owner.getOwnerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteOwner(int ownerId) throws SQLException {
        String sql = "DELETE FROM owners WHERE owner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countOwners() throws SQLException {
        String sql = "SELECT COUNT(*) FROM owners";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Owner mapRow(ResultSet rs) throws SQLException {
        return new Owner(
                rs.getInt("owner_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getTimestamp("created_at")
        );
    }
}
