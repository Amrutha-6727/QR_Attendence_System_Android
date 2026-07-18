package com.attendance.qrattendance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "university_roll_no", unique = true, nullable = false)
    private String universityRollNo;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "personal_info", columnDefinition = "json")
    private PersonalInfo personalInfo;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "academic_info", columnDefinition = "json")
    private AcademicInfo academicInfo;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "skills", columnDefinition = "json")
    private Skills skills;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "documents", columnDefinition = "json")
    private Documents documents;

    public StudentProfile() {
    }

    @PrePersist
    public void ensureId() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUniversityRollNo() { return universityRollNo; }
    public void setUniversityRollNo(String universityRollNo) { this.universityRollNo = universityRollNo; }
    public PersonalInfo getPersonalInfo() { return personalInfo; }
    public void setPersonalInfo(PersonalInfo personalInfo) { this.personalInfo = personalInfo; }
    public AcademicInfo getAcademicInfo() { return academicInfo; }
    public void setAcademicInfo(AcademicInfo academicInfo) { this.academicInfo = academicInfo; }
    public Skills getSkills() { return skills; }
    public void setSkills(Skills skills) { this.skills = skills; }
    public Documents getDocuments() { return documents; }
    public void setDocuments(Documents documents) { this.documents = documents; }

    public static class PersonalInfo {
        private String fullName;
        private String profilePicture;
        private String dob;
        private String gender;
        private String contactNumber;
        private String email;
        private String address;
        private String linkedin;
        private String github;
        private java.util.List<Double> faceDescriptor;
        private String faceRegisteredAt;

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getProfilePicture() { return profilePicture; }
        public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
        public String getDob() { return dob; }
        public void setDob(String dob) { this.dob = dob; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getContactNumber() { return contactNumber; }
        public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getLinkedin() { return linkedin; }
        public void setLinkedin(String linkedin) { this.linkedin = linkedin; }
        public String getGithub() { return github; }
        public void setGithub(String github) { this.github = github; }
        public java.util.List<Double> getFaceDescriptor() { return faceDescriptor; }
        public void setFaceDescriptor(java.util.List<Double> faceDescriptor) { this.faceDescriptor = faceDescriptor; }
        public String getFaceRegisteredAt() { return faceRegisteredAt; }
        public void setFaceRegisteredAt(String faceRegisteredAt) { this.faceRegisteredAt = faceRegisteredAt; }
    }

    public static class AcademicInfo {
        private String universityName;
        private String classRollNo;
        private String regNo;
        private String department;
        private String courseDuration;
        private String admissionYear;
        private String gradYear;
        private String section;
        private String academicYear;
        private Double attendancePercentage;
        private Double cgpa;
        private String advisor;

        public String getUniversityName() { return universityName; }
        public void setUniversityName(String universityName) { this.universityName = universityName; }
        public String getClassRollNo() { return classRollNo; }
        public void setClassRollNo(String classRollNo) { this.classRollNo = classRollNo; }
        public String getRegNo() { return regNo; }
        public void setRegNo(String regNo) { this.regNo = regNo; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getCourseDuration() { return courseDuration; }
        public void setCourseDuration(String courseDuration) { this.courseDuration = courseDuration; }
        public String getAdmissionYear() { return admissionYear; }
        public void setAdmissionYear(String admissionYear) { this.admissionYear = admissionYear; }
        public String getGradYear() { return gradYear; }
        public void setGradYear(String gradYear) { this.gradYear = gradYear; }
        public String getSection() { return section; }
        public void setSection(String section) { this.section = section; }
        public String getAcademicYear() { return academicYear; }
        public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
        public Double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(Double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
        public Double getCgpa() { return cgpa; }
        public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
        public String getAdvisor() { return advisor; }
        public void setAdvisor(String advisor) { this.advisor = advisor; }
    }

    public static class Skills {
        private List<String> programming;
        private List<String> tools;
        private List<String> domains;
        private List<String> softSkills;
        private Map<String, String> proficiency;

        public List<String> getProgramming() { return programming; }
        public void setProgramming(List<String> programming) { this.programming = programming; }
        public List<String> getTools() { return tools; }
        public void setTools(List<String> tools) { this.tools = tools; }
        public List<String> getDomains() { return domains; }
        public void setDomains(List<String> domains) { this.domains = domains; }
        public List<String> getSoftSkills() { return softSkills; }
        public void setSoftSkills(List<String> softSkills) { this.softSkills = softSkills; }
        public Map<String, String> getProficiency() { return proficiency; }
        public void setProficiency(Map<String, String> proficiency) { this.proficiency = proficiency; }
    }

    public static class Documents {
        private String idCardUrl;
        private String bonafideUrl;
        private List<String> feeReceipts;
        private List<String> gradeSheets;
        private String resumeUrl;

        public String getIdCardUrl() { return idCardUrl; }
        public void setIdCardUrl(String idCardUrl) { this.idCardUrl = idCardUrl; }
        public String getBonafideUrl() { return bonafideUrl; }
        public void setBonafideUrl(String bonafideUrl) { this.bonafideUrl = bonafideUrl; }
        public List<String> getFeeReceipts() { return feeReceipts; }
        public void setFeeReceipts(List<String> feeReceipts) { this.feeReceipts = feeReceipts; }
        public List<String> getGradeSheets() { return gradeSheets; }
        public void setGradeSheets(List<String> gradeSheets) { this.gradeSheets = gradeSheets; }
        public String getResumeUrl() { return resumeUrl; }
        public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    }
}