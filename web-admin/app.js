import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signOut,
  onAuthStateChanged
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import {
  getFirestore,
  collection,
  doc,
  getDoc,
  getDocs,
  setDoc,
  addDoc,
  updateDoc,
  deleteDoc,
  query,
  orderBy,
  limit,
  serverTimestamp
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

// Firebase project credentials synchronized with app/google-services.json & firebase_applet_config.xml
const firebaseConfig = {
  apiKey: "AIzaSyBh-WYnJNBbZgY0J-Trmxzo8K-ejTxr7oc",
  authDomain: "gen-lang-client-0098001696.firebaseapp.com",
  projectId: "gen-lang-client-0098001696",
  storageBucket: "gen-lang-client-0098001696.firebasestorage.app",
  messagingSenderId: "998775495009",
  appId: "1:998775495009:android:760a37944d3c6f39d5cd20"
};

const DATABASE_ID = "ai-studio-android-rjcoachi-da9704bc-361e-4e1c-830a-5225d995f105";
const BOOTSTRAP_ADMIN_EMAIL = "balandj143@gmail.com";

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app, DATABASE_ID);
const googleProvider = new GoogleAuthProvider();

let currentUser = null;
let isAdmin = false;
let currentLang = "en";

const statusBanner = document.getElementById("statusBanner");
const authActionBtn = document.getElementById("authActionBtn");
const toggleLangBtn = document.getElementById("toggleLangBtn");
const adminIdentityBadge = document.getElementById("adminIdentityBadge");

function showBanner(msg, type = "info") {
  statusBanner.textContent = msg;
  statusBanner.className = `banner ${type}`;
  statusBanner.classList.remove("hidden");
  setTimeout(() => statusBanner.classList.add("hidden"), 5000);
}

// Navigation tabs
document.querySelectorAll(".nav-item").forEach((btn) => {
  btn.addEventListener("click", () => {
    const tab = btn.dataset.tab;
    if (btn.classList.contains("admin-only") && !isAdmin) {
      showBanner("Please sign in with an authorized Admin Google account first.", "error");
      return;
    }
    document.querySelectorAll(".nav-item").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(`tab-${tab}`)?.classList.add("active");
  });
});

toggleLangBtn.addEventListener("click", () => {
  currentLang = currentLang === "en" ? "hi" : "en";
  toggleLangBtn.textContent = currentLang === "en" ? "हिंदी / EN" : "EN / हिंदी";
  showBanner(currentLang === "hi" ? "हिंदी मोड सक्रिय" : "English mode active", "info");
});

authActionBtn.addEventListener("click", async () => {
  try {
    if (currentUser) {
      await signOut(auth);
      showBanner("Signed out successfully.", "info");
    } else {
      await signInWithPopup(auth, googleProvider);
    }
  } catch (err) {
    showBanner(`Auth error: ${err.message}`, "error");
  }
});

document.getElementById("copyApkLinkBtn")?.addEventListener("click", async () => {
  const url = document.getElementById("pubDownloadBtn")?.getAttribute("href") || window.location.href;
  const fullUrl = new URL(url, window.location.href).href;
  try {
    await navigator.clipboard.writeText(fullUrl);
    showBanner(`Copied APK download link: ${fullUrl}`, "success");
  } catch {
    showBanner(`APK URL: ${fullUrl}`, "info");
  }
});

async function checkAdminStatus(user) {
  if (!user) return false;
  if (user.email === BOOTSTRAP_ADMIN_EMAIL && user.emailVerified) return true;
  try {
    const adminSnap = await getDoc(doc(db, "admins", user.uid));
    return adminSnap.exists();
  } catch {
    return false;
  }
}

