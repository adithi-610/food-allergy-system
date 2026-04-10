const API = {
  students: "/api/students",
  foodAllergens: "/api/queries/food-allergens",
  unsafeFoods: "/api/queries/unsafe-foods",
  safeFoods: "/api/queries/safe-foods"
};

const state = {
  students: []
};

const refs = {
  dbStatus: document.getElementById("dbStatus"),
  studentsBody: document.getElementById("studentsBody"),
  studentForm: document.getElementById("studentForm"),
  studentId: document.getElementById("studentId"),
  name: document.getElementById("name"),
  hostel: document.getElementById("hostel"),
  contact: document.getElementById("contact"),
  cancelEdit: document.getElementById("cancelEdit"),
  refreshStudents: document.getElementById("refreshStudents"),
  foodNameInput: document.getElementById("foodNameInput"),
  unsafeStudentId: document.getElementById("unsafeStudentId"),
  safeStudentId: document.getElementById("safeStudentId"),
  foodAllergensOut: document.getElementById("foodAllergensOut"),
  unsafeOut: document.getElementById("unsafeOut"),
  safeOut: document.getElementById("safeOut"),
  rowTemplate: document.getElementById("rowTemplate")
};

function pad(value, width) {
  const text = String(value ?? "-");
  return text.length >= width ? text : text + " ".repeat(width - text.length);
}

function formatFoodAllergens(rows) {
  if (!Array.isArray(rows) || rows.length === 0) {
    return "No allergens found for this food.";
  }

  const headers = ["Food Name", "Allergen"];
  const foodWidth = Math.max(headers[0].length, ...rows.map((r) => String(r.foodName ?? "-").length));
  const allergenWidth = Math.max(headers[1].length, ...rows.map((r) => String(r.allergenName ?? "-").length));
  const divider = "-".repeat(foodWidth) + "-+-" + "-".repeat(allergenWidth);

  const lines = [
    pad(headers[0], foodWidth) + " | " + pad(headers[1], allergenWidth),
    divider
  ];

  for (const row of rows) {
    lines.push(pad(row.foodName, foodWidth) + " | " + pad(row.allergenName, allergenWidth));
  }

  return lines.join("\n");
}

function formatUnsafeFoods(rows) {
  if (!Array.isArray(rows) || rows.length === 0) {
    return "No unsafe foods found for this student.";
  }

  const headers = ["Student", "Food Name", "Allergen"];
  const studentWidth = Math.max(headers[0].length, ...rows.map((r) => String(r.studentName ?? "-").length));
  const foodWidth = Math.max(headers[1].length, ...rows.map((r) => String(r.foodName ?? "-").length));
  const allergenWidth = Math.max(headers[2].length, ...rows.map((r) => String(r.allergenName ?? "-").length));
  const divider = "-".repeat(studentWidth) + "-+-" + "-".repeat(foodWidth) + "-+-" + "-".repeat(allergenWidth);

  const lines = [
    pad(headers[0], studentWidth) + " | " + pad(headers[1], foodWidth) + " | " + pad(headers[2], allergenWidth),
    divider
  ];

  for (const row of rows) {
    lines.push(
      pad(row.studentName, studentWidth) + " | " + pad(row.foodName, foodWidth) + " | " + pad(row.allergenName, allergenWidth)
    );
  }

  return lines.join("\n");
}

function formatSafeFoods(rows) {
  if (!Array.isArray(rows) || rows.length === 0) {
    return "No safe foods found for this student.";
  }

  const headers = ["Food Name", "Category"];
  const foodWidth = Math.max(headers[0].length, ...rows.map((r) => String(r.foodName ?? "-").length));
  const categoryWidth = Math.max(headers[1].length, ...rows.map((r) => String(r.category ?? "-").length));
  const divider = "-".repeat(foodWidth) + "-+-" + "-".repeat(categoryWidth);

  const lines = [
    pad(headers[0], foodWidth) + " | " + pad(headers[1], categoryWidth),
    divider
  ];

  for (const row of rows) {
    lines.push(pad(row.foodName, foodWidth) + " | " + pad(row.category, categoryWidth));
  }

  return lines.join("\n");
}

function showError(target, message) {
  target.textContent = "Error: " + message;
}

function setDbStatus(ok, message) {
  refs.dbStatus.classList.remove("ok", "bad");
  refs.dbStatus.classList.add(ok ? "ok" : "bad");
  refs.dbStatus.textContent = message;
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, {
    headers: {
      "Content-Type": "application/json"
    },
    ...options
  });

  let payload = null;
  try {
    payload = await response.json();
  } catch (_ignored) {
    payload = null;
  }

  if (!response.ok) {
    const msg = payload && payload.error ? payload.error : response.statusText;
    throw new Error(msg);
  }

  return payload;
}

