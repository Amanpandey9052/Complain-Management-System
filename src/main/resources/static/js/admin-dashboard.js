// Admin Dashboard UI & API Integration

let currentAdmin = null;
let currentStatusFilter = "";

document.addEventListener("DOMContentLoaded", async function () {
  currentAdmin = await ensureAuthenticated("ADMIN", "/pages/admin-login.html");
  if (!currentAdmin) return;

  const greeting = document.getElementById("adminGreeting");
  if (greeting) {
    greeting.innerText = `Welcome Admin ${currentAdmin.fullName}`;
  }

  await showAdminOverview();
});

async function showAdminOverview() {
  try {
    const data = await apiFetch("/api/dashboard");
    const perfRows = (data.solverPerformance || []).map(p => `
      <tr>
        <td>${escapeHtml(p.solverName)}</td>
        <td>${escapeHtml(p.solverType || "N/A")}</td>
        <td>${p.totalAssigned}</td>
        <td>${p.resolvedCount}</td>
        <td>${p.pendingCount}</td>
      </tr>
    `).join("");

    document.getElementById("contentArea").innerHTML = `
      <h3>System Overview &amp; Statistics</h3>
      <div class="stats-grid">
        <div class="stat-card"><h4>Total Complaints</h4><div class="stat-value">${data.totalComplaints}</div></div>
        <div class="stat-card"><h4>Pending</h4><div class="stat-value">${data.pendingCount}</div></div>
        <div class="stat-card"><h4>In Progress</h4><div class="stat-value">${data.inProgressCount}</div></div>
        <div class="stat-card"><h4>Resolved</h4><div class="stat-value">${data.resolvedCount}</div></div>
        <div class="stat-card"><h4>Escalated</h4><div class="stat-value">${data.escalatedCount}</div></div>
        <div class="stat-card"><h4>Students</h4><div class="stat-value">${data.totalStudents}</div></div>
        <div class="stat-card"><h4>Solvers</h4><div class="stat-value">${data.totalSolvers}</div></div>
      </div>

      <h4>Solver Performance</h4>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Solver</th>
              <th>Specialization</th>
              <th>Assigned</th>
              <th>Resolved</th>
              <th>Pending</th>
            </tr>
          </thead>
          <tbody>${perfRows || "<tr><td colspan='5'>No solvers found.</td></tr>"}</tbody>
        </table>
      </div>
    `;
  } catch (err) {
    document.getElementById("contentArea").innerHTML = `<p style="color:#b91c1c;">${escapeHtml(err.message)}</p>`;
  }
}

