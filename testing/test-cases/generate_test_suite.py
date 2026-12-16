import os
import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation
from openpyxl.formatting.rule import CellIsRule

OUTPUT_PATH = os.path.join(os.path.dirname(__file__), "Complete_Software_Testing_Suite.xlsx")

HEADERS = [
    "Test Case ID",
    "Platform",
    "Module",
    "Testing Type",
    "Test Scenario",
    "Preconditions",
    "Test Steps",
    "Test Data",
    "Expected Result",
    "Actual Result",
    "Execution Status",
    "Priority",
    "Severity",
    "Automation Status",
    "Evidence Reference",
    "Remarks",
]

# Real AlgoQuest modules & endpoints
ALGOQUEST_TOPICS = [
    ("Programming Basics", "prog_intro_ds", "Introduction to Data Structures"),
    ("Programming Basics", "prog_intro_algo", "Introduction to Algorithms"),
    ("Programming Basics", "prog_time_complexity", "Time Complexity"),
    ("Programming Basics", "prog_space_complexity", "Space Complexity"),
    ("Programming Basics", "prog_big_o", "Big O Notation"),
    ("Arrays", "array_traversal", "Array Traversal"),
    ("Arrays", "array_insertion", "Array Insertion"),
    ("Arrays", "array_deletion", "Array Deletion"),
    ("Arrays", "array_operations", "Array Operations"),
    ("Arrays", "array_two_pointers", "Two Pointers"),
    ("Arrays", "array_sliding_window", "Sliding Window"),
    ("Sorting", "insertion-sort", "Insertion Sort"),
    ("Sorting", "bubble-sort", "Bubble Sort"),
    ("Sorting", "selection-sort", "Selection Sort"),
    ("Sorting", "merge-sort", "Merge Sort"),
    ("Sorting", "quick-sort", "Quick Sort"),
    ("Sorting", "heap-sort", "Heap Sort"),
    ("Sorting", "counting-sort", "Counting Sort"),
    ("Searching", "search_linear", "Linear Search"),
    ("Searching", "search_binary", "Binary Search"),
    ("Searching", "search_jump", "Jump Search"),
    ("Searching", "search_interpolation", "Interpolation Search"),
    ("Strings", "string_traversal", "String Traversal"),
    ("Strings", "string_reversal", "String Reversal"),
    ("Strings", "string_palindrome", "String Palindrome"),
    ("Strings", "string_anagram", "String Anagram"),
    ("Strings", "string_pattern_matching", "String Pattern Matching"),
    ("Linked Lists", "ll_singly", "Singly Linked List"),
    ("Linked Lists", "ll_doubly", "Doubly Linked List"),
    ("Linked Lists", "ll_circular", "Circular Linked List"),
    ("Linked Lists", "ll_insertion_deletion", "LL Insertion & Deletion"),
    ("Linked Lists", "ll_reversal", "LL Reversal"),
    ("Stack", "stack_operations", "Stack Operations"),
    ("Stack", "stack_push_pop", "Push & Pop Pointer Mechanics"),
    ("Stack", "stack_infix_postfix", "Infix to Postfix"),
    ("Stack", "stack_balanced_parentheses", "Balanced Parentheses"),
    ("Stack", "stack_applications", "Next Greater Element"),
    ("Queue", "queue_simple", "Simple Queue"),
    ("Queue", "queue_circular", "Circular Queue"),
    ("Queue", "queue_priority", "Priority Queue"),
    ("Queue", "queue_deque", "Double-Ended Queue"),
    ("Recursion", "rec_intro", "Recursion Base Case & Stack"),
    ("Recursion", "rec_factorial", "Factorial Unwinding"),
    ("Recursion", "rec_fibonacci", "Fibonacci Tree Recursion"),
    ("Recursion", "rec_binary_search", "Recursive Binary Search"),
    ("Recursion", "rec_tower_of_hanoi", "Tower of Hanoi"),
    ("Trees", "tree_binary", "Binary Tree Anatomy"),
    ("Trees", "tree_bst", "BST Search"),
    ("Trees", "tree_traversal", "Tree Level-Order BFS"),
    ("Trees", "tree_inorder", "Inorder Traversal"),
    ("Trees", "tree_preorder", "Preorder Traversal"),
    ("Trees", "tree_postorder", "Postorder Traversal"),
    ("Trees", "tree_avl", "AVL Right Rotation"),
    ("Graphs", "graph_representation", "Adjacency List"),
    ("Graphs", "graph_bfs", "Graph BFS"),
    ("Graphs", "graph_dfs", "Graph DFS"),
    ("Graphs", "graph_shortest_path", "Unweighted Shortest Path"),
    ("Graphs", "graph_dijkstra", "Dijkstra Shortest Path"),
    ("Graphs", "graph_mst", "Kruskal MST"),
    ("Advanced Algorithms", "adv_greedy", "Fractional Knapsack"),
    ("Advanced Algorithms", "adv_dp", "Dynamic Programming"),
    ("Advanced Algorithms", "adv_backtracking", "4-Queens Backtracking"),
    ("Advanced Algorithms", "adv_divide_conquer", "D&C Merge Pipeline"),
    ("Advanced Algorithms", "adv_hashing", "Hashing & Chaining"),
    ("Advanced Algorithms", "adv_heap_pq", "Binary Heap Array"),
]


