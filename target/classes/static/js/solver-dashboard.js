// Solver Dashboard UI & API Integration

let currentSolver = null;

document.addEventListener("DOMContentLoaded", async function () {
  currentSolver = await ensureAuthenticated("SOLVER", "/pages/solver-login.html");
  if (!currentSolver) return;

  const greeting = document.getElementById("solverGreeting");
  if (greeting) {
    greeting.innerText = `Welcome ${currentSolver.fullName} (${currentSolver.solverType || "SOLVER"})`;
  }

  await showSolverOverview();
});

async function showSolverOverview() {
  try {
    const data = await apiFetch("/api/dashboard");
    document.getElementById("contentArea").innerHTML = `
      <h3>Solver Dashboard Overview</h3>
      <div class="stats-grid">
        <div class="stat-card"><h4>Total Assigned</h4><div class="stat-value">${data.totalComplaints}</div></div>
        <div class="stat-card"><h4>Pending</h4><div class="stat-value">${data.pendingCount}</div></div>
        <div class="stat-card"><h4>In Progress</h4><div class="stat-value">${data.inProgressCount}</div></div>
        <div class="stat-card"><h4>Resolved</h4><div class="stat-value">${data.resolvedCount}</div></div>
      </div>
      <p>Specialization: <strong>${escapeHtml(data.user.solverType || "Staff")}</strong> | Email: <strong>${escapeHtml(data.user.email)}</strong></p>
      <button class="btn-primary" onclick="showAssigned()">View Active Assignments</button>
    `;
  } catch (err) {
    document.getElementById("contentArea").innerHTML = `<p style="color:#b91c1c;">${escapeHtml(err.message)}</p>`;
  }
}

function renderSolverStatusBadge(status, display) {
  const cls = status === "RESOLVED"
    ? "badge-resolved"
    : status === "IN_PROGRESS"
      ? "badge-in-progress"
      : status === "ESCALATED"
        ? "badge-escalated"
        : "badge-pending";
  return `<span class="badge ${cls}">${escapeHtml(display || status)}</span>`;
}

async function showAssigned() {
  try {
    const assigned = await apiFetch("/api/complaints/assigned?activeOnly=true");

    if (assigned.length === 0) {
      document.getElementById("contentArea").innerHTML =
        "<h3>Assigned Complaints</h3><p>No active complaints assigned to you.</p>";
      return;
    }

    let html = "<h3>Assigned Active Complaints</h3>";
    assigned.forEach(c => {
      html += `
        <div style="border:1px solid #cbd5e1; padding:12px; margin:12px 0;">
          <p><strong>Complaint #${c.id}</strong> ${renderSolverStatusBadge(c.status, c.statusDisplay)}
             <span class="badge badge-${(c.priority || 'medium').toLowerCase()}">${escapeHtml(c.priority)} Priority</span></p>
          <p><strong>Student:</strong> ${escapeHtml(c.studentName)} (${escapeHtml(c.studentRollNumber || "")} | ${escapeHtml(c.studentPhone || "N/A")})</p>
          <p><strong>Category:</strong> ${escapeHtml(c.category)} | <strong>AI Est. Time:</strong> ${escapeHtml(c.aiEstimatedTime || "N/A")}</p>
          <p><strong>Problem:</strong> ${escapeHtml(c.description)}</p>
          <p><strong>Location:</strong> ${escapeHtml(c.location)} | <strong>Floor:</strong> ${escapeHtml(c.floor || "N/A")} | <strong>Room / Facility:</strong> ${escapeHtml(c.room || "N/A")}</p>

          <label>Progress Remarks</label>
          <input type="text" id="remarks-${c.id}" value="${escapeHtml(c.progressRemarks || "")}" placeholder="Add progress update or inspection notes...">

          <label>Resolution Description (when marking Resolved)</label>
          <input type="text" id="resolution-${c.id}" value="${escapeHtml(c.resolutionDescription || "")}" placeholder="Describe how the issue was fixed...">

          <button class="btn-primary" onclick="updateSolverComplaint(${c.id}, 'IN_PROGRESS')">Accept / Mark In Progress</button>
          <button class="btn-success" onclick="updateSolverComplaint(${c.id}, 'RESOLVED')">Mark Resolved</button>
          <button class="btn-danger" onclick="updateSolverComplaint(${c.id}, 'ESCALATED')">Escalate</button>
          <button class="btn-secondary" onclick="toggleChat(${c.id})">Open Chat</button>

          <div id="chatBox-${c.id}" style="display:none; margin-top:10px;">
            <div id="messages-${c.id}" style="height:150px; overflow-y:auto; border:1px solid #aaa; padding:8px; background:#f8fafc;"></div>
            <input type="text" id="chatInput-${c.id}" placeholder="Type message to student...">
            <button class="btn-primary" onclick="sendSolverMessage(${c.id})">Send</button>
          </div>
        </div>
      `;
    });

    document.getElementById("contentArea").innerHTML = html;
  } catch (err) {
    alert(err.message);
  }
}