function clearForm() {
  refs.studentId.value = "";
  refs.name.value = "";
  refs.hostel.value = "";
  refs.contact.value = "";
}

function renderStudents() {
  refs.studentsBody.innerHTML = "";

  if (state.students.length === 0) {
    const row = document.createElement("tr");
    row.innerHTML = "<td colspan=\"5\">No students found.</td>";
    refs.studentsBody.appendChild(row);
    return;
  }

  for (const student of state.students) {
    const row = refs.rowTemplate.content.firstElementChild.cloneNode(true);
    row.querySelector(".sid").textContent = student.studentId;
    row.querySelector(".sname").textContent = student.name;
    row.querySelector(".shostel").textContent = student.hostel;
    row.querySelector(".scontact").textContent = student.contact;

    row.querySelector(".edit-btn").addEventListener("click", () => {
      refs.studentId.value = student.studentId;
      refs.name.value = student.name;
      refs.hostel.value = student.hostel;
      refs.contact.value = student.contact;
      refs.name.focus();
    });

    row.querySelector(".del-btn").addEventListener("click", async () => {
      const ok = window.confirm("Delete student ID " + student.studentId + "?");
      if (!ok) {
        return;
      }
      try {
        await requestJson(API.students + "/" + student.studentId, { method: "DELETE" });
        await loadStudents();
      } catch (err) {
        window.alert(err.message);
      }
    });

    refs.studentsBody.appendChild(row);
  }
}

async function loadStudents() {
  const data = await requestJson(API.students);
  state.students = data;
  renderStudents();
}

async function saveStudent(event) {
  event.preventDefault();

  const payload = {
    name: refs.name.value.trim(),
    hostel: refs.hostel.value.trim(),
    contact: refs.contact.value.trim()
  };

  if (refs.studentId.value) {
    payload.studentId = Number(refs.studentId.value);
    await requestJson(API.students, {
      method: "PUT",
      body: JSON.stringify(payload)
    });
  } else {
    await requestJson(API.students, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  }

  clearForm();
  await loadStudents();
}

async function runFoodAllergens() {
  refs.foodAllergensOut.textContent = "Running...";
  const foodName = refs.foodNameInput.value.trim();
  try {
    const data = await requestJson(API.foodAllergens + "?foodName=" + encodeURIComponent(foodName));
    refs.foodAllergensOut.textContent = formatFoodAllergens(data);
  } catch (err) {
    showError(refs.foodAllergensOut, err.message);
  }
}

async function runUnsafeFoods() {
  refs.unsafeOut.textContent = "Running...";
  const studentId = refs.unsafeStudentId.value.trim();
  try {
    const data = await requestJson(API.unsafeFoods + "?studentId=" + encodeURIComponent(studentId));
    refs.unsafeOut.textContent = formatUnsafeFoods(data);
  } catch (err) {
    showError(refs.unsafeOut, err.message);
  }
}

async function runSafeFoods() {
  refs.safeOut.textContent = "Running...";
  const studentId = refs.safeStudentId.value.trim();
  try {
    const data = await requestJson(API.safeFoods + "?studentId=" + encodeURIComponent(studentId));
    refs.safeOut.textContent = formatSafeFoods(data);
  } catch (err) {
    showError(refs.safeOut, err.message);
  }
}

function setupTabs() {
  const tabs = document.querySelectorAll(".tab-btn");
  const studentsPanel = document.getElementById("studentsPanel");
  const queriesPanel = document.getElementById("queriesPanel");

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      tabs.forEach((t) => t.classList.remove("active"));
      tab.classList.add("active");

      const target = tab.dataset.tab;
      studentsPanel.classList.toggle("active", target === "students");
      queriesPanel.classList.toggle("active", target === "queries");
    });
  });
}

function hookEvents() {
  refs.studentForm.addEventListener("submit", async (event) => {
    try {
      await saveStudent(event);
    } catch (err) {
      window.alert(err.message);
    }
  });

  refs.cancelEdit.addEventListener("click", clearForm);
  refs.refreshStudents.addEventListener("click", async () => {
    try {
      await loadStudents();
    } catch (err) {
      window.alert(err.message);
    }
  });

  document.getElementById("runFoodAllergens").addEventListener("click", runFoodAllergens);
  document.getElementById("runUnsafe").addEventListener("click", runUnsafeFoods);
  document.getElementById("runSafe").addEventListener("click", runSafeFoods);
}

async function init() {
  setupTabs();
  hookEvents();
  try {
    await loadStudents();
    setDbStatus(true, "DB Connected");
  } catch (err) {
    setDbStatus(false, "DB Not Connected");
    refs.studentsBody.innerHTML = "<tr><td colspan=\"5\">" + err.message + "</td></tr>";
  }
}

init();
