# QA Verification Test Report — Team22-LaundrySystem

## 1. Environment Summary
- **OS**: Windows (`Microsoft Windows NT 10.0.26300.0`, 64-bit)
- **JDK**: Eclipse Temurin `openjdk version "21.0.13.1" 2026-11-17 LTS` (`javac 21.0.13.1`) — installed via `winget` (`EclipseAdoptium.Temurin.21.JDK`)
- **Git**: `git version 2.56.1.windows.2` — installed via `winget` (`Git.Git`)
- **Repository**: `https://github.com/im7amzaa/Team22-LaundrySystem.git`
- **Local Path**: `C:\Users\hashi\Desktop\team22hashem\Team22-LaundrySystem`
- **HEAD Commit**: `7587284c3fc140ad6c99cf75cedd9b91ce64d4ed` (`7587284` by `daoudabood6-dev`: *"feat: align repo with Java Swing/SQLite project, fix backend bugs, bundle cross-platform sqlite-jdbc, and verify 14/14 JUnit tests"*)
- **Repository Integrity**: No source files modified, no existing `evidence/` files overwritten, no commits/pushes performed.

---

## 2. Clean Compile Status (UTF-8)
- **Main sources (`src/` -> `bin/`)**:
  - Command: `javac -encoding UTF-8 -cp "lib/*" -d bin <all 20 .java files under src/>`
  - Result: **PASS** — Exit code `0`, **0 errors, 0 warnings**.
- **Test sources (`tests/` -> `bin-test/`)**:
  - Command: `javac -encoding UTF-8 -cp "lib/*;bin" -d bin-test <all 4 .java files under tests/>`
  - Result: **PASS** — Exit code `0`, **0 errors, 0 warnings**.

---

## 3. Automated JUnit Results vs `evidence/test-results.txt`
- **Discovered Test Classes**:
  1. `com.team22.laundry.AdminServiceTest` (`TC12`–`TC14`, 3 tests)
  2. `com.team22.laundry.AuthServiceTest` (`TC01`–`TC03`, 3 tests)
  3. `com.team22.laundry.CatalogServiceTest` (`TC04`–`TC06`, 3 tests)
  4. `com.team22.laundry.OrderServiceTest` (`TC07`–`TC11`, 5 tests)
- **Raw Output Saved To**: `evidence/qa-junit-output.txt`
- **Comparison**:

| Metric | `evidence/test-results.txt` | `evidence/qa-junit-output.txt` | Match? |
|---|---|---|---|
| JUnit Version | `4.13.2` | `4.13.2` | Match |
| Total Tests | `14` | `14` | Match |
| Passed | `14` (`OK (14 tests)`) | `14` (`OK (14 tests)`) | Match |
| Failed / Errors | `0` | `0` | Match |
| Skipped / Ignored | `0` | `0` | Match |
| Execution Time | `0.517s` | `0.236s` | Timing diff only |
| Individual Test Names | Not printed (standard `JUnitCore` dots) | Not printed (standard `JUnitCore` dots) | Match |

- **Mismatch Flag**: None (only expected runtime difference `0.517s` vs `0.236s`). All unit tests run against in-memory SQLite (`jdbc:sqlite::memory:`).

---

## 4. Functional & Edge-Case Verification (FR-1 to FR-5)
Tested against fresh SQLite databases (`Main.java` CLI interactive runs + direct business-tier verification harness; temporary test DB removed afterward so no polluted `laundry.db` remains).

