// Student Dashboard UI & API Integration

let currentStudent = null;
let cachedLocations = [];
let cachedCategories = [];

document.addEventListener("DOMContentLoaded", async function () {
  currentStudent = await ensureAuthenticated("STUDENT", "/pages/student-login.html");
  if (!currentStudent) return;

  const hour = new Date().getHours();
  const greet = hour < 12 ? "Good Morning" : (hour < 18 ? "Good Afternoon" : "Good Evening");

  const greetingElement = document.getElementById("greeting");
  if (greetingElement) {
    greetingElement.innerText = `Hello ${currentStudent.fullName}, ${greet}`;
  }

  await showOverview();
});

async function showOverview() {
  try {
    const data = await apiFetch("/api/dashboard");
    document.getElementById("contentArea").innerHTML = `
      <h3>Student Dashboard Overview</h3>
      <div class="stats-grid">
        <div class="stat-card"><h4>Total Complaints</h4><div class="stat-value">${data.totalComplaints}</div></div>
        <div class="stat-card"><h4>Pending</h4><div class="stat-value">${data.pendingCount}</div></div>
        <div class="stat-card"><h4>In Progress</h4><div class="stat-value">${data.inProgressCount}</div></div>
        <div class="stat-card"><h4>Resolved</h4><div class="stat-value">${data.resolvedCount}</div></div>
      </div>
      <p>Welcome back, <strong>${escapeHtml(data.user.fullName)}</strong> (${escapeHtml(data.user.rollNumber || "")}). Use the sidebar to register a new complaint, track live status, or chat with your assigned solver.</p>
      <button class="btn-primary" onclick="showRegister()">+ Register New Complaint</button>
      <button class="btn-secondary" onclick="showStatus()">Track Active Complaints</button>
    `;
  } catch (err) {
    document.getElementById("contentArea").innerHTML = `<p style="color:#b91c1c;">${escapeHtml(err.message)}</p>`;
  }
}

async function showProfile() {
  try {
    const user = await apiFetch("/api/users/me");
    setLoggedUser(user);
    currentStudent = user;

    document.getElementById("contentArea").innerHTML = `
      <h3>Your Profile</h3>
      <div>
        <p><strong>Full Name:</strong> ${escapeHtml(user.fullName)}</p>
        <p><strong>Email:</strong> ${escapeHtml(user.email)}</p>
        <p><strong>Role:</strong> ${escapeHtml(user.role)}</p>
        <p><strong>Roll Number:</strong> ${escapeHtml(user.rollNumber || "N/A")}</p>
        <p><strong>Phone:</strong> ${escapeHtml(user.phone || "N/A")}</p>
        <p><strong>Course:</strong> ${escapeHtml(user.course || "N/A")}</p>
        <p><strong>Branch:</strong> ${escapeHtml(user.branch || "N/A")}</p>
        <p><strong>Semester:</strong> ${escapeHtml(user.semester || "N/A")}</p>
      </div>
      <h4>Update Profile Information</h4>
      <form onsubmit="updateStudentProfile(event)">
        <label>Full Name</label>
        <input type="text" id="profFullName" value="${escapeHtml(user.fullName)}" required>
        <label>Phone Number</label>
        <input type="text" id="profPhone" value="${escapeHtml(user.phone || "")}">
        <label>Course</label>
        <input type="text" id="profCourse" value="${escapeHtml(user.course || "")}">
        <label>Branch</label>
        <input type="text" id="profBranch" value="${escapeHtml(user.branch || "")}">
        <label>Semester</label>
        <input type="text" id="profSemester" value="${escapeHtml(user.semester || "")}">
        <button type="submit" class="btn-primary">Save Changes</button>
        <button type="button" onclick="goBack()">Back</button>
      </form>
    `;
  } catch (err) {
    alert(err.message);
  }
}

async function updateStudentProfile(event) {
  event.preventDefault();
  try {
    const updated = await apiFetch("/api/users/me", {
      method: "PUT",
      body: JSON.stringify({
        fullName: document.getElementById("profFullName").value.trim(),
        phone: document.getElementById("profPhone").value.trim(),
        course: document.getElementById("profCourse").value.trim(),
        branch: document.getElementById("profBranch").value.trim(),
        semester: document.getElementById("profSemester").value.trim()
      })
    });
    setLoggedUser(updated);
    currentStudent = updated;
    alert("Profile updated successfully!");
    showProfile();
  } catch (err) {
    alert(err.message);
  }
}