onAuthStateChanged(auth, async (user) => {
  currentUser = user;
  isAdmin = await checkAdminStatus(user);

  document.querySelectorAll(".admin-only").forEach((el) => {
    el.classList.toggle("locked", !isAdmin);
  });

  if (user) {
    authActionBtn.textContent = isAdmin ? `Sign Out (${user.displayName || user.email})` : "Sign Out";
    adminIdentityBadge.textContent = isAdmin
      ? `Authorized Admin: ${user.email}`
      : `Signed in (${user.email}) — Not an Admin`;
    await loadPublicReleases();
    if (isAdmin) {
      await loadAllAdminData();
    } else {
      showBanner("Signed in account does not have Admin permissions.", "error");
    }
  } else {
    authActionBtn.textContent = "Admin Sign In (Google)";
    adminIdentityBadge.textContent = "Not Signed In";
    await loadPublicReleases();
  }
});

async function loadPublicReleases() {
  const historyBox = document.getElementById("publicReleaseHistory");
  if (!currentUser) {
    historyBox.innerHTML = `<div class="muted">Sign in to sync live cloud release history from Firestore, or tap Download Android APK above.</div>`;
    return;
  }
  try {
    const snap = await getDocs(query(collection(db, "app_releases"), orderBy("versionCode", "desc"), limit(10)));
    const releases = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    if (releases.length > 0) {
      const latest = releases.find((r) => r.latest) || releases[0];
      document.getElementById("pubVersion").textContent = `v${latest.versionName}`;
      document.getElementById("pubSize").textContent = latest.fileSizeLabel;
      document.getElementById("pubDate").textContent = latest.releaseDate;
      document.getElementById("pubWhatsNew").textContent = latest.whatsNew;
      if (latest.downloadUrl) {
        document.getElementById("pubDownloadBtn").setAttribute("href", latest.downloadUrl);
      }
      historyBox.innerHTML = releases
        .map(
          (r) => `
        <div class="row-card">
          <div>
            <strong>v${r.versionName} (Code ${r.versionCode}) • ${r.buildType}</strong>
            <div class="muted">${r.releaseDate} • ${r.fileSizeLabel} — ${r.whatsNew}</div>
          </div>
          <a href="${r.downloadUrl}" target="_blank" rel="noopener" class="btn btn-blue">Download</a>
        </div>`
        )
        .join("");
    }
  } catch (err) {
    historyBox.innerHTML = `<div class="muted">Release sync note: ${err.message}</div>`;
  }
}

async function loadAllAdminData() {
  try {
    const [
      seriesSnap,
      qSnap,
      matSnap,
      jobSnap,
      stuSnap,
      attSnap,
      enqSnap,
      paySnap,
      relSnap,
      roleSnap
    ] = await Promise.all([
      getDocs(collection(db, "test_series")),
      getDocs(collection(db, "questions")),
      getDocs(collection(db, "study_materials")),
      getDocs(collection(db, "job_alerts")),
      getDocs(collection(db, "users")),
      getDocs(query(collection(db, "test_attempts"), orderBy("createdAt", "desc"), limit(50))),
      getDocs(query(collection(db, "enquiries"), orderBy("createdAt", "desc"), limit(50))),
      getDocs(query(collection(db, "payments"), orderBy("createdAt", "desc"), limit(50))),
      getDocs(query(collection(db, "app_releases"), orderBy("versionCode", "desc"))),
      getDocs(collection(db, "admins"))
    ]);

    const series = seriesSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const questions = qSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const materials = matSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const jobs = jobSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const students = stuSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const attempts = attSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const enquiries = enqSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const payments = paySnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const releases = relSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const roles = roleSnap.docs.map((d) => ({ id: d.id, ...d.data() }));

    // Stats
    document.getElementById("statStudents").textContent = students.length;
    document.getElementById("statSeries").textContent = series.length;
    document.getElementById("statQuestions").textContent = questions.length;
    document.getElementById("statAttempts").textContent = attempts.length;
    document.getElementById("statEnquiries").textContent = enquiries.length;
    const rev = payments.reduce((acc, p) => acc + (p.amountInr || 0), 0);
    document.getElementById("statRevenue").textContent = `₹${rev}`;

    // Populate Question series dropdown
    const qSelect = document.getElementById("qSeriesId");
    qSelect.innerHTML = series.map((s) => `<option value="${s.id}">${s.title} (${s.examTag})</option>`).join("");

    // Render lists
    renderSeries(series);
    renderQuestions(questions);
    renderMaterials(materials);
    renderJobs(jobs);
    renderStudents(students, attempts);
    renderEnquiries(enquiries, payments);
    renderReleases(releases);
    renderRoles(roles);
  } catch (err) {
    showBanner(`Error loading admin data: ${err.message}`, "error");
  }
}

