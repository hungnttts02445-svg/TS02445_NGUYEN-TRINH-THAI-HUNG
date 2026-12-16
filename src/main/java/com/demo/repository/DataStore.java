package com.demo.repository;

import com.demo.model.MedicalService;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String SERVICES_CSV = "/data/services.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<MedicalService> services = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger serviceIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        services.clear();
        loadUsers();
        loadServices();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadServices() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(SERVICES_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + SERVICES_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    MedicalService service = new MedicalService(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    services.add(service);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + SERVICES_CSV, e);
        }
        serviceIdGenerator.set(maxId);
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            user.setId(userIdGenerator.incrementAndGet());
        }
        users.add(user);
        return user;
    }

    public synchronized List<MedicalService> findAllServices() {
        return new ArrayList<>(services);
    }

    public synchronized MedicalService findServiceById(int id) {
        for (MedicalService s : services) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public synchronized MedicalService findServiceByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MedicalService s : services) {
            if (s.getCode().equalsIgnoreCase(code)) {
                return s;
            }
        }
        return null;
    }

    public synchronized MedicalService saveService(MedicalService service) {
        if (service.getId() <= 0) {
            service.setId(serviceIdGenerator.incrementAndGet());
            services.add(service);
            return service;
        }
        for (int i = 0; i < services.size(); i++) {
            if (services.get(i).getId() == service.getId()) {
                services.set(i, service);
                return service;
            }
        }
        services.add(service);
        return service;
    }

    public synchronized boolean deleteService(int id) {
        return services.removeIf(s -> s.getId() == id);
    }
}
