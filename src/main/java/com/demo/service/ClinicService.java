package com.demo.service;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ClinicService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    public static final double MAX_FEE = 50_000_000;
    public static final int MAX_QUOTA = 200;

    private final DataStore dataStore;

    public ClinicService() {
        this(DataStore.getInstance());
    }

    public ClinicService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<MedicalService> findAll() {
        return dataStore.findAllServices();
    }

    public List<MedicalService> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String kw = keyword.trim().toLowerCase();
        List<MedicalService> result = new ArrayList<>();
        for (MedicalService s : dataStore.findAllServices()) {
            if (s.getCode().toLowerCase().contains(kw)
                    || s.getName().toLowerCase().contains(kw)
                    || s.getDepartment().toLowerCase().contains(kw)) {
                result.add(s);
            }
        }
        return result;
    }

    public MedicalService findById(int id) {
        return dataStore.findServiceById(id);
    }

    public MedicalService create(String code, String name, double fee, int quota, String department) {
        String normalizedCode = normalizeAndValidateCode(code, null);
        String trimmedName = validateName(name);
        validateFee(fee);
        validateQuota(quota);
        String trimmedDept = validateDepartment(department);

        MedicalService service = new MedicalService(0, normalizedCode, trimmedName, fee, quota, trimmedDept);
        return dataStore.saveService(service);
    }

    public MedicalService update(int id, String code, String name, double fee, int quota, String department) {
        MedicalService existing = dataStore.findServiceById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy dịch vụ với ID: " + id);
        }
        String normalizedCode = normalizeAndValidateCode(code, id);
        String trimmedName = validateName(name);
        validateFee(fee);
        validateQuota(quota);
        String trimmedDept = validateDepartment(department);

        existing.setCode(normalizedCode);
        existing.setName(trimmedName);
        existing.setFee(fee);
        existing.setQuota(quota);
        existing.setDepartment(trimmedDept);
        return dataStore.saveService(existing);
    }

    public void delete(int id) {
        if (!dataStore.deleteService(id)) {
            throw new IllegalArgumentException("Không tìm thấy dịch vụ để xóa với ID: " + id);
        }
    }

    private String normalizeAndValidateCode(String code, Integer currentId) {
        String normalized = code == null ? "" : code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã dịch vụ phải từ 3–15 ký tự (chữ in hoa, số, dấu gạch ngang)");
        }
        MedicalService duplicate = dataStore.findServiceByCode(normalized);
        if (duplicate != null && (currentId == null || duplicate.getId() != currentId)) {
            throw new IllegalArgumentException("Mã dịch vụ đã tồn tại: " + normalized);
        }
        return normalized;
    }

    private String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên dịch vụ phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateFee(double fee) {
        if (fee <= 0 || fee > MAX_FEE) {
            throw new IllegalArgumentException("Phí dịch vụ phải > 0 và <= 50.000.000 VNĐ");
        }
    }

    private void validateQuota(int quota) {
        if (quota < 0 || quota > MAX_QUOTA) {
            throw new IllegalArgumentException("Định mức lượt khám phải từ 0 đến 200");
        }
    }

    private String validateDepartment(String department) {
        String trimmed = department == null ? "" : department.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("Chuyên khoa phải từ 2–50 ký tự");
        }
        return trimmed;
    }
}
