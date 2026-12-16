package com.college.complaint;

import com.college.complaint.entity.User;
import com.college.complaint.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ComplaintSystemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    void staticFrontendPagesAndAssetsAreServed() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pages/index.html"));

        mockMvc.perform(get("/pages/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/pages/student-login.html")).andExpect(status().isOk());
        mockMvc.perform(get("/pages/solver-login.html")).andExpect(status().isOk());
        mockMvc.perform(get("/pages/admin-login.html")).andExpect(status().isOk());
        mockMvc.perform(get("/pages/dashboard.html")).andExpect(status().isOk());
        mockMvc.perform(get("/css/dashboard.css")).andExpect(status().isOk());
        mockMvc.perform(get("/js/dashboard.js")).andExpect(status().isOk());
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/complaints/my"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentRegistrationHashesPasswordAndEnforcesRoleAndUniqueness() throws Exception {
        Map<String, Object> registerPayload = Map.of(
                "fullName", "Priya Sharma",
                "email", "priya@college.edu",
                "password", "Secret@123",
                "phone", "9876501234",
                "rollNumber", "CS2024999",
                "course", "B.Tech",
                "branch", "CSE",
                "semester", "4th"
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.redirectUrl").value("/pages/dashboard.html"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andReturn();

        User saved = userRepository.findByEmailIgnoreCase("priya@college.edu").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("Secret@123");
        assertThat(saved.getPassword()).startsWith("$2");

        MockHttpSession studentSession = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(studentSession).isNotNull();

        // Duplicate email rejected with 409 Conflict
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerPayload)))
                .andExpect(status().isConflict());

        // Student cannot access admin endpoints
        mockMvc.perform(get("/api/admin/users").session(studentSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullComplaintLifecycleWithRbacAndAiRouting() throws Exception {
        // 1. Login as seeded Student
        MockHttpSession studentSession = loginAndGetSession("aman@college.edu", "Student@123", "STUDENT");

        // 2. Submit electrical complaint -> AI detects Electrical/ELECTRICIAN and auto-assigns Electrician
        Map<String, Object> complaintPayload = Map.of(
                "category", "Auto (AI Detect)",
                "location", "A Block",
                "floor", "2",
                "room", "204",
                "description", "Ceiling fan spark and short circuit in classroom 204"
        );

        MvcResult createRes = mockMvc.perform(post("/api/complaints")
                        .session(studentSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(complaintPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("Electrical"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.aiRecommendedSolverType").value("ELECTRICIAN"))
                .andExpect(jsonPath("$.solverType").value("ELECTRICIAN"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        long complaintId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Another student cannot view this private complaint
        MockHttpSession otherStudentSession = registerStudentAndGetSession("rohit@college.edu", "CS2024888");
        mockMvc.perform(get("/api/complaints/" + complaintId).session(otherStudentSession))
                .andExpect(status().isForbidden());

        // 4. Another solver (Plumber) cannot update Electrician's complaint
        MockHttpSession plumberSession = loginAndGetSession("plumber@college.com", "Solver@123", "SOLVER");
        mockMvc.perform(put("/api/complaints/" + complaintId + "/solver-status")
                        .session(plumberSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isForbidden());

        // 5. Assigned Electrician logs in, updates progress, exchanges messages, and resolves
        MockHttpSession electricianSession = loginAndGetSession("electrician@college.com", "Solver@123", "SOLVER");

        mockMvc.perform(put("/api/complaints/" + complaintId + "/solver-status")
                        .session(electricianSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"progressRemarks\":\"Inspecting MCB and fan wiring\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/complaints/" + complaintId + "/messages")
                        .session(electricianSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"On my way to A Block 204.\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/complaints/" + complaintId + "/messages")
                        .session(studentSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Thank you, waiting near the door.\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/complaints/" + complaintId + "/solver-status")
                        .session(electricianSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"resolutionDescription\":\"Replaced faulty capacitor and wiring.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolutionDescription").value("Replaced faulty capacitor and wiring."));

        // 6. Admin verifies dashboard metrics and creates a new staff solver
        MockHttpSession adminSession = loginAndGetSession("admin@college.com", "Admin@123", "ADMIN");

        mockMvc.perform(get("/api/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.resolvedCount").isNumber())
                .andExpect(jsonPath("$.solverPerformance").isArray());

        Map<String, Object> staffPayload = Map.of(
                "fullName", "Vikram Caretaker",
                "email", "vikram.caretaker@college.com",
                "password", "Staff@123",
                "phone", "9998887776",
                "role", "SOLVER",
                "solverType", "CARETAKER"
        );
        mockMvc.perform(post("/api/admin/staff")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(staffPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("SOLVER"))
                .andExpect(jsonPath("$.solverType").value("CARETAKER"));
    }

    private MockHttpSession loginAndGetSession(String email, String password, String expectedRole) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value(expectedRole))
                .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    private MockHttpSession registerStudentAndGetSession(String email, String rollNumber) throws Exception {
        Map<String, Object> payload = Map.of(
                "fullName", "Student " + rollNumber,
                "email", email,
                "password", "Student@123",
                "phone", "9876540000",
                "rollNumber", rollNumber,
                "course", "B.Tech",
                "branch", "IT",
                "semester", "4th"
        );
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        assertThat(node.get("user").get("role").asText()).isEqualTo("STUDENT");
        return (MockHttpSession) res.getRequest().getSession(false);
    }
}
