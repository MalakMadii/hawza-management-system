package com.example.hawza.model;



import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String moammam; // معمم أو غير معمم
    private String name; // الاسم
    private String fatherName; // اسم الاب
    private String nickname; // الشهرة
    private String maritalStatus; // الوضع العائلي
    private String phoneNumber; // رقم الهاتف
    private String motherName;// اسم الام

    @ManyToOne
    @JoinColumn(name = "level_id", nullable = false)
    private Level level;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private Class aClass;

    private String newOrOld; // جديد او قديم
    private String comingFromHawza; // قادم من حوزة
    private String residence; // مكان الاقامة
    private String birthPlace; // محل الولادة
    private LocalDate birthDate; // تاريخ الولادة
    private String nationality; // جنسية
    private String district; // القضاء
    private String registryPlace; // مكان السجل
    private String registryNumber; // رقم السجل

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMoammam() {
        return moammam;
    }

    public void setMoammam(String attribute) {
        this.moammam = attribute;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getMotherName() {
        return motherName;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public void setLevel(Level level) {
        this.level = level;
    }
    public Level getLevel(){
        return this.level;
    }
    public void setaClass(Class aClass) {
        this.aClass = aClass;
    }
    public Class getaClass(){
        return this.aClass;
    }
    public String getNewOrOld() {
        return newOrOld;
    }

    public void setNewOrOld(String newOrOld) {
        this.newOrOld = newOrOld;
    }

    public String getComingFromHawza() {
        return comingFromHawza;
    }

    public void setComingFromHawza(String comingFromHawza) {
        this.comingFromHawza = comingFromHawza;
    }

    public String getResidence() {
        return residence;
    }

    public void setResidence(String residence) {
        this.residence = residence;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public void setBirthPlace(String birthPlace) {
        this.birthPlace = birthPlace;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getRegistryPlace() {
        return registryPlace;
    }

    public void setRegistryPlace(String registryPlace) {
        this.registryPlace = registryPlace;
    }

    public String getRegistryNumber() {
        return registryNumber;
    }


    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFullName(){
        return name +" "+ fatherName +" "+ nickname;
    }

    public void setRegistryNumber(String registryNumber) {
        this.registryNumber = registryNumber;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}