| ID | Scenario | Exact Input | Expected Result | Actual Output | Status |
|---|---|---|---|---|---|
| FR-1.1 | Valid Admin login | `admin` / `admin123` | Login succeeds, role `Admin` | `Main`: `مرحباً Admin User (Admin)` + Admin menu; `AuthService`: `ok=true, role=Admin` | **PASS** |
| FR-1.2 | Valid User login | `user1` / `user123` | Login succeeds, role `User` | `Main`: `مرحباً Khalil Qudaimi (User)` + User menu; `AuthService`: `ok=true, role=User` | **PASS** |
| FR-1.3 | Wrong password | `admin` / `wrongpass` | Login rejected | `Main`: `خطأ: كلمة المرور غير صحيحة`; `AuthService`: `ok=false` | **PASS** |
| FR-1.4 | Unknown username | `ghost` / `whatever` | Login rejected | `Main`: `خطأ: اسم المستخدم غير موجود`; `AuthService`: `ok=false` | **PASS** |
| FR-1.5 | Duplicate registration | `auth.register("Dup User", "079", "user1", "pass123", "User")` | Rejected with duplicate error | `AppException: اسم المستخدم مستخدم مسبقاً` *(Note: `register` exists in `AuthService`, not exposed in CLI/GUI)* | **PASS (API)** |
| FR-2.1 | List seeded services | Menu `1` after login | 4 seeded services with prices | `#1 قميص (غسيل) 1.50`, `#2 بنطال (غسيل) 2.00`, `#3 قميص (كي) 1.00`, `#4 بدلة (تنظيف جاف) 6.00` | **PASS** |
| FR-2.2 | Track existing receipt ID | Receipt `1` | Order details + line items shown | `Receipt #1 | date=2026-12-17 18:31:22 | total=5.00 | status=Received` + `detail#1` (`3.00`), `detail#2` (`2.00`) | **PASS** |
| FR-2.3 | Track non-existent numeric receipt | `9999` | Graceful "not found" message | `Main`: `الطلب غير موجود`; `CatalogService`: `Optional.empty()` | **PASS** |
| FR-2.4 | Track string receipt ID | `REC-9999` | Rejected without crash | `Main`: `خطأ: For input string: "REC-9999"` (caught `NumberFormatException` — raw Java exception text shown in CLI; GUI shows `أدخل رقم وصل صحيح`) | **PASS (with UX caveat)** |
| FR-3.1 | Create order valid qty | Service `#1` qty `2` + `#2` qty `1` | `total_amount = 5.00`, status `Received` | `Receipt #1 | ... | total=5.00 | status=Received` | **PASS** |
| FR-3.2 | Reject quantity `0` | Service `#1`, qty `0` | Rejected, nothing saved | `Main` & `OrderService`: `تعذر إنشاء الطلب: الكمية يجب أن تكون 1 على الأقل (service #1)` | **PASS** |
| FR-3.3 | Reject negative quantity | Service `#1`, qty `-2` | Rejected, nothing saved | `Main` & `OrderService`: `تعذر إنشاء الطلب: الكمية يجب أن تكون 1 على الأقل (service #1)` | **PASS** |
| FR-3.4 | Reject blank input | `""` on service/receipt input | Rejected without crash | `Main`: `خطأ: For input string: ""` (caught `NumberFormatException`) | **PASS (with UX caveat)** |
| FR-3.5 | Reject text input | `abc` on service/qty input | Rejected without crash | `Main`: `خطأ: For input string: "abc"` (caught `NumberFormatException`) | **PASS (with UX caveat)** |
| FR-4.1 | Cancel `Received` order | `user1` cancels order `#2` (`Received`) | Status becomes `Cancelled` | `status=Cancelled` | **PASS** |
| FR-4.2 | Cancel `Washing` order | `user1` cancels order `#1` (`Washing`) | Rejected | `Main`: `تعذر الإلغاء: لا يمكن إلغاء الطلب بعد بدء تنفيذه (الحالة الحالية: Washing)` | **PASS** |
| FR-5.1 | Admin add/edit/delete service | `addService("Jacket","Dry Clean",5.0)`, `updateServicePrice(..., 6.50)`, `updateService(..., 7.25)`, `deleteService(...)` | All succeed and reflect immediately | Service `#5` created (`5.00`), updated (`6.50` -> `Coat 7.25`), deleted (`present=false`) | **PASS** |
| FR-5.2 | Admin updates status; `user1` sees update | Admin sets order `#1` to `Washing`; `user1` tracks `#1` | `user1` sees `Washing` | `user1` sees `Receipt #1 ... | status=Washing` | **PASS** |
| FR-5.3 | Admin views revenue report | Menu `7` / `getRevenueReport(admin)` | Non-cancelled orders summed | `إجمالي الطلبات: 2 | مكتملة (Delivered): 0 | قيد التنفيذ: 1 | ملغاة: 1 | إجمالي الإيرادات: 5.00` (and `1` order = `5.00` in CLI) | **PASS** |
| FR-5.4 | `user1` blocked from all admin actions | `user1` calls `addService`, `updateServicePrice`, `updateService`, `deleteService`, `getRevenueReport`, `updateStatus` | All blocked with `AppException` | All 6 calls threw `AppException: هذه العملية تتطلب صلاحية Admin` | **PASS** |
| Persist | Survives restart / new connection | Exit `Main` / close `Connection`, reopen DB | Added services & updated orders persist | Session 2 of `Main` + new `Connection` still showed `#5 Jacket (Dry Clean) | 5.00` and `Receipt #1 ... | status=Washing` | **PASS** |

