package com.educore.service;

import com.educore.dao.UserAccountDAO;
import com.educore.exception.AuthenticationException;
import com.educore.exception.NotFoundException;
import com.educore.model.Permission;
import com.educore.model.UserAccount;
import com.educore.util.PasswordUtil;

public class AuthService {

    private final UserAccountDAO accountDao;

    public AuthService(UserAccountDAO accountDao) {
        this.accountDao = accountDao;
    }

    public UserAccount register(String username, String password, String role, String personId) {
        String hash = PasswordUtil.hash(password);
        UserAccount account = new UserAccount(normalize(username), hash, role, personId);
        accountDao.add(account);
        return account;
    }

    public UserAccount login(String username, String password) {
        if (username == null || password == null) {
            throw new AuthenticationException("Invalid username or password");
        }
        try {
            UserAccount account = accountDao.findByUsername(normalize(username));
            if (PasswordUtil.matches(password, account.getPasswordHash())) {
                return account;
            }
        } catch (NotFoundException e) {
            // نكمل ونرمي نفس الرسالة بالأسفل
        }
        throw new AuthenticationException("Invalid username or password");
    }

    public boolean can(UserAccount account, Permission permission) {
        return account != null && RolePermissions.hasPermission(account.getRole(), permission);
    }

    private String normalize(String username) {
        return username == null ? null : username.trim().toLowerCase();
    }
}