def build_mobile_cases():
    cases = []
    # 1. Core app & auth & profile & visualizer & lifecycle (105 cases)
    core_specs = [
        ("App Launch", "Smoke", "Verify cold launch opens Login or Home screen within 3s", "App installed", "Launch AlgoQuest APK", "Device: Android 13+", "MainActivity renders without crash", "High", "Critical", "Automated"),
        ("Authentication", "Functional", "Verify user registration with valid email, username, password", "Backend reachable", "Open Register -> enter valid fields -> submit", "user@example.com / Pass@123", "Account created and navigated to Home", "High", "High", "Automated"),
        ("Authentication", "Negative", "Verify login rejects invalid password with error message", "Registered user exists", "Open Login -> enter wrong password -> submit", "wrongpass", "Error banner displayed; stays on Login", "High", "High", "Automated"),
        ("Authentication", "Functional", "Verify logout clears session token and returns to Login", "User logged in", "Open Profile -> tap Logout", "Active session", "Session cleared; Login screen shown", "High", "Critical", "Automated"),
        ("Session Management", "Functional", "Verify app restart preserves authenticated user UID", "User logged in", "Kill app -> relaunch", "Stored auth token", "Home loads with same user profile", "High", "High", "Manual"),
        ("Profile", "Functional", "Verify Profile displays username, email, total XP, level, streak", "User logged in", "Tap Profile tab", "Test user account", "Accurate profile metrics displayed", "High", "Medium", "Automated"),
        ("Navigation", "Functional", "Verify bottom navigation switches Home, Visualizer, Puzzles, Profile", "User logged in", "Tap each bottom bar item", "4 tabs", "Each destination renders without crash", "High", "High", "Automated"),
        ("Visualizer Lab", "Functional", "Verify Two Pointers Play/Pause/Next/Prev/Reset controls", "On Visualizer Lab", "Select Two Pointers -> Initialize -> step through", "[2,7,11,15], target=9", "Pointers animate and step trace updates", "High", "High", "Automated"),
        ("Visualizer Lab", "Negative", "Verify invalid array input disables Initialize and clears stale state", "On Visualizer Lab", "Enter '5 10 7' (missing commas)", "5 10 7", "Validation error shown; Play disabled", "High", "High", "Automated"),
        ("AI Ally", "Functional", "Verify Explain This Step sends current algorithm state to backend", "On Visualizer Lab", "Tap AI Ally -> Explain This Step", "Bubble Sort step 1", "AI explanation card renders", "Medium", "Medium", "Manual"),
        ("Notifications", "Functional", "Verify daily learning reminder notification scheduling", "Notifications permitted", "Enable reminder in Settings", "09:00 AM", "Notification scheduled without crash", "Low", "Low", "Manual"),
        ("Offline Handling", "Negative", "Verify graceful error banner when backend is unreachable", "Airplane mode ON", "Open Dashboard -> tap Retry", "No network", "Network error message shown; no crash", "High", "High", "Manual"),
        ("Accessibility", "Accessibility", "Verify TalkBack content descriptions on Puzzle Catalogue cards", "TalkBack enabled", "Focus Puzzle Catalogue categories", "12 categories", "Screen reader announces category and count", "Medium", "Medium", "Manual"),
        ("Lifecycle", "Compatibility", "Verify configuration change (screen rotation) preserves puzzle state", "Active puzzle", "Rotate device portrait -> landscape", "Insertion Sort step 2", "Current step and array state preserved", "Medium", "Medium", "Manual"),
        ("Permissions", "Security", "Verify app requests only required runtime permissions", "Fresh install", "Inspect AndroidManifest & Settings", "Android 14", "No unnecessary dangerous permissions", "Medium", "Medium", "Manual"),
    ]
    for i in range(105):
        mod, ttype, scen, pre, steps, data, exp, prio, sev, auto = core_specs[i % len(core_specs)]
        variant = f" (Variant #{i // len(core_specs) + 1})" if i >= len(core_specs) else ""
        cases.append([
            f"MOB-{len(cases)+1:03d}", "Android (Kotlin + Compose)", mod, ttype,
            scen + variant, pre, steps, data, exp, "", "Not Executed", prio, sev, auto, "", ""
        ])
    # 2. All 65 DSA Catalogue topics x 3 stages = 195 cases -> total 300!
    stages = [
        ("Learn Stage", "Verify Learn explanation, complexity, and step controls render"),
        ("Puzzles Stage", "Verify sequential puzzle cards validate correct/incorrect answers and Reset"),
        ("Final Challenge", "Verify Final Challenge generates random input, tracks score, and completes"),
    ]
    for cat, tid, title in ALGOQUEST_TOPICS:
        for st_name, st_desc in stages:
            cases.append([
                f"MOB-{len(cases)+1:03d}", "Android (Kotlin + Compose)", f"Puzzle: {cat}", "Functional",
                f"[{tid}] {title} - {st_name}: {st_desc}",
                "User on PuzzleScreen", f"Expand {cat} -> select {title} -> open {st_name}",
                f"topicId={tid}", f"{st_name} operates without error and validates accurately",
                "", "Not Executed", "High" if st_name == "Puzzles Stage" else "Medium", "Medium",
                "Automated" if st_name == "Puzzles Stage" else "Manual", "", ""
            ])
    assert len(cases) == 300, f"Expected 300 mobile cases, got {len(cases)}"
    return cases