async function showAllComplaints(filterStatus = currentStatusFilter) {
  currentStatusFilter = filterStatus;
  try {
    let url = "/api/admin/complaints";
    if (filterStatus === "ESCALATED_ONLY") {
      url += "?escalatedOnly=true";
    } else if (filterStatus) {
      url += `?status=${encodeURIComponent(filterStatus)}`;
    }

    const [complaints, solvers] = await Promise.all([
      apiFetch(url),
      apiFetch("/api/admin/solvers")
    ]);

    const solverOptions = solvers.map(s =>
      `<option value="${s.id}">${escapeHtml(s.fullName)} (${escapeHtml(s.solverType || "")})</option>`
    ).join("");

    let html = `
      <h3>All Complaints</h3>
      <div style="margin-bottom:12px; box-shadow:none; padding:0;">
        <button class="btn-secondary" onclick="showAllComplaints('')">All</button>
        <button class="btn-warning" onclick="showAllComplaints('PENDING')">Pending</button>
        <button class="btn-primary" onclick="showAllComplaints('IN_PROGRESS')">In Progress</button>
        <button class="btn-success" onclick="showAllComplaints('RESOLVED')">Resolved</button>
        <button class="btn-danger" onclick="showAllComplaints('ESCALATED_ONLY')">Escalated</button>
      </div>
    `;

    if (complaints.length === 0) {
      html += "<p>No complaints found for this filter.</p>";
      document.getElementById("contentArea").innerHTML = html;
      return;
    }

    html += `
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Problem &amp; AI Info</th>
              <th>Location</th>
              <th>Status</th>
              <th>Assign Solver</th>
              <th>Chat</th>
            </tr>
          </thead>
          <tbody>
    `;

    complaints.forEach(c => {
      html += `
        <tr>
          <td>
            <strong>#${c.id}</strong> ${escapeHtml(c.studentName)}<br>
            <small>${escapeHtml(c.studentEmail)}</small><br>
            <small>${escapeHtml(c.studentRollNumber || "")}</small>
          </td>
          <td>
            <strong>${escapeHtml(c.category)}</strong> (${escapeHtml(c.priority)})<br>
            ${escapeHtml(c.description)}<br>
            <small>AI Est: ${escapeHtml(c.aiEstimatedTime || "N/A")}</small>
            ${c.resolutionDescription ? `<br><small><strong>Resolution:</strong> ${escapeHtml(c.resolutionDescription)}</small>` : ""}
          </td>
          <td>
            ${escapeHtml(c.location)}<br>
            Floor: ${escapeHtml(c.floor || "N/A")}<br>
            Room: ${escapeHtml(c.room || "N/A")}
          </td>
          <td>
            <strong>${escapeHtml(c.statusDisplay || c.status)}</strong>
            ${c.escalated ? `<br><span class="badge badge-escalated">ESCALATED</span>` : ""}
            <br><br>
            <select onchange="updateStatus(${c.id}, this.value)">
              <option value="">Change Status</option>
              <option value="PENDING">Pending</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="RESOLVED">Resolved</option>
              <option value="ESCALATED">Escalated</option>
            </select>
          </td>
          <td>
            ${escapeHtml(c.solverName || "Not Assigned")}
            ${c.solverType ? `<br><small>(${escapeHtml(c.solverType)})</small>` : ""}
            <br><br>
            <select onchange="assignSolver(${c.id}, this.value)">
              <option value="">Assign / Reassign</option>
              ${solverOptions}
            </select>
          </td>
          <td style="min-width:220px;">
            <div id="chatBox-${c.id}" style="height:120px; overflow-y:auto; background:#f1f5f9; padding:5px; margin-bottom:6px; box-shadow:none;">
              ${(c.messages || []).map(m =>
                `<p><b>${escapeHtml(m.senderName)} (${escapeHtml(m.senderRole)}):</b> ${escapeHtml(m.content)}</p>`
              ).join("") || "<p><em>No messages</em></p>"}
            </div>
            <input type="text" id="chatInput-${c.id}" placeholder="Message..." style="width:68%;">
            <button class="btn-primary" onclick="adminSendMessage(${c.id})">Send</button>
          </td>
        </tr>
      `;
    });

    html += "</tbody></table></div>";
    document.getElementById("contentArea").innerHTML = html;
  } catch (err) {
    alert(err.message);
  }
}

async function assignSolver(complaintId, solverId) {
  if (!solverId) return;
  try {
    await apiFetch(`/api/admin/complaints/${complaintId}/assign`, {
      method: "PUT",
      body: JSON.stringify({ solverId: Number(solverId) })
    });
    await showAllComplaints();
  } catch (err) {
    alert(err.message);
  }
}

async function updateStatus(complaintId, status) {
  if (!status) return;
  try {
    await apiFetch(`/api/admin/complaints/${complaintId}/status`, {
      method: "PUT",
      body: JSON.stringify({ status, escalated: status === "ESCALATED" })
    });
    await showAllComplaints();
  } catch (err) {
    alert(err.message);
  }
}

async function adminSendMessage(complaintId) {
  const input = document.getElementById(`chatInput-${complaintId}`);
  const content = input.value.trim();
  if (!content) return;

  try {
    await apiFetch(`/api/complaints/${complaintId}/messages`, {
      method: "POST",
      body: JSON.stringify({ content })
    });
    await showAllComplaints();
  } catch (err) {
    alert(err.message);
  }
}

