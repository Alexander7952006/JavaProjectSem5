"use strict";

const API = "/api/v1";
const ALL_ROLES = ["SUPER_ADMIN", "ADMIN", "TEACHER"];

// Текущая сессия: { token, email, roles: ["ADMIN", ...] } или null
let session = null;
try { session = JSON.parse(localStorage.getItem("session")); } catch (e) { session = null; }

let editingStudentId = null; // null = режим добавления
let editingUserId = null;
let usersCache = [];

// Вспомогательные функции

const $ = (id) => document.getElementById(id);

// Создаёт DOM-элемент
function h(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (key === "class") node.className = value;
    else if (key.startsWith("on")) node.addEventListener(key.slice(2), value);
    else node.setAttribute(key, value);
  }
  node.append(...children.filter((c) => c !== null && c !== undefined && c !== false));
  return node;
}

function hasRole(...roles) {
  return !!session && roles.some((r) => session.roles.includes(r));
}

let messageTimer = null;
function showMessage(text, isError = false) {
  const box = $("message");
  box.textContent = text;
  box.className = isError ? "error" : "";
  box.hidden = false;
  clearTimeout(messageTimer);
  messageTimer = setTimeout(() => { box.hidden = true; }, 5000);
}

function fail(err) {
  if (err.status === 401) return; // уже обработано в api(): выход на экран логина
  showMessage(err.message || String(err), true);
}

class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

function errorText(status, data) {
  if (data && typeof data === "object") {
    if (data.message) return data.message;      // AppError {statusCode, message}
    if (data.error) return data.error;          // ответ JwtFilter {"error": "..."}
  }
  switch (status) {
    case 400: return "Некорректные данные (400)";
    case 403: return "Доступ запрещён (403)";
    case 404: return "Не найдено (404)";
    case 500: return "Ошибка сервера (500)";
    default: return "Ошибка запроса (" + status + ")";
  }
}

// Единая функция запросов к бэкенду
async function api(path, { method = "GET", body, auth = true } = {}) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (auth && session) headers["Authorization"] = "Bearer " + session.token;

  let res;
  try {
    res = await fetch(API + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch (e) {
    throw new ApiError(0, "Не удаётся связаться с сервером. Он запущен?");
  }

  // Тело может быть пустым (DELETE, PUT /users) или не JSON - обрабатываем оба случая.
  const text = await res.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch (e) { data = text; }
  }

  if (!res.ok) {
    if (auth && res.status === 401) {
      logout("Сессия истекла, войдите заново.", true);
      throw new ApiError(401, "Сессия истекла");
    }
    throw new ApiError(res.status, errorText(res.status, data));
  }
  return data;
}

// Вход / выход

function logout(message, isError = false) {
  session = null;
  try { localStorage.removeItem("session"); } catch (e) { /* ignore */ }
  resetStudentForm();
  resetUserForm();
  render();
  if (message) showMessage(message, isError);
}

$("login-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const email = $("login-email").value.trim();
  const password = $("login-password").value;
  try {
    const data = await api("/auth/login", { method: "POST", body: { email, password }, auth: false });
    // Бэкенд возвращает роли вида "ROLE_ADMIN" - убираем префикс
    const roles = (data.roles || []).map((r) => r.replace(/^ROLE_/, ""));
    session = { token: data.token, email, roles };
    try { localStorage.setItem("session", JSON.stringify(session)); } catch (err) { /* ignore */ }
    $("login-password").value = "";
    render();
  } catch (err) {
    if (err.status === 401 || err.status === 403) err.message = "Неверный email или пароль";
    fail(err);
  }
});

$("logout-btn").addEventListener("click", () => logout());

// Отрисовка экрана по роли

function render() {
  const loggedIn = !!session;
  $("login-view").hidden = loggedIn;
  $("app-view").hidden = !loggedIn;
  $("userbar").hidden = !loggedIn;
  if (!loggedIn) return;

  $("who").textContent = session.email + " (" + session.roles.join(", ") + ")";

  const seeStudents = hasRole("ADMIN", "TEACHER");
  const seeUsers = hasRole("SUPER_ADMIN");
  $("students-section").hidden = !seeStudents;
  $("student-form").hidden = !hasRole("ADMIN");
  $("users-section").hidden = !seeUsers;
  $("no-access").hidden = seeStudents || seeUsers;

  if (seeStudents) loadStudents();
  if (seeUsers) loadUsers();
}

