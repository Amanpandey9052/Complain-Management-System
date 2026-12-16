package com.college.complaint.config;

import com.college.complaint.entity.ComplaintCategory;
import com.college.complaint.entity.Location;
import com.college.complaint.entity.User;
import com.college.complaint.enums.Role;
import com.college.complaint.enums.SolverType;
import com.college.complaint.repository.ComplaintCategoryRepository;
import com.college.complaint.repository.LocationRepository;
import com.college.complaint.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds essential reference data (locations, categories) and default accounts securely on startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final ComplaintCategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           LocationRepository locationRepository,
                           ComplaintCategoryRepository categoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedLocations();
        seedCategories();
        seedDefaultUsers();
    }

    private void seedLocations() {
        if (locationRepository.count() > 0) {
            return;
        }
        List<Location> defaults = List.of(
                createLocation("A Block", "BLOCK", 4, true, "Academic Block A"),
                createLocation("B Block", "BLOCK", 4, true, "Academic Block B"),
                createLocation("C Block", "BLOCK", 4, true, "Academic Block C"),
                createLocation("D Block", "BLOCK", 4, true, "Academic Block D"),
                createLocation("F Block", "BLOCK", 4, true, "Academic Block F"),
                createLocation("Vidyavati Hostel", "HOSTEL", 3, true, "Vidyavati Hostel Building"),
                createLocation("New Boys Hostel", "HOSTEL", 3, true, "New Boys Hostel Building"),
                createLocation("Girls Hostel", "HOSTEL", 3, true, "Girls Hostel Building"),
                createLocation("Canteen", "OPEN_AREA", 0, false, "Campus Canteen Area"),
                createLocation("A Block Ground", "OPEN_AREA", 0, false, "Ground near A Block"),
                createLocation("Main Gate Ground", "OPEN_AREA", 0, false, "Main Gate Ground"),
                createLocation("Basketball Court", "OPEN_AREA", 0, false, "Campus Basketball Court"),
                createLocation("Volleyball Court", "OPEN_AREA", 0, false, "Campus Volleyball Court"),
                createLocation("C Block Ground", "OPEN_AREA", 0, false, "Ground near C Block"),
                createLocation("New Boys Hostel Ground", "OPEN_AREA", 0, false, "Ground near New Boys Hostel")
        );
        locationRepository.saveAll(defaults);
    }

    private Location createLocation(String name, String type, int floors, boolean hasRooms, String description) {
        Location loc = new Location();
        loc.setName(name);
        loc.setLocationType(type);
        loc.setTotalFloors(floors);
        loc.setHasRooms(hasRooms);
        loc.setDescription(description);
        loc.setActive(true);
        return loc;
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) {
            return;
        }
        List<ComplaintCategory> defaults = List.of(
                createCategory("Electrical", SolverType.ELECTRICIAN, 2, "Power, lights, fans, AC, switches, and wiring issues"),
                createCategory("Plumbing", SolverType.PLUMBER, 3, "Water leakage, taps, pipes, washroom drainage, and water purifier plumbing"),
                createCategory("Cleanliness & Maintenance", SolverType.CARETAKER, 4, "Cleaning, furniture repair, doors, windows, and common areas"),
                createCategory("Hostel & Discipline", SolverType.WARDEN, 6, "Hostel room allocation, mess, curfew, safety, and resident issues"),
                createCategory("General Campus Issue", SolverType.CARETAKER, 6, "Other general campus infrastructure or facility issues")
        );
        categoryRepository.saveAll(defaults);
    }

    private ComplaintCategory createCategory(String name, SolverType solverType, int hours, String description) {
        ComplaintCategory cat = new ComplaintCategory();
        cat.setName(name);
        cat.setDefaultSolverType(solverType);
        cat.setEstimatedHours(hours);
        cat.setDescription(description);
        cat.setActive(true);
        return cat;
    }

    private void seedDefaultUsers() {
        seedUserIfMissing("Campus Admin", "admin@college.com", "Admin@123", "9000000001",
                Role.ADMIN, null, null, null, null, null);

        seedUserIfMissing("Ramesh Kumar (Electrician)", "electrician@college.com", "Solver@123", "9876543210",
                Role.SOLVER, SolverType.ELECTRICIAN, null, null, null, null);

        seedUserIfMissing("Suresh Verma (Plumber)", "plumber@college.com", "Solver@123", "9876543211",
                Role.SOLVER, SolverType.PLUMBER, null, null, null, null);

        seedUserIfMissing("Mahesh Singh (Caretaker)", "caretaker@college.com", "Solver@123", "9876543212",
                Role.SOLVER, SolverType.CARETAKER, null, null, null, null);

        seedUserIfMissing("Dr. Kavita Sharma (Warden)", "warden@college.com", "Solver@123", "9876543213",
                Role.SOLVER, SolverType.WARDEN, null, null, null, null);

        seedUserIfMissing("Aman Pandey", "aman@college.edu", "Student@123", "9811112222",
                Role.STUDENT, null, "CS2024001", "B.Tech", "Computer Science", "6th");
    }

    private void seedUserIfMissing(String fullName,
                                   String email,
                                   String rawPassword,
                                   String phone,
                                   Role role,
                                   SolverType solverType,
                                   String rollNumber,
                                   String course,
                                   String branch,
                                   String semester) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(phone);
        user.setRole(role);
        user.setSolverType(solverType);
        user.setRollNumber(rollNumber);
        user.setCourse(course);
        user.setBranch(branch);
        user.setSemester(semester);
        user.setActive(true);
        userRepository.save(user);
    }
}