function renderSeries(items) {
  document.getElementById("seriesList").innerHTML = items
    .map(
      (s) => `
    <div class="row-card">
      <div>
        <strong>${s.title} / ${s.titleHi}</strong>
        <div class="muted">${s.category} • ${s.examTag} • ${s.durationMinutes} min • ${s.paidSeries ? `₹${s.priceInr}` : "FREE"}</div>
      </div>
      <button class="btn btn-danger" onclick="window.__rjDelete('test_series','${s.id}')">Delete</button>
    </div>`
    )
    .join("");
}

function renderQuestions(items) {
  document.getElementById("questionsList").innerHTML = items
    .slice(0, 40)
    .map(
      (q) => `
    <div class="row-card">
      <div>
        <strong>${q.questionText}</strong>
        <div class="muted">${q.subject} • ${q.chapter} • Series: ${q.seriesId}</div>
      </div>
      <button class="btn btn-danger" onclick="window.__rjDelete('questions','${q.id}')">Delete</button>
    </div>`
    )
    .join("");
}

function renderMaterials(items) {
  document.getElementById("materialsList").innerHTML = items
    .map(
      (m) => `
    <div class="row-card">
      <div>
        <strong>${m.title}</strong>
        <div class="muted">${m.materialType} • ${m.examTag} • ${m.subject}</div>
      </div>
      <button class="btn btn-danger" onclick="window.__rjDelete('study_materials','${m.id}')">Delete</button>
    </div>`
    )
    .join("");
}

function renderJobs(items) {
  document.getElementById("jobsList").innerHTML = items
    .map(
      (j) => `
    <div class="row-card">
      <div>
        <strong>${j.title}</strong>
        <div class="muted">${j.alertType} • ${j.organization} • Last Date: ${j.lastDate}</div>
      </div>
      <button class="btn btn-danger" onclick="window.__rjDelete('job_alerts','${j.id}')">Delete</button>
    </div>`
    )
    .join("");
}

function renderStudents(students, attempts) {
  document.getElementById("studentsList").innerHTML = students
    .map(
      (u) => `
    <div class="row-card">
      <div>
        <strong>${u.displayName}</strong>
        <div class="muted">${u.email || ""} • ${u.phone || ""} • Target: ${u.targetExam || ""}</div>
      </div>
      <span class="badge-blue">${u.testsTaken || 0} tests • ${Number(u.totalScore || 0).toFixed(1)} pts</span>
    </div>`
    )
    .join("");

  document.getElementById("attemptsList").innerHTML = attempts
    .map(
      (a) => `
    <div class="row-card">
      <div>
        <strong>${a.studentName} — ${a.seriesTitle}</strong>
        <div class="muted">Correct: ${a.correctCount} | Wrong: ${a.wrongCount} | Marks: ${Number(a.totalMarks).toFixed(2)}</div>
      </div>
      <span class="badge-orange">${Number(a.percentage).toFixed(1)}%</span>
    </div>`
    )
    .join("");
}