async function showRegister() {
  try {
    const [locations, categories] = await Promise.all([
      apiFetch("/api/locations"),
      apiFetch("/api/categories")
    ]);
    cachedLocations = locations;
    cachedCategories = categories;

    const categoryOptions = [
      `<option value="Auto (AI Detect)">Auto (AI Detect from Description)</option>`,
      ...categories.map(c => `<option value="${escapeHtml(c.name)}">${escapeHtml(c.name)}</option>`)
    ].join("");

    const locationOptions = [
      `<option value="">Select Location</option>`,
      ...locations.map(l => `<option value="${escapeHtml(l.name)}">${escapeHtml(l.name)}</option>`)
    ].join("");

    document.getElementById("contentArea").innerHTML = `
      <h3>Register Complaint</h3>

      <label>Complaint Category</label>
      <select id="category">
        ${categoryOptions}
      </select>

      <label>Location</label>
      <select id="location" onchange="handleLocationChange()">
        ${locationOptions}
      </select>

      <label>Floor</label>
      <select id="floor" onchange="handleFloorChange()">
        <option value="">Select Floor</option>
      </select>

      <label>Room No / Facility</label>
      <select id="room">
        <option value="">Select Room</option>
      </select>

      <label>Problem Description</label>
      <textarea id="description" placeholder="Describe the issue clearly (e.g., Fan not working or water pipe leaking in room 204)..."></textarea>

      <div id="aiPreview" class="ai-preview-box" style="display:none;"></div>

      <button type="button" class="btn-warning" onclick="previewAiAnalysis()">AI Analyze</button>
      <button type="button" onclick="submitComplaint()">Submit</button>
      <button type="button" onclick="goBack()">Back</button>
    `;
  } catch (err) {
    alert("Failed to load complaint form metadata: " + err.message);
  }
}

function handleLocationChange() {
  const locationName = document.getElementById("location").value;
  const floorSelect = document.getElementById("floor");
  const roomSelect = document.getElementById("room");

  const loc = cachedLocations.find(l => l.name === locationName);

  if (!loc) {
    floorSelect.disabled = false;
    roomSelect.disabled = false;
    floorSelect.innerHTML = `<option value="">Select Floor</option>`;
    roomSelect.innerHTML = `<option value="">Select Room</option>`;
    return;
  }

  if (!loc.hasRooms || loc.locationType === "OPEN_AREA" || loc.totalFloors === 0) {
    floorSelect.disabled = true;
    roomSelect.disabled = true;
    floorSelect.innerHTML = `<option value="">No Floor Required</option>`;
    roomSelect.innerHTML = `<option value="">No Room Required</option>`;
    return;
  }

  floorSelect.disabled = false;
  roomSelect.disabled = false;
  floorSelect.innerHTML = `<option value="">Select Floor</option>`;
  roomSelect.innerHTML = `<option value="">Select Room</option>`;

  for (let i = 1; i <= loc.totalFloors; i++) {
    floorSelect.innerHTML += `<option value="${i}">${i} Floor</option>`;
  }
}

function handleFloorChange() {
  const floor = document.getElementById("floor").value;
  const roomSelect = document.getElementById("room");

  roomSelect.innerHTML = `<option value="">Select Room / Facility</option>`;
  if (!floor) return;

  for (let i = 1; i <= 9; i++) {
    const roomNumber = `${floor}0${i}`;
    roomSelect.innerHTML += `<option value="${roomNumber}">${roomNumber}</option>`;
  }

  const facilities = ["Washroom", "Toilet", "Water Purifier", "Washing Machine"];
  facilities.forEach(facility => {
    roomSelect.innerHTML += `<option value="${facility}">${facility}</option>`;
  });
}

async function previewAiAnalysis() {
  const description = document.getElementById("description").value.trim();
  const location = document.getElementById("location").value;
  const category = document.getElementById("category").value;

  if (!description) {
    alert("Please enter a problem description for AI analysis.");
    return;
  }

  try {
    const ai = await apiFetch("/api/complaints/ai-analyze", {
      method: "POST",
      body: JSON.stringify({ category, location, description })
    });
    const box = document.getElementById("aiPreview");
    box.style.display = "block";
    box.innerHTML = `
      <strong>AI Assessment:</strong><br>
      Suggested Category: <strong>${escapeHtml(ai.suggestedCategory)}</strong> |
      Recommended Staff: <strong>${escapeHtml(ai.recommendedSolverType)}</strong> |
      Priority: <strong>${escapeHtml(ai.priority)}</strong> |
      Est. Resolution Time: <strong>${escapeHtml(ai.estimatedTime)}</strong>
    `;
  } catch (err) {
    alert(err.message);
  }
}

async function submitComplaint() {
  const location = document.getElementById("location").value;
  const floor = document.getElementById("floor").value;
  const room = document.getElementById("room").value;
  const category = document.getElementById("category").value;
  const description = document.getElementById("description").value.trim();

  if (!location) {
    alert("Please select a campus location");
    return;
  }
  if (!description || description.length < 5) {
    alert("Please enter a problem description (at least 5 characters)");
    return;
  }

  try {
    await apiFetch("/api/complaints", {
      method: "POST",
      body: JSON.stringify({ category, location, floor, room, description })
    });
    alert("Complaint Registered Successfully!");
    await showStatus();
  } catch (err) {
    alert(err.message);
  }
}

function renderStatusBadge(status, display) {
  const cls = status === "RESOLVED"
    ? "badge-resolved"
    : status === "IN_PROGRESS"
      ? "badge-in-progress"
      : status === "ESCALATED"
        ? "badge-escalated"
        : "badge-pending";
  return `<span class="badge ${cls}">${escapeHtml(display || status)}</span>`;
}

