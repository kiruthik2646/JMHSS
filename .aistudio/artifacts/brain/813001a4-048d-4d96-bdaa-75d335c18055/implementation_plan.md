# JMHSS - School Management & Transport Native Android App

JMHSS is a comprehensive, production-grade native Android application designed specifically for schools in Tamil Nadu, India. It centralizes student attendance, academic marks, two-tier leave approvals, transport fleet monitoring with active driver GPS, Room offline caching, geofence proximity alerts, school-wide notifications, multi-child management, and Gemini-powered academic intelligence into a secure, role-based mobile ecosystem.

---

### Core Highlights & Completed Features

- **Gemini API Integration (Firebase AI Logic & App Check)**:
  - **Attestation & Security**: Integrated Firebase App Check (`configureAppCheck`) using debug token in test/dev and Play Integrity / reCAPTCHA for production.
  - **Recommended Model**: Uses `gemini-3.8-flash` with lazy evaluation to protect app launch time, 60s coroutine timeouts, and cooperative cancellation handling.
  - **Academic Advisor**: Analyzes individual student marks, subject mastery, and attendance rate to provide personalized strengths, board exam growth areas, and revision habits tailored to the Tamil Nadu Matriculation Board curriculum.
  - **Study Assistant / AI Tutor**: Real-time streaming tutor (`askStudyAssistantStream`) for students and parents across Mathematics, Science, Tamil, English, and Social Science.
  - **Parent Leave Letter Drafter**: Polishes informal leave reasons into respectful, formal leave letters addressed to class teachers and the principal.
  - **Official School Circular Drafter**: Automatically drafts official circulars and notices for the Principal and Administrative Office Staff.
- **Optional Email for Account Registration**:
  - Email is strictly optional (`Email Address (Optional)`) during account signup.
  - Mobile phone number and parent name serve as the primary identifiers for urgent SMS and school communication.
  - Users can sign in seamlessly via Phone Number, Admission Number, or Email (if provided).
- **Driver Console Layout (Start/End Trip as First Big Button)**:
  - The very first element on the Driver Console is the huge, distraction-free trip control button (86dp height):
    - **`START TRIP (Live GPS)`** when idle (emerald green with Play icon).
    - **`END TRIP (At School)`** when active (crimson red with Stop icon).
  - Driver status card, Room offline caching banner, interactive route map, and passenger boarding checklist follow directly beneath.
- **Multi-Child Switcher (Up to 5 Children)**:
  - Default parent profile seamlessly links 5 children across diverse grades and genders:
    1. **Kavin M.** — Male (👦 Boy), Class 10-A, Roll 12, Van Route 04 (Ammapet Main Road).
    2. **Nithya M.** — Female (👧 Girl), Class 6-B, Roll 8, Van Route 04 (Ammapet Main Road).
    3. **Ananya M.** — Female (👧 Girl), Class 1-A, Roll 4, Private / Self Commute.
    4. **Tharun M.** — Male (👦 Boy), Class 12-B, Roll 2, Van Route 04 (Salem Old Bus Stand).
    5. **Yazhini M.** — Female (👧 Girl), Class 4-C, Roll 14, Private / Self Commute.
- **Clean Grade Representation**:
  - Displays clean class identifiers: `Class 10-A • Roll 12`, `Class 6-B • Roll 8`, `Class 1-A • Roll 4`, etc.
- **Real-Life Role Verification Matrix**:
  1. **Parent**: Multi-child switching, Google-style live van tracking for riders, clean private commute card for non-riders, 500m geofence alerts, birthday greetings, leave application submission, report card view, Gemini Academic Advisor, and Gemini Study Tutor.
  2. **Teacher**: Daily attendance register with live present count, mark entry for assessments, Tier-1 leave review with recommendation remarks.
  3. **Driver**: First big button Start/End trip, passenger boarding toggle, Room offline trip caching with auto-sync to cloud.
  4. **Principal**: Role approval desk for pending registrations, Tier-2 final leave sanctions, master student/attendance metrics, fleet oversight.
  5. **Management**: School-wide circular and event notice publishing with Gemini AI circular drafting.
- **Language Localization**:
  - Supports English, Tamil (தமிழ்), and Hindi (हिन्दी).
- **Automated Verification**:
  - 33 JVM unit tests passing with 100% success rate.
