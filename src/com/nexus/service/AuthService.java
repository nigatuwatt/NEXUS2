package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.model.Operator;

public class AuthService {
    private final DataStore dataStore;

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public boolean register(String username, String password, String displayName) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        String user = username.trim().toLowerCase();
        for (Operator op : dataStore.getAppData().getOperators()) {
            if (op.getUsername().equalsIgnoreCase(user)) {
                throw new IllegalArgumentException("Username already exists.");
            }
        }
        dataStore.getAppData().getOperators().add(
                new Operator(user, DataStore.hash(password), displayName.trim()));
        dataStore.save();
        return true;
    }

    public Operator login(String username, String password) throws Exception {
        String user = username.trim().toLowerCase();
        String hash = DataStore.hash(password);
        for (Operator op : dataStore.getAppData().getOperators()) {
            if (op.getUsername().equalsIgnoreCase(user) && op.getPasswordHash().equals(hash)) {
                dataStore.setCurrentOperator(op);
                return op;
            }
        }
        throw new IllegalArgumentException("Invalid username or password.");
    }

    public void logout() {
        dataStore.setCurrentOperator(null);
    }
}
