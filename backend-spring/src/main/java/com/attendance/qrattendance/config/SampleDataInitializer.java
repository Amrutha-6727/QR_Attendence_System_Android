package com.attendance.qrattendance.config;

import com.attendance.qrattendance.model.Attendance;
import com.attendance.qrattendance.model.StudentProfile;
import com.attendance.qrattendance.model.User;
import com.attendance.qrattendance.repository.AttendanceRepository;
import com.attendance.qrattendance.repository.StudentProfileRepository;
import com.attendance.qrattendance.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
public class SampleDataInitializer {

    private static final double CLASS_LAT = 17.4459044;
    private static final double CLASS_LNG = 78.3578002;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Bean
    CommandLineRunner loadSampleData(UserRepository userRepository,
                                     AttendanceRepository attendanceRepository,
                                     StudentProfileRepository studentProfileRepository) {
        return args -> {
            if (userRepository.count() > 0 || attendanceRepository.count() > 0) {
                return;
            }

            List<User> users = List.of(
                    createUser("Arjun Kumar", "CSE-001", "A", "1"),
                    createUser("Priya Sharma", "CSE-002", "A", "2"),
                    createUser("Rahul Verma", "CSE-003", "B", "3"),
                    createUser("Anjali Rao", "CSE-004", "B", "4"),
                    createUser("Kiran Patel", "CSE-005", "C", "5")
            );

            List<User> savedUsers = userRepository.saveAll(users);

            List<StudentProfile> profiles = new ArrayList<>();
            for (User user : savedUsers) {
                profiles.add(createProfile(user));
            }
            studentProfileRepository.saveAll(profiles);

            LocalDate startDate = LocalDate.now().minusDays(9);
            List<Attendance> attendanceRecords = new ArrayList<>();
            addSeries(attendanceRecords, savedUsers.get(0), startDate, 8, 0);
            addSeries(attendanceRecords, savedUsers.get(1), startDate, 9, 0);
            addSeries(attendanceRecords, savedUsers.get(2), startDate, 6, 0);
            addSeries(attendanceRecords, savedUsers.get(3), startDate, 7, 2);
            addSeries(attendanceRecords, savedUsers.get(4), startDate, 5, 1);

            attendanceRepository.saveAll(attendanceRecords);
        };
    }

    private User createUser(String name, String rollNo, String section, String classRollNo) {
        User user = new User();
        user.setName(name);
        user.setUniversityRollNo(rollNo);
        user.setSection(section);
        user.setClassRollNo(classRollNo);
        return user;
    }

    private StudentProfile createProfile(User user) {
        StudentProfile profile = new StudentProfile();
        profile.setUniversityRollNo(user.getUniversityRollNo());

        StudentProfile.PersonalInfo personalInfo = new StudentProfile.PersonalInfo();
        personalInfo.setFullName(user.getName());

        StudentProfile.AcademicInfo academicInfo = new StudentProfile.AcademicInfo();
        academicInfo.setUniversityName("Demo University");
        academicInfo.setClassRollNo(user.getClassRollNo());
        academicInfo.setDepartment("Computer Science");
        academicInfo.setSection(user.getSection());
        academicInfo.setAttendancePercentage(0d);

        StudentProfile.Skills skills = new StudentProfile.Skills();
        skills.setProficiency(Map.of());

        StudentProfile.Documents documents = new StudentProfile.Documents();
        documents.setFeeReceipts(List.of());
        documents.setGradeSheets(List.of());

        profile.setPersonalInfo(personalInfo);
        profile.setAcademicInfo(academicInfo);
        profile.setSkills(skills);
        profile.setDocuments(documents);
        return profile;
    }

    private void addSeries(List<Attendance> records, User user, LocalDate startDate, int presentCount, int absentCount) {
        int total = presentCount + absentCount;
        for (int i = 0; i < total; i++) {
            LocalDate date = startDate.plusDays(i);
            boolean present = i < presentCount;

            Attendance attendance = new Attendance();
            attendance.setName(user.getName());
            attendance.setUniversityRollNo(user.getUniversityRollNo());
            attendance.setSection(user.getSection());
            attendance.setClassRollNo(user.getClassRollNo());
            attendance.setDate(date.toString());
            attendance.setTime(LocalTime.of(9, 30).plusMinutes(i).format(TIME_FORMAT));
            attendance.setLatitude(present ? CLASS_LAT : CLASS_LAT + 0.001);
            attendance.setLongitude(present ? CLASS_LNG : CLASS_LNG + 0.001);
            attendance.setDistance(present ? 12d : 145d);
            attendance.setSessionId("seed-session-" + user.getUniversityRollNo() + "-" + i);
            attendance.setDeviceFingerprint(user.getUniversityRollNo() + "-device-" + i);
            attendance.setAttendancePhoto(null);
            attendance.setStatus(present ? "present" : "absent");
            attendance.setStudentId(user.getId());
            records.add(attendance);
        }
    }
}