async function showUsersManagement() {
  try {
    const users = await apiFetch("/api/admin/users");

    const userRows = users.map(u => `
      <tr>
        <td>${u.id}</td>
        <td>${escapeHtml(u.fullName)}</td>
        <td>${escapeHtml(u.email)}</td>
        <td>${escapeHtml(u.role)} ${u.solverType ? `(${escapeHtml(u.solverType)})` : ""}</td>
        <td>${escapeHtml(u.rollNumber || u.phone || "N/A")}</td>
        <td>${u.active ? "Active" : "Disabled"}</td>
        <td>
          <button class="${u.active ? "btn-warning" : "btn-success"}" onclick="toggleUserActive(${u.id}, ${!u.active})">
            ${u.active ? "Disable" : "Enable"}
          </button>
        </td>
      </tr>
    `).join("");

    document.getElementById("contentArea").innerHTML = `
      <h3>Users &amp; Solver Management</h3>

      <h4>Create Solver / Admin Account</h4>
      <form onsubmit="createStaffAccount(event)" style="margin-bottom:20px;">
        <div class="inline-form-grid">
          <div>
            <label>Full Name</label>
            <input type="text" id="staffName" required>
          </div>
          <div>
            <label>Email</label>
            <input type="email" id="staffEmail" required>
          </div>
          <div>
            <label>Password</label>
            <input type="password" id="staffPassword" minlength="6" required>
          </div>
          <div>
            <label>Phone</label>
            <input type="text" id="staffPhone">
          </div>
          <div>
            <label>Role</label>
            <select id="staffRole" onchange="toggleSolverTypeField()">
              <option value="SOLVER">SOLVER</option>
              <option value="ADMIN">ADMIN</option>
            </select>
          </div>
          <div id="solverTypeWrapper">
            <label>Solver Specialization</label>
            <select id="staffSolverType">
              <option value="ELECTRICIAN">ELECTRICIAN</option>
              <option value="PLUMBER">PLUMBER</option>
              <option value="CARETAKER">CARETAKER</option>
              <option value="WARDEN">WARDEN</option>
            </select>
          </div>
        </div>
        <button type="submit" class="btn-primary">Create Staff Account</button>
      </form>

      <h4>Registered Users (${users.length})</h4>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Roll / Phone</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>${userRows}</tbody>
        </table>
      </div>
    `;
  } catch (err) {
    alert(err.message);
  }
}

function toggleSolverTypeField() {
  const role = document.getElementById("staffRole").value;
  document.getElementById("solverTypeWrapper").style.display = role === "SOLVER" ? "block" : "none";
}

