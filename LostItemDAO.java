package com.lostfound.dao;

import com.lostfound.db.DBConnection;
import com.lostfound.model.LostItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the lost_items table.
 */
public class LostItemDAO {

    public boolean create(LostItem item) throws SQLException {
        String sql = "INSERT INTO lost_items (user_id, item_name, category, description, date_lost, location_lost, image_path, contact_details, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Lost')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setDate(5, item.getDateLost());
            ps.setString(6, item.getLocationLost());
            ps.setString(7, item.getImagePath());
            ps.setString(8, item.getContactDetails());
            return ps.executeUpdate() > 0;
        }
    }

    public List<LostItem> findAll(String keyword, String category, String location, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT l.*, u.full_name AS reporter_name " +
            "FROM lost_items l JOIN users u ON l.user_id = u.user_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (l.item_name LIKE ? OR l.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND l.category = ?");
            params.add(category.trim());
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append(" AND l.location_lost LIKE ?");
            params.add("%" + location.trim() + "%");
        }

        sql.append(" ORDER BY l.created_at DESC");
        if (limit > 0) {
            sql.append(" LIMIT ?");
            params.add(limit);
        }

        List<LostItem> items = new ArrayList<>();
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

    public LostItem findById(int lostId) throws SQLException {
        String sql = "SELECT l.*, u.full_name AS reporter_name "
                   + "FROM lost_items l JOIN users u ON l.user_id = u.user_id WHERE l.lost_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<LostItem> findByUserId(int userId) throws SQLException {
        String sql = "SELECT l.*, u.full_name AS reporter_name "
                   + "FROM lost_items l JOIN users u ON l.user_id = u.user_id "
                   + "WHERE l.user_id = ? ORDER BY l.created_at DESC";
        List<LostItem> items = new ArrayList<>();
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

    public boolean updateOwned(LostItem item, int userId) throws SQLException {
        String sql = "UPDATE lost_items SET item_name = ?, category = ?, description = ?, date_lost = ?, "
                   + "location_lost = ?, image_path = COALESCE(?, image_path), contact_details = ?, status = ? "
                   + "WHERE lost_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getDescription());
            ps.setDate(4, item.getDateLost());
            ps.setString(5, item.getLocationLost());
            ps.setString(6, item.getImagePath());
            ps.setString(7, item.getContactDetails());
            ps.setString(8, item.getStatus());
            ps.setInt(9, item.getLostId());
            ps.setInt(10, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteOwned(int lostId, int userId) throws SQLException {
        String sql = "DELETE FROM lost_items WHERE lost_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteByAdmin(int lostId) throws SQLException {
        String sql = "DELETE FROM lost_items WHERE lost_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lostId);
            return ps.executeUpdate() > 0;
        }
    }

    private LostItem mapRow(ResultSet rs) throws SQLException {
        LostItem item = new LostItem();
        item.setLostId(rs.getInt("lost_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setItemName(rs.getString("item_name"));
        item.setCategory(rs.getString("category"));
        item.setDescription(rs.getString("description"));
        item.setDateLost(rs.getDate("date_lost"));
        item.setLocationLost(rs.getString("location_lost"));
        item.setImagePath(rs.getString("image_path"));
        item.setContactDetails(rs.getString("contact_details"));
        item.setStatus(rs.getString("status"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setReporterName(rs.getString("reporter_name"));
        return item;
    }
}