function renderEnquiries(enquiries, payments) {
  document.getElementById("enquiriesList").innerHTML = enquiries
    .map(
      (e) => `
    <div class="row-card">
      <div>
        <strong>${e.studentName} (${e.mobile})</strong>
        <div class="muted">${e.examPreference} • ${e.qualification} • ${e.message || ""}</div>
      </div>
      <div style="display:flex;gap:6px;align-items:center;">
        <span class="badge-blue">${e.status}</span>
        <button class="btn btn-blue" onclick="window.__rjMarkEnquiry('${e.id}','CONTACTED')">Mark Contacted</button>
        <button class="btn btn-orange" onclick="window.__rjMarkEnquiry('${e.id}','ADMITTED')">Admit</button>
      </div>
    </div>`
    )
    .join("");

  document.getElementById("paymentsList").innerHTML = payments
    .map(
      (p) => `
    <div class="row-card">
      <div>
        <strong>${p.studentName} — ${p.seriesTitle}</strong>
        <div class="muted">${p.paymentMethod} • Ref: ${p.transactionRef}</div>
      </div>
      <span class="badge-orange">₹${p.amountInr} (${p.status})</span>
    </div>`
    )
    .join("");
}

function renderReleases(releases) {
  document.getElementById("adminReleasesList").innerHTML = releases
    .map(
      (r) => `
    <div class="row-card">
      <div>
        <strong>v${r.versionName} (Code ${r.versionCode}) • ${r.buildType} ${r.latest ? "⭐ LATEST" : ""}</strong>
        <div class="muted">${r.releaseDate} • ${r.fileSizeLabel} — ${r.whatsNew}</div>
      </div>
      <div style="display:flex;gap:8px;">
        <a href="${r.downloadUrl}" target="_blank" rel="noopener" class="btn btn-blue">Download</a>
        <button class="btn btn-danger" onclick="window.__rjDelete('app_releases','${r.id}')">Delete</button>
      </div>
    </div>`
    )
    .join("");
}

function renderRoles(roles) {
  document.getElementById("rolesList").innerHTML = roles
    .map(
      (r) => `
    <div class="row-card">
      <div>
        <strong>${r.name} (${r.email})</strong>
        <div class="muted">UID: ${r.uid} • Role: ${r.role}</div>
      </div>
      <button class="btn btn-danger" onclick="window.__rjDelete('admins','${r.id}')">Revoke</button>
    </div>`
    )
    .join("");
}