async function createStaffAccount(event) {
  event.preventDefault();
  const role = document.getElementById("staffRole").value;
  const payload = {
    fullName: document.getElementById("staffName").value.trim(),
    email: document.getElementById("staffEmail").value.trim(),
    password: document.getElementById("staffPassword").value,
    phone: document.getElementById("staffPhone").value.trim(),
    role,
    solverType: role === "SOLVER" ? document.getElementById("staffSolverType").value : null
  };

  try {
    await apiFetch("/api/admin/staff", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    alert("Staff account created successfully!");
    await showUsersManagement();
  } catch (err) {
    alert(err.message);
  }
}

async function toggleUserActive(userId, active) {
  try {
    await apiFetch(`/api/admin/users/${userId}`, {
      method: "PUT",
      body: JSON.stringify({ active })
    });
    await showUsersManagement();
  } catch (err) {
    alert(err.message);
  }
}

async function showLocationsAndCategories() {
  try {
    const [locations, categories] = await Promise.all([
      apiFetch("/api/admin/locations"),
      apiFetch("/api/admin/categories")
    ]);

    const locRows = locations.map(l => `
      <tr>
        <td>${escapeHtml(l.name)}</td>
        <td>${escapeHtml(l.locationType)}</td>
        <td>${l.totalFloors}</td>
        <td>${l.hasRooms ? "Yes" : "No"}</td>
      </tr>
    `).join("");

    const catRows = categories.map(c => `
      <tr>
        <td>${escapeHtml(c.name)}</td>
        <td>${escapeHtml(c.defaultSolverType)}</td>
        <td>${c.estimatedHours} Hours</td>
      </tr>
    `).join("");

    document.getElementById("contentArea").innerHTML = `
      <h3>Manage Campus Locations &amp; Complaint Categories</h3>

      <h4>Add Campus Location</h4>
      <form onsubmit="addCampusLocation(event)" style="margin-bottom:18px;">
        <div class="inline-form-grid">
          <div>
            <label>Name</label>
            <input type="text" id="locName" placeholder="e.g. Library Block" required>
          </div>
          <div>
            <label>Type</label>
            <select id="locType">
              <option value="BLOCK">BLOCK</option>
              <option value="HOSTEL">HOSTEL</option>
              <option value="OPEN_AREA">OPEN_AREA</option>
            </select>
          </div>
          <div>
            <label>Total Floors</label>
            <input type="number" id="locFloors" value="3" min="0" required>
          </div>
          <div>
            <label>Has Rooms</label>
            <select id="locHasRooms">
              <option value="true">Yes</option>
              <option value="false">No</option>
            </select>
          </div>
        </div>
        <button type="submit" class="btn-primary">Add Location</button>
      </form>

      <div class="table-wrapper" style="margin-bottom:24px;">
        <table class="data-table">
          <thead><tr><th>Name</th><th>Type</th><th>Floors</th><th>Rooms</th></tr></thead>
          <tbody>${locRows}</tbody>
        </table>
      </div>

      <h4>Add Complaint Category</h4>
      <form onsubmit="addComplaintCategory(event)" style="margin-bottom:18px;">
        <div class="inline-form-grid">
          <div>
            <label>Category Name</label>
            <input type="text" id="catName" placeholder="e.g. Network & Wi-Fi" required>
          </div>
          <div>
            <label>Default Solver Type</label>
            <select id="catSolverType">
              <option value="ELECTRICIAN">ELECTRICIAN</option>
              <option value="PLUMBER">PLUMBER</option>
              <option value="CARETAKER">CARETAKER</option>
              <option value="WARDEN">WARDEN</option>
            </select>
          </div>
          <div>
            <label>Estimated Hours</label>
            <input type="number" id="catHours" value="4" min="1" required>
          </div>
        </div>
        <button type="submit" class="btn-primary">Add Category</button>
      </form>

      <div class="table-wrapper">
        <table class="data-table">
          <thead><tr><th>Category</th><th>Default Solver</th><th>Est. Time</th></tr></thead>
          <tbody>${catRows}</tbody>
        </table>
      </div>
    `;
  } catch (err) {
    alert(err.message);
  }
}

async function addCampusLocation(event) {
  event.preventDefault();
  try {
    await apiFetch("/api/admin/locations", {
      method: "POST",
      body: JSON.stringify({
        name: document.getElementById("locName").value.trim(),
        locationType: document.getElementById("locType").value,
        totalFloors: Number(document.getElementById("locFloors").value),
        hasRooms: document.getElementById("locHasRooms").value === "true"
      })
    });
    alert("Location added!");
    await showLocationsAndCategories();
  } catch (err) {
    alert(err.message);
  }
}

async function addComplaintCategory(event) {
  event.preventDefault();
  try {
    await apiFetch("/api/admin/categories", {
      method: "POST",
      body: JSON.stringify({
        name: document.getElementById("catName").value.trim(),
        defaultSolverType: document.getElementById("catSolverType").value,
        estimatedHours: Number(document.getElementById("catHours").value)
      })
    });
    alert("Category added!");
    await showLocationsAndCategories();
  } catch (err) {
    alert(err.message);
  }
}