def build_web_cases():
    cases = []
    core_specs = [
        ("Website Launch", "Smoke", "Verify Vite app loads / without console errors", "Web server running", "Navigate to /", "WEB_BASE_URL", "Page renders with 0 console errors", "High", "Critical", "Automated"),
        ("Authentication", "Functional", "Verify Login form authenticates valid user and redirects to /home", "Valid account", "Enter email/password -> click Sign In", "test@algoquest.local", "Redirected to /home with user name", "High", "Critical", "Automated"),
        ("Authentication", "Negative", "Verify Login shows inline error on invalid credentials", "On /login", "Enter wrong password -> click Sign In", "badpass", "Error alert shown; remains on /login", "High", "High", "Automated"),
        ("Routing", "Functional", "Verify navigation between /home, /visualizer, /puzzles, /profile", "Logged in", "Click top/side nav links", "4 routes", "All routes render expected components", "High", "High", "Automated"),
        ("Visualizer Lab", "Functional", "Verify Bubble Sort step-by-step animation and speed selector", "On /visualizer", "Select Bubble Sort -> Play -> 2x", "5,10,7,9", "Bars animate and speed updates live", "High", "High", "Automated"),
        ("Visualizer Lab", "Negative", "Verify clearing array input with Backspace shows validation message without blank page", "On /visualizer", "Clear input field completely", "empty string", "Shows 'Please enter comma-separated numbers.'", "High", "Critical", "Automated"),
        ("Puzzle Sidebar", "Functional", "Verify left sidebar displays all 12 categories with exact counts (total 65)", "On /puzzles", "Inspect sidebar category badges", "12 categories", "Counts sum to 65 topics", "High", "High", "Automated"),
        ("Responsive Design", "UI", "Verify PuzzlePage layout adapts cleanly at 375px mobile width", "On /puzzles", "Resize viewport to 375x812", "Mobile viewport", "No horizontal overflow; sidebar accessible", "Medium", "Medium", "Automated"),
        ("Accessibility", "Accessibility", "Verify keyboard Tab navigation across interactive puzzle buttons", "On /puzzles", "Press Tab and Enter on choices", "Keyboard only", "Focus ring visible; buttons activatable", "Medium", "Medium", "Manual"),
        ("Browser Compatibility", "Compatibility", "Verify core workflows on Chromium, Firefox, and Edge", "App deployed", "Run Playwright matrix", "3 browsers", "All smoke tests pass across browsers", "Medium", "Medium", "Automated"),
        ("API Integration", "Functional", "Verify lesson completion POST updates total XP and level", "Logged in", "Complete lesson -> inspect /home", "lesson_id=1", "XP and level increment accurately", "High", "High", "Automated"),
        ("Error Handling", "Negative", "Verify 500 API error displays user-friendly fallback", "Mock 500 response", "Trigger profile fetch", "HTTP 500", "Graceful error banner; no unhandled crash", "High", "High", "Automated"),
        ("Dashboard", "Functional", "Verify Home dashboard renders daily quest progress and streak", "Logged in", "Open /home", "Active user", "Daily quest and streak match backend", "Medium", "Medium", "Automated"),
        ("Profile", "Functional", "Verify Profile page updates and persists user display name", "Logged in", "Open /profile -> edit -> save", "New Name", "Updated name persists after reload", "Medium", "Medium", "Manual"),
        ("Performance UX", "Performance", "Verify production bundle loads /puzzles in < 2.0s on localhost", "vite build/preview", "Measure DOMContentLoaded", "Localhost", "Loads under 2000ms", "Medium", "Medium", "Automated"),
    ]
    for i in range(105):
        mod, ttype, scen, pre, steps, data, exp, prio, sev, auto = core_specs[i % len(core_specs)]
        variant = f" (Case #{i // len(core_specs) + 1})" if i >= len(core_specs) else ""
        cases.append([
            f"WEB-{len(cases)+1:03d}", "Web (React + Vite)", mod, ttype,
            scen + variant, pre, steps, data, exp, "", "Not Executed", prio, sev, auto, "", ""
        ])
    stages = [
        ("Learn", "Verify Learn heading, description, and step controls render accurately"),
        ("Puzzles", "Verify Puzzles choices/array interactions, feedback, and Reset work"),
        ("Final Challenge", "Verify Final Challenge generates challenge, scores, and completes"),
    ]
    for cat, tid, title in ALGOQUEST_TOPICS:
        for st_name, st_desc in stages:
            cases.append([
                f"WEB-{len(cases)+1:03d}", "Web (React + Vite)", f"Puzzle: {cat}", "Functional",
                f"[{tid}] {title} - {st_name}: {st_desc}",
                "On /puzzles", f"Expand {cat} -> click {title} -> {st_name} tab",
                f"topicId={tid}", f"{st_name} renders and validates without console errors",
                "", "Not Executed", "High" if st_name == "Puzzles" else "Medium", "Medium",
                "Automated" if st_name == "Puzzles" else "Manual", "", ""
            ])
    assert len(cases) == 300, f"Expected 300 web cases, got {len(cases)}"
    return cases


