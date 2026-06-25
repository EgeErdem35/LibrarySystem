const state = {
  token: localStorage.getItem("library.token") || "",
  user: JSON.parse(localStorage.getItem("library.user") || "null"),
  books: [],
  authors: [],
  adminLoans: [],
  myLoans: [],
  loanFilter: "all"
};

const nodes = {
  toast: document.querySelector("#toast"),
  loginForm: document.querySelector("#login-form"),
  registerForm: document.querySelector("#register-form"),
  registerStatus: document.querySelector("#register-status"),
  logoutButton: document.querySelector("#logout-button"),
  sessionCard: document.querySelector("#session-card"),
  sessionRole: document.querySelector("#session-role"),
  sessionName: document.querySelector("#session-name"),
  sessionEmail: document.querySelector("#session-email"),
  bookGrid: document.querySelector("#book-grid"),
  bookSearch: document.querySelector("#book-search"),
  refreshButton: document.querySelector("#refresh-button"),
  authorForm: document.querySelector("#author-form"),
  bookForm: document.querySelector("#book-form"),
  authorSelect: document.querySelector("#author-select"),
  myLoans: document.querySelector("#my-loans"),
  adminLoans: document.querySelector("#admin-loans"),
  roleNote: document.querySelector("#role-note"),
  metricBooks: document.querySelector("#metric-books"),
  metricAuthors: document.querySelector("#metric-authors"),
  metricAvailable: document.querySelector("#metric-available"),
  metricLoans: document.querySelector("#metric-loans")
};

const accents = ["#d74f3f", "#0c8f8f", "#f1b84b", "#6d5dfc", "#3a8f5a"];

document.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  revealOnLoad();
  refreshAll();
  renderSession();
});

function bindEvents() {
  document.querySelectorAll("[data-scroll]").forEach((button) => {
    button.addEventListener("click", () => {
      document.querySelector(button.dataset.scroll)?.scrollIntoView({ behavior: "smooth", block: "start" });
    });
  });

  nodes.loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = formToObject(event.currentTarget);
    const response = await api("/api/auth/login", {
      method: "POST",
      body: payload,
      auth: false
    });

    state.token = response.token;
    state.user = {
      userId: response.userId,
      name: response.name,
      email: response.email,
      role: response.role
    };

    localStorage.setItem("library.token", state.token);
    localStorage.setItem("library.user", JSON.stringify(state.user));
    renderSession();
    await refreshAll();
    showToast("Giris basarili. Rol: " + state.user.role);
  });

  nodes.registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const payload = formToObject(form);

    setRegisterStatus("");

    try {
      await api("/api/auth/register", {
        method: "POST",
        body: payload,
        auth: false
      });

      form.reset();
      setRegisterStatus(`User (${payload.name}) created. You can now log in.`);
      showToast(`User (${payload.name}) created.`);
    } catch (error) {
      setRegisterStatus(error.message, true);
    }
  });

  nodes.logoutButton.addEventListener("click", () => {
    state.token = "";
    state.user = null;
    state.myLoans = [];
    state.adminLoans = [];
    localStorage.removeItem("library.token");
    localStorage.removeItem("library.user");
    renderSession();
    renderBooks();
    renderLoans();
    showToast("Oturum kapatildi.");
  });

  nodes.bookSearch.addEventListener("input", renderBooks);
  nodes.refreshButton.addEventListener("click", refreshAll);

  nodes.authorForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    await api("/api/authors", {
      method: "POST",
      body: formToObject(event.currentTarget)
    });
    event.currentTarget.reset();
    await refreshAll();
    showToast("Yazar kaydedildi.");
  });

  nodes.bookForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = formToObject(event.currentTarget);
    payload.publicationYear = Number(payload.publicationYear);
    payload.pageCount = Number(payload.pageCount);
    payload.authorId = Number(payload.authorId);
    payload.available = true;

    await api("/api/books", {
      method: "POST",
      body: payload
    });
    event.currentTarget.reset();
    await refreshAll();
    showToast("Kitap kaydedildi.");
  });

  document.querySelectorAll("[data-loan-filter]").forEach((button) => {
    button.addEventListener("click", async () => {
      state.loanFilter = button.dataset.loanFilter;
      document.querySelectorAll("[data-loan-filter]").forEach((item) => item.classList.remove("active"));
      button.classList.add("active");
      await loadAdminLoans();
      renderLoans();
    });
  });
}

