/* JMHSS Unified Web Portal Engine — Supports strictly isolated REAL and DEMO modes */
(function () {
  const MODE = window.JMHSS_PORTAL_MODE === 'DEMO' ? 'DEMO' : 'REAL';
  const IS_DEMO = MODE === 'DEMO';
  const STORAGE_KEY = IS_DEMO ? 'jmhss_demo_portal_v1' : 'jmhss_real_portal_v1';
  const BACKUP_KEY = IS_DEMO ? 'jmhss_demo_backup_v1' : 'jmhss_real_backup_v1';

  const TIRUPPUR_STOPS = {
    'JMHSS Campus': [11.0545, 77.3482],
    'Arulpuram': [11.0592, 77.3418],
    'Palladam Road': [11.0734, 77.3396],
    'Veerapandi': [11.0642, 77.3358],
    'Avinashi Road': [11.1130, 77.3318],
    'Kangayam Road': [11.0972, 77.3724],
    'Mangalam Road': [11.1065, 77.3198],
    'Tiruppur Bus Stand': [11.1085, 77.3411],
    'PN Road': [11.1246, 77.3402],
    'Dharapuram Road': [11.0762, 77.3595]
  };

  const LANG_STRINGS = {
    en: { title: 'Jayanthi Matric Hr. Sec. School', motto: 'Duty · Discipline · Dignity', signIn: 'Sign In', register: 'New Registration', dashboard: 'Dashboard', settings: 'Backup & Settings' },
    ta: { title: 'ஜெயந்தி மெட்ரிக் மேல்நிலைப் பள்ளி', motto: 'கடமை · ஒழுக்கம் · கண்ணியம்', signIn: 'உள்நுழைக', register: 'புதிய பதிவு', dashboard: 'முகப்பு', settings: 'காப்பு & அமைப்புகள்' },
    hi: { title: 'जयंती मैट्रिक हायर सेकेंडरी स्कूल', motto: 'कर्तव्य · अनुशासन · गरिमा', signIn: 'साइन इन', register: 'नया पंजीकरण', dashboard: 'डैशबोर्ड', settings: 'बैकअप और सेटिंग्स' },
    te: { title: 'జయంతి మెట్రిక్ హయ్యర్ సెకండరీ స్కూల్', motto: 'విధి · క్రమశిక్షణ · గౌరవం', signIn: 'సైన్ ఇన్', register: 'కొత్త నమోదు', dashboard: 'డ్యాష్‌బోర్డ్', settings: 'బ్యాకప్ & సెట్టింగ్స్' },
    kn: { title: 'ಜಯಂತಿ ಮೆಟ್ರಿಕ್ ಹೈಯರ್ ಸೆಕೆಂಡರಿ ಶಾಲೆ', motto: 'ಕರ್ತವ್ಯ · ಶಿಸ್ತು · ಗೌರವ', signIn: 'ಸೈನ್ ಇನ್', register: 'ಹೊಸ ನೋಂದಣಿ', dashboard: 'ಡ್ಯಾಶ್‌ಬೋರ್ಡ್', settings: 'ಬ್ಯಾಕಪ್ ಮತ್ತು ಸೆಟ್ಟಿಂಗ್ಸ್' },
    ml: { title: 'ജയന്തി മെട്രിക് ഹയർ സെക്കൻഡറി സ്കൂൾ', motto: 'കടമ · അച്ചടക്കം · അന്തസ്സ്', signIn: 'സൈൻ ഇൻ', register: 'പുതിയ രജിസ്ട്രേഷൻ', dashboard: 'ഡാഷ്ബോർഡ്', settings: 'ബാക്കപ്പ് & ക്രമീകരണങ്ങൾ' }
  };

  const CLASSES_LIST = ['Pre-KG', 'LKG', 'UKG', '1-A', '1-B', '2-A', '2-B', '3-A', '3-B', '4-A', '4-B', '5-A', '5-B', '6-A', '6-B', '7-A', '7-B', '8-A', '8-B', '9-A', '9-B', '10-A', '10-B', '11-A', '11-B', '12-A', '12-B'];

  function createEmptyState() {
    return {
      mode: MODE,
      language: 'en',
      currentUserId: null,
      activePersona: 'STAFF',
      activeTab: 'overview',
      selectedChildIdx: 0,
      authTab: 'login',
      dismissedEmergencyId: null,
      users: [],
      students: [],
      vans: [],
      attendance: [],
      marks: [],
      leaves: [],
      homework: [],
      notices: [],
      gradeAnnouncements: [],
      examSchedules: [],
      notifications: [],
      autoBackup: true,
      lastBackup: '',
      backupCount: 0,
      gpsStepIdx: 0
    };
  }

  function createDemoSeedState() {
    const today = new Date().toISOString().slice(0, 10);
    return {
      mode: 'DEMO',
      language: 'en',
      currentUserId: null,
      activePersona: 'STAFF',
      activeTab: 'overview',
      selectedChildIdx: 0,
      authTab: 'login',
      dismissedEmergencyId: null,
      users: [
        { id: 'u-prin', name: 'Dr. R. Subramanian', phone: '9842201001', email: 'principal@jmhss.edu.in', role: 'PRINCIPAL', status: 'ACTIVE', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-corr', name: 'Thiru M. Jayanth', phone: '9842201002', email: 'correspondent@jmhss.edu.in', role: 'CORRESPONDENT', status: 'ACTIVE', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-mgmt', name: 'Smt. V. Lakshmi', phone: '9842201003', email: 'office@jmhss.edu.in', role: 'MANAGEMENT', status: 'ACTIVE', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-t1', name: 'Anitha Krishnan', phone: '9842211229', email: 'anitha@jmhss.edu.in', role: 'TEACHER', status: 'ACTIVE', classTeacherFor: '10-A', subjectSpecialization: 'Mathematics', subjectClasses: ['10-A', '10-B', '9-A'], classSubjectsMap: { '10-A': 'Mathematics', '10-B': 'Mathematics', '9-A': 'Algebra' }, availableTime: '3:30 PM – 4:30 PM', isAlsoParent: true, linkedStudentIds: ['s-4'] },
        { id: 'u-t2', name: 'Senthil Kumar', phone: '9842211230', email: 'senthil@jmhss.edu.in', role: 'TEACHER', status: 'ACTIVE', classTeacherFor: '8-B', subjectSpecialization: 'Science', subjectClasses: ['8-B', '7-A', '10-A'], classSubjectsMap: { '8-B': 'Science', '7-A': 'Physics', '10-A': 'Science' }, availableTime: '4:00 PM – 5:00 PM', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-d1', name: 'Murugan S', phone: '9789033445', email: 'driver1@jmhss.edu.in', role: 'DRIVER', status: 'ACTIVE', vanName: 'Van 1', assignedRouteId: 'van-1', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-d2', name: 'Raja P', phone: '9789033446', email: 'driver2@jmhss.edu.in', role: 'DRIVER', status: 'ACTIVE', vanName: 'Van 2', assignedRouteId: 'van-2', isAlsoParent: false, linkedStudentIds: [] },
        { id: 'u-p1', name: 'Karthikeyan N', phone: '9842255661', email: 'karthik.parent@gmail.com', role: 'PARENT', status: 'ACTIVE', linkedStudentIds: ['s-1', 's-2'] },
        { id: 'u-p2', name: 'Meena Sundaram', phone: '9842255662', email: 'meena.s@gmail.com', role: 'PARENT', status: 'ACTIVE', linkedStudentIds: ['s-3'] },
        { id: 'u-p3', name: 'Prakash Raj', phone: '9842255663', email: 'prakash.r@gmail.com', role: 'PARENT', status: 'ACTIVE', linkedStudentIds: ['s-5'] }
      ],
      students: [
        { id: 's-1', name: 'Kavya Karthikeyan', admissionNo: '1042', grade: '10', section: 'A', rollNo: 1, parentPhone: '9842255661', parentName: 'Karthikeyan N', usesSchoolVan: true, vanName: 'Van 1', vanRouteId: 'van-1', vanStop: 'Arulpuram', boarded: true },
        { id: 's-2', name: 'Aarav Karthikeyan', admissionNo: '1089', grade: '5', section: 'A', rollNo: 4, parentPhone: '9842255661', parentName: 'Karthikeyan N', usesSchoolVan: false, vanName: '', vanRouteId: '', vanStop: '', boarded: false },
        { id: 's-3', name: 'Harini Sundaram', admissionNo: '1105', grade: '8', section: 'B', rollNo: 7, parentPhone: '9842255662', parentName: 'Meena Sundaram', usesSchoolVan: true, vanName: 'Van 2', vanRouteId: 'van-2', vanStop: 'Kangayam Road', boarded: true },
        { id: 's-4', name: 'Nithin Krishnan', admissionNo: '1120', grade: '7', section: 'A', rollNo: 9, parentPhone: '9842211229', parentName: 'Anitha Krishnan', usesSchoolVan: true, vanName: 'Van 1', vanRouteId: 'van-1', vanStop: 'Palladam Road', boarded: false },
        { id: 's-5', name: 'Divya Prakash', admissionNo: '1154', grade: '10', section: 'A', rollNo: 12, parentPhone: '9842255663', parentName: 'Prakash Raj', usesSchoolVan: true, vanName: 'Van 4', vanRouteId: 'van-4', vanStop: 'Tiruppur Bus Stand', boarded: false }
      ],
      vans: [
        { id: 'van-1', busName: 'Van 1', vehicleNumber: 'TN 39 J 1001', driverId: 'u-d1', driverName: 'Murugan S', driverPhone: '9789033445', isActive: true, lat: 11.0642, lng: 77.3358, speedKmh: 34, nextStop: 'Arulpuram', stops: ['Veerapandi', 'Arulpuram', 'Palladam Road', 'JMHSS Campus'] },
        { id: 'van-2', busName: 'Van 2', vehicleNumber: 'TN 39 J 1002', driverId: 'u-d2', driverName: 'Raja P', driverPhone: '9789033446', isActive: true, lat: 11.0972, lng: 77.3724, speedKmh: 29, nextStop: 'Kangayam Road', stops: ['Kangayam Road', 'Dharapuram Road', 'JMHSS Campus'] },
        { id: 'van-4', busName: 'Van 4', vehicleNumber: 'TN 39 J 1004', driverId: '', driverName: 'Selvam K', driverPhone: '9789033449', isActive: false, lat: 11.1085, lng: 77.3411, speedKmh: 0, nextStop: 'Tiruppur Bus Stand', stops: ['Tiruppur Bus Stand', 'PN Road', 'JMHSS Campus'] }
      ],
      attendance: [
        { id: 'a-1', studentId: 's-1', date: today, status: 'PRESENT', markedBy: 'Anitha Krishnan', reason: '' },
        { id: 'a-2', studentId: 's-2', date: today, status: 'PRESENT', markedBy: 'Class Teacher', reason: '' },
        { id: 'a-3', studentId: 's-3', date: today, status: 'ABSENT', markedBy: 'Senthil Kumar', reason: 'Fever' },
        { id: 'a-4', studentId: 's-4', date: today, status: 'PRESENT', markedBy: 'Senthil Kumar', reason: '' },
        { id: 'a-5', studentId: 's-5', date: today, status: 'PRESENT', markedBy: 'Anitha Krishnan', reason: '' }
      ],
      marks: [
        { id: 'm-1', studentId: 's-1', examName: 'Unit Test 1', scores: { Tamil: 91, English: 88, Mathematics: 96, Science: 94, Social: 90 } },
        { id: 'm-2', studentId: 's-1', examName: 'Quarterly Exam', scores: { Tamil: 94, English: 91, Mathematics: 98, Science: 95, Social: 93 } },
        { id: 'm-3', studentId: 's-3', examName: 'Quarterly Exam', scores: { Tamil: 86, English: 89, Mathematics: 84, Science: 92, Social: 88 } }
      ],
      leaves: [
        { id: 'l-1', studentId: 's-3', studentName: 'Harini Sundaram', classSection: '8-B', startDate: today, endDate: today, reason: 'Viral fever recovery', status: 'TEACHER_APPROVED', teacherRemarks: 'Forwarded to Principal', principalRemarks: '' }
      ],
      homework: [
        { id: 'hw-1', title: 'Quadratic Equations Ex 4.2', subject: 'Mathematics', description: 'Solve sums 1 to 10 in classwork notebook.', targetClasses: ['10-A', '10-B'], dueDate: today, teacherName: 'Anitha Krishnan' },
        { id: 'hw-2', title: 'Light Refraction Lab Notes', subject: 'Science', description: 'Draw ray diagrams for convex lens.', targetClasses: ['8-B', '10-A'], dueDate: today, teacherName: 'Senthil Kumar' }
      ],
      notices: [
        { id: 'n-1', title: 'Parent-Teacher Review Meet', content: 'Quarterly Parent-Teacher interactive session this Saturday 9:30 AM – 1:00 PM at JMHSS Auditorium, Tiruppur.', category: 'CIRCULAR', audience: 'PARENTS', author: 'Dr. R. Subramanian', date: today }
      ],
      gradeAnnouncements: [
        { id: 'ga-1', title: 'Class 10 Math Special Coaching', message: 'Evening board exam prep 4:00 PM – 5:00 PM.', targetClass: '10-A', priority: 'IMPORTANT', sender: 'Anitha Krishnan', date: today }
      ],
      examSchedules: [
        { id: 'ex-1', examName: 'Half-Yearly Examination', subject: 'Mathematics', targetClass: '10-A', date: '2026-12-10', time: '09:30 AM – 12:30 PM' },
        { id: 'ex-2', examName: 'Half-Yearly Examination', subject: 'Science', targetClass: '10-A', date: '2026-12-12', time: '09:30 AM – 12:30 PM' }
      ],
      notifications: [
        'Van 1 live GPS active near Arulpuram',
        'Attendance marked for Kavya Karthikeyan (10-A): PRESENT'
      ],
      autoBackup: true,
      lastBackup: new Date().toLocaleString(),
      backupCount: 1,
      gpsStepIdx: 0
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && parsed.mode === MODE) return parsed;
      }
    } catch (_) {}
    const initial = IS_DEMO ? createDemoSeedState() : createEmptyState();
    saveState(initial);
    return initial;
  }

  function saveState(nextState) {
    try {
      if (nextState.autoBackup) {
        nextState.lastBackup = new Date().toLocaleString();
      }
      localStorage.setItem(STORAGE_KEY, JSON.stringify(nextState));
      if (nextState.autoBackup) {
        localStorage.setItem(BACKUP_KEY, JSON.stringify(nextState));
      }
    } catch (_) {}
  }

  let state = loadState();
  let leafletMapInstance = null;
  let deferredInstallPrompt = null;
  let leafletLoadingPromise = null;

  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    const btn = document.getElementById('portalInstallBtn');
    if (btn) btn.style.display = 'inline-flex';
  });

  function activeBusNames() {
    const names = new Set();
    state.vans.forEach(v => { if (v.busName && v.busName.trim()) names.add(v.busName.trim()); });
    state.users.filter(u => u.role === 'DRIVER').forEach(u => { if (u.vanName && u.vanName.trim()) names.add(u.vanName.trim()); });
    return Array.from(names);
  }

  function currentUser() {
    return state.users.find(u => u.id === state.currentUserId) || null;
  }

  function esc(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function t(key) {
    const lang = LANG_STRINGS[state.language] || LANG_STRINGS.en;
    return lang[key] || LANG_STRINGS.en[key] || key;
  }

  function showToast(msg) {
    const el = document.getElementById('toastBox');
    if (!el) return;
    el.textContent = msg;
    el.classList.add('visible');
    clearTimeout(window.__jmhssToastTimer);
    window.__jmhssToastTimer = setTimeout(() => el.classList.remove('visible'), 3200);
  }

  function haversineMeters(lat1, lon1, lat2, lon2) {
    const R = 6371000;
    const toRad = d => d * Math.PI / 180;
    const dLat = toRad(lat2 - lat1);
    const dLon = toRad(lon2 - lon1);
    const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) ** 2;
    return Math.round(2 * R * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
  }

  function upsertDriverBusName(driver, rawBusName) {
    const clean = (rawBusName || '').trim();
    if (!clean) return;
    driver.vanName = clean;
    let route = state.vans.find(v => v.id === driver.assignedRouteId || v.driverId === driver.id || v.busName.toLowerCase() === clean.toLowerCase());
    if (!route) {
      route = {
        id: 'van-' + Date.now(),
        busName: clean,
        vehicleNumber: 'TN 39 J ' + (1000 + state.vans.length + 1),
        driverId: driver.id,
        driverName: driver.name,
        driverPhone: driver.phone,
        isActive: false,
        lat: 11.0545,
        lng: 77.3482,
        speedKmh: 0,
        nextStop: 'JMHSS Campus',
        stops: ['Arulpuram', 'Palladam Road', 'JMHSS Campus']
      };
      state.vans.push(route);
    } else {
      const oldName = route.busName;
      route.busName = clean;
      route.driverId = driver.id;
      route.driverName = driver.name;
      route.driverPhone = driver.phone;
      state.students.forEach(s => {
        if (s.vanRouteId === route.id || (oldName && s.vanName.toLowerCase() === oldName.toLowerCase())) {
          s.vanName = clean;
          s.vanRouteId = route.id;
        }
      });
    }
    driver.assignedRouteId = route.id;
  }

  function getTeachersForClass(classFormatted) {
    const gradeToken = (classFormatted || '').split('-')[0].trim().toLowerCase();
    return state.users.filter(u => {
      if (u.role !== 'TEACHER') return false;
      const matchCT = (u.classTeacherFor || '').toLowerCase() === classFormatted.toLowerCase() ||
        (gradeToken && (u.classTeacherFor || '').toLowerCase().startsWith(gradeToken));
      const matchSubj = (u.subjectClasses || []).some(c =>
        c.toLowerCase() === classFormatted.toLowerCase() || (gradeToken && c.toLowerCase().startsWith(gradeToken))
      );
      return matchCT || matchSubj || Object.keys(u.classSubjectsMap || {}).some(c => c.toLowerCase() === classFormatted.toLowerCase());
    });
  }

  function commitAndRender(toastMsg) {
    saveState(state);
    render();
    if (toastMsg) showToast(toastMsg);
  }

  function render() {
    const app = document.getElementById('portalRoot');
    if (!app) return;
    if (leafletMapInstance) {
      try { leafletMapInstance.remove(); } catch (_) {}
      leafletMapInstance = null;
    }

    const user = currentUser();
    const strings = LANG_STRINGS[state.language] || LANG_STRINGS.en;
    const isDark = document.documentElement.getAttribute('data-theme') === 'dark';

    const emergencyNotice = state.notices.find(n => (n.title || '').toUpperCase().includes('EMERGENCY')) ||
      state.gradeAnnouncements.find(a => a.priority === 'URGENT');
    const emergencyId = emergencyNotice ? emergencyNotice.id : null;

    app.innerHTML = `
      <header class="topbar">
        <div class="topbar-inner">
          <div class="brand">
            <img src="school_logo.jpg" alt="JMHSS Logo" class="brand-logo" />
            <div>
              <div class="brand-title">${esc(strings.title)}</div>
              <div class="brand-sub">Tiruppur · TN · DB: asia-south1 (Mumbai) · <span class="badge ${IS_DEMO ? 'badge-warn' : 'badge-ok'}">${IS_DEMO ? 'INTERACTIVE DEMO' : 'LIVE PRODUCTION'}</span></div>
            </div>
          </div>
          <div class="topbar-actions">
            <button id="portalInstallBtn" type="button" class="top-btn" style="display:${deferredInstallPrompt ? 'inline-flex' : 'none'}; background:#27845B; border-color:#27845B;" onclick="window.__jmhss.installWebApk()">Install WebAPK</button>
            <select id="langSelect" class="top-select" aria-label="Select Language">
              <option value="en" ${state.language === 'en' ? 'selected' : ''}>English</option>
              <option value="ta" ${state.language === 'ta' ? 'selected' : ''}>தமிழ்</option>
              <option value="hi" ${state.language === 'hi' ? 'selected' : ''}>हिन्दी</option>
              <option value="te" ${state.language === 'te' ? 'selected' : ''}>తెలుగు</option>
              <option value="kn" ${state.language === 'kn' ? 'selected' : ''}>ಕನ್ನಡ</option>
              <option value="ml" ${state.language === 'ml' ? 'selected' : ''}>മലയാളം</option>
            </select>
            <button type="button" class="top-btn" onclick="window.__jmhss.toggleTheme()">${isDark ? 'Navy & White' : 'Dark Mode'}</button>
            <a href="./index.html" class="top-btn" style="text-decoration:none;">APK &amp; Home</a>
            ${user ? `<button type="button" class="top-btn top-btn-danger" onclick="window.__jmhss.signOut()">Sign Out</button>` : ''}
          </div>
        </div>
      </header>

      ${IS_DEMO ? `
        <div class="demo-bar">
          <div class="demo-bar-inner">
            <span class="demo-label">1-Tap Demo Switcher:</span>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-p1')">Parent Demo</button>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-t1')">Teacher Demo</button>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-d1')">Driver Demo (Van 1)</button>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-prin')">Principal Demo</button>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-mgmt')">Office Staff</button>
            <button type="button" class="demo-chip" onclick="window.__jmhss.quickDemoLogin('u-corr')">Correspondent</button>
            <button type="button" class="demo-chip demo-reset" onclick="window.__jmhss.resetDemo()">Reset Demo Data</button>
          </div>
        </div>
      ` : ''}

      <main class="main-wrap">
        ${user && emergencyId && state.dismissedEmergencyId !== emergencyId ? `
          <div class="emergency-banner">
            <div>
              <strong>EMERGENCY ALERT: ${esc(emergencyNotice.title)}</strong>
              <div>${esc(emergencyNotice.content || emergencyNotice.message || '')}</div>
            </div>
            <button type="button" class="btn-sm" onclick="window.__jmhss.dismissEmergency('${esc(emergencyId)}')">Dismiss</button>
          </div>
        ` : ''}

        ${!user ? renderAuthView() : renderPortalView(user)}
      </main>
    `;

    const langSelect = document.getElementById('langSelect');
    if (langSelect) {
      langSelect.addEventListener('change', (e) => {
        state.language = e.target.value;
        commitAndRender('Language updated');
      });
    }

    if (user) {
      setTimeout(() => initVisibleMaps(user), 30);
    }
  }

  function renderAuthView() {
    const hasPrincipal = state.users.some(u => u.role === 'PRINCIPAL');
    const hasCorrespondent = state.users.some(u => u.role === 'CORRESPONDENT');
    const buses = activeBusNames();

    return `
      <div class="auth-shell">
        <div class="tab-strip">
          <button type="button" class="tab-btn ${state.authTab === 'login' ? 'active' : ''}" onclick="window.__jmhss.setAuthTab('login')">${esc(t('signIn'))}</button>
          <button type="button" class="tab-btn ${state.authTab === 'register' ? 'active' : ''}" onclick="window.__jmhss.setAuthTab('register')">${esc(t('register'))}</button>
        </div>

        ${state.authTab === 'login' ? `
          <div class="card">
            <h2 class="card-title">Sign In to Portal</h2>
            <p class="card-sub">${IS_DEMO ? 'Use the 1-tap Demo Role Switcher above or sign in manually below.' : 'Enter your registered school mobile number, name, or admission number.'}</p>
            <form id="loginForm" onsubmit="window.__jmhss.handleLogin(event)">
              <div class="form-grid">
                <div>
                  <label class="field-label">Portal Role</label>
                  <select id="loginRole" class="input" onchange="window.__jmhss.onLoginRoleChange(this.value)">
                    <option value="PARENT">Parent</option>
                    <option value="TEACHER">Teacher</option>
                    <option value="DRIVER">Bus / Van Driver</option>
                    <option value="PRINCIPAL">Principal</option>
                    <option value="MANAGEMENT">Office Staff</option>
                    <option value="CORRESPONDENT">Correspondent</option>
                  </select>
                </div>
                <div>
                  <label class="field-label">Name / Mobile / Email / Admission No *</label>
                  <input id="loginId" class="input" required placeholder="e.g. 9842255661 or registered name" />
                </div>
              </div>
              <div id="driverBusLoginBox" style="display:none; margin-top:12px;">
                <label class="field-label">Driver Bus / Van Name *</label>
                <input id="loginBusName" class="input" placeholder="e.g. Van 1, Van 4" />
                ${buses.length ? `
                  <div class="quick-label">Quick Select Van Name</div>
                  <div class="chip-row">${buses.map(b => `<button type="button" class="chip" onclick="document.getElementById('loginBusName').value='${esc(b)}'">${esc(b)}</button>`).join('')}</div>
                ` : ''}
              </div>
              <button type="submit" class="btn btn-primary full" style="margin-top:16px;">Sign In</button>
            </form>
          </div>
          ${!IS_DEMO ? `
            <div class="card">
              <h3 class="card-title">First-Time Setup (Real School Database)</h3>
              <p class="card-sub">This Real Working Portal starts with zero sample data. Start by switching to <strong>New Registration</strong> to activate the Principal / Correspondent master account, or register Teachers, Drivers, and Parents.</p>
            </div>
          ` : ''}
        ` : `
          <div class="card">
            <h2 class="card-title">New Account Registration</h2>
            <p class="card-sub">Tiruppur / Tamil Nadu Institutional Registry · All van names strictly synced from Drivers</p>
            <form id="regForm" onsubmit="window.__jmhss.handleRegister(event)">
              <div class="form-grid">
                <div>
                  <label class="field-label">Register As Role</label>
                  <select id="regRole" class="input" onchange="window.__jmhss.onRegRoleChange(this.value)">
                    <option value="PARENT">Parent</option>
                    <option value="TEACHER">Teacher</option>
                    <option value="DRIVER">Bus / Van Driver</option>
                    ${hasPrincipal ? '' : '<option value="PRINCIPAL">Principal (1 Master Account)</option>'}
                    <option value="MANAGEMENT">Office Staff</option>
                    ${hasCorrespondent ? '' : '<option value="CORRESPONDENT">Correspondent (1 Master Account)</option>'}
                  </select>
                </div>
                <div>
                  <label class="field-label">Full Name *</label>
                  <input id="regName" class="input" required placeholder="Full legal name" />
                </div>
                <div>
                  <label class="field-label">Mobile Number *</label>
                  <input id="regPhone" class="input" required placeholder="10-digit mobile number" />
                </div>
                <div>
                  <label class="field-label">Email Address</label>
                  <input id="regEmail" type="email" class="input" placeholder="name@example.com" />
                </div>
              </div>

              <!-- Parent Child Details -->
              <div id="regParentSection" class="subpanel" style="margin-top:16px;">
                <h3 class="sub-title">Child Details &amp; Transport</h3>
                <div class="form-grid">
                  <div>
                    <label class="field-label">Child Full Name *</label>
                    <input id="regChildName" class="input" placeholder="Student name" />
                  </div>
                  <div>
                    <label class="field-label">Admission Number *</label>
                    <input id="regChildAdm" class="input" placeholder="Numbers only, e.g. 1042" />
                  </div>
                  <div>
                    <label class="field-label">Class &amp; Section</label>
                    <select id="regChildClass" class="input" onchange="window.__jmhss.refreshRegTeachers()">
                      ${CLASSES_LIST.map(c => `<option value="${esc(c)}" ${c === '10-A' ? 'selected' : ''}>${esc(c)}</option>`).join('')}
                    </select>
                  </div>
                  <div>
                    <label class="field-label">Transport Mode</label>
                    <select id="regChildTransport" class="input" onchange="window.__jmhss.toggleRegVanFields(this.value)">
                      <option value="VAN">School Van (GPS Tracking Enabled)</option>
                      <option value="PRIVATE">Private / Not Going by Van (GPS Locked)</option>
                    </select>
                  </div>
                </div>
                <div id="regVanBox" style="margin-top:12px;">
                  <div class="form-grid">
                    <div>
                      <label class="field-label">School Van Name *</label>
                      <input id="regChildVanName" class="input" placeholder="e.g. Van 1" />
                    </div>
                    <div>
                      <label class="field-label">Tiruppur Pickup Stop</label>
                      <select id="regChildStop" class="input">
                        ${Object.keys(TIRUPPUR_STOPS).map(st => `<option value="${esc(st)}">${esc(st)}</option>`).join('')}
                      </select>
                    </div>
                  </div>
                  <div class="quick-label">Quick Select Van Name (from Driver Logins)</div>
                  <div class="chip-row">
                    ${buses.length ? buses.map(b => `<button type="button" class="chip" onclick="document.getElementById('regChildVanName').value='${esc(b)}'">${esc(b)}</button>`).join('') : '<span class="muted-small">No drivers logged in yet. Enter Van Name manually or wait for driver login.</span>'}
                  </div>
                </div>

                <!-- View Children's Teachers Contact during registration -->
                <div style="margin-top:14px; padding-top:12px; border-top:1px solid var(--border);">
                  <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px;">
                    <strong>Children's Teachers Directory Preview</strong>
                    <button type="button" class="btn-sm" onclick="window.__jmhss.refreshRegTeachers()">View Class Teachers</button>
                  </div>
                  <div id="regTeachersPreview" style="margin-top:10px;"></div>
                </div>
              </div>

              <!-- Teacher Multi-Class Subject Section -->
              <div id="regTeacherSection" class="subpanel" style="display:none; margin-top:16px;">
                <h3 class="sub-title">Teacher Subject &amp; Class Assignment</h3>
                <p class="muted-small" style="margin-bottom:10px;">Teachers can teach different subjects across different classes. Enter comma-separated mappings or pick your Class Teacher section.</p>
                <div class="form-grid">
                  <div>
                    <label class="field-label">Class Teacher For (Optional)</label>
                    <select id="regTeacherCT" class="input">
                      <option value="">None (Subject Teacher Only)</option>
                      ${CLASSES_LIST.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('')}
                    </select>
                  </div>
                  <div>
                    <label class="field-label">Primary Specialization</label>
                    <input id="regTeacherSpec" class="input" placeholder="e.g. Mathematics, Physics" />
                  </div>
                </div>
                <div style="margin-top:10px;">
                  <label class="field-label">Class -&gt; Subject Assignments (e.g. 10-A:Mathematics, 9-A:Algebra)</label>
                  <input id="regTeacherClassMap" class="input" placeholder="e.g. 10-A:Mathematics, 10-B:Physics, 8-A:Science" />
                </div>
                <div style="margin-top:10px;">
                  <label style="display:flex; align-items:center; gap:8px; font-size:13.5px; font-weight:500;">
                    <input type="checkbox" id="regTeacherAlsoParent" /> Also register as Parent (Dual Portal Access)
                  </label>
                </div>
              </div>

              <!-- Driver Section -->
              <div id="regDriverSection" class="subpanel" style="display:none; margin-top:16px;">
                <h3 class="sub-title">Bus / Van Assignment</h3>
                <div>
                  <label class="field-label">Assigned Bus / Van Name *</label>
                  <input id="regDriverBusName" class="input" placeholder="e.g. Van 1, Van 4" />
                </div>
              </div>

              <button type="submit" class="btn btn-primary full" style="margin-top:18px;">Complete Registration</button>
            </form>
          </div>
        `}
      </div>
    `;
  }

  function renderPortalView(user) {
    if (user.status === 'PENDING') {
      return `
        <div class="card" style="max-width:540px; margin:24px auto; text-align:center;">
          <span class="badge badge-warn">PENDING PRINCIPAL APPROVAL</span>
          <h2 style="margin-top:12px;">Verification Under Review</h2>
          <p class="card-sub">Hello ${esc(user.name)}, your ${esc(user.role)} registration has been submitted to the JMHSS Principal for verification.</p>
          <p class="muted-small">Mobile: ${esc(user.phone)}</p>
        </div>
      `;
    }

    const hasDual = (user.isAlsoParent || (user.linkedStudentIds || []).length > 0) && user.role !== 'PARENT';
    const effectiveRole = (hasDual && state.activePersona === 'PARENT') ? 'PARENT' : user.role;

    const navTabs = getTabsForRole(effectiveRole);
    if (!navTabs.some(tb => tb.id === state.activeTab)) {
      state.activeTab = navTabs[0].id;
    }

    return `
      ${hasDual ? `
        <div class="card" style="padding:12px 16px; margin-bottom:16px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
          <div>
            <strong>Dual Persona Active</strong>
            <span class="muted-small"> · ${esc(user.name)}</span>
          </div>
          <div class="tab-strip" style="margin:0; width:auto;">
            <button type="button" class="tab-btn ${state.activePersona !== 'PARENT' ? 'active' : ''}" onclick="window.__jmhss.setPersona('STAFF')">Staff Console</button>
            <button type="button" class="tab-btn ${state.activePersona === 'PARENT' ? 'active' : ''}" onclick="window.__jmhss.setPersona('PARENT')">Parent Portal</button>
          </div>
        </div>
      ` : ''}

      <div class="portal-nav">
        ${navTabs.map(tb => `
          <button type="button" class="nav-pill ${state.activeTab === tb.id ? 'active' : ''}" onclick="window.__jmhss.setTab('${tb.id}')">${esc(tb.label)}</button>
        `).join('')}
      </div>

      ${effectiveRole === 'PARENT' ? renderParentPortal(user) :
        effectiveRole === 'TEACHER' ? renderTeacherPortal(user) :
        effectiveRole === 'DRIVER' ? renderDriverPortal(user) :
        effectiveRole === 'PRINCIPAL' ? renderPrincipalPortal(user) :
        effectiveRole === 'MANAGEMENT' ? renderManagementPortal(user) :
        renderCorrespondentPortal(user)}
    `;
  }

  function getTabsForRole(role) {
    if (role === 'PARENT') {
      return [
        { id: 'overview', label: 'Overview' },
        { id: 'tracking', label: 'Bus Map' },
        { id: 'academics', label: 'Attendance & Marks' },
        { id: 'teachers', label: 'Teachers Contact' },
        { id: 'settings', label: 'Backup & Settings' }
      ];
    }
    if (role === 'TEACHER') {
      return [
        { id: 'overview', label: 'Attendance & Class' },
        { id: 'academics', label: 'Marks & Homework' },
        { id: 'leaves', label: 'Leaves & Alerts' },
        { id: 'load', label: 'Subjects & Classes' },
        { id: 'settings', label: 'Backup & Settings' }
      ];
    }
    if (role === 'DRIVER') {
      return [
        { id: 'overview', label: 'Driver Console & GPS' },
        { id: 'settings', label: 'Backup & Settings' }
      ];
    }
    if (role === 'PRINCIPAL') {
      return [
        { id: 'overview', label: 'Executive KPIs' },
        { id: 'fleet', label: 'Fleet & Vans' },
        { id: 'people', label: 'Faculty & Approvals' },
        { id: 'comms', label: 'Leaves & Alerts' },
        { id: 'settings', label: 'Backup & Settings' }
      ];
    }
    if (role === 'MANAGEMENT') {
      return [
        { id: 'overview', label: 'Office Circulars & Exams' },
        { id: 'settings', label: 'Backup & Settings' }
      ];
    }
    return [
      { id: 'overview', label: 'Correspondent Board' },
      { id: 'settings', label: 'Backup & Settings' }
    ];
  }

  function renderParentPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    const myStudents = state.students.filter(s => (user.linkedStudentIds || []).includes(s.id) || s.parentPhone === user.phone);
    if (!myStudents.length) {
      return `<div class="card"><h3>No Linked Children</h3><p class="card-sub">Register a child under your mobile number to view attendance, bus tracking, marks, and teacher contacts.</p></div>`;
    }
    const idx = Math.min(state.selectedChildIdx, myStudents.length - 1);
    const child = myStudents[idx];
    const buses = activeBusNames();
    const matchedRoute = child.usesSchoolVan ? state.vans.find(v =>
      v.id === child.vanRouteId || (child.vanName && v.busName.toLowerCase() === child.vanName.toLowerCase())
    ) : null;

    const childAttendance = state.attendance.filter(a => a.studentId === child.id);
    const presentCount = childAttendance.filter(a => a.status === 'PRESENT').length;
    const attPct = childAttendance.length ? Math.round((presentCount / childAttendance.length) * 100) : 100;
    const childMarks = state.marks.filter(m => m.studentId === child.id);
    const childClass = child.grade + (child.section ? '-' + child.section : '');
    const childHomework = state.homework.filter(h => (h.targetClasses || []).includes('All') || (h.targetClasses || []).includes(childClass));
    const childLeaves = state.leaves.filter(l => l.studentId === child.id);
    const teachers = getTeachersForClass(childClass);

    const childSelector = `
      <div class="chip-row" style="margin-bottom:14px;">
        ${myStudents.map((st, i) => `<button type="button" class="chip ${i === idx ? 'active' : ''}" onclick="window.__jmhss.selectChild(${i})">${esc(st.name)} (${esc(st.grade)}${st.section ? '-' + esc(st.section) : ''})</button>`).join('')}
      </div>
    `;

    if (state.activeTab === 'tracking') {
      const stopCoords = TIRUPPUR_STOPS[child.vanStop] || TIRUPPUR_STOPS['Arulpuram'];
      const dist = matchedRoute ? haversineMeters(matchedRoute.lat, matchedRoute.lng, stopCoords[0], stopCoords[1]) : 0;
      const eta = matchedRoute ? Math.max(1, Math.round(dist / 300)) : 0;

      return childSelector + `
        <div class="card">
          <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-bottom:12px;">
            <div>
              <h2 class="card-title">Live School Van Tracking</h2>
              <p class="card-sub">${esc(child.name)} · Class ${esc(childClass)}</p>
            </div>
            <span class="badge ${child.usesSchoolVan && matchedRoute ? 'badge-ok' : 'badge-warn'}">${child.usesSchoolVan ? (child.vanName || 'Van Assigned') : 'Private Commute (Locked)'}</span>
          </div>

          ${(!child.usesSchoolVan || !matchedRoute) ? `
            <div class="subpanel" style="text-align:center; padding:26px;">
              <h3>GPS Bus Location Restricted</h3>
              <p class="card-sub" style="margin-top:6px;">Under JMHSS transit privacy policy, only students riding an assigned school bus can access live GPS coordinates. ${esc(child.name)} is currently set to <strong>${child.usesSchoolVan ? 'Unmatched Bus: ' + esc(child.vanName) : 'Private / Not Going'}</strong>.</p>
            </div>
          ` : `
            <div id="parentBusMap" class="map-canvas"></div>
            <div class="kpi-grid" style="margin-top:12px;">
              <div class="kpi-box"><div class="kpi-val">${esc(matchedRoute.busName)}</div><div class="kpi-lbl">Vehicle ${esc(matchedRoute.vehicleNumber)}</div></div>
              <div class="kpi-box"><div class="kpi-val">${matchedRoute.speedKmh} km/h</div><div class="kpi-lbl">${matchedRoute.isActive ? 'Trip Active' : 'Parked'}</div></div>
              <div class="kpi-box"><div class="kpi-val">${dist} m · ${eta} min</div><div class="kpi-lbl">To ${esc(child.vanStop || 'Stop')}</div></div>
              <div class="kpi-box"><div class="kpi-val">${matchedRoute.lat.toFixed(4)}, ${matchedRoute.lng.toFixed(4)}</div><div class="kpi-lbl">Driver: ${esc(matchedRoute.driverName)}</div></div>
            </div>
            <div style="margin-top:12px; display:flex; gap:10px; flex-wrap:wrap;">
              <a class="btn btn-primary" href="tel:${esc(matchedRoute.driverPhone)}">Call Driver (${esc(matchedRoute.driverPhone)})</a>
              <a class="btn btn-outline" target="_blank" rel="noopener" href="https://www.google.com/maps/search/?api=1&query=${matchedRoute.lat},${matchedRoute.lng}">Open in Google Maps</a>
            </div>
          `}

          <div class="subpanel" style="margin-top:16px;">
            <h3 class="sub-title">Parent Bus Preference (Update Anytime)</h3>
            <form onsubmit="window.__jmhss.updateChildTransport(event, '${esc(child.id)}')">
              <div class="form-grid">
                <div>
                  <label class="field-label">Commute Mode</label>
                  <select id="pUsesVan" class="input">
                    <option value="true" ${child.usesSchoolVan ? 'selected' : ''}>School Van</option>
                    <option value="false" ${!child.usesSchoolVan ? 'selected' : ''}>Private / Not Going</option>
                  </select>
                </div>
                <div>
                  <label class="field-label">Bus Name</label>
                  <input id="pVanName" class="input" value="${esc(child.vanName)}" placeholder="e.g. Van 1" />
                </div>
                <div>
                  <label class="field-label">Tiruppur Stop</label>
                  <select id="pVanStop" class="input">
                    ${Object.keys(TIRUPPUR_STOPS).map(st => `<option value="${esc(st)}" ${child.vanStop === st ? 'selected' : ''}>${esc(st)}</option>`).join('')}
                  </select>
                </div>
              </div>
              ${buses.length ? `
                <div class="quick-label">Quick Select Van Name</div>
                <div class="chip-row">${buses.map(b => `<button type="button" class="chip" onclick="document.getElementById('pVanName').value='${esc(b)}'">${esc(b)}</button>`).join('')}</div>
              ` : ''}
              <button type="submit" class="btn btn-blue" style="margin-top:12px;">Save Transport Mode</button>
            </form>
          </div>
        </div>
      `;
    }

    if (state.activeTab === 'academics') {
      return childSelector + `
        <div class="card">
          <h2 class="card-title">Monthly Attendance &amp; Daily Status (${attPct}%)</h2>
          <p class="card-sub">${presentCount} Present out of ${childAttendance.length} recorded days</p>
          ${childAttendance.length ? childAttendance.map(a => `
            <div class="row-item">
              <div><strong>${esc(a.date)}</strong> · Marked by ${esc(a.markedBy)}${a.reason ? ' (' + esc(a.reason) + ')' : ''}</div>
              <span class="badge ${a.status === 'PRESENT' ? 'badge-ok' : 'badge-err'}">${esc(a.status)}</span>
            </div>
          `).join('') : '<p class="muted-small">No attendance marked yet for this student.</p>'}
        </div>

        <div class="card">
          <h2 class="card-title">Academic Performance Trend &amp; Exam Marks</h2>
          ${renderMarksSvgChart(childMarks)}
          ${childMarks.length ? childMarks.map(m => `
            <div class="subpanel" style="margin-top:10px;">
              <strong>${esc(m.examName)}</strong>
              <div class="chip-row" style="margin-top:6px;">
                ${Object.entries(m.scores).map(([sub, val]) => `<span class="badge badge-info">${esc(sub)}: ${val}/100</span>`).join('')}
              </div>
            </div>
          `).join('') : '<p class="muted-small">No exam marks uploaded yet.</p>'}
        </div>

        <div class="card">
          <h2 class="card-title">Leave Request (2-Tier: Teacher -&gt; Principal)</h2>
          <form onsubmit="window.__jmhss.submitLeave(event, '${esc(child.id)}')">
            <div class="form-grid">
              <div><label class="field-label">From Date</label><input id="lvStart" type="date" class="input" required value="${new Date().toISOString().slice(0, 10)}" /></div>
              <div><label class="field-label">To Date</label><input id="lvEnd" type="date" class="input" required value="${new Date().toISOString().slice(0, 10)}" /></div>
            </div>
            <div style="margin-top:10px;"><label class="field-label">Reason *</label><input id="lvReason" class="input" required placeholder="Family function / medical leave" /></div>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Submit Leave to Class Teacher</button>
          </form>
          <div style="margin-top:14px;">
            ${childLeaves.map(l => `
              <div class="row-item">
                <div><strong>${esc(l.startDate)} to ${esc(l.endDate)}</strong> · ${esc(l.reason)}</div>
                <span class="badge ${l.status === 'PRINCIPAL_APPROVED' ? 'badge-ok' : l.status === 'REJECTED' ? 'badge-err' : 'badge-warn'}">${esc(l.status)}</span>
              </div>
            `).join('')}
          </div>
        </div>
      `;
    }

    if (state.activeTab === 'teachers') {
      return childSelector + `
        <div class="card">
          <h2 class="card-title">${esc(child.name)}'s Teachers Contact (Class ${esc(childClass)})</h2>
          <p class="card-sub">Class teachers and multi-subject faculty assigned to this class</p>
          ${teachers.length ? teachers.map(tc => `
            <div class="subpanel" style="margin-top:10px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
              <div>
                <strong>${esc(tc.name)}</strong> ${tc.classTeacherFor === childClass ? '<span class="badge badge-ok">Class Teacher</span>' : ''}
                <div class="muted-small">Subjects: ${esc((tc.classSubjectsMap && tc.classSubjectsMap[childClass]) || tc.subjectSpecialization || 'Assigned Faculty')}</div>
                <div class="muted-small">Hours: ${esc(tc.availableTime || '3:30 PM – 4:30 PM')} · ${esc(tc.phone)}</div>
              </div>
              <div style="display:flex; gap:8px;">
                <a class="btn-sm" href="tel:${esc(tc.phone)}">Call</a>
                ${tc.email ? `<a class="btn-sm" href="mailto:${esc(tc.email)}">Email</a>` : ''}
              </div>
            </div>
          `).join('') : '<p class="muted-small">No teachers assigned to this class yet.</p>'}
        </div>
      `;
    }

    return childSelector + `
      <div class="kpi-grid">
        <div class="kpi-box"><div class="kpi-val">${attPct}%</div><div class="kpi-lbl">Monthly Attendance</div></div>
        <div class="kpi-box"><div class="kpi-val">${child.usesSchoolVan ? esc(child.vanName || 'Van') : 'Private'}</div><div class="kpi-lbl">Transport Mode</div></div>
        <div class="kpi-box"><div class="kpi-val">${childHomework.length}</div><div class="kpi-lbl">Homework Tasks</div></div>
        <div class="kpi-box"><div class="kpi-val">${teachers.length}</div><div class="kpi-lbl">Assigned Teachers</div></div>
      </div>

      <div class="card" style="margin-top:16px;">
        <h2 class="card-title">Recent Homework &amp; School Circulars</h2>
        ${childHomework.map(h => `
          <div class="row-item">
            <div><strong>${esc(h.title)}</strong> (${esc(h.subject)})<div class="muted-small">${esc(h.description)} · Due ${esc(h.dueDate)}</div></div>
            <span class="badge badge-info">${esc((h.targetClasses || []).join(', '))}</span>
          </div>
        `).join('') || '<p class="muted-small">No homework assigned yet.</p>'}
        ${state.notices.map(n => `
          <div class="row-item">
            <div><strong>${esc(n.title)}</strong><div class="muted-small">${esc(n.content)}</div></div>
            <span class="badge badge-ok">${esc(n.category)}</span>
          </div>
        `).join('')}
      </div>
    `;
  }

  function renderTeacherPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    const assignedSet = new Set([...(user.subjectClasses || []), ...Object.keys(user.classSubjectsMap || {})]);
    if (user.classTeacherFor) assignedSet.add(user.classTeacherFor);
    const myClasses = Array.from(assignedSet).filter(Boolean);
    const classStudents = myClasses.length
      ? state.students.filter(s => myClasses.includes(s.grade + (s.section ? '-' + s.section : '')) || myClasses.includes(s.grade))
      : state.students;

    if (state.activeTab === 'academics') {
      return `
        <div class="card">
          <h2 class="card-title">Upload Student Marks</h2>
          <form onsubmit="window.__jmhss.teacherAddMark(event)">
            <div class="form-grid">
              <div>
                <label class="field-label">Student</label>
                <select id="mkStudent" class="input" required>
                  ${classStudents.map(s => `<option value="${esc(s.id)}">${esc(s.name)} (${esc(s.grade)}${s.section ? '-' + esc(s.section) : ''})</option>`).join('')}
                </select>
              </div>
              <div><label class="field-label">Exam Name *</label><input id="mkExam" class="input" required value="Quarterly Exam" /></div>
              <div><label class="field-label">Subject *</label><input id="mkSubject" class="input" required value="${esc(user.subjectSpecialization || 'Mathematics')}" /></div>
              <div><label class="field-label">Score (0-100) *</label><input id="mkScore" type="number" min="0" max="100" class="input" required /></div>
            </div>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Save Exam Mark</button>
          </form>
        </div>

        <div class="card">
          <h2 class="card-title">Assign Class Homework</h2>
          <form onsubmit="window.__jmhss.teacherAssignHomework(event)">
            <div class="form-grid">
              <div><label class="field-label">Homework Title *</label><input id="hwTitle" class="input" required placeholder="Chapter 5 Worksheet" /></div>
              <div><label class="field-label">Subject *</label><input id="hwSubject" class="input" required value="${esc(user.subjectSpecialization || 'Mathematics')}" /></div>
              <div><label class="field-label">Target Class</label>
                <select id="hwClass" class="input">
                  <option value="All">All Classes</option>
                  ${CLASSES_LIST.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('')}
                </select>
              </div>
              <div><label class="field-label">Due Date</label><input id="hwDue" type="date" class="input" value="${new Date().toISOString().slice(0, 10)}" /></div>
            </div>
            <div style="margin-top:10px;"><label class="field-label">Instructions</label><input id="hwDesc" class="input" required placeholder="Complete questions 1–10" /></div>
            <button type="submit" class="btn btn-blue" style="margin-top:12px;">Publish Homework</button>
          </form>
        </div>
      `;
    }

    if (state.activeTab === 'leaves') {
      return `
        <div class="card">
          <h2 class="card-title">Leave Requests Review</h2>
          <p class="card-sub">Approve and forward parent leave requests to the Principal for final sanction.</p>
          ${state.leaves.map(l => `
            <div class="row-item">
              <div><strong>${esc(l.studentName)} (${esc(l.classSection)})</strong> · ${esc(l.startDate)} to ${esc(l.endDate)}<div class="muted-small">${esc(l.reason)}</div></div>
              <div style="display:flex; gap:6px; align-items:center;">
                <span class="badge badge-info">${esc(l.status)}</span>
                ${l.status === 'PENDING' ? `
                  <button type="button" class="btn-sm" onclick="window.__jmhss.teacherReviewLeave('${esc(l.id)}', true)">Forward to Principal</button>
                  <button type="button" class="btn-sm" onclick="window.__jmhss.teacherReviewLeave('${esc(l.id)}', false)">Decline</button>
                ` : ''}
              </div>
            </div>
          `).join('') || '<p class="muted-small">No leave requests waiting.</p>'}
        </div>

        <div class="card">
          <h2 class="card-title">Send Class Announcement / Contact Parents</h2>
          <form onsubmit="window.__jmhss.teacherPostAnnouncement(event)">
            <div class="form-grid">
              <div><label class="field-label">Title *</label><input id="gaTitle" class="input" required placeholder="Class Test Schedule" /></div>
              <div><label class="field-label">Target Class</label><select id="gaClass" class="input">${CLASSES_LIST.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('')}</select></div>
            </div>
            <div style="margin-top:10px;"><label class="field-label">Message *</label><input id="gaMsg" class="input" required placeholder="Message for parents via approved school channel" /></div>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Send Approved School Communication</button>
          </form>
        </div>
      `;
    }

    if (state.activeTab === 'load') {
      const currentMapStr = Object.entries(user.classSubjectsMap || {}).map(([k, v]) => `${k}:${v}`).join(', ');
      return `
        <div class="card">
          <h2 class="card-title">Multi-Class &amp; Multi-Subject Teaching Load</h2>
          <p class="card-sub">Synced automatically with the Parent Registration Teachers Directory</p>
          <form onsubmit="window.__jmhss.updateTeacherLoad(event)">
            <div class="form-grid">
              <div>
                <label class="field-label">Class Teacher Section</label>
                <select id="tLoadCT" class="input">
                  <option value="">None</option>
                  ${CLASSES_LIST.map(c => `<option value="${esc(c)}" ${user.classTeacherFor === c ? 'selected' : ''}>${esc(c)}</option>`).join('')}
                </select>
              </div>
              <div>
                <label class="field-label">Specialization</label>
                <input id="tLoadSpec" class="input" value="${esc(user.subjectSpecialization || '')}" />
              </div>
            </div>
            <div style="margin-top:10px;">
              <label class="field-label">Class -&gt; Subject Mappings (comma-separated, e.g. 10-A:Mathematics, 9-A:Algebra)</label>
              <input id="tLoadMap" class="input" value="${esc(currentMapStr)}" />
            </div>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Save Teaching Load</button>
          </form>
        </div>
      `;
    }

    return `
      <div class="card">
        <h2 class="card-title">Assigned Classes &amp; Daily Attendance</h2>
        <p class="card-sub">Classes: ${esc(myClasses.join(', ') || 'All Registered Classes')} · Marking attendance pushes an instant alert to parents.</p>
        ${classStudents.map(s => `
          <div class="row-item">
            <div><strong>${esc(s.name)}</strong> · Class ${esc(s.grade)}${s.section ? '-' + esc(s.section) : ''} · Adm #${esc(s.admissionNo)}</div>
            <div style="display:flex; gap:6px;">
              <button type="button" class="btn-sm btn-ok" onclick="window.__jmhss.markAttendance('${esc(s.id)}', 'PRESENT')">Present</button>
              <button type="button" class="btn-sm btn-err" onclick="window.__jmhss.markAttendance('${esc(s.id)}', 'ABSENT')">Absent</button>
            </div>
          </div>
        `).join('') || '<p class="muted-small">No students enrolled yet.</p>'}
      </div>
    `;
  }

  function renderDriverPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    const route = state.vans.find(v => v.id === user.assignedRouteId || v.driverId === user.id || (user.vanName && v.busName.toLowerCase() === user.vanName.toLowerCase()));
    const passengers = route ? state.students.filter(s => s.usesSchoolVan && (s.vanRouteId === route.id || s.vanName.toLowerCase() === route.busName.toLowerCase())) : [];

    return `
      <div class="card">
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
          <div>
            <h2 class="card-title">Driver Console · ${esc(route ? route.busName : (user.vanName || 'Unassigned Bus'))}</h2>
            <p class="card-sub">${route ? `${esc(route.vehicleNumber)} · GPS: ${route.lat.toFixed(4)}, ${route.lng.toFixed(4)} · ${route.speedKmh} km/h` : 'Set your Bus Name below to sync live GPS'}</p>
          </div>
          <span class="badge ${route && route.isActive ? 'badge-ok' : 'badge-warn'}">${route && route.isActive ? 'LIVE TRIP' : 'IDLE'}</span>
        </div>

        <form onsubmit="window.__jmhss.driverRenameBus(event)" style="margin-top:14px; display:flex; gap:10px; flex-wrap:wrap;">
          <input id="drvBusRenameInput" class="input" style="max-width:260px;" value="${esc(route ? route.busName : (user.vanName || ''))}" placeholder="Enter Bus Name (e.g. Van 1)" required />
          <button type="submit" class="btn btn-outline">Change Bus Name (Syncs Quick Select)</button>
        </form>

        ${route ? `
          <div style="margin-top:14px; display:flex; gap:10px; flex-wrap:wrap;">
            <button type="button" class="btn ${route.isActive ? 'btn-err' : 'btn-primary'}" onclick="window.__jmhss.toggleDriverTrip('${esc(route.id)}')">${route.isActive ? 'End Trip' : 'Start Trip (Live GPS)'}</button>
            <button type="button" class="btn btn-blue" onclick="window.__jmhss.advanceDriverStop('${esc(route.id)}')">Advance Stop (${esc(route.nextStop)})</button>
            ${IS_DEMO ? `<button type="button" class="btn btn-outline" onclick="window.__jmhss.simulateDemoGps('${esc(route.id)}')">Simulate GPS Step (Demo)</button>` : ''}
          </div>
          <div id="driverBusMap" class="map-canvas" style="margin-top:14px;"></div>
        ` : ''}
      </div>

      <div class="card">
        <h2 class="card-title">Assigned Bus Passengers (${passengers.length})</h2>
        ${passengers.map(p => `
          <div class="row-item">
            <div><strong>${esc(p.name)}</strong> (${esc(p.grade)}${p.section ? '-' + esc(p.section) : ''}) · Stop: ${esc(p.vanStop || 'Campus')}</div>
            <button type="button" class="btn-sm ${p.boarded ? 'btn-ok' : ''}" onclick="window.__jmhss.toggleBoarded('${esc(p.id)}')">${p.boarded ? 'On-Board ✓' : 'Mark Boarded'}</button>
          </div>
        `).join('') || '<p class="muted-small">No students assigned to this bus yet.</p>'}
      </div>
    `;
  }

  function renderPrincipalPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    const today = new Date().toISOString().slice(0, 10);
    const teachers = state.users.filter(u => u.role === 'TEACHER');
    const staff = state.users.filter(u => u.role === 'MANAGEMENT');
    const drivers = state.users.filter(u => u.role === 'DRIVER');
    const presentToday = state.attendance.filter(a => a.date === today && a.status === 'PRESENT').length;
    const absentToday = state.attendance.filter(a => a.date === today && a.status === 'ABSENT').length;
    const activeVans = state.vans.filter(v => v.isActive).length;

    if (state.activeTab === 'fleet') {
      return `
        <div class="card">
          <h2 class="card-title">School Fleet Management &amp; Driver Bus Assignment</h2>
          <p class="card-sub">Change any driver's bus name directly — immediately reflected in Parent Quick Select.</p>
          ${state.vans.map(v => `
            <div class="subpanel" style="margin-top:10px;">
              <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px;">
                <div><strong>${esc(v.busName)}</strong> (${esc(v.vehicleNumber)}) · Driver: ${esc(v.driverName)} (${esc(v.driverPhone)})</div>
                <span class="badge ${v.isActive ? 'badge-ok' : 'badge-warn'}">${v.isActive ? 'ACTIVE' : 'INACTIVE'}</span>
              </div>
              <form onsubmit="window.__jmhss.principalRenameBus(event, '${esc(v.id)}')" style="margin-top:8px; display:flex; gap:8px; flex-wrap:wrap;">
                <input id="pBusInput_${esc(v.id)}" class="input" style="max-width:220px;" value="${esc(v.busName)}" required />
                <button type="submit" class="btn-sm">Update Bus Name</button>
              </form>
            </div>
          `).join('') || '<p class="muted-small">No vans registered yet.</p>'}

          <form onsubmit="window.__jmhss.principalAddVan(event)" class="subpanel" style="margin-top:16px;">
            <h3 class="sub-title">Add New School Van</h3>
            <div class="form-grid">
              <input id="nvBusName" class="input" required placeholder="Bus Name (e.g. Van 5)" />
              <input id="nvVehicle" class="input" required placeholder="Vehicle No (TN 39 J 1005)" />
              <input id="nvDriver" class="input" required placeholder="Driver Name" />
              <input id="nvPhone" class="input" required placeholder="Driver Phone" />
            </div>
            <button type="submit" class="btn btn-primary" style="margin-top:10px;">Add School Van</button>
          </form>
        </div>
      `;
    }

    if (state.activeTab === 'people') {
      const pending = state.users.filter(u => u.status === 'PENDING');
      return `
        <div class="card">
          <h2 class="card-title">Pending Account Approvals (${pending.length})</h2>
          ${pending.map(u => `
            <div class="row-item">
              <div><strong>${esc(u.name)}</strong> (${esc(u.role)}) · ${esc(u.phone)}</div>
              <div style="display:flex; gap:6px;">
                <button type="button" class="btn-sm btn-ok" onclick="window.__jmhss.approveUser('${esc(u.id)}')">Approve</button>
                <button type="button" class="btn-sm btn-err" onclick="window.__jmhss.rejectUser('${esc(u.id)}')">Reject</button>
              </div>
            </div>
          `).join('') || '<p class="muted-small">No pending accounts.</p>'}
        </div>

        <div class="card">
          <h2 class="card-title">Faculty &amp; Driver Directory</h2>
          ${teachers.map(tc => `
            <div class="row-item">
              <div><strong>${esc(tc.name)}</strong> · ${esc(tc.classTeacherFor ? 'CT ' + tc.classTeacherFor : 'Subject Teacher')} · ${esc(tc.subjectSpecialization || '')}</div>
              <span class="badge badge-info">${esc(tc.phone)}</span>
            </div>
          `).join('') || '<p class="muted-small">No teachers registered yet.</p>'}
          ${drivers.map(d => `
            <div class="row-item">
              <div><strong>Driver: ${esc(d.name)}</strong> · Bus: ${esc(d.vanName || 'Unassigned')}</div>
              <span class="badge badge-ok">${esc(d.phone)}</span>
            </div>
          `).join('')}
        </div>
      `;
    }

    if (state.activeTab === 'comms') {
      return `
        <div class="card">
          <h2 class="card-title">Principal Final Leave Sanctions</h2>
          ${state.leaves.map(l => `
            <div class="row-item">
              <div><strong>${esc(l.studentName)} (${esc(l.classSection)})</strong> · ${esc(l.startDate)} to ${esc(l.endDate)} · ${esc(l.reason)}</div>
              <div style="display:flex; gap:6px; align-items:center;">
                <span class="badge badge-info">${esc(l.status)}</span>
                ${l.status !== 'PRINCIPAL_APPROVED' && l.status !== 'REJECTED' ? `
                  <button type="button" class="btn-sm btn-ok" onclick="window.__jmhss.principalSanction('${esc(l.id)}', true)">Sanction</button>
                  <button type="button" class="btn-sm btn-err" onclick="window.__jmhss.principalSanction('${esc(l.id)}', false)">Decline</button>
                ` : ''}
              </div>
            </div>
          `).join('') || '<p class="muted-small">No leave requests.</p>'}
        </div>

        <div class="card">
          <h2 class="card-title">School Circulars &amp; Emergency Alert Dispatch</h2>
          <form onsubmit="window.__jmhss.principalNotice(event)">
            <div class="form-grid">
              <input id="pnTitle" class="input" required placeholder="Announcement / Alert Title" />
              <select id="pnType" class="input">
                <option value="CIRCULAR">School Announcement</option>
                <option value="EMERGENCY">EMERGENCY NOTIFICATION (Global Banner)</option>
              </select>
            </div>
            <div style="margin-top:10px;"><input id="pnBody" class="input" required placeholder="Full message details..." /></div>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Dispatch Broadcast</button>
          </form>
        </div>
      `;
    }

    return `
      <div class="kpi-grid">
        <div class="kpi-box"><div class="kpi-val">${state.students.length}</div><div class="kpi-lbl">Total Students</div></div>
        <div class="kpi-box"><div class="kpi-val">${teachers.length}</div><div class="kpi-lbl">Total Teachers</div></div>
        <div class="kpi-box"><div class="kpi-val">${staff.length}</div><div class="kpi-lbl">Total Staff</div></div>
        <div class="kpi-box"><div class="kpi-val">${presentToday} / ${absentToday}</div><div class="kpi-lbl">Present / Absent Today</div></div>
        <div class="kpi-box"><div class="kpi-val">${state.vans.length}</div><div class="kpi-lbl">Total School Vans</div></div>
        <div class="kpi-box"><div class="kpi-val">${activeVans} / ${state.vans.length - activeVans}</div><div class="kpi-lbl">Active / Inactive Vans</div></div>
      </div>

      <div class="card" style="margin-top:16px;">
        <h2 class="card-title">Academic &amp; Class Attendance Summary</h2>
        ${renderMarksSvgChart(state.marks)}
        <p class="muted-small" style="margin-top:10px;">Recent Notices (${state.notices.length}) · Exam Marks Entries (${state.marks.length})</p>
      </div>
    `;
  }

  function renderManagementPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    return `
      <div class="card">
        <h2 class="card-title">Office Administration &amp; Circulars</h2>
        <form onsubmit="window.__jmhss.officePublishNotice(event)">
          <div class="form-grid">
            <input id="ofTitle" class="input" required placeholder="Circular Title" />
            <input id="ofAudience" class="input" required value="ALL" placeholder="Audience (ALL / PARENTS)" />
          </div>
          <div style="margin-top:10px;"><input id="ofBody" class="input" required placeholder="Circular content..." /></div>
          <button type="submit" class="btn btn-primary" style="margin-top:12px;">Publish Official Circular</button>
        </form>
      </div>
      <div class="card">
        <h2 class="card-title">Published Exam Schedules (${state.examSchedules.length})</h2>
        ${state.examSchedules.map(ex => `<div class="row-item"><div><strong>${esc(ex.examName)}</strong> · ${esc(ex.subject)} (${esc(ex.targetClass)})</div><span class="badge badge-info">${esc(ex.date)}</span></div>`).join('') || '<p class="muted-small">No exam schedules added.</p>'}
      </div>
    `;
  }

  function renderCorrespondentPortal(user) {
    if (state.activeTab === 'settings') return renderSettingsTab(user);
    return `
      <div class="card">
        <h2 class="card-title">Correspondent Executive Oversight</h2>
        <p class="card-sub">Jayanthi Gardens Educational Trust · Tiruppur</p>
        <div class="kpi-grid">
          <div class="kpi-box"><div class="kpi-val">${state.students.length}</div><div class="kpi-lbl">Students</div></div>
          <div class="kpi-box"><div class="kpi-val">${state.users.length}</div><div class="kpi-lbl">Portal Users</div></div>
          <div class="kpi-box"><div class="kpi-val">${state.vans.length}</div><div class="kpi-lbl">Fleet Vans</div></div>
        </div>
        <form onsubmit="window.__jmhss.correspondentDirective(event)" style="margin-top:16px;">
          <input id="corTitle" class="input" required placeholder="Trust Directive Title" />
          <input id="corBody" class="input" style="margin-top:8px;" required placeholder="Executive directive to campus..." />
          <button type="submit" class="btn btn-primary" style="margin-top:10px;">Publish Trust Directive</button>
        </form>
      </div>
    `;
  }

  function renderSettingsTab(user) {
    return `
      <div class="card">
        <h2 class="card-title">Automatic Data Backup &amp; Restore</h2>
        <p class="card-sub">Mode: <strong>${IS_DEMO ? 'Interactive Demo' : 'Live Production'}</strong> · Last Backup: ${esc(state.lastBackup || 'Auto-synced')}</p>
        <div style="display:flex; gap:10px; flex-wrap:wrap; margin-top:12px;">
          <button type="button" class="btn btn-primary" onclick="window.__jmhss.manualBackup()">Back Up Now (Count: ${state.backupCount})</button>
          <button type="button" class="btn btn-outline" onclick="window.__jmhss.downloadJsonBackup()">Download JSON Backup</button>
          <button type="button" class="btn btn-outline" onclick="window.__jmhss.restoreLatestBackup()">Restore Latest Snapshot</button>
          ${IS_DEMO ? `<button type="button" class="btn btn-outline" onclick="window.__jmhss.resetDemo()">Reset Demo Data</button>` : ''}
        </div>
      </div>

      <div class="card">
        <h2 class="card-title">Notifications &amp; Account (${esc(user.name)})</h2>
        ${state.notifications.slice(0, 8).map(n => `<div class="row-item"><span>${esc(n)}</span></div>`).join('') || '<p class="muted-small">No notifications yet.</p>'}
      </div>
    `;
  }

  function renderMarksSvgChart(marksList) {
    if (!marksList || !marksList.length) return '';
    const points = marksList.map((m, i) => {
      const vals = Object.values(m.scores || {});
      const avg = vals.length ? Math.round(vals.reduce((a, b) => a + b, 0) / vals.length) : 0;
      return { label: m.examName, avg, i };
    });
    const w = 520, h = 150, pad = 28;
    const stepX = points.length > 1 ? (w - pad * 2) / (points.length - 1) : 0;
    const polyPts = points.map((p, idx) => {
      const x = points.length === 1 ? w / 2 : pad + idx * stepX;
      const y = h - pad - ((p.avg / 100) * (h - pad * 2));
      return `${x},${y}`;
    }).join(' ');

    return `
      <svg viewBox="0 0 ${w} ${h}" style="width:100%; max-width:560px; height:auto; display:block; margin-top:8px;">
        <polyline fill="none" stroke="#315E91" stroke-width="3" points="${polyPts}" />
        ${points.map((p, idx) => {
          const x = points.length === 1 ? w / 2 : pad + idx * stepX;
          const y = h - pad - ((p.avg / 100) * (h - pad * 2));
          return `<circle cx="${x}" cy="${y}" r="5" fill="#14243A" /><text x="${x}" y="${y - 10}" text-anchor="middle" font-size="11" fill="#315E91" font-weight="700">${p.avg}%</text><text x="${x}" y="${h - 8}" text-anchor="middle" font-size="10" fill="#778397">${esc(p.label.slice(0, 12))}</text>`;
        }).join('')}
      </svg>
    `;
  }

  function ensureLeafletLoaded() {
    if (typeof L !== 'undefined') return Promise.resolve(true);
    if (leafletLoadingPromise) return leafletLoadingPromise;
    leafletLoadingPromise = new Promise((resolve) => {
      const css = document.createElement('link');
      css.rel = 'stylesheet';
      css.href = 'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css';
      document.head.appendChild(css);

      const loadScript = (src, onFail) => {
        const s = document.createElement('script');
        s.src = src;
        s.async = true;
        s.onload = () => resolve(typeof L !== 'undefined');
        s.onerror = onFail;
        document.head.appendChild(s);
      };
      loadScript('https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js', () => {
        loadScript('https://unpkg.com/leaflet@1.9.4/dist/leaflet.js', () => resolve(false));
      });
    });
    return leafletLoadingPromise;
  }

  function renderInstantSvgMap(targetEl, route, stopCoords, stopName, campusPos) {
    const lats = [stopCoords[0], route.lat, campusPos[0]];
    const lngs = [stopCoords[1], route.lng, campusPos[1]];
    const minLat = Math.min(...lats) - 0.012, maxLat = Math.max(...lats) + 0.012;
    const minLng = Math.min(...lngs) - 0.012, maxLng = Math.max(...lngs) + 0.012;
    const proj = (la, ln) => {
      const x = 60 + ((ln - minLng) / (maxLng - minLng || 0.02)) * 480;
      const y = 210 - ((la - minLat) / (maxLat - minLat || 0.02)) * 160;
      return [Math.round(x), Math.round(y)];
    };
    const [sx, sy] = proj(stopCoords[0], stopCoords[1]);
    const [bx, by] = proj(route.lat, route.lng);
    const [cx, cy] = proj(campusPos[0], campusPos[1]);
    const dist = haversineMeters(route.lat, route.lng, stopCoords[0], stopCoords[1]);
    targetEl.innerHTML = `
      <div style="position:relative; width:100%; height:100%; background:#EEF3F9; overflow:hidden;">
        <svg viewBox="0 0 600 250" style="width:100%; height:100%; display:block;">
          <defs>
            <pattern id="gGrid" width="30" height="30" patternUnits="userSpaceOnUse">
              <path d="M 30 0 L 0 0 0 30" fill="none" stroke="#DCE5F0" stroke-width="1"/>
            </pattern>
          </defs>
          <rect width="600" height="250" fill="url(#gGrid)" />
          <circle cx="${sx}" cy="${sy}" r="38" fill="rgba(49,94,145,0.14)" stroke="#315E91" stroke-dasharray="5,5" stroke-width="1.5" />
          <polyline fill="none" stroke="#315E91" stroke-width="4" stroke-linecap="round" points="${sx},${sy} ${bx},${by} ${cx},${cy}" />
          <circle cx="${cx}" cy="${cy}" r="8" fill="#6D28D9" stroke="#FFF" stroke-width="2" />
          <text x="${cx}" y="${cy - 13}" text-anchor="middle" font-size="11" font-weight="700" fill="#14243A">JMHSS Campus</text>
          <circle cx="${sx}" cy="${sy}" r="8" fill="#27845B" stroke="#FFF" stroke-width="2" />
          <text x="${sx}" y="${sy + 20}" text-anchor="middle" font-size="11" font-weight="700" fill="#27845B">${esc(stopName)}</text>
          <circle cx="${bx}" cy="${by}" r="18" fill="rgba(49,94,145,0.22)" />
          <circle cx="${bx}" cy="${by}" r="11" fill="#14243A" stroke="#FFF" stroke-width="2.5" />
          <text x="${bx}" y="${by - 16}" text-anchor="middle" font-size="12" font-weight="800" fill="#14243A">${esc(route.busName)} (${route.speedKmh} km/h)</text>
        </svg>
        <div style="position:absolute; bottom:10px; left:10px; background:rgba(20,36,58,0.92); color:#FFF; padding:5px 10px; border-radius:8px; font-size:11px; font-weight:600;">
          Instant Tiruppur GPS Radar · ~${dist}m to ${esc(stopName)}
        </div>
      </div>
    `;
  }

  function initVisibleMaps(user) {
    const parentMapEl = document.getElementById('parentBusMap');
    const driverMapEl = document.getElementById('driverBusMap');
    const targetEl = parentMapEl || driverMapEl;
    if (!targetEl) return;

    let route = null;
    let stopCoords = TIRUPPUR_STOPS['JMHSS Campus'];
    let stopName = 'JMHSS Campus';

    if (parentMapEl) {
      const myStudents = state.students.filter(s => (user.linkedStudentIds || []).includes(s.id) || s.parentPhone === user.phone);
      const child = myStudents[Math.min(state.selectedChildIdx, Math.max(0, myStudents.length - 1))];
      if (!child || !child.usesSchoolVan) return;
      route = state.vans.find(v => v.id === child.vanRouteId || (child.vanName && v.busName.toLowerCase() === child.vanName.toLowerCase()));
      stopName = child.vanStop || 'Arulpuram';
      stopCoords = TIRUPPUR_STOPS[stopName] || TIRUPPUR_STOPS['Arulpuram'];
    } else if (driverMapEl) {
      route = state.vans.find(v => v.id === user.assignedRouteId || v.driverId === user.id || (user.vanName && v.busName.toLowerCase() === user.vanName.toLowerCase()));
    }
    if (!route) return;

    const busPos = [route.lat, route.lng];
    const campusPos = TIRUPPUR_STOPS['JMHSS Campus'];

    // 1. Render built-in Tiruppur GPS Radar at 0ms (zero network delay)
    renderInstantSvgMap(targetEl, route, stopCoords, stopName, campusPos);

    // 2. Lazy-load Leaflet only when user opens the map screen
    ensureLeafletLoaded().then((loaded) => {
      const freshTarget = document.getElementById(targetEl.id);
      if (!loaded || !freshTarget || typeof L === 'undefined') return;
      if (leafletMapInstance) {
        try { leafletMapInstance.remove(); } catch (_) {}
        leafletMapInstance = null;
      }
      freshTarget.innerHTML = '';
      leafletMapInstance = L.map(freshTarget).setView(busPos, 13);
      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(leafletMapInstance);
      L.polyline([stopCoords, busPos, campusPos], { color: '#315E91', weight: 4 }).addTo(leafletMapInstance);
      L.circle(stopCoords, { radius: 500, color: '#315E91', fillOpacity: 0.12 }).addTo(leafletMapInstance);
      L.marker(busPos).addTo(leafletMapInstance).bindPopup(`<b>${esc(route.busName)}</b><br>${esc(route.vehicleNumber)} · ${route.speedKmh} km/h`).openPopup();
      L.marker(stopCoords).addTo(leafletMapInstance).bindPopup(`Stop: ${esc(stopName)}`);
      L.marker(campusPos).addTo(leafletMapInstance).bindPopup('JMHSS Campus, Tiruppur');
      leafletMapInstance.fitBounds([busPos, stopCoords, campusPos], { padding: [26, 26] });
    });
  }

  window.__jmhss = {
    installWebApk() {
      if (!deferredInstallPrompt) return;
      deferredInstallPrompt.prompt();
      deferredInstallPrompt.userChoice.then(() => { deferredInstallPrompt = null; render(); });
    },
    toggleTheme() {
      const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
      if (isDark) {
        document.documentElement.removeAttribute('data-theme');
        localStorage.setItem('jmhss_site_theme', 'light');
      } else {
        document.documentElement.setAttribute('data-theme', 'dark');
        localStorage.setItem('jmhss_site_theme', 'dark');
      }
      render();
    },
    setAuthTab(tab) { state.authTab = tab; saveState(state); render(); },
    setTab(tab) { state.activeTab = tab; saveState(state); render(); },
    setPersona(p) { state.activePersona = p; state.activeTab = 'overview'; saveState(state); render(); },
    selectChild(i) { state.selectedChildIdx = i; saveState(state); render(); },
    signOut() { state.currentUserId = null; state.activeTab = 'overview'; commitAndRender('Signed out'); },
    dismissEmergency(id) { state.dismissedEmergencyId = id; commitAndRender(); },
    onLoginRoleChange(val) {
      const box = document.getElementById('driverBusLoginBox');
      if (box) box.style.display = val === 'DRIVER' ? 'block' : 'none';
    },
    onRegRoleChange(val) {
      const p = document.getElementById('regParentSection');
      const tEl = document.getElementById('regTeacherSection');
      const d = document.getElementById('regDriverSection');
      if (p) p.style.display = val === 'PARENT' ? 'block' : 'none';
      if (tEl) tEl.style.display = val === 'TEACHER' ? 'block' : 'none';
      if (d) d.style.display = val === 'DRIVER' ? 'block' : 'none';
    },
    toggleRegVanFields(val) {
      const b = document.getElementById('regVanBox');
      if (b) b.style.display = val === 'VAN' ? 'block' : 'none';
    },
    refreshRegTeachers() {
      const box = document.getElementById('regTeachersPreview');
      const clsEl = document.getElementById('regChildClass');
      if (!box || !clsEl) return;
      const cls = clsEl.value;
      const list = getTeachersForClass(cls);
      box.innerHTML = list.length
        ? list.map(tc => `<div class="row-item"><div><strong>${esc(tc.name)}</strong> · ${esc((tc.classSubjectsMap && tc.classSubjectsMap[cls]) || tc.subjectSpecialization || 'Teacher')}</div><span class="badge badge-info">${esc(tc.phone)}</span></div>`).join('')
        : `<p class="muted-small">No teachers registered for ${esc(cls)} yet.</p>`;
    },
    handleLogin(e) {
      e.preventDefault();
      const role = document.getElementById('loginRole').value;
      const idVal = document.getElementById('loginId').value.trim().toLowerCase();
      const busVal = (document.getElementById('loginBusName')?.value || '').trim();
      let found = state.users.find(u =>
        u.role === role && (u.phone.toLowerCase() === idVal || (u.email || '').toLowerCase() === idVal || u.name.toLowerCase() === idVal)
      );
      if (!found && role === 'PARENT') {
        const st = state.students.find(s => s.admissionNo.toLowerCase() === idVal);
        if (st) found = state.users.find(u => u.phone === st.parentPhone || (u.linkedStudentIds || []).includes(st.id));
      }
      if (!found) { showToast('Account not found for selected role. Please use New Registration.'); return; }
      if (role === 'DRIVER' && busVal) { upsertDriverBusName(found, busVal); }
      state.currentUserId = found.id;
      state.activeTab = 'overview';
      commitAndRender('Signed in as ' + found.name);
    },
    handleRegister(e) {
      e.preventDefault();
      const role = document.getElementById('regRole').value;
      const name = document.getElementById('regName').value.trim();
      const phone = document.getElementById('regPhone').value.trim();
      const email = document.getElementById('regEmail').value.trim();
      if (!name || !phone) return;
      if (role === 'PRINCIPAL' && state.users.some(u => u.role === 'PRINCIPAL')) { showToast('Principal account already exists'); return; }
      if (role === 'CORRESPONDENT' && state.users.some(u => u.role === 'CORRESPONDENT')) { showToast('Correspondent account already exists'); return; }

      const newUser = {
        id: 'u-' + Date.now(),
        name, phone, email, role,
        status: (role === 'PRINCIPAL' || role === 'CORRESPONDENT' || role === 'PARENT') ? 'ACTIVE' : 'PENDING',
        isAlsoParent: role === 'TEACHER' && Boolean(document.getElementById('regTeacherAlsoParent')?.checked),
        linkedStudentIds: []
      };

      if (role === 'PARENT') {
        const cName = document.getElementById('regChildName').value.trim() || 'Student';
        const cAdm = document.getElementById('regChildAdm').value.replace(/\D/g, '') || String(Math.floor(1000 + Math.random() * 8999));
        const cCls = document.getElementById('regChildClass').value;
        const parts = cCls.split('-');
        const usesVan = document.getElementById('regChildTransport').value === 'VAN';
        const vanName = usesVan ? document.getElementById('regChildVanName').value.trim() : '';
        const vanStop = usesVan ? document.getElementById('regChildStop').value : '';
        const matched = vanName ? state.vans.find(v => v.busName.toLowerCase() === vanName.toLowerCase()) : null;
        const stId = 's-' + Date.now();
        state.students.push({
          id: stId, name: cName, admissionNo: cAdm,
          grade: parts[0] || cCls, section: parts[1] || '',
          rollNo: state.students.length + 1,
          parentPhone: phone, parentName: name,
          usesSchoolVan: usesVan, vanName, vanRouteId: matched ? matched.id : '', vanStop, boarded: false
        });
        newUser.linkedStudentIds.push(stId);
      } else if (role === 'TEACHER') {
        newUser.classTeacherFor = document.getElementById('regTeacherCT').value;
        newUser.subjectSpecialization = document.getElementById('regTeacherSpec').value.trim();
        const rawMap = document.getElementById('regTeacherClassMap').value.trim();
        const mapObj = {};
        rawMap.split(',').forEach(pair => {
          const [cls, sub] = pair.split(':').map(x => (x || '').trim());
          if (cls && sub) mapObj[cls] = sub;
        });
        newUser.classSubjectsMap = mapObj;
        newUser.subjectClasses = Object.keys(mapObj);
      } else if (role === 'DRIVER') {
        const bName = document.getElementById('regDriverBusName').value.trim();
        upsertDriverBusName(newUser, bName);
      }

      state.users.push(newUser);
      state.currentUserId = newUser.id;
      commitAndRender('Registration complete!');
    },
    quickDemoLogin(uid) {
      if (!IS_DEMO) return;
      state.currentUserId = uid;
      state.activeTab = 'overview';
      commitAndRender('Switched Demo Account');
    },
    resetDemo() {
      if (!IS_DEMO) return;
      state = createDemoSeedState();
      commitAndRender('Demo Tiruppur data reset to defaults');
    },
    updateChildTransport(e, studentId) {
      e.preventDefault();
      const st = state.students.find(s => s.id === studentId);
      if (!st) return;
      const usesVan = document.getElementById('pUsesVan').value === 'true';
      const vanName = usesVan ? document.getElementById('pVanName').value.trim() : '';
      const matched = vanName ? state.vans.find(v => v.busName.toLowerCase() === vanName.toLowerCase()) : null;
      st.usesSchoolVan = usesVan;
      st.vanName = vanName;
      st.vanRouteId = matched ? matched.id : '';
      st.vanStop = usesVan ? document.getElementById('pVanStop').value : '';
      commitAndRender('Transport preference updated');
    },
    submitLeave(e, studentId) {
      e.preventDefault();
      const st = state.students.find(s => s.id === studentId);
      if (!st) return;
      state.leaves.unshift({
        id: 'lv-' + Date.now(), studentId: st.id, studentName: st.name,
        classSection: st.grade + (st.section ? '-' + st.section : ''),
        startDate: document.getElementById('lvStart').value,
        endDate: document.getElementById('lvEnd').value,
        reason: document.getElementById('lvReason').value.trim(),
        status: 'PENDING'
      });
      commitAndRender('Leave submitted to Class Teacher');
    },
    markAttendance(studentId, status) {
      const today = new Date().toISOString().slice(0, 10);
      const st = state.students.find(s => s.id === studentId);
      const u = currentUser();
      const existing = state.attendance.find(a => a.studentId === studentId && a.date === today);
      if (existing) { existing.status = status; existing.markedBy = u ? u.name : 'Teacher'; }
      else { state.attendance.unshift({ id: 'att-' + Date.now(), studentId, date: today, status, markedBy: u ? u.name : 'Teacher', reason: '' }); }
      if (st) state.notifications.unshift(`Attendance marked for ${st.name}: ${status}`);
      commitAndRender(`Marked ${status} & notified parent`);
    },
    teacherAddMark(e) {
      e.preventDefault();
      const sid = document.getElementById('mkStudent').value;
      const examName = document.getElementById('mkExam').value.trim();
      const subj = document.getElementById('mkSubject').value.trim();
      const score = parseInt(document.getElementById('mkScore').value, 10);
      const existing = state.marks.find(m => m.studentId === sid && m.examName.toLowerCase() === examName.toLowerCase());
      if (existing) existing.scores[subj] = score;
      else state.marks.push({ id: 'mk-' + Date.now(), studentId: sid, examName, scores: { [subj]: score } });
      commitAndRender('Exam mark saved');
    },
    teacherAssignHomework(e) {
      e.preventDefault();
      const u = currentUser();
      state.homework.unshift({
        id: 'hw-' + Date.now(),
        title: document.getElementById('hwTitle').value.trim(),
        subject: document.getElementById('hwSubject').value.trim(),
        description: document.getElementById('hwDesc').value.trim(),
        targetClasses: [document.getElementById('hwClass').value],
        dueDate: document.getElementById('hwDue').value,
        teacherName: u ? u.name : 'Teacher'
      });
      commitAndRender('Homework assigned');
    },
    teacherReviewLeave(id, approve) {
      const lv = state.leaves.find(l => l.id === id);
      if (lv) lv.status = approve ? 'TEACHER_APPROVED' : 'REJECTED';
      commitAndRender(approve ? 'Forwarded to Principal' : 'Leave declined');
    },
    teacherPostAnnouncement(e) {
      e.preventDefault();
      const u = currentUser();
      state.gradeAnnouncements.unshift({
        id: 'ga-' + Date.now(),
        title: document.getElementById('gaTitle').value.trim(),
        message: document.getElementById('gaMsg').value.trim(),
        targetClass: document.getElementById('gaClass').value,
        priority: 'IMPORTANT',
        sender: u ? u.name : 'Teacher',
        date: new Date().toISOString().slice(0, 10)
      });
      commitAndRender('Announcement sent to parents');
    },
    updateTeacherLoad(e) {
      e.preventDefault();
      const u = currentUser();
      if (!u) return;
      u.classTeacherFor = document.getElementById('tLoadCT').value;
      u.subjectSpecialization = document.getElementById('tLoadSpec').value.trim();
      const mapObj = {};
      document.getElementById('tLoadMap').value.split(',').forEach(pair => {
        const [cls, sub] = pair.split(':').map(x => (x || '').trim());
        if (cls && sub) mapObj[cls] = sub;
      });
      u.classSubjectsMap = mapObj;
      u.subjectClasses = Object.keys(mapObj);
      commitAndRender('Teaching load saved');
    },
    driverRenameBus(e) {
      e.preventDefault();
      const u = currentUser();
      if (!u) return;
      const val = document.getElementById('drvBusRenameInput').value.trim();
      upsertDriverBusName(u, val);
      commitAndRender(`Bus renamed to '${val}' (Quick Select synced)`);
    },
    toggleDriverTrip(routeId) {
      const r = state.vans.find(v => v.id === routeId);
      if (r) { r.isActive = !r.isActive; r.speedKmh = r.isActive ? 30 : 0; }
      commitAndRender(r && r.isActive ? 'Live GPS trip started' : 'Trip ended');
    },
    advanceDriverStop(routeId) {
      const r = state.vans.find(v => v.id === routeId);
      if (!r || !r.stops.length) return;
      const curIdx = r.stops.indexOf(r.nextStop);
      const next = r.stops[(curIdx + 1) % r.stops.length];
      r.nextStop = next;
      const coords = TIRUPPUR_STOPS[next];
      if (coords) { r.lat = coords[0]; r.lng = coords[1]; }
      commitAndRender('Approaching ' + next);
    },
    simulateDemoGps(routeId) {
      if (!IS_DEMO) return;
      const r = state.vans.find(v => v.id === routeId);
      if (!r) return;
      const entries = Object.entries(TIRUPPUR_STOPS);
      state.gpsStepIdx = (state.gpsStepIdx + 1) % entries.length;
      const [name, coords] = entries[state.gpsStepIdx];
      r.isActive = true;
      r.lat = coords[0];
      r.lng = coords[1];
      r.speedKmh = 34;
      r.nextStop = name;
      commitAndRender('Simulated GPS moved to ' + name);
    },
    toggleBoarded(studentId) {
      const s = state.students.find(st => st.id === studentId);
      if (s) s.boarded = !s.boarded;
      commitAndRender();
    },
    principalRenameBus(e, vanId) {
      e.preventDefault();
      const v = state.vans.find(x => x.id === vanId);
      const val = document.getElementById('pBusInput_' + vanId).value.trim();
      if (!v || !val) return;
      const old = v.busName;
      v.busName = val;
      const drv = state.users.find(u => u.id === v.driverId || u.assignedRouteId === v.id);
      if (drv) drv.vanName = val;
      state.students.forEach(s => { if (s.vanRouteId === v.id || s.vanName.toLowerCase() === old.toLowerCase()) s.vanName = val; });
      commitAndRender(`Bus renamed to '${val}'`);
    },
    principalAddVan(e) {
      e.preventDefault();
      const busName = document.getElementById('nvBusName').value.trim();
      state.vans.push({
        id: 'van-' + Date.now(), busName,
        vehicleNumber: document.getElementById('nvVehicle').value.trim(),
        driverId: '', driverName: document.getElementById('nvDriver').value.trim(),
        driverPhone: document.getElementById('nvPhone').value.trim(),
        isActive: false, lat: 11.0545, lng: 77.3482, speedKmh: 0,
        nextStop: 'JMHSS Campus', stops: ['Arulpuram', 'Palladam Road', 'JMHSS Campus']
      });
      commitAndRender('Added ' + busName);
    },
    approveUser(id) { const u = state.users.find(x => x.id === id); if (u) u.status = 'ACTIVE'; commitAndRender('Account approved'); },
    rejectUser(id) { state.users = state.users.filter(x => x.id !== id); commitAndRender('Account declined'); },
    principalSanction(id, approve) { const lv = state.leaves.find(l => l.id === id); if (lv) lv.status = approve ? 'PRINCIPAL_APPROVED' : 'REJECTED'; commitAndRender(approve ? 'Leave sanctioned' : 'Leave declined'); },
    principalNotice(e) {
      e.preventDefault();
      const type = document.getElementById('pnType').value;
      const rawTitle = document.getElementById('pnTitle').value.trim();
      const title = type === 'EMERGENCY' ? `EMERGENCY: ${rawTitle}` : rawTitle;
      state.notices.unshift({
        id: 'n-' + Date.now(), title, content: document.getElementById('pnBody').value.trim(),
        category: type, audience: 'ALL', author: currentUser()?.name || 'Principal', date: new Date().toISOString().slice(0, 10)
      });
      commitAndRender(type === 'EMERGENCY' ? 'Emergency Alert broadcasted!' : 'Circular published');
    },
    officePublishNotice(e) {
      e.preventDefault();
      state.notices.unshift({
        id: 'n-' + Date.now(), title: document.getElementById('ofTitle').value.trim(),
        content: document.getElementById('ofBody').value.trim(), category: 'CIRCULAR',
        audience: document.getElementById('ofAudience').value.trim(),
        author: currentUser()?.name || 'Office', date: new Date().toISOString().slice(0, 10)
      });
      commitAndRender('Office circular published');
    },
    correspondentDirective(e) {
      e.preventDefault();
      state.notices.unshift({
        id: 'n-' + Date.now(), title: document.getElementById('corTitle').value.trim(),
        content: document.getElementById('corBody').value.trim(), category: 'DIRECTIVE',
        audience: 'ALL', author: currentUser()?.name || 'Correspondent', date: new Date().toISOString().slice(0, 10)
      });
      commitAndRender('Trust directive published');
    },
    manualBackup() {
      state.backupCount += 1;
      state.lastBackup = new Date().toLocaleString();
      localStorage.setItem(BACKUP_KEY, JSON.stringify(state));
      commitAndRender('Snapshot saved (' + state.backupCount + ')');
    },
    downloadJsonBackup() {
      const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `jmhss-${MODE.toLowerCase()}-backup-${new Date().toISOString().slice(0, 10)}.json`;
      a.click();
      URL.revokeObjectURL(url);
      showToast('Backup JSON downloaded');
    },
    restoreLatestBackup() {
      try {
        const raw = localStorage.getItem(BACKUP_KEY);
        if (!raw) { showToast('No backup snapshot found'); return; }
        state = JSON.parse(raw);
        commitAndRender('Latest backup snapshot restored');
      } catch (_) { showToast('Restore failed'); }
    }
  };

  (function applyTheme() {
    const saved = localStorage.getItem('jmhss_site_theme');
    if (saved === 'dark') document.documentElement.setAttribute('data-theme', 'dark');
  })();

  render();
})();