window.__rjDelete = async (col, id) => {
  try {
    await deleteDoc(doc(db, col, id));
    showBanner(`Deleted record from ${col}.`, "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(`Delete error: ${err.message}`, "error");
  }
};

window.__rjMarkEnquiry = async (id, status) => {
  try {
    await updateDoc(doc(db, "enquiries", id), {
      status,
      adminNote: `Updated via Web Admin (${status})`,
      updatedAt: serverTimestamp()
    });
    showBanner(`Enquiry updated to ${status}.`, "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(`Update error: ${err.message}`, "error");
  }
};

// Forms
document.getElementById("seriesForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const paid = document.getElementById("sPaid").checked;
    await addDoc(collection(db, "test_series"), {
      title: document.getElementById("sTitle").value.trim(),
      titleHi: document.getElementById("sTitleHi").value.trim(),
      category: document.getElementById("sCategory").value,
      examTag: document.getElementById("sExamTag").value.trim(),
      description: "",
      descriptionHi: "",
      priceInr: Number(document.getElementById("sPrice").value || 0),
      durationMinutes: Number(document.getElementById("sDuration").value || 60),
      marksPerQuestion: 1.0,
      negativeMarking: Number(document.getElementById("sNegMark").value || 0.25),
      questionCount: 0,
      paidSeries: paid,
      published: true,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Test series published!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("questionForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const opts = [
      document.getElementById("qOpt0").value.trim(),
      document.getElementById("qOpt1").value.trim(),
      document.getElementById("qOpt2").value.trim(),
      document.getElementById("qOpt3").value.trim()
    ];
    await addDoc(collection(db, "questions"), {
      seriesId: document.getElementById("qSeriesId").value,
      subject: document.getElementById("qSubject").value.trim(),
      chapter: document.getElementById("qChapter").value.trim(),
      questionText: document.getElementById("qText").value.trim(),
      questionTextHi: document.getElementById("qTextHi").value.trim(),
      options: opts,
      optionsHi: opts,
      correctIndex: Number(document.getElementById("qCorrect").value),
      explanation: document.getElementById("qExp").value.trim(),
      explanationHi: document.getElementById("qExpHi").value.trim(),
      difficulty: document.getElementById("qDifficulty").value,
      active: true,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Question added to bank!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("materialForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await addDoc(collection(db, "study_materials"), {
      title: document.getElementById("mTitle").value.trim(),
      titleHi: document.getElementById("mTitleHi").value.trim(),
      materialType: document.getElementById("mType").value,
      examTag: document.getElementById("mExamTag").value.trim(),
      subject: document.getElementById("mSubject").value.trim(),
      year: "2026",
      description: "",
      pdfUrl: document.getElementById("mPdfUrl").value.trim(),
      fileSizeLabel: document.getElementById("mSize").value.trim(),
      published: true,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Study material published!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("jobForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await addDoc(collection(db, "job_alerts"), {
      title: document.getElementById("jTitle").value.trim(),
      titleHi: document.getElementById("jTitleHi").value.trim(),
      organization: document.getElementById("jOrg").value.trim(),
      alertType: document.getElementById("jType").value,
      examTag: document.getElementById("jExamTag").value.trim(),
      totalPosts: "",
      startDate: "",
      lastDate: document.getElementById("jLastDate").value.trim(),
      eligibility: document.getElementById("jEligibility").value.trim(),
      ageLimit: document.getElementById("jAge").value.trim(),
      applicationFee: document.getElementById("jFee").value.trim(),
      notificationPdfUrl: document.getElementById("jPdfUrl").value.trim(),
      applyUrl: document.getElementById("jApplyUrl").value.trim(),
      published: true,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Job alert published!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("notifForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await addDoc(collection(db, "notifications"), {
      title: document.getElementById("nTitle").value.trim(),
      titleHi: document.getElementById("nTitleHi").value.trim(),
      body: document.getElementById("nBody").value.trim(),
      bodyHi: document.getElementById("nBodyHi").value.trim(),
      category: document.getElementById("nCategory").value,
      published: true,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Broadcast notification sent!", "success");
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("releaseForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await addDoc(collection(db, "app_releases"), {
      versionName: document.getElementById("rVersionName").value.trim(),
      versionCode: Number(document.getElementById("rVersionCode").value),
      buildType: document.getElementById("rBuildType").value,
      fileSizeLabel: document.getElementById("rSizeLabel").value.trim(),
      fileSizeBytes: Number(document.getElementById("rSizeBytes").value || 0),
      releaseDate: document.getElementById("rDate").value.trim(),
      whatsNew: document.getElementById("rWhatsNew").value.trim(),
      whatsNewHi: document.getElementById("rWhatsNewHi").value.trim(),
      downloadUrl: document.getElementById("rDownloadUrl").value.trim(),
      sha256: "",
      published: true,
      latest: document.getElementById("rLatest").checked,
      createdBy: currentUser.uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("APK release metadata published!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});

document.getElementById("roleForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const uid = document.getElementById("roleUid").value.trim();
    await setDoc(doc(db, "admins", uid), {
      uid,
      email: document.getElementById("roleEmail").value.trim(),
      name: document.getElementById("roleName").value.trim(),
      role: document.getElementById("roleType").value,
      addedBy: currentUser.uid,
      createdAt: serverTimestamp()
    });
    e.target.reset();
    showBanner("Admin role granted!", "success");
    await loadAllAdminData();
  } catch (err) {
    showBanner(err.message, "error");
  }
});
