package com.clinicmanager.dto;

public class DepartmentDTO {
    private Long id;
    private String name;
    private String description;
    private int specialtyCount;

    public DepartmentDTO() {}

    public DepartmentDTO(Long id, String name, String description, int specialtyCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.specialtyCount = specialtyCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getSpecialtyCount() {
        return specialtyCount;
    }

    public void setSpecialtyCount(int specialtyCount) {
        this.specialtyCount = specialtyCount;
    }
}