async function refreshAll() {
  await Promise.all([loadAuthors(), loadBooks()]);

  if (state.user?.role === "ADMIN") {
    await loadAdminLoans();
  }

  if (state.user?.role === "USER") {
    await loadMyLoans();
  }

  renderAuthors();
  renderBooks();
  renderLoans();
  renderMetrics();
}

async function loadBooks() {
  state.books = await api("/api/books", { auth: false });
}

async function loadAuthors() {
  state.authors = await api("/api/authors", { auth: false });
}

async function loadMyLoans() {
  state.myLoans = await api("/api/users/me/loans");
}

async function loadAdminLoans() {
  const suffix = state.loanFilter === "all" ? "" : "/" + state.loanFilter;
  state.adminLoans = await api("/api/admin/loans" + suffix);
}

async function api(path, options = {}) {
  const headers = {
    "Content-Type": "application/json"
  };

  if (options.auth !== false && state.token) {
    headers.Authorization = "Bearer " + state.token;
  }

  const response = await fetch(path, {
    method: options.method || "GET",
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined
  });

  const envelope = await response.json().catch(() => ({
    success: false,
    message: "Beklenmeyen cevap alindi.",
    data: null
  }));

  if (!response.ok || envelope.success === false) {
    const message = envelope.message || "Istek basarisiz.";
    showToast(message, true);
    throw new Error(message);
  }

  return envelope.data;
}

function renderSession() {
  const signedIn = Boolean(state.token && state.user);
  nodes.sessionCard.classList.toggle("hidden", !signedIn);
  nodes.loginForm.classList.toggle("hidden", signedIn);
  nodes.roleNote.classList.toggle("hidden", signedIn);

  if (signedIn) {
    nodes.sessionRole.textContent = state.user.role;
    nodes.sessionName.textContent = state.user.name;
    nodes.sessionEmail.textContent = state.user.email;
  }

  document.querySelectorAll(".admin-only").forEach((node) => {
    node.classList.toggle("hidden", state.user?.role !== "ADMIN");
  });

  document.querySelectorAll(".user-only").forEach((node) => {
    node.classList.toggle("hidden", state.user?.role !== "USER");
  });
}

function renderAuthors() {
  if (!state.authors.length) {
    nodes.authorSelect.innerHTML = "<option value=\"\">Once yazar ekle</option>";
    return;
  }

  nodes.authorSelect.innerHTML = state.authors
    .map((author) => {
      const name = [author.firstName, author.lastName].filter(Boolean).join(" ");
      return `<option value="${escapeHtml(author.id)}">${escapeHtml(name)}</option>`;
    })
    .join("");
}

function renderBooks() {
  const query = nodes.bookSearch.value.trim().toLowerCase();
  const filtered = state.books.filter((book) => {
    const authorName = book.author ? `${book.author.firstName} ${book.author.lastName}` : "";
    return [book.title, book.category, authorName].join(" ").toLowerCase().includes(query);
  });

  if (!filtered.length) {
    nodes.bookGrid.innerHTML = "<div class=\"empty-state\">Katalogda gosterilecek kitap yok.</div>";
    renderMetrics();
    return;
  }

  nodes.bookGrid.innerHTML = filtered
    .map((book, index) => {
      const authorName = book.author ? `${book.author.firstName} ${book.author.lastName}` : "Yazar yok";
      const availabilityClass = book.available ? "available" : "unavailable";
      const availabilityText = book.available ? "Musait" : "Oduncte";
      const canUserAct = state.user?.role === "USER";
      const action = book.available
        ? `<button class="primary-action" type="button" data-borrow="${book.id}" ${canUserAct ? "" : "disabled"}>Odunc al</button>`
        : `<button class="ghost-action" type="button" data-return="${book.id}" ${canUserAct ? "" : "disabled"}>Iade et</button>`;

      return `
        <article class="book-card" style="--book-accent: ${accents[index % accents.length]}">
          <div class="book-top">
            <span class="status-chip">${escapeHtml(book.category)}</span>
            <span class="availability ${availabilityClass}">${availabilityText}</span>
          </div>
          <div>
            <h3>${escapeHtml(book.title)}</h3>
            <div class="book-meta">
              <span><strong>${escapeHtml(authorName)}</strong></span>
              <span>${escapeHtml(book.publicationYear)} yilinda yayinlandi</span>
              <span>${escapeHtml(book.pageCount)} sayfa</span>
            </div>
          </div>
          <div class="card-actions">
            ${action}
          </div>
        </article>
      `;
    })
    .join("");

  nodes.bookGrid.querySelectorAll("[data-borrow]").forEach((button) => {
    button.addEventListener("click", () => borrowBook(button.dataset.borrow));
  });

  nodes.bookGrid.querySelectorAll("[data-return]").forEach((button) => {
    button.addEventListener("click", () => returnBook(button.dataset.return));
  });

  renderMetrics();
}

