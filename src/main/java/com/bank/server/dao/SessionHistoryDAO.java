package com.bank.server.dao;

import java.sql.*;

public class SessionHistoryDAO {
    
    public void insertSessionHistory(String sessionId, Integer userId, String eventType, 
                                     Timestamp eventTime, String actor, String reason, String metadata) throws SQLException {
        String sql = "INSERT INTO session_history (session_id, user_id, event_type, event_time, actor, reason, metadata) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            if (userId != null) {
                ps.setInt(2, userId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, eventType);
            ps.setTimestamp(4, eventTime);
            ps.setString(5, actor);
            ps.setString(6, reason);
            ps.setString(7, metadata);
            ps.executeUpdate();
        }
    }
    
    public void insertSessionHistoryWithConnection(Connection conn, String sessionId, Integer userId, String eventType, 
                                                   Timestamp eventTime, String actor, String reason, String metadata) throws SQLException {
        String sql = "INSERT INTO session_history (session_id, user_id, event_type, event_time, actor, reason, metadata) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            if (userId != null) {
                ps.setInt(2, userId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, eventType);
            ps.setTimestamp(4, eventTime);
            ps.setString(5, actor);
            ps.setString(6, reason);
            ps.setString(7, metadata);
            ps.executeUpdate();
        }
    }
}