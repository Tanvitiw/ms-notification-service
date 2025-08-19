package com.tsm.notificationservice.infrastructure.repository;

import com.tsm.notificationservice.infrastructure.exception.DatabaseException;
import com.tsm.notificationservice.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    private static final Logger logger = LoggerFactory.getLogger(NotificationRepositoryImpl.class);
    private final JdbcTemplate jdbcTemplate;

    public NotificationRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long createNotification(String type, String recipients, String subject,
                                   String message, String templateId, String placeholders) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "CREATE");
                cs.setNull(2, Types.BIGINT);
                cs.setString(3, type);
                cs.setString(4, recipients);
                cs.setString(5, subject);
                cs.setString(6, message);
                cs.setString(7, templateId);
                cs.setString(8, placeholders);
                cs.setNull(9, Types.VARCHAR);
                cs.setNull(10, Types.VARCHAR);

                boolean hasResult = cs.execute();
                if (hasResult && cs.getResultSet().next()) {
                    Long id = cs.getResultSet().getLong("NotificationId");
                    logger.info("Notification created with ID: {}", id);
                    return id;
                } else {
                    throw new DatabaseException("Failed to create notification");
                }
            } catch (SQLException e) {
                logger.error("Error while creating notification", e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }
    
    @Override
    public Notification getNotificationById(Long notificationId) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "READ_BY_ID");
                cs.setLong(2, notificationId);
                cs.setNull(3, Types.VARCHAR);
                cs.setNull(4, Types.VARCHAR);
                cs.setNull(5, Types.VARCHAR);
                cs.setNull(6, Types.VARCHAR);
                cs.setNull(7, Types.VARCHAR);
                cs.setNull(8, Types.VARCHAR);
                cs.setNull(9, Types.VARCHAR);
                cs.setNull(10, Types.VARCHAR);

                boolean hasResult = cs.execute();
                if (hasResult && cs.getResultSet().next()) {
                    Notification n = new Notification();
                    n.setNotificationId(cs.getResultSet().getLong("NotificationId"));
                    n.setType(cs.getResultSet().getString("Type"));
                    n.setRecipients(cs.getResultSet().getString("Recipients"));
                    n.setSubject(cs.getResultSet().getString("Subject"));
                    n.setMessage(cs.getResultSet().getString("Message"));
                    n.setTemplateId(cs.getResultSet().getString("TemplateId"));
                    n.setPlaceholders(cs.getResultSet().getString("Placeholders"));
                    n.setStatus(cs.getResultSet().getString("Status"));
                    n.setErrorMessage(cs.getResultSet().getString("ErrorMessage"));
                    n.setCreatedAt(cs.getResultSet().getTimestamp("CreatedAt").toLocalDateTime());
                    if (cs.getResultSet().getTimestamp("DeliveredAt") != null) {
                        n.setDeliveredAt(cs.getResultSet().getTimestamp("DeliveredAt").toLocalDateTime());
                    }
                    n.setUpdatedAt(cs.getResultSet().getTimestamp("UpdatedAt").toLocalDateTime());
                    return n;
                } else {
                    return null;
                }
            } catch (SQLException e) {
                logger.error("Error while fetching notification by id {}", notificationId, e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }
    
    @Override
    public int updateNotificationStatus(Long notificationId, String status, String errorMessage) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "UPDATE");
                cs.setLong(2, notificationId);
                cs.setNull(3, Types.VARCHAR); // Type
                cs.setNull(4, Types.VARCHAR); // Recipients
                cs.setNull(5, Types.VARCHAR); // Subject
                cs.setNull(6, Types.VARCHAR); // Message
                cs.setNull(7, Types.VARCHAR); // TemplateId
                cs.setNull(8, Types.VARCHAR); // Placeholders
                cs.setString(9, status);      // New status
                cs.setString(10, errorMessage);

                boolean hasResult = cs.execute();
                if (hasResult && cs.getResultSet().next()) {
                    return cs.getResultSet().getInt("RowsAffected");
                }
                return 0;
            } catch (SQLException e) {
                logger.error("Error while updating notification status for id {}", notificationId, e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }
    
    @Override
    public List<Notification> getAllNotifications(String type, String status) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "READ_ALL");
                cs.setNull(2, Types.BIGINT); 
                cs.setString(3, type);       // filter by type if provided
                cs.setNull(4, Types.VARCHAR);
                cs.setNull(5, Types.VARCHAR);
                cs.setNull(6, Types.VARCHAR);
                cs.setNull(7, Types.VARCHAR);
                cs.setNull(8, Types.VARCHAR);
                cs.setString(9, status);     // filter by status if provided
                cs.setNull(10, Types.VARCHAR);

                boolean hasResult = cs.execute();
                List<Notification> notifications = new ArrayList<>();
                if (hasResult) {
                    var rs = cs.getResultSet();
                    while (rs.next()) {
                        Notification n = new Notification();
                        n.setNotificationId(rs.getLong("NotificationId"));
                        n.setType(rs.getString("Type"));
                        n.setRecipients(rs.getString("Recipients"));
                        n.setStatus(rs.getString("Status"));
                        n.setErrorMessage(rs.getString("ErrorMessage"));
                        n.setCreatedAt(rs.getTimestamp("CreatedAt").toLocalDateTime());
                        notifications.add(n);
                    }
                }
                return notifications;
            } catch (SQLException e) {
                logger.error("Error while fetching all notifications", e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }
    
    @Override
    public int updateNotification(Long notificationId, String type, String recipients, String subject,
                                  String message, String templateId, String placeholders,
                                  String status, String errorMessage) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "UPDATE");
                cs.setLong(2, notificationId);
                cs.setString(3, type);
                cs.setString(4, recipients);
                cs.setString(5, subject);
                cs.setString(6, message);
                cs.setString(7, templateId);
                cs.setString(8, placeholders);
                cs.setString(9, status);
                cs.setString(10, errorMessage);

                boolean hasResult = cs.execute();
                if (hasResult && cs.getResultSet().next()) {
                    return cs.getResultSet().getInt("RowsAffected");
                }
                return 0;
            } catch (SQLException e) {
                logger.error("Error while updating notification {}", notificationId, e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }

    @Override
    public int deleteNotification(Long notificationId) {
        return jdbcTemplate.execute((Connection con) -> {
            try (CallableStatement cs = con.prepareCall("{CALL USP_ManageNotification(?,?,?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "DELETE");
                cs.setLong(2, notificationId);
                cs.setNull(3, Types.VARCHAR);
                cs.setNull(4, Types.VARCHAR);
                cs.setNull(5, Types.VARCHAR);
                cs.setNull(6, Types.VARCHAR);
                cs.setNull(7, Types.VARCHAR);
                cs.setNull(8, Types.VARCHAR);
                cs.setNull(9, Types.VARCHAR);
                cs.setNull(10, Types.VARCHAR);

                boolean hasResult = cs.execute();
                if (hasResult && cs.getResultSet().next()) {
                    return cs.getResultSet().getInt("RowsAffected");
                }
                return 0;
            } catch (SQLException e) {
                logger.error("Error while deleting notification {}", notificationId, e);
                throw new DatabaseException(e.getMessage());
            }
        });
    }


}