---

## 5. Ranked Bug & Security Risk List (Read-Only Audit)

### Critical
1. **Plaintext Password Storage & Comparison**
   - `src/com/team22/laundry/business/AuthService.java:55, 87`
   - `src/com/team22/laundry/data/UserDAO.java:24, 79`
   - `src/com/team22/laundry/Main.java:68-69`, `src/com/team22/laundry/ui/GuiMain.java:52-53`
   - Passwords are stored and compared in plaintext (`user.getPassword().equals(password)`), with no hashing or salt.
2. **Broken Object-Level Authorization (IDOR) in Order Search**
   - `src/com/team22/laundry/business/CatalogService.java:32-38` vs `40-49`
   - `src/com/team22/laundry/Main.java:167`
   - `src/com/team22/laundry/ui/UserDashboardFrame.java:199`
   - `CatalogService` implements an ownership-checked `searchOrderByReceiptNumber(User actor, int orderId)` (lines 40–49), but both `Main.java` (line 167) and `UserDashboardFrame.java` (line 199) call the unauthenticated 1-arg `searchOrderByReceiptNumber(id)` overload. Any logged-in `User` can view other customers' orders by guessing sequential receipt IDs.
3. **Unrestricted Admin Role Self-Registration in `AuthService.register`**
   - `src/com/team22/laundry/business/AuthService.java:61-88` (specifically lines 74–75)
   - `register(...)` accepts `"Admin"` as `role` without verifying that the caller is an `Admin`. (Currently not wired to `Main` or `LoginFrame`, so latent until registration UI is added.)

### Medium
4. **Swing `UiTheme.applyRtl` Overwrites Custom Fonts Across Entire Window**
   - `src/com/team22/laundry/ui/UiTheme.java:20-28` (specifically line 22: `c.setFont(FONT_NORMAL)`)
   - Called at the end of constructors in `LoginFrame.java:58`, `UserDashboardFrame.java:40`, `AdminDashboardFrame.java:40`, and `AdminDashboardFrame.java:249`.
   - Recursively resets every component's font to `FONT_NORMAL` (15pt plain), wiping out `FONT_TITLE` (20pt bold) on `"تسجيل الدخول"`, `FONT_BOLD` on primary buttons, welcome headers, result labels, and `11f` gray hint text in `LoginFrame.java:49`.
5. **Logout Does Not Clear `ctx.currentUser` in Swing Frames**
   - `src/com/team22/laundry/ui/UserDashboardFrame.java:49-52`
   - `src/com/team22/laundry/ui/AdminDashboardFrame.java:49-52`
   - Logout disposes the dashboard and creates a new `LoginFrame(ctx)`, leaving `ctx.currentUser` populated with the prior user.
6. **`NaN` / `Infinity` Price Bypasses Validation and Crashes `BigDecimal`**
   - `src/com/team22/laundry/business/AdminService.java:27, 42, 49, 62`
   - `Double.parseDouble("NaN")` or `"Infinity"` passes `if (unitPrice < 0)` (`false` for `NaN` and `+Infinity`) and causes `BigDecimal.valueOf(value)` at line 27 to throw an unhandled `NumberFormatException` instead of `AppException`.