async function updateSolverComplaint(id, status) {
  const progressRemarks = document.getElementById(`remarks-${id}`)?.value.trim() || "";
  const resolutionDescription = document.getElementById(`resolution-${id}`)?.value.trim() || "";

  try {
    await apiFetch(`/api/complaints/${id}/solver-status`, {
      method: "PUT",
      body: JSON.stringify({ status, progressRemarks, resolutionDescription })
    });
    await showAssigned();
  } catch (err) {
    alert(err.message);
  }
}

function toggleChat(id) {
  const chatBox = document.getElementById(`chatBox-${id}`);
  if (chatBox.style.display === "none" || chatBox.style.display === "") {
    chatBox.style.display = "block";
    loadMessages(id);
  } else {
    chatBox.style.display = "none";
  }
}

async function loadMessages(id) {
  try {
    const messages = await apiFetch(`/api/complaints/${id}/messages`);
    const messageDiv = document.getElementById(`messages-${id}`);
    if (messages.length === 0) {
      messageDiv.innerHTML = "<p><em>No messages yet.</em></p>";
      return;
    }
    messageDiv.innerHTML = messages.map(m => `
      <p><strong>${escapeHtml(m.senderName)} (${escapeHtml(m.senderRole)}):</strong> ${escapeHtml(m.content)}
      <small style="color:#64748b;">(${formatDateTime(m.createdAt)})</small></p>
    `).join("");
  } catch (err) {
    alert(err.message);
  }
}

async function sendSolverMessage(id) {
  const input = document.getElementById(`chatInput-${id}`);
  const content = input.value.trim();
  if (!content) return;

  try {
    await apiFetch(`/api/complaints/${id}/messages`, {
      method: "POST",
      body: JSON.stringify({ content })
    });
    input.value = "";
    await loadMessages(id);
  } catch (err) {
    alert(err.message);
  }
}

async function showSolverHistory() {
  try {
    const history = await apiFetch("/api/complaints/assigned");
    if (history.length === 0) {
      document.getElementById("contentArea").innerHTML =
        "<h3>Complaint History</h3><p>No complaint assignments found.</p>";
      return;
    }

    let html = "<h3>Assigned Complaint History</h3>";
    history.forEach(c => {
      html += `
        <div style="border:1px solid #cbd5e1; padding:12px; margin:12px 0;">
          <p><strong>Complaint #${c.id}</strong> ${renderSolverStatusBadge(c.status, c.statusDisplay)}</p>
          <p><strong>Student:</strong> ${escapeHtml(c.studentName)} | <strong>Location:</strong> ${escapeHtml(c.location)} (${escapeHtml(c.room || "N/A")})</p>
          <p><strong>Problem:</strong> ${escapeHtml(c.description)}</p>
          <p><strong>Progress Remarks:</strong> ${escapeHtml(c.progressRemarks || "N/A")}</p>
          <p><strong>Resolution:</strong> ${escapeHtml(c.resolutionDescription || "Pending")}</p>
          <p><strong>Created:</strong> ${formatDateTime(c.createdAt)} ${c.resolvedAt ? `| <strong>Resolved:</strong> ${formatDateTime(c.resolvedAt)}` : ""}</p>
        </div>
      `;
    });
    document.getElementById("contentArea").innerHTML = html;
  } catch (err) {
    alert(err.message);
  }
}