// Студенты

async function loadStudents() {
  try {
    const data = await api("/student");
    const list = data.response || [];
    $("students-count").textContent = "(" + (data.totalCount ?? list.length) + ")";
    $("students-empty").hidden = list.length > 0;
    $("student-details").hidden = true;

    const isAdmin = hasRole("ADMIN");
    const rows = list.map((s) =>
      h("tr", {},
        h("td", {}, s.id),
        h("td", {}, s.name),
        h("td", {}, s.surname),
        h("td", { class: "actions" },
          h("button", { type: "button", onclick: () => showStudent(s.id) }, "Подробнее"),
          isAdmin && h("button", { type: "button", onclick: () => editStudent(s.id) }, "Изменить"),
          isAdmin && h("button", { type: "button", class: "danger", onclick: () => deleteStudent(s) }, "Удалить")
        )
      )
    );
    $("students-table").tBodies[0].replaceChildren(...rows);
  } catch (err) {
    fail(err);
  }
}

async function showStudent(id) {
  try {
    const s = await api("/student/" + id);
    const dash = (v) => v || "—";
    const box = $("student-details");
    box.replaceChildren(
      h("h3", {}, "Студент #" + s.id),
      h("dl", {},
        h("dt", {}, "Имя"), h("dd", {}, dash(s.name)),
        h("dt", {}, "Фамилия"), h("dd", {}, dash(s.surname)),
        h("dt", {}, "Телефон"), h("dd", {}, dash(s.phoneNumber)),
        h("dt", {}, "Email"), h("dd", {}, dash(s.email))
      ),
      h("button", { type: "button", class: "secondary", onclick: () => { box.hidden = true; } }, "Закрыть")
    );
    box.hidden = false;
  } catch (err) {
    fail(err);
  }
}

async function editStudent(id) {
  try {
    const s = await api("/student/" + id);
    editingStudentId = s.id;
    $("student-form-title").textContent = "Изменить студента #" + s.id + " (можно менять только телефон и email)";
    $("st-name").value = s.name || "";
    $("st-surname").value = s.surname || "";
    $("st-name").readOnly = true;   // бэкенд не позволяет менять имя и фамилию
    $("st-surname").readOnly = true;
    $("st-phone").value = s.phoneNumber || "";
    $("st-email").value = s.email || "";
    $("student-submit").textContent = "Сохранить";
    $("student-cancel").hidden = false;
    $("student-form").scrollIntoView({ behavior: "smooth", block: "center" });
  } catch (err) {
    fail(err);
  }
}

function resetStudentForm() {
  editingStudentId = null;
  $("student-form").reset();
  $("st-name").readOnly = false;
  $("st-surname").readOnly = false;
  $("student-form-title").textContent = "Добавить студента";
  $("student-submit").textContent = "Добавить";
  $("student-cancel").hidden = true;
}

$("student-cancel").addEventListener("click", resetStudentForm);

$("student-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const phone = $("st-phone").value.trim();
  const email = $("st-email").value.trim();
  try {
    if (editingStudentId === null) {
      // Создание: бэкенд ждёт поле "phone_number" (со знаком подчёркивания)
      await api("/student/save", {
        method: "POST",
        body: {
          name: $("st-name").value.trim(),
          surname: $("st-surname").value.trim(),
          phone_number: phone || null,
          email: email || null,
        },
      });
      showMessage("Студент добавлен");
    } else {
      // Изменение: здесь поле называется "phoneNumber". Пустая строка очищает значение
      await api("/student/" + editingStudentId, {
        method: "PUT",
        body: { phoneNumber: phone, email },
      });
      showMessage("Изменения сохранены");
    }
    resetStudentForm();
    loadStudents();
  } catch (err) {
    fail(err);
  }
});

