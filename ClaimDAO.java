package com.lostfound.dao;

import com.lostfound.db.DBConnection;
import com.lostfound.model.Claim;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the claims table.
 */
public class ClaimDAO {

    public boolean hasUserClaimed(int foundId, int claimantId) throws SQLException {
        String sql = "SELECT 1 FROM claims WHERE found_id = ? AND claimant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundId);
            ps.setInt(2, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean create(Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (found_id, claimant_id, ownership_description, additional_information, claim_status) "
                   + "VALUES (?, ?, ?, ?, 'Pending')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claim.getFoundId());
            ps.setInt(2, claim.getClaimantId());
            ps.setString(3, claim.getOwnershipDescription());
            ps.setString(4, claim.getAdditionalInformation());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Claim> findByClaimantId(int claimantId) throws SQLException {
        String sql = "SELECT c.*, f.item_name, f.location_found, "
                   + "u.full_name AS claimant_name, u.phone AS claimant_phone, "
                   + "u.student_id AS claimant_student_id, u.email AS claimant_email "
                   + "FROM claims c "
                   + "JOIN found_items f ON c.found_id = f.found_id "
                   + "JOIN users u ON c.claimant_id = u.user_id "
                   + "WHERE c.claimant_id = ? ORDER BY c.created_at DESC";
        List<Claim> claims = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapRow(rs));
                }
            }
        }
        return claims;
    }

    public List<Claim> findAll() throws SQLException {
        String sql = "SELECT c.*, f.item_name, f.location_found, "
                   + "u.full_name AS claimant_name, u.phone AS claimant_phone, "
                   + "u.student_id AS claimant_student_id, u.email AS claimant_email "
                   + "FROM claims c "
                   + "JOIN found_items f ON c.found_id = f.found_id "
                   + "JOIN users u ON c.claimant_id = u.user_id "
                   + "ORDER BY c.created_at DESC";
        List<Claim> claims = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                claims.add(mapRow(rs));
            }
        }
        return claims;
    }

    public Claim findById(int claimId) throws SQLException {
        String sql = "SELECT c.*, f.item_name, f.location_found, "
                   + "u.full_name AS claimant_name, u.phone AS claimant_phone, "
                   + "u.student_id AS claimant_student_id, u.email AS claimant_email "
                   + "FROM claims c "
                   + "JOIN found_items f ON c.found_id = f.found_id "
                   + "JOIN users u ON c.claimant_id = u.user_id "
                   + "WHERE c.claim_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean updateStatus(int claimId, String status) throws SQLException {
        String sql = "UPDATE claims SET claim_status = ? WHERE claim_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, claimId);
            return ps.executeUpdate() > 0;
        }
    }

    private Claim mapRow(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setClaimId(rs.getInt("claim_id"));
        claim.setFoundId(rs.getInt("found_id"));
        claim.setClaimantId(rs.getInt("claimant_id"));
        claim.setOwnershipDescription(rs.getString("ownership_description"));
        claim.setAdditionalInformation(rs.getString("additional_information"));
        claim.setClaimStatus(rs.getString("claim_status"));
        claim.setCreatedAt(rs.getTimestamp("created_at"));
        claim.setItemName(rs.getString("item_name"));
        claim.setLocationFound(rs.getString("location_found"));
        claim.setClaimantName(rs.getString("claimant_name"));
        claim.setClaimantPhone(rs.getString("claimant_phone"));
        claim.setClaimantStudentId(rs.getString("claimant_student_id"));
        claim.setClaimantEmail(rs.getString("claimant_email"));
        return claim;
    }
}
