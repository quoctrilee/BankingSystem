package com.bank.server.service;

import com.bank.server.dao.DBConnection;
import com.bank.server.dao.SessionDAO;
import com.bank.server.dao.SessionHistoryDAO;
import com.bank.server.model.Session;

import java.sql.*;
import java.util.List;
import java.util.UUID;

public class SessionService {

	private final SessionDAO sessionDAO = new SessionDAO();
	private final SessionHistoryDAO sessionHistoryDAO = new SessionHistoryDAO();

	// APP session (có userId)
	public Session createSession(int userId, String deviceType, String deviceInfo, String ipAddress)
			throws SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			revokeUserSessionsByDeviceType(conn, userId, "APP", "New APP login");

			String sessionId = UUID.randomUUID().toString();
			Timestamp now = new Timestamp(System.currentTimeMillis());
			Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 24 * 60 * 60 * 1000); // 24h

			Session session = new Session();
			session.setSessionId(sessionId);
			session.setUserId(userId);
			session.setDeviceType(deviceType);
			session.setDeviceInfo(deviceInfo);
			session.setIpAddress(ipAddress);
			session.setCreatedAt(now);
			session.setLastSeen(now);
			session.setExpiresAt(expiresAt);
			session.setActive(true);

			sessionDAO.insertSessionWithConnection(conn, session);

			sessionHistoryDAO.insertSessionHistoryWithConnection(conn, sessionId, userId, "CREATED", now, "system",
					"APP session created", null);

			conn.commit();
			return session;

		} catch (SQLException e) {
			if (conn != null)
				conn.rollback();
			throw e;
		} finally {
			if (conn != null) {
				conn.setAutoCommit(true);
				conn.close();
			}
		}
	}

	// ← THÊM: ATM session (KHÔNG CÓ userId)
	public Session createATMSession(int cardId, int accountId, String cardNumber, String deviceInfo, String ipAddress)
			throws SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			String sessionId = UUID.randomUUID().toString();
			Timestamp now = new Timestamp(System.currentTimeMillis());
			Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 4 * 60 * 60 * 1000); // 4h for ATM

			Session session = new Session();
			session.setSessionId(sessionId);
			session.setUserId(-1); // ATM không có userId
			session.setDeviceType("ATM");
			session.setDeviceInfo(deviceInfo + " | Card:" + cardNumber);
			session.setIpAddress(ipAddress);
			session.setCreatedAt(now);
			session.setLastSeen(now);
			session.setExpiresAt(expiresAt);
			session.setActive(true);

			sessionDAO.insertSessionWithConnection(conn, session);

			sessionHistoryDAO.insertSessionHistoryWithConnection(conn, sessionId, null, "CREATED", now, "system",
					"ATM session created", null);

			conn.commit();
			return session;

		} catch (SQLException e) {
			if (conn != null)
				conn.rollback();
			throw e;
		} finally {
			if (conn != null) {
				conn.setAutoCommit(true);
				conn.close();
			}
		}
	}

	public boolean validateSession(String sessionId) throws SQLException {
		Session session = sessionDAO.getSessionById(sessionId);

		if (session == null)
			return false;
		if (!session.isActive())
			return false;

		Timestamp now = new Timestamp(System.currentTimeMillis());
		if (session.getExpiresAt().before(now)) {
			expireSession(sessionId);
			return false;
		}

		sessionDAO.updateLastSeen(sessionId, now);
		return true;
	}

	public void logoutSession(String sessionId) throws SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			Session session = sessionDAO.getSessionById(sessionId);
			if (session == null)
				return;

			sessionDAO.deactivateSessionWithConnection(conn, sessionId, "User logout");

			Integer userId = session.getUserId() != -1 ? session.getUserId() : null;
			sessionHistoryDAO.insertSessionHistoryWithConnection(conn, sessionId, userId, "LOGOUT",
					new Timestamp(System.currentTimeMillis()), "user", "User logout", null);

			conn.commit();
		} catch (SQLException e) {
			if (conn != null)
				conn.rollback();
			throw e;
		} finally {
			if (conn != null) {
				conn.setAutoCommit(true);
				conn.close();
			}
		}
	}

	private void revokeUserSessionsByDeviceType(Connection conn, int userId, String deviceType, String reason)
			throws SQLException {
		String sql = "SELECT session_id FROM sessions WHERE user_id = ? AND device_type = ? AND active = 1";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setString(2, deviceType);
			ResultSet rs = ps.executeQuery();

			Timestamp now = new Timestamp(System.currentTimeMillis());

			while (rs.next()) {
				String sessionId = rs.getString("session_id");

				sessionDAO.deactivateSessionWithConnection(conn, sessionId, reason);
				sessionHistoryDAO.insertSessionHistoryWithConnection(conn, sessionId, userId, "REVOKED", now, "system",
						reason, null);
			}
		}
	}

	private void expireSession(String sessionId) throws SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			Session session = sessionDAO.getSessionById(sessionId);
			if (session == null)
				return;

			sessionDAO.deactivateSessionWithConnection(conn, sessionId, "Session expired");

			Integer userId = session.getUserId() != -1 ? session.getUserId() : null;
			sessionHistoryDAO.insertSessionHistoryWithConnection(conn, sessionId, userId, "EXPIRED",
					new Timestamp(System.currentTimeMillis()), "system", "Session expired", null);

			conn.commit();
		} catch (SQLException e) {
			if (conn != null)
				conn.rollback();
			throw e;
		} finally {
			if (conn != null) {
				conn.setAutoCommit(true);
				conn.close();
			}
		}
	}

	public Integer getUserIdFromSession(String sessionId) throws SQLException {
		Session session = sessionDAO.getSessionById(sessionId);
		if (session == null || !session.isActive()) {
			return null;
		}
		return session.getUserId() != -1 ? session.getUserId() : null;
	}
}