const { readFileSync } = require("node:fs");
const { test, before, after, beforeEach } = require("node:test");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "demo-no-project";

let testEnv;

before(async () => {
  const [host, port] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host,
      port: Number(port),
      rules: readFileSync("firestore.rules", "utf8"),
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  await testEnv.clearFirestore();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc("principal-1").set({
      name: "Dr. Lakshmi",
      role: "PRINCIPAL",
      status: "APPROVED",
      email: "principal@jayanthimatric.edu.in",
    });
    await db.collection("users").doc("teacher-1").set({
      name: "Prof. Sundararajan",
      role: "TEACHER",
      status: "APPROVED",
      email: "sundar@jayanthimatric.edu.in",
    });
    await db.collection("users").doc("driver-1").set({
      name: "Murugan",
      role: "DRIVER",
      status: "APPROVED",
    });
    await db.collection("users").doc("parent-1").set({
      name: "Ramesh",
      role: "PARENT",
      status: "APPROVED",
    });
    await db.collection("users").doc("parent-2").set({
      name: "Priya",
      role: "PARENT",
      status: "APPROVED",
    });
  });
});

test("unauthenticated users are denied reads and writes everywhere", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("students").doc("s1").get());
  await assertFails(db.collection("timetable_entries").doc("t1").get());
  await assertFails(db.collection("notices").doc("n1").set({
    title: "Fake Notice",
    content: "Should fail",
    category: "CIRCULAR",
  }));
});

test("parent cannot escalate own role or status on update or create", async () => {
  const newDb = testEnv.authenticatedContext("new-user").firestore();
  await assertFails(newDb.collection("users").doc("new-user").set({
    name: "Attacker",
    role: "PRINCIPAL",
    status: "APPROVED",
  }));
  await assertSucceeds(newDb.collection("users").doc("new-user").set({
    name: "New Parent",
    role: "PARENT",
    status: "PENDING",
  }));

  const parentDb = testEnv.authenticatedContext("parent-1").firestore();
  await assertFails(parentDb.collection("users").doc("parent-1").update({
    role: "PRINCIPAL",
  }));
});

test("RBAC enforces attendance, exam marks, and timetable writes", async () => {
  const parentDb = testEnv.authenticatedContext("parent-1").firestore();
  const teacherDb = testEnv.authenticatedContext("teacher-1").firestore();

  await assertFails(parentDb.collection("attendance").doc("a1").set({
    studentId: "s1",
    date: "2026-12-27",
    status: "PRESENT",
  }));

  await assertSucceeds(teacherDb.collection("attendance").doc("a1").set({
    studentId: "s1",
    date: "2026-12-27",
    status: "PRESENT",
  }));

  await assertFails(parentDb.collection("exam_marks").doc("m1").set({
    studentId: "s1",
    examName: "Mid-Term",
    totalMarks: 95,
    maxMarks: 100,
    percentage: 95,
  }));

  await assertSucceeds(teacherDb.collection("exam_marks").doc("m1").set({
    studentId: "s1",
    examName: "Mid-Term",
    totalMarks: 95,
    maxMarks: 100,
    percentage: 95,
  }));

  await assertFails(parentDb.collection("timetable_entries").doc("tt1").set({
    classSection: "10-A",
    dayOfWeek: "MON",
    periodNumber: 1,
    startTime: "09:00 AM",
    endTime: "09:45 AM",
    subject: "Mathematics",
  }));

  await assertSucceeds(teacherDb.collection("timetable_entries").doc("tt1").set({
    classSection: "10-A",
    dayOfWeek: "MON",
    periodNumber: 1,
    startTime: "09:00 AM",
    endTime: "09:45 AM",
    subject: "Mathematics",
  }));

  await assertSucceeds(parentDb.collection("timetable_entries").doc("tt1").get());
});

test("leave workflow enforces step-by-step approval hierarchy", async () => {
  const parentDb = testEnv.authenticatedContext("parent-1").firestore();
  const teacherDb = testEnv.authenticatedContext("teacher-1").firestore();
  const principalDb = testEnv.authenticatedContext("principal-1").firestore();

  await assertFails(parentDb.collection("leaves").doc("l-bad").set({
    studentId: "s1",
    parentId: "parent-1",
    startDate: "2026-12-28",
    endDate: "2026-12-29",
    reason: "Family function",
    status: "APPROVED",
  }));

  await assertSucceeds(parentDb.collection("leaves").doc("l1").set({
    studentId: "s1",
    parentId: "parent-1",
    startDate: "2026-12-28",
    endDate: "2026-12-29",
    reason: "Family function",
    status: "PENDING_TEACHER",
  }));

  await assertFails(teacherDb.collection("leaves").doc("l1").update({
    status: "APPROVED",
  }));

  await assertSucceeds(teacherDb.collection("leaves").doc("l1").update({
    status: "PENDING_PRINCIPAL",
  }));

  await assertSucceeds(principalDb.collection("leaves").doc("l1").update({
    status: "APPROVED",
  }));
});

test("driver can update bus location; parent cannot", async () => {
  const driverDb = testEnv.authenticatedContext("driver-1").firestore();
  const parentDb = testEnv.authenticatedContext("parent-1").firestore();

  await assertFails(parentDb.collection("bus_locations").doc("r1").set({
    routeId: "r1",
    currentLat: 11.0545,
    currentLng: 77.3482,
    speedKmh: 35,
  }));

  await assertSucceeds(driverDb.collection("bus_locations").doc("r1").set({
    routeId: "r1",
    currentLat: 11.0545,
    currentLng: 77.3482,
    speedKmh: 35,
  }));
});

test("direct message threads and messages isolate non-participants and prevent tampering", async () => {
  const parent1Db = testEnv.authenticatedContext("parent-1").firestore();
  const teacherDb = testEnv.authenticatedContext("teacher-1").firestore();
  const parent2Db = testEnv.authenticatedContext("parent-2").firestore();

  const threadRef = parent1Db.collection("direct_messages").doc("thread-1");
  await assertSucceeds(threadRef.set({
    participantUids: ["parent-1", "teacher-1"],
    subject: "Homework Inquiry",
    lastMessageText: "Hello Sir",
  }));

  await assertFails(parent2Db.collection("direct_messages").doc("thread-1").get());
  await assertFails(parent2Db.collection("direct_messages").doc("thread-1").collection("messages").doc("m-bad").set({
    threadId: "thread-1",
    participantUids: ["parent-1", "teacher-1"],
    senderUid: "parent-2",
    senderName: "Priya",
    text: "Snooping",
  }));

  const msgRef = parent1Db.collection("direct_messages").doc("thread-1").collection("messages").doc("m1");
  await assertSucceeds(msgRef.set({
    threadId: "thread-1",
    participantUids: ["parent-1", "teacher-1"],
    senderUid: "parent-1",
    senderName: "Ramesh",
    text: "Could you share tomorrow's Maths homework page?",
  }));

  await assertFails(teacherDb.collection("direct_messages").doc("thread-1").collection("messages").doc("m-spoof").set({
    threadId: "thread-1",
    participantUids: ["parent-1", "teacher-1"],
    senderUid: "parent-1",
    senderName: "Ramesh",
    text: "Spoofed message",
  }));

  await assertFails(parent1Db.collection("direct_messages").doc("thread-1").collection("messages").doc("m1").update({
    text: "Edited after sending",
  }));

  await assertSucceeds(teacherDb.collection("direct_messages").doc("thread-1").collection("messages").doc("m1").get());
});
