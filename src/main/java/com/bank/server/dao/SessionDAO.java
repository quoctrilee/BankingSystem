package com.bank.server.dao;

import com.bank.server.model.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SessionDAO - Manages session data
 * 
 * IMPORTANT: user_id can be NULL for ATM sessions - APP sessions: user_id is
 * NOT NULL (required) - ATM sessions: user_id is NULL (not required)
 * 
 * @author quoctrilee
 * @version 2.0
 * @since 2025-11-23
 */
public class SessionDAO {

	// ==================== CREATE ====================

	public void insertSession(Session session) throws SQLException {
		validateSession(session); // ← THÊM validation

		String sql = "INSERT INTO sessions (session_id, user_id, device_type, device_info, ip_address, "
				+ "created_at, last_seen, expires_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			setSessionParameters(ps, session); // ← Extract logic
			ps.executeUpdate();

			System.out.println(
					"[SESSION] Inserted session: " + session.getSessionId() + " | deviceType=" + session.getDeviceType()
							+ " | userId=" + (session.getUserId() == -1 ? "NULL" : session.getUserId()));
		}
	}

	public void insertSessionWithConnection(Connection conn, Session session) throws SQLException {
		validateSession(session); // ← THÊM validation

		String sql = "INSERT INTO sessions (session_id, user_id, device_type, device_info, ip_address, "
				+ "created_at, last_seen, expires_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			setSessionParameters(ps, session); // ← Extract logic
			ps.executeUpdate();

			System.out.println(
					"[SESSION] Inserted session: " + session.getSessionId() + " | deviceType=" + session.getDeviceType()
							+ " | userId=" + (session.getUserId() == -1 ? "NULL" : session.getUserId()));
		}
	}

	// ==================== HELPER METHODS ====================

	/**
	 * Validate session before insert
	 * 
	 * @param session Session to validate
	 * @throws IllegalArgumentException if validation fails
	 */
	private void validateSession(Session session) {
		if (session == null) {
			throw new IllegalArgumentException("Session cannot be null");
		}
		if (session.getSessionId() == null || session.getSessionId().isEmpty()) {
			throw new IllegalArgumentException("Session ID cannot be null or empty");
		}
		if (session.getDeviceType() == null || session.getDeviceType().isEmpty()) {
			throw new IllegalArgumentException("Device type cannot be null or empty");
		}

		// ✅ VALIDATE: APP sessions MUST have userId
		if ("APP".equals(session.getDeviceType()) && session.getUserId() == -1) {
			throw new IllegalArgumentException("APP sessions must have a valid user_id");
		}

		// ✅ VALIDATE: ATM sessions MUST NOT have userId
		if ("ATM".equals(session.getDeviceType()) && session.getUserId() != -1) {
			System.out.println("[WARNING] ATM session has user_id=" + session.getUserId() + ", will be set to NULL");
		}
	}

	/**
	 * Set session parameters to PreparedStatement Handles NULL user_id for ATM
	 * sessions
	 * 
	 * @param ps      PreparedStatement
	 * @param session Session data
	 * @throws SQLException if database error
	 */
	private void setSessionParameters(PreparedStatement ps, Session session) throws SQLException {
		ps.setString(1, session.getSessionId());

		// ✅ CRITICAL: Handle NULL user_id for ATM sessions
		if (session.getUserId() == -1 || "ATM".equals(session.getDeviceType())) {
			ps.setNull(2, Types.INTEGER);
			System.out.println("[SESSION] Setting user_id to NULL for " + session.getDeviceType() + " session");
		} else {
			ps.setInt(2, session.getUserId());
			System.out.println("[SESSION] Setting user_id to " + session.getUserId() + " for APP session");
		}

		ps.setString(3, session.getDeviceType());
		ps.setString(4, session.getDeviceInfo());
		ps.setString(5, session.getIpAddress());
		ps.setTimestamp(6, session.getCreatedAt());
		ps.setTimestamp(7, session.getLastSeen());
		ps.setTimestamp(8, session.getExpiresAt());
		ps.setBoolean(9, session.isActive());
	}

	// ==================== READ ====================

	public Session getSessionById(String sessionId) throws SQLException {
		String sql = "SELECT * FROM sessions WHERE session_id = ? FOR UPDATE";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, sessionId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return mapResultSetToSession(rs);
			}
			return null;
		}
	}

	public List<Session> getActiveSessionsByUserId(int userId) throws SQLException {
		String sql = "SELECT * FROM sessions WHERE user_id = ? AND active = 1";
		List<Session> sessions = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				sessions.add(mapResultSetToSession(rs));
			}
		}
		return sessions;
	}

	public List<Session> getAllActiveSessionsByUserId(Connection conn, int userId) throws SQLException {
		String sql = "SELECT * FROM sessions WHERE user_id = ? AND active = 1";
		List<Session> sessions = new ArrayList<>();

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				sessions.add(mapResultSetToSession(rs));
			}
		}
		return sessions;
	}

	// ==================== UPDATE ====================

	public void updateLastSeen(String sessionId, Timestamp lastSeen) throws SQLException {
		String sql = "UPDATE sessions SET last_seen = ? WHERE session_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setTimestamp(1, lastSeen);
			ps.setString(2, sessionId);
			ps.executeUpdate();
		}
	}

	public void deactivateSession(String sessionId, String revokedReason) throws SQLException {
		String sql = "UPDATE sessions SET active = 0, revoked_reason = ? WHERE session_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, revokedReason);
			ps.setString(2, sessionId);
			ps.executeUpdate();
		}
	}

	public void deactivateSessionWithConnection(Connection conn, String sessionId, String revokedReason)
			throws SQLException {
		String sql = "UPDATE sessions SET active = 0, revoked_reason = ? WHERE session_id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, revokedReason);
			ps.setString(2, sessionId);
			ps.executeUpdate();
		}
	}

	// ==================== HELPER ====================

	/**
	 * Map ResultSet to Session object Handles NULL user_id for ATM sessions
	 */
	private Session mapResultSetToSession(ResultSet rs) throws SQLException {
		Session session = new Session();
		session.setSessionId(rs.getString("session_id"));

		// ✅ HANDLE NULL user_id
		Object userIdObj = rs.getObject("user_id");
		session.setUserId(userIdObj != null ? (Integer) userIdObj : -1);

		session.setDeviceType(rs.getString("device_type"));
		session.setDeviceInfo(rs.getString("device_info"));
		session.setIpAddress(rs.getString("ip_address"));
		session.setCreatedAt(rs.getTimestamp("created_at"));
		session.setLastSeen(rs.getTimestamp("last_seen"));
		session.setExpiresAt(rs.getTimestamp("expires_at"));
		session.setActive(rs.getBoolean("active"));
		session.setRevokedReason(rs.getString("revoked_reason"));
		return session;
	}

	public List<Session> getActiveSessionsByUserIdAndDeviceType(int userId, String deviceType) throws SQLException {
		String sql = "SELECT * FROM sessions WHERE user_id = ? AND device_type = ? AND active = 1";
		List<Session> sessions = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setString(2, deviceType);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				sessions.add(mapResultSetToSession(rs));
			}
		}
		return sessions;
	}
}