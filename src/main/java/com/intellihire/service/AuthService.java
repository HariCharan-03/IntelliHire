package com.intellihire.service;

import com.intellihire.dao.AuditLogDAO;
import com.intellihire.dao.RecruiterProfileDAO;
import com.intellihire.dao.StudentProfileDAO;
import com.intellihire.dao.UserDAO;
import com.intellihire.exception.AuthenticationException;
import com.intellihire.exception.ValidationException;
import com.intellihire.model.AccountStatus;
import com.intellihire.model.AuditLog;
import com.intellihire.model.RecruiterProfile;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.User;
import com.intellihire.model.UserRole;
import com.intellihire.util.PasswordUtil;
import com.intellihire.util.ValidationUtil;

/**
 * Authentication and Session Management Service.
 * Enforces role-based boundaries, secure password hashing, and audit logging.
 */
public class AuthService {
    private final UserDAO userDAO;
    private final StudentProfileDAO studentProfileDAO;
    private final RecruiterProfileDAO recruiterProfileDAO;
    private final AuditLogDAO auditLogDAO;

    // Active session state
    private static User currentUser;
    private static StudentProfile currentStudentProfile;
    private static RecruiterProfile currentRecruiterProfile;

    public AuthService() {
        this.userDAO = new UserDAO();
        this.studentProfileDAO = new StudentProfileDAO();
        this.recruiterProfileDAO = new RecruiterProfileDAO();
        this.auditLogDAO = new AuditLogDAO();
    }

    public AuthService(UserDAO userDAO, StudentProfileDAO studentProfileDAO,
                       RecruiterProfileDAO recruiterProfileDAO, AuditLogDAO auditLogDAO) {
        this.userDAO = userDAO;
        this.studentProfileDAO = studentProfileDAO;
        this.recruiterProfileDAO = recruiterProfileDAO;
        this.auditLogDAO = auditLogDAO;
    }

    /**
     * Authenticates a user with email and password.
     */
    public User login(String email, String password) throws AuthenticationException, ValidationException {
        ValidationUtil.validateEmail(email);
        ValidationUtil.validateNotEmpty(password, "Password");

        User user = userDAO.findByEmail(email);
        if (user == null) {
            throw new AuthenticationException("No account registered with this email address.");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new AuthenticationException("This account has been deactivated. Please contact an administrator.");
        }

        boolean match = PasswordUtil.checkPassword(password, user.getPasswordHash());
        if (!match) {
            throw new AuthenticationException("Incorrect password. Please try again.");
        }

        // Setup session
        currentUser = user;
        if (user.getRole() == UserRole.STUDENT) {
            currentStudentProfile = studentProfileDAO.findByUserId(user.getUserId());
            currentRecruiterProfile = null;
        } else if (user.getRole() == UserRole.RECRUITER) {
            currentRecruiterProfile = recruiterProfileDAO.findByUserId(user.getUserId());
            currentStudentProfile = null;
        } else {
            currentStudentProfile = null;
            currentRecruiterProfile = null;
        }

        auditLogDAO.logAction(new AuditLog(
            user.getUserId(), "LOGIN", "USER", user.getUserId(),
            "User logged in successfully (" + user.getRole() + ")"
        ));

        return user;
    }

    /**
     * Registers a new Student account and initializes profile.
     */
    public User registerStudent(String fullName, String email, String password,
                                String phone, String education, int graduationYear)
            throws ValidationException, AuthenticationException {

        ValidationUtil.validateNotEmpty(fullName, "Full Name");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePassword(password);
        ValidationUtil.validateGraduationYear(graduationYear);

        if (userDAO.findByEmail(email) != null) {
            throw new AuthenticationException("An account with email " + email + " already exists.");
        }

        String hash = PasswordUtil.hashPassword(password);
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(hash);
        user.setRole(UserRole.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        user = userDAO.createUser(user);

        StudentProfile sp = new StudentProfile();
        sp.setUserId(user.getUserId());
        sp.setPhone(phone != null ? phone.trim() : "");
        sp.setEducation(education != null ? education.trim() : "");
        sp.setGraduationYear(graduationYear);
        studentProfileDAO.createProfile(sp);

        auditLogDAO.logAction(new AuditLog(
            user.getUserId(), "REGISTER_STUDENT", "USER", user.getUserId(),
            "New student account registered: " + user.getEmail()
        ));

        return user;
    }

    /**
     * Registers a new Recruiter account and initializes corporate profile.
     */
    public User registerRecruiter(String fullName, String email, String password,
                                  String companyName, String designation, String companyWebsite)
            throws ValidationException, AuthenticationException {

        ValidationUtil.validateNotEmpty(fullName, "Full Name");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePassword(password);
        ValidationUtil.validateNotEmpty(companyName, "Company Name");

        if (userDAO.findByEmail(email) != null) {
            throw new AuthenticationException("An account with email " + email + " already exists.");
        }

        String hash = PasswordUtil.hashPassword(password);
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(hash);
        user.setRole(UserRole.RECRUITER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        user = userDAO.createUser(user);

        RecruiterProfile rp = new RecruiterProfile();
        rp.setUserId(user.getUserId());
        rp.setCompanyName(companyName.trim());
        rp.setDesignation(designation != null ? designation.trim() : "");
        rp.setCompanyWebsite(companyWebsite != null ? companyWebsite.trim() : "");
        recruiterProfileDAO.createProfile(rp);

        auditLogDAO.logAction(new AuditLog(
            user.getUserId(), "REGISTER_RECRUITER", "USER", user.getUserId(),
            "New recruiter account registered: " + user.getEmail() + " (" + companyName + ")"
        ));

        return user;
    }

    public void changePassword(int userId, String currentPassword, String newPassword)
            throws AuthenticationException, ValidationException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new ValidationException("User account not found.");
        }
        if (!PasswordUtil.checkPassword(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect.");
        }
        ValidationUtil.validatePassword(newPassword);
        String newHash = PasswordUtil.hashPassword(newPassword);
        userDAO.updatePassword(userId, newHash);
        auditLogDAO.logAction(new AuditLog(
            userId, "CHANGE_PASSWORD", "USER", userId,
            "User " + user.getEmail() + " successfully updated account password."
        ));
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static StudentProfile getCurrentStudentProfile() {
        return currentStudentProfile;
    }

    public static void refreshCurrentStudentProfile(StudentProfile sp) {
        currentStudentProfile = sp;
    }

    public static RecruiterProfile getCurrentRecruiterProfile() {
        return currentRecruiterProfile;
    }

    public static void refreshCurrentRecruiterProfile(RecruiterProfile rp) {
        currentRecruiterProfile = rp;
    }

    public static void logout() {
        currentUser = null;
        currentStudentProfile = null;
        currentRecruiterProfile = null;
    }
}
