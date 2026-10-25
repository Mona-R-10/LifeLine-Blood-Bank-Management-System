package com.lifeline.service;

import com.lifeline.dao.RecipientDao;
import com.lifeline.model.Recipient;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service managing business rules and operations for Blood Recipients.
 */
public class RecipientService {

    private static final Logger logger = LoggerFactory.getLogger(RecipientService.class);
    private final RecipientDao recipientDao;

    public RecipientService() {
        this.recipientDao = new RecipientDao();
    }

    public RecipientService(RecipientDao recipientDao) {
        this.recipientDao = recipientDao;
    }

    public void registerRecipient(Recipient recipient) {
        validateRecipient(recipient);
        boolean success = recipientDao.insert(recipient);
        if (!success) {
            throw new IllegalStateException("Failed to register recipient in database.");
        }
        logger.info("Successfully registered recipient: {} (ID: {})", recipient.getFullName(), recipient.getRecipientId());
    }

    public void updateRecipient(Recipient recipient) {
        if (recipient.getRecipientId() <= 0) {
            throw new IllegalArgumentException("Invalid recipient ID.");
        }
        validateRecipient(recipient);
        boolean success = recipientDao.update(recipient);
        if (!success) {
            throw new IllegalStateException("Failed to update recipient details.");
        }
        logger.info("Successfully updated recipient ID: {}", recipient.getRecipientId());
    }

    public boolean deleteRecipient(int recipientId) {
        if (recipientId <= 0) {
            throw new IllegalArgumentException("Invalid recipient ID.");
        }
        return recipientDao.delete(recipientId);
    }

    public Recipient getRecipientById(int recipientId) {
        if (recipientId <= 0) return null;
        return recipientDao.findById(recipientId);
    }

    public List<Recipient> listRecipients(String search, String bloodGroup, String status, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 10;
        int offset = Math.max(0, (page - 1) * limit);
        return recipientDao.findAll(search, bloodGroup, status, offset, limit);
    }

    public int countRecipients(String search, String bloodGroup, String status) {
        return recipientDao.count(search, bloodGroup, status);
    }

    private void validateRecipient(Recipient recipient) {
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient details cannot be empty.");
        }
        if (ValidationUtil.isBlank(recipient.getFullName())) {
            throw new IllegalArgumentException("Recipient full name is required.");
        }
        if (!ValidationUtil.isValidBloodGroup(recipient.getBloodGroup())) {
            throw new IllegalArgumentException("Invalid blood group: " + recipient.getBloodGroup());
        }
        if (!ValidationUtil.isValidPhone(recipient.getPhone())) {
            throw new IllegalArgumentException("A valid phone number is required.");
        }
        if (ValidationUtil.isBlank(recipient.getCity())) {
            throw new IllegalArgumentException("City is required.");
        }
        if (recipient.getRequestDate() == null) {
            throw new IllegalArgumentException("Request date is required.");
        }
    }
}