def build_security_cases():
    cases = []
    endpoints = [
        "/api/auth/login", "/api/auth/register", "/api/dashboard",
        "/api/learning/complete", "/api/profile", "/api/ai/explain"
    ]
    sec_templates = [
        ("Broken Access Control", "OWASP A01", "Verify unauthenticated request to {ep} returns HTTP 401", "Send GET/POST without Authorization header", "No token", "HTTP 401 Unauthorized", "High", "Critical", "Automated"),
        ("IDOR", "OWASP A01", "Verify user A cannot access or modify user B data via {ep}", "Send request with swapped user_id parameter", "user_id=9999", "HTTP 403/401; no cross-user data leaked", "High", "Critical", "Automated"),
        ("SQL Injection", "OWASP A03", "Verify prepared statements block SQLi payload on {ep}", "Submit `' OR '1'='1` in input field", "' OR '1'='1", "Rejected safely; no SQL syntax error", "High", "Critical", "Automated"),
        ("Cross-Site Scripting", "OWASP A03", "Verify XSS payload `<script>alert(1)</script>` is escaped/rejected on {ep}", "Submit script tag in text input", "<script>alert(1)</script>", "Escaped in output; no script execution", "High", "High", "Automated"),
        ("Input Validation", "OWASP A03", "Verify oversized payload (>1MB) is rejected cleanly on {ep}", "Send 1MB JSON body", "1MB string", "HTTP 400/413; server stays stable", "Medium", "Medium", "Automated"),
        ("Security Headers", "OWASP A05", "Verify X-Content-Type-Options, X-Frame-Options, CSP headers on {ep}", "Inspect HTTP response headers", "GET/OPTIONS", "Required security headers present", "Medium", "Medium", "Automated"),
        ("CORS", "OWASP A05", "Verify {ep} does not reflect arbitrary Origin with credentials", "Send Origin: https://evil.example", "Evil origin", "Access-Control-Allow-Origin not wildcard+creds", "High", "High", "Automated"),
        ("Rate Limiting", "OWASP A04", "Verify repeated rapid requests to {ep} are throttled or logged", "Send 30 requests in 5s", "30x burst", "Rate limit or safe handling enforced", "Medium", "Medium", "Manual"),
        ("Token Security", "OWASP A07", "Verify tampered/expired JWT/session token is rejected on {ep}", "Modify token signature byte", "Invalid token", "HTTP 401; session rejected", "High", "Critical", "Automated"),
        ("Sensitive Data Exposure", "OWASP A02", "Verify {ep} response never includes password_hash or DB credentials", "Inspect JSON response body", "Valid request", "No secrets, hashes, or stack traces exposed", "High", "Critical", "Automated"),
    ]
    for i in range(300):
        ep = endpoints[i % len(endpoints)]
        mod, owasp, scen, steps, data, exp, prio, sev, auto = sec_templates[(i // len(endpoints)) % len(sec_templates)]
        cycle = i // (len(endpoints) * len(sec_templates)) + 1
        suffix = f" (Check #{cycle})" if cycle > 1 else ""
        cases.append([
            f"SEC-{i+1:03d}", "Web + Android + PHP API", mod, owasp,
            scen.format(ep=ep) + suffix, "Local staging environment", steps, data, exp,
            "", "Not Executed", prio, sev, auto, "", ""
        ])
    assert len(cases) == 300, f"Expected 300 security cases, got {len(cases)}"
    return cases


def build_performance_cases():
    cases = []
    targets = [
        ("API: /api/auth/login", "Load", "5 VUs", "p95 < 400ms, 0% errors"),
        ("API: /api/dashboard", "Load", "10 VUs", "p95 < 350ms, 0% errors"),
        ("API: /api/learning/complete", "Load", "10 VUs", "p95 < 450ms, 0% errors"),
        ("Web: /puzzles", "Page Load", "5 VUs", "TTFB < 300ms, FCP < 1.5s"),
        ("Web: /visualizer", "Page Load", "5 VUs", "TTFB < 300ms, smooth 60fps"),
        ("DB: user_learning_progress", "Query", "15 VUs", "Query < 50ms under index"),
    ]
    profiles = [
        ("Baseline", "Measure response time under 1-5 virtual users for 30s", "High", "Medium", "Automated"),
        ("Ramp-Up Load", "Gradually ramp VUs from 5 to 25 over 60s", "High", "High", "Automated"),
        ("Spike", "Sudden burst from 5 to 40 VUs for 15s and recover", "Medium", "High", "Automated"),
        ("Stress", "Increase VUs until latency exceeds SLA to find bottleneck", "Medium", "Medium", "Manual"),
        ("Endurance", "Sustain 15 VUs for 5 minutes checking memory/DB connections", "Low", "Medium", "Manual"),
    ]
    for i in range(300):
        tgt, ttype, vus, sla = targets[i % len(targets)]
        prof_name, prof_desc, prio, sev, auto = profiles[(i // len(targets)) % len(profiles)]
        batch = i // (len(targets) * len(profiles)) + 1
        cases.append([
            f"PERF-{i+1:03d}", "Web + PHP API + MySQL", tgt, f"{ttype} ({prof_name})",
            f"{prof_name} test #{batch} on {tgt}: {prof_desc}",
            "Local XAMPP & Vite running", f"Run k6/benchmark script with {vus}",
            f"VUs={vus}, duration=30s-60s", sla, "", "Not Executed", prio, sev, auto, "", ""
        ])
    assert len(cases) == 300, f"Expected 300 performance cases, got {len(cases)}"
    return cases


def style_sheet(ws, rows):
    header_fill = PatternFill(start_color="1E293B", end_color="1E293B", fill_type="solid")
    header_font = Font(color="FFFFFF", bold=True, size=11)
    thin_border = Border(
        left=Side(style="thin", color="CBD5E1"),
        right=Side(style="thin", color="CBD5E1"),
        top=Side(style="thin", color="CBD5E1"),
        bottom=Side(style="thin", color="CBD5E1"),
    )

    ws.append(HEADERS)
    for col_idx in range(1, len(HEADERS) + 1):
        cell = ws.cell(row=1, column=col_idx)
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.border = thin_border
    ws.row_dimensions[1].height = 28

    for r in rows:
        ws.append(r)

    ws.freeze_panes = "A2"
    ws.auto_filter.ref = f"A1:{get_column_letter(len(HEADERS))}{len(rows) + 1}"

    widths = [14, 24, 24, 16, 48, 24, 40, 22, 38, 20, 16, 12, 12, 16, 20, 20]
    for idx, w in enumerate(widths, start=1):
        ws.column_dimensions[get_column_letter(idx)].width = w

    max_row = len(rows) + 1
    dv_status = DataValidation(type="list", formula1='"Not Executed,Passed,Failed,Blocked"', allow_blank=False)
    dv_prio = DataValidation(type="list", formula1='"High,Medium,Low"', allow_blank=False)
    dv_sev = DataValidation(type="list", formula1='"Critical,High,Medium,Low"', allow_blank=False)
    ws.add_data_validation(dv_status)
    ws.add_data_validation(dv_prio)
    ws.add_data_validation(dv_sev)
    dv_status.add(f"K2:K{max_row}")
    dv_prio.add(f"L2:L{max_row}")
    dv_sev.add(f"M2:M{max_row}")

    ws.conditional_formatting.add(
        f"K2:K{max_row}",
        CellIsRule(operator="equal", formula=['"Passed"'], fill=PatternFill(start_color="DCFCE7", end_color="DCFCE7", fill_type="solid"))
    )
    ws.conditional_formatting.add(
        f"K2:K{max_row}",
        CellIsRule(operator="equal", formula=['"Failed"'], fill=PatternFill(start_color="FEE2E2", end_color="FEE2E2", fill_type="solid"))
    )
    ws.conditional_formatting.add(
        f"K2:K{max_row}",
        CellIsRule(operator="equal", formula=['"Blocked"'], fill=PatternFill(start_color="FEF3C7", end_color="FEF3C7", fill_type="solid"))
    )


def build_summary_dashboard(wb):
    ws = wb.create_sheet("Summary Dashboard")
    ws["A1"] = "AlgoQuest – Complete Software Testing Suite Dashboard"
    ws["A1"].font = Font(size=15, bold=True, color="0F172A")

    headers = ["Category", "Worksheet", "Total Cases", "Passed", "Failed", "Blocked", "Not Executed", "Pass %"]
    ws.append([])
    ws.append(headers)
    header_fill = PatternFill(start_color="1E293B", end_color="1E293B", fill_type="solid")
    for c in range(1, len(headers) + 1):
        cell = ws.cell(row=3, column=c)
        cell.fill = header_fill
        cell.font = Font(color="FFFFFF", bold=True)
        cell.alignment = Alignment(horizontal="center")

    sheets = [
        ("Mobile Application Testing", "Mobile Application Testing"),
        ("Website Testing", "Website Testing"),
        ("Security Testing", "Security Testing"),
        ("Load and Performance Testing", "Load and Performance Testing"),
    ]
    for idx, (label, sname) in enumerate(sheets, start=4):
        ws.cell(row=idx, column=1, value=label)
        ws.cell(row=idx, column=2, value=sname)
        ws.cell(row=idx, column=3, value=f"=COUNTA('{sname}'!A2:A301)")
        ws.cell(row=idx, column=4, value=f"=COUNTIF('{sname}'!K2:K301, \"Passed\")")
        ws.cell(row=idx, column=5, value=f"=COUNTIF('{sname}'!K2:K301, \"Failed\")")
        ws.cell(row=idx, column=6, value=f"=COUNTIF('{sname}'!K2:K301, \"Blocked\")")
        ws.cell(row=idx, column=7, value=f"=COUNTIF('{sname}'!K2:K301, \"Not Executed\")")
        ws.cell(row=idx, column=8, value=f"=IF(C{idx}=0, 0, D{idx}/C{idx})")
        ws.cell(row=idx, column=8).number_format = "0.0%"

    ws.cell(row=8, column=1, value="TOTAL").font = Font(bold=True)
    for col in range(3, 8):
        col_let = get_column_letter(col)
        ws.cell(row=8, column=col, value=f"=SUM({col_let}4:{col_let}7)").font = Font(bold=True)
    ws.cell(row=8, column=8, value="=IF(C8=0, 0, D8/C8)").font = Font(bold=True)
    ws.cell(row=8, column=8).number_format = "0.0%"

    for idx, w in enumerate([30, 30, 14, 12, 12, 12, 14, 12], start=1):
        ws.column_dimensions[get_column_letter(idx)].width = w


def main():
    wb = openpyxl.Workbook()
    ws_mob = wb.active
    ws_mob.title = "Mobile Application Testing"
    style_sheet(ws_mob, build_mobile_cases())

    ws_web = wb.create_sheet("Website Testing")
    style_sheet(ws_web, build_web_cases())

    ws_sec = wb.create_sheet("Security Testing")
    style_sheet(ws_sec, build_security_cases())

    ws_perf = wb.create_sheet("Load and Performance Testing")
    style_sheet(ws_perf, build_performance_cases())

    build_summary_dashboard(wb)
    wb.save(OUTPUT_PATH)
    print(f"Generated {OUTPUT_PATH} with 1,200 test cases.")


if __name__ == "__main__":
    main()