7. **Floating-Point Multiplication Before `BigDecimal` Rounding**
   - `src/com/team22/laundry/business/OrderService.java:79`
   - `round2(service.getUnitPrice() * line.quantity)` multiplies `double * int` in IEEE-754 before converting to `BigDecimal`, which can misround `.xx5` edge cases (e.g., `1.005 * 3 == 3.0149999999999997` -> `3.01` instead of `3.02`).
8. **CLI `NumberFormatException` Shows Raw English Error & Aborts Multi-Line Order Loop**
   - `src/com/team22/laundry/Main.java:123, 153, 166, 185, 188, 202, 213, 230, 241, 243, 254`
   - Invalid numeric inputs (`REC-9999`, `abc`, `""`) throw `NumberFormatException` and print `خطأ: For input string: "..."` rather than a localized Arabic validation message; inside `createOrderFlow()`, it exits the item-entry loop immediately.

### Low
9. **RTL & BiDi Quirks in Swing UI**
   - `src/com/team22/laundry/ui/UserDashboardFrame.java:47, 53, 97, 176` & `AdminDashboardFrame.java:47, 53, 91`: Uses physical `BorderLayout.EAST`/`WEST` and `FlowLayout.RIGHT` instead of orientation-aware `LINE_START`/`LINE_END` and `FlowLayout.LEADING`.
   - `src/com/team22/laundry/ui/UiTheme.java:68-74` & `AdminDashboardFrame.java:200, 222, 251`: `JOptionPane` dialogs do not inherit RTL orientation (`OK`/`Cancel`/`Yes`/`No` remain LTR).
   - `src/com/team22/laundry/model/Order.java:42`: `Order.toString()` outputs English (`Receipt #1 | date=...`) inside RTL `JLabel`s (`UserDashboardFrame.java:205`, `AdminDashboardFrame.java:117`), causing BiDi reordering.
   - `src/com/team22/laundry/ui/LoginFrame.java:25, 30, 48-52`: `setResizable(false)` with `420x320` and `GridLayout(2,2)` can clip under Windows High-DPI scaling.
10. **Stale UI Data Across Tabs & Unclosed Swing DB Connection**
    - `src/com/team22/laundry/ui/AdminDashboardFrame.java:205, 227, 256`: Service CRUD updates `manageModel` only, not `browseServicesTab`'s table model.
    - `src/com/team22/laundry/ui/UserDashboardFrame.java:99`: `serviceCombo` is loaded once at construction and does not refresh.
    - `src/com/team22/laundry/ui/GuiMain.java:26`: `Connection` is opened without a shutdown/window-close `conn.close()` hook.
11. **Positive Security / Quality Notes**
    - **SQL Injection**: None found — all parameterized queries in `UserDAO`, `ServiceDAO`, `OrderDAO`, `OrderItemDAO` use `PreparedStatement` with `?` placeholders.
    - **Silent Catch Blocks**: None found — every `catch` block handles, logs/displays, rolls back, or rethrows.
    - **Transactions**: `OrderService.createOrder` (`OrderService.java:68-100`) properly wraps order + item inserts in a transaction with rollback.

---

## 6. Manual Launch Commands (Windows PowerShell)
Run from `C:\Users\hashi\Desktop\team22hashem\Team22-LaundrySystem`:

- **Compile (if `bin/` does not exist)**:
```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
```

- **Launch Swing GUI (`com.team22.laundry.ui.GuiMain`)**:
```powershell
java -cp "lib/*;bin" com.team22.laundry.ui.GuiMain
```

- **Launch Console CLI (`com.team22.laundry.Main`)**:
```powershell
chcp 65001
java "-Dstdout.encoding=UTF-8" -cp "lib/*;bin" com.team22.laundry.Main
```
*(Default accounts: `admin / admin123` and `user1 / user123`)*