async function borrowBook(bookId) {
  await api(`/api/books/${bookId}/borrow`, { method: "POST" });
  await refreshAll();
  showToast("Kitap odunc alindi.");
}

async function returnBook(bookId) {
  await api(`/api/books/${bookId}/return`, { method: "POST" });
  await refreshAll();
  showToast("Kitap iade edildi.");
}

function renderLoans() {
  renderSession();
  nodes.myLoans.innerHTML = renderLoanRows(state.myLoans, "User loan kaydi yok.");
  nodes.adminLoans.innerHTML = renderLoanRows(state.adminLoans, "Loan kaydi yok.");
  renderMetrics();
}

function renderLoanRows(loans, emptyMessage) {
  if (!loans.length) {
    return `<div class="empty-state">${emptyMessage}</div>`;
  }

  return loans
    .map((loan) => {
      const status = String(loan.status || "").toLowerCase();
      const user = loan.user ? loan.user.email : "-";
      const title = loan.book ? loan.book.title : "-";
      return `
        <article class="loan-row">
          <div>
            <strong>${escapeHtml(title)}</strong>
            <small>${escapeHtml(user)}</small>
          </div>
          <div class="loan-meta">
            <span class="status-chip ${status}">${escapeHtml(loan.status)}</span>
            <small>${formatDate(loan.borrowedAt)}</small>
          </div>
        </article>
      `;
    })
    .join("");
}

function renderMetrics() {
  nodes.metricBooks.textContent = state.books.length;
  nodes.metricAuthors.textContent = state.authors.length;
  nodes.metricAvailable.textContent = state.books.filter((book) => book.available).length;
  nodes.metricLoans.textContent = state.user?.role === "ADMIN" ? state.adminLoans.length : state.myLoans.length;
}

function formToObject(form) {
  return Object.fromEntries(new FormData(form).entries());
}

function showToast(message, isError = false) {
  nodes.toast.textContent = message;
  nodes.toast.classList.toggle("error", isError);
  nodes.toast.classList.add("show");
  window.clearTimeout(showToast.timeout);
  showToast.timeout = window.setTimeout(() => {
    nodes.toast.classList.remove("show");
  }, 3300);
}

function setRegisterStatus(message, isError = false) {
  nodes.registerStatus.textContent = message;
  nodes.registerStatus.classList.toggle("error", isError);
}

function formatDate(value) {
  if (!value) {
    return "-";
  }

  return new Intl.DateTimeFormat("tr-TR", {
    day: "2-digit",
    month: "short",
    year: "numeric"
  }).format(new Date(value));
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll("\"", "&quot;")
    .replaceAll("'", "&#039;");
}

function revealOnLoad() {
  const revealNodes = document.querySelectorAll(".reveal");

  if (!("IntersectionObserver" in window)) {
    revealNodes.forEach((node) => node.classList.add("visible"));
    return;
  }

  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add("visible");
        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.12 });

  revealNodes.forEach((node) => observer.observe(node));
}