async function deleteStudent(s) {
  if (!confirm("Удалить студента " + s.name + " " + s.surname + "?")) return;
  try {
    await api("/student/" + s.id, { method: "DELETE" });
    if (editingStudentId === s.id) resetStudentForm();
    showMessage("Студент удалён");
    loadStudents();
  } catch (err) {
    fail(err);
  }
}

// Пользователи (SUPER_ADMIN)

// Чекбоксы ролей рисуем один раз
$("us-roles").replaceChildren(
  ...ALL_ROLES.map((role) =>
    h("label", {}, h("input", { type: "checkbox", name: "role", value: role }), " " + role)
  )
);

function selectedRoles() {
  return [...document.querySelectorAll("#us-roles input:checked")].map((i) => i.value);
}

async function loadUsers() {
  try {
    const data = await api("/users");
    usersCache = data.responses || [];
    $("users-count").textContent = "(" + (data.totalCount ?? usersCache.length) + ")";

    const rows = usersCache.map((u) => {
      const isMe = u.email === session.email;
      return h("tr", {},
        h("td", {}, u.id),
        h("td", {}, u.email),
        h("td", {}, (u.roles || []).join(", ")),
        h("td", { class: "actions" },
          // Себя менять и удалять нельзя - чтобы случайно не потерять доступ.
          isMe && h("span", { class: "hint" }, "это вы"),
          !isMe && h("button", { type: "button", onclick: () => editUser(u) }, "Роли"),
          !isMe && h("button", { type: "button", class: "danger", onclick: () => deleteUser(u) }, "Удалить")
        )
      );
    });
    $("users-table").tBodies[0].replaceChildren(...rows);
  } catch (err) {
    fail(err);
  }
}

function editUser(u) {
  editingUserId = u.id;
  $("user-form-title").textContent = "Изменить роли пользователя #" + u.id;
  $("us-email").value = u.email;
  $("us-email").readOnly = true;
  $("us-password-label").hidden = true;
  $("us-password").required = false;
  document.querySelectorAll("#us-roles input").forEach((i) => { i.checked = (u.roles || []).includes(i.value); });
  $("user-submit").textContent = "Сохранить";
  $("user-cancel").hidden = false;
  $("user-form").scrollIntoView({ behavior: "smooth", block: "center" });
}

function resetUserForm() {
  editingUserId = null;
  $("user-form").reset();
  $("us-email").readOnly = false;
  $("us-password-label").hidden = false;
  $("us-password").required = true;
  $("user-form-title").textContent = "Добавить пользователя";
  $("user-submit").textContent = "Добавить";
  $("user-cancel").hidden = true;
}
resetUserForm();

$("user-cancel").addEventListener("click", resetUserForm);

$("user-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const email = $("us-email").value.trim();
  const roles = selectedRoles();
  if (roles.length === 0) {
    showMessage("Выберите хотя бы одну роль", true);
    return;
  }
  try {
    if (editingUserId === null) {
      // Бэкенд не отдаёт понятную ошибку при дубликате email, поэтому проверяем сами
      if (usersCache.some((u) => u.email.toLowerCase() === email.toLowerCase())) {
        showMessage("Пользователь с таким email уже существует", true);
        return;
      }
      await api("/users/save", {
        method: "POST",
        body: { email, password: $("us-password").value, roles },
      });
      showMessage("Пользователь добавлен");
    } else {
      // Ответ на PUT пустой - api() это учитывает. Пользователь определяется по email
      await api("/users/" + editingUserId, { method: "PUT", body: { email, roles } });
      showMessage("Роли обновлены");
    }
    resetUserForm();
    loadUsers();
  } catch (err) {
    fail(err);
  }
});

async function deleteUser(u) {
  if (!confirm("Удалить пользователя " + u.email + "?")) return;
  try {
    await api("/users/" + u.id, { method: "DELETE" });
    if (editingUserId === u.id) resetUserForm();
    showMessage("Пользователь удалён");
    loadUsers();
  } catch (err) {
    fail(err);
  }
}

// Старт
render();
