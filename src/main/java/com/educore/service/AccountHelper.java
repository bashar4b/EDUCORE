package com.educore.service;

import com.educore.dao.UserAccountDAO;
import com.educore.model.UserAccount;

class AccountHelper {

    private AccountHelper() {
    }

    // يحذف حساب الدخول المرتبط بشخص (عند حذف الطالب أو المعلم أو الأب)
    static void deleteByPerson(UserAccountDAO dao, String role, String personId) {
        for (UserAccount account : dao.findAll()) {
            if (role.equals(account.getRole()) && personId.equals(account.getPersonId())) {
                dao.delete(account.getId());
            }
        }
    }
}