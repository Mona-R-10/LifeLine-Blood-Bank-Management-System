package com.lifeline.service;

import com.lifeline.dao.DonorDao;
import com.lifeline.model.Donor;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service managing business rules and validation for Blood Donors.
 */
public class DonorService {

    private static final Logger logger = LoggerFactory.getLogger(DonorService.class);
    private final DonorDao donorDao;

    public DonorService() {
        this.donorDao = new DonorDao();
    }

    public DonorService(DonorDao donorDao) {
        this.donorDao = donorDao;
    }

    public void registerDonor(Donor donor) {
        validateDonor(donor);

        // Check for duplicate donor phone
        Donor existing = donorDao.findByPhone(donor.getPhone());
        if (existing != null) {
            throw new IllegalArgumentException("A donor with phone number " + donor.getPhone() + " is already registered.");
        }

        boolean success = donorDao.insert(donor);
        if (!success) {
            throw new IllegalStateException("Failed to register donor in database.");
        }
        logger.info("Successfully registered donor: {} (ID: {})", donor.getFullName(), donor.getDonorId());
    }

    public void updateDonor(Donor donor) {
        if (donor.getDonorId() <= 0) {
            throw new IllegalArgumentException("Invalid donor ID.");
        }
        validateDonor(donor);

        // Check phone uniqueness against other donors
        Donor existing = donorDao.findByPhone(donor.getPhone());
        if (existing != null && existing.getDonorId() != donor.getDonorId()) {
            throw new IllegalArgumentException("Another donor already has phone number " + donor.getPhone());
        }

        boolean success = donorDao.update(donor);
        if (!success) {
            throw new IllegalStateException("Failed to update donor details.");
        }
        logger.info("Successfully updated donor ID: {}", donor.getDonorId());
    }

    public boolean deleteDonor(int donorId) {
        if (donorId <= 0) {
            throw new IllegalArgumentException("Invalid donor ID.");
        }
        return donorDao.delete(donorId);
    }

    public Donor getDonorById(int donorId) {
        if (donorId <= 0) return null;
        return donorDao.findById(donorId);
    }

    public List<Donor> listDonors(String search, String bloodGroup, String status, int page, int pageSize) {
        int limit = pageSize > 0 ? pageSize : 10;
        int offset = Math.max(0, (page - 1) * limit);
        return donorDao.findAll(search, bloodGroup, status, offset, limit);
    }

    public int countDonors(String search, String bloodGroup, String status) {
        return donorDao.count(search, bloodGroup, status);
    }

    private void validateDonor(Donor donor) {
        if (donor == null) {
            throw new IllegalArgumentException("Donor details cannot be empty.");
        }
        if (ValidationUtil.isBlank(donor.getFullName())) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (donor.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        if (!ValidationUtil.isEligibleAge(donor.getDateOfBirth())) {
            throw new IllegalArgumentException("Donor age must be between 18 and 65 years for voluntary blood donation.");
        }
        if (!ValidationUtil.isValidBloodGroup(donor.getBloodGroup())) {
            throw new IllegalArgumentException("Invalid blood group: " + donor.getBloodGroup());
        }
        if (!ValidationUtil.isValidPhone(donor.getPhone())) {
            throw new IllegalArgumentException("A valid phone number is required.");
        }
        if (ValidationUtil.isNotBlank(donor.getEmail()) && !ValidationUtil.isValidEmail(donor.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (ValidationUtil.isBlank(donor.getCity())) {
            throw new IllegalArgumentException("City is required.");
        }
    }
}