async function showStatus() {
  try {
    const pendingComplaints = await apiFetch("/api/complaints/my?activeOnly=true");

    if (pendingComplaints.length === 0) {
      document.getElementById("contentArea").innerHTML =
        `<h3>Current Status</h3><p>No active complaints.</p><button onclick="goBack()">Back</button>`;
      return;
    }

    let html = "<h3>Current Active Complaints</h3>";
    pendingComplaints.forEach(c => {
      html += `
        <div style="border:1px solid #cbd5e1; padding:12px; margin:12px 0;">
          <p><strong>Complaint #${c.id}</strong> ${renderStatusBadge(c.status, c.statusDisplay)}
             <span class="badge badge-${(c.priority || 'medium').toLowerCase()}">${escapeHtml(c.priority)} Priority</span></p>
          <p><strong>Category:</strong> ${escapeHtml(c.category)}</p>
          <p><strong>Problem:</strong> ${escapeHtml(c.description)}</p>
          <p><strong>Location:</strong> ${escapeHtml(c.location)} | <strong>Floor:</strong> ${escapeHtml(c.floor || "N/A")} | <strong>Room:</strong> ${escapeHtml(c.room || "N/A")}</p>
          <p><strong>Assigned To:</strong> ${escapeHtml(c.solverName || "Awaiting Assignment")} ${c.solverType ? `(${escapeHtml(c.solverType)})` : ""}</p>
          <p><strong>Solver Phone:</strong> ${escapeHtml(c.solverPhone || "N/A")}</p>
          <p><strong>Estimated Time (AI):</strong> ${escapeHtml(c.aiEstimatedTime || "N/A")}</p>
          ${c.progressRemarks ? `<p><strong>Progress Remarks:</strong> ${escapeHtml(c.progressRemarks)}</p>` : ""}

          <div id="chatBox-${c.id}" class="chat-box"
               style="background:#f1f5f9; padding:10px; height:150px; overflow-y:auto; margin-top:10px;">
            ${(c.messages || []).map(m =>
              `<p><strong>${escapeHtml(m.senderName)} (${escapeHtml(m.senderRole)}):</strong> ${escapeHtml(m.content)} <small style="color:#64748b;">(${formatDateTime(m.createdAt)})</small></p>`
            ).join("") || "<p><em>No messages yet.</em></p>"}
          </div>

          <input type="text" id="chatInput-${c.id}" placeholder="Type message to solver/admin..." style="width:70%; margin-top:10px;">
          <button class="btn-primary" onclick="sendMessage(${c.id})">Send</button>
          <button onclick="goBack()">Back</button>
        </div>
      `;
    });

    document.getElementById("contentArea").innerHTML = html;
  } catch (err) {
    alert(err.message);
  }
}

async function sendMessage(complaintId) {
  const input = document.getElementById(`chatInput-${complaintId}`);
  const content = input.value.trim();
  if (!content) return;

  try {
    await apiFetch(`/api/complaints/${complaintId}/messages`, {
      method: "POST",
      body: JSON.stringify({ content })
    });
    await showStatus();
  } catch (err) {
    alert(err.message);
  }
}

async function showHistory() {
  try {
    const userComplaints = await apiFetch("/api/complaints/my");

    if (userComplaints.length === 0) {
      document.getElementById("contentArea").innerHTML =
        `<h3>Your History</h3><p>No complaints registered yet.</p><button onclick="goBack()">Back</button>`;
      return;
    }

    let html = "<h3>Your Complaint History</h3>";
    userComplaints.forEach(c => {
      html += `
        <div style="border:1px solid #cbd5e1; padding:12px; margin:12px 0;">
          <p><strong>Complaint #${c.id}</strong> ${renderStatusBadge(c.status, c.statusDisplay)}</p>
          <p><strong>Category:</strong> ${escapeHtml(c.category)} | <strong>Priority:</strong> ${escapeHtml(c.priority)}</p>
          <p><strong>Problem:</strong> ${escapeHtml(c.description)}</p>
          <p><strong>Location:</strong> ${escapeHtml(c.location)} | <strong>Floor:</strong> ${escapeHtml(c.floor || "N/A")} | <strong>Room:</strong> ${escapeHtml(c.room || "N/A")}</p>
          <p><strong>Assigned To:</strong> ${escapeHtml(c.solverName || "Unassigned")} (${escapeHtml(c.solverPhone || "N/A")})</p>
          <p><strong>Submitted:</strong> ${formatDateTime(c.createdAt)}</p>
          ${c.progressRemarks ? `<p><strong>Progress Remarks:</strong> ${escapeHtml(c.progressRemarks)}</p>` : ""}
          ${c.resolutionDescription ? `<p><strong>Resolution Details:</strong> ${escapeHtml(c.resolutionDescription)} (${formatDateTime(c.resolvedAt)})</p>` : ""}
          <button onclick="goBack()">Back</button>
        </div>
      `;
    });

    document.getElementById("contentArea").innerHTML = html;
  } catch (err) {
    alert(err.message);
  }
}

function goBack() {
  showOverview();
}
