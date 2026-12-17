package com.lostfound.dao;

import com.lostfound.db.DBConnection;
import com.lostfound.model.FoundItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the found_items table.
 */
public class FoundItemDAO {

    public boolean create(FoundItem item) throws SQLException {
        String sql = "INSERT INTO found_items (user_id, item_name, category, description, date_found, location_found, image_path, contact_details, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Available')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setDate(5, item.getDateFound());
            ps.setString(6, item.getLocationFound());
            ps.setString(7, item.getImagePath());
            ps.setString(8, item.getContactDetails());
            return ps.executeUpdate() > 0;
        }
    }

    public List<FoundItem> findAll(String keyword, String category, String location, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT f.*, u.full_name AS reporter_name " +
            "FROM found_items f JOIN users u ON f.user_id = u.user_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (f.item_name LIKE ? OR f.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND f.category = ?");
            params.add(category.trim());
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append(" AND f.location_found LIKE ?");
            params.add("%" + location.trim() + "%");
        }

        sql.append(" ORDER BY f.created_at DESC");
        if (limit > 0) {
            sql.append(" LIMIT ?");
            params.add(limit);
        }

        List<FoundItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else {
                    ps.setString(i + 1, (String) param);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public FoundItem findById(int foundId) throws SQLException {
        String sql = "SELECT f.*, u.full_name AS reporter_name "
                   + "FROM found_items f JOIN users u ON f.user_id = u.user_id WHERE f.found_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<FoundItem> findByUserId(int userId) throws SQLException {
        String sql = "SELECT f.*, u.full_name AS reporter_name "
                   + "FROM found_items f JOIN users u ON f.user_id = u.user_id "
                   + "WHERE f.user_id = ? ORDER BY f.created_at DESC";
        List<FoundItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public boolean updateOwned(FoundItem item, int userId) throws SQLException {
        String sql = "UPDATE found_items SET item_name = ?, category = ?, description = ?, date_found = ?, "
                   + "location_found = ?, image_path = COALESCE(?, image_path), contact_details = ? "
                   + "WHERE found_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getDescription());
            ps.setDate(4, item.getDateFound());
            ps.setString(5, item.getLocationFound());
            ps.setString(6, item.getImagePath());
            ps.setString(7, item.getContactDetails());
            ps.setInt(8, item.getFoundId());
            ps.setInt(9, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int foundId, String status) throws SQLException {
        String sql = "UPDATE found_items SET status = ? WHERE found_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, foundId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteOwned(int foundId, int userId) throws SQLException {
        String sql = "DELETE FROM found_items WHERE found_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteByAdmin(int foundId) throws SQLException {
        String sql = "DELETE FROM found_items WHERE found_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundId);
            return ps.executeUpdate() > 0;
        }
    }

    private FoundItem mapRow(ResultSet rs) throws SQLException {
        FoundItem item = new FoundItem();
        item.setFoundId(rs.getInt("found_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setItemName(rs.getString("item_name"));
        item.setCategory(rs.getString("category"));
        item.setDescription(rs.getString("description"));
        item.setDateFound(rs.getDate("date_found"));
        item.setLocationFound(rs.getString("location_found"));
        item.setImagePath(rs.getString("image_path"));
        item.setContactDetails(rs.getString("contact_details"));
        item.setStatus(rs.getString("status"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setReporterName(rs.getString("reporter_name"));
        return item;
    }
}
