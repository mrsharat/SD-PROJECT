package com.vetclinic.dao;

import com.vetclinic.config.DBConnection;
import com.vetclinic.model.Pet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the 'patients_pets' table.
 */
public class PetDAO {

    private static final String BASE_SELECT =
            "SELECT p.pet_id, p.owner_id, o.full_name AS owner_name, p.pet_name, p.species, "
                    + "p.breed, p.gender, p.date_of_birth, p.weight_kg, p.medical_notes, p.created_at "
                    + "FROM patients_pets p "
                    + "JOIN owners o ON p.owner_id = o.owner_id ";

    public int addPet(Pet pet) throws SQLException {
        String sql = "INSERT INTO patients_pets "
                + "(owner_id, pet_name, species, breed, gender, date_of_birth, weight_kg, medical_notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindPetFields(ps, pet);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    pet.setPetId(id);
                    return id;
                }
            }
            return -1;
        }
    }

    public List<Pet> getAllPets() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY p.pet_id";
        List<Pet> pets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pets.add(mapRow(rs));
            }
        }
        return pets;
    }

    public Pet getPetById(int petId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.pet_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, petId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pet> getPetsByOwner(int ownerId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.owner_id = ? ORDER BY p.pet_id";
        List<Pet> pets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(mapRow(rs));
                }
            }
        }
        return pets;
    }

    public List<Pet> searchPets(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE p.pet_name LIKE ? OR p.species LIKE ? OR p.breed LIKE ? OR o.full_name LIKE ? "
                + "ORDER BY p.pet_name";
        String pattern = "%" + keyword + "%";
        List<Pet> pets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(mapRow(rs));
                }
            }
        }
        return pets;
    }

    public boolean updatePet(Pet pet) throws SQLException {
        String sql = "UPDATE patients_pets SET "
                + "owner_id = ?, pet_name = ?, species = ?, breed = ?, gender = ?, "
                + "date_of_birth = ?, weight_kg = ?, medical_notes = ? "
                + "WHERE pet_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindPetFields(ps, pet);
            ps.setInt(9, pet.getPetId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePet(int petId) throws SQLException {
        String sql = "DELETE FROM patients_pets WHERE pet_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, petId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countPets() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients_pets";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bindPetFields(PreparedStatement ps, Pet pet) throws SQLException {
        ps.setInt(1, pet.getOwnerId());
        ps.setString(2, pet.getPetName());
        ps.setString(3, pet.getSpecies());
        setNullableString(ps, 4, pet.getBreed());
        ps.setString(5, pet.getGender());
        if (pet.getDateOfBirth() == null) {
            ps.setNull(6, Types.DATE);
        } else {
            ps.setDate(6, pet.getDateOfBirth());
        }
        if (pet.getWeightKg() == null) {
            ps.setNull(7, Types.DECIMAL);
        } else {
            ps.setBigDecimal(7, pet.getWeightKg());
        }
        setNullableString(ps, 8, pet.getMedicalNotes());
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private Pet mapRow(ResultSet rs) throws SQLException {
        Pet pet = new Pet();
        pet.setPetId(rs.getInt("pet_id"));
        pet.setOwnerId(rs.getInt("owner_id"));
        pet.setOwnerName(rs.getString("owner_name"));
        pet.setPetName(rs.getString("pet_name"));
        pet.setSpecies(rs.getString("species"));
        pet.setBreed(rs.getString("breed"));
        pet.setGender(rs.getString("gender"));
        pet.setDateOfBirth(rs.getDate("date_of_birth"));
        pet.setWeightKg(rs.getBigDecimal("weight_kg"));
        pet.setMedicalNotes(rs.getString("medical_notes"));
        pet.setCreatedAt(rs.getTimestamp("created_at"));
        return pet;
    }
}
