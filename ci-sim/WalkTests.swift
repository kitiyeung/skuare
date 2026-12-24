import XCTest

struct Run: Decodable { let name: String; let args: [String]; let strings: [String: String] }

/// Opens every screen the demo watch reaches. A step that fails is noted and the walk goes on.
final class WalkTests: XCTestCase {
    let env = ProcessInfo.processInfo.environment
    var app: XCUIApplication!
    var run: Run!
    var log: [String] = []
    var shot = 0

    func testWalk() throws {
        continueAfterFailure = true
        let runs = try JSONDecoder().decode([Run].self, from: Data(contentsOf: URL(fileURLWithPath: env["STRINGS"]!)))
        for r in runs { run = r; shot = 0; walk() }
        let text = log.joined(separator: "\n") + "\n"
        try text.write(toFile: env["OUT"]! + "/walk.txt", atomically: true, encoding: .utf8)
        XCTAssertFalse(text.contains("FAIL"), text)
    }

    func note(_ s: String) { log.append("\(run.name): \(s)"); print("WALK \(run.name): \(s)") }

    func snap(_ name: String) {
        Thread.sleep(forTimeInterval: 0.8)
        shot += 1
        let file = String(format: "%@/%@-%02d-%@.png", env["OUT"]!, run.name, shot, name)
        try? XCUIScreen.main.screenshot().pngRepresentation.write(to: URL(fileURLWithPath: file))
        if app.state != .runningForeground { note("FAIL app not in the foreground at \(name), state \(app.state.rawValue)") }
    }

    func find(_ key: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", run.strings[key]!)).firstMatch
    }

    @discardableResult func see(_ key: String, _ timeout: TimeInterval = 8) -> Bool {
        let ok = find(key).waitForExistence(timeout: timeout)
        note("\(ok ? "ok  " : "FAIL") see \(key)")
        if !ok { dump(key) }
        return ok
    }

    @discardableResult func tap(_ key: String, last: Bool = false) -> Bool {
        let all = app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", run.strings[key]!))
        guard all.firstMatch.waitForExistence(timeout: 8) else { note("FAIL tap \(key)"); dump(key); return false }
        let e = last ? all.element(boundBy: all.count - 1) : all.firstMatch
        e.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5)).tap()
        note("ok   tap \(key)")
        return true
    }

    func dump(_ key: String) {
        shot += 1
        let base = String(format: "%@/%@-%02d-missing-%@", env["OUT"]!, run.name, shot, key)
        try? app.debugDescription.write(toFile: base + ".txt", atomically: true, encoding: .utf8)
        try? XCUIScreen.main.screenshot().pngRepresentation.write(to: URL(fileURLWithPath: base + ".png"))
    }

    func allowSystemPrompts() {
        let board = XCUIApplication(bundleIdentifier: "com.apple.springboard")
        for _ in 0..<3 where board.alerts.firstMatch.waitForExistence(timeout: 3) {
            note("system prompt: \(board.alerts.firstMatch.label)")
            snap("system-prompt")
            let buttons = board.alerts.firstMatch.buttons
            buttons.element(boundBy: buttons.count - 1).tap()
        }
    }

    func walk() {
        app = XCUIApplication(bundleIdentifier: env["APP_ID"]!)
        app.launchArguments = run.args
        app.launch()
        allowSystemPrompts()
        snap("start")
        if tap("locations_title") { see("locations_empty"); snap("locations"); tap("app_settings_back") }
        if tap("common_more_options") {
            snap("menu"); tap("app_settings_title"); see("app_settings_find_phone_title"); snap("app-settings"); tap("app_settings_back")
        }
        guard tap("common_more_options"), tap("pairing_connect_demo_watch"), see("nav_alarms", 15) else { app.terminate(); return }
        snap("timezones")
        app.swipeUp(); snap("timezones-scrolled")
        for tab in ["nav_alarms", "nav_timer", "nav_reminders", "nav_settings"] {
            // the tab's own label is the last one, a title or card may share it
            tap(tab, last: true); snap(tab)
            app.swipeUp(); snap(tab + "-scrolled")
            if tab == "nav_reminders" {
                app.swipeDown()
                let date = app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", run.strings["reminder_starts_on"]!)).firstMatch
                if date.exists { date.tap(); snap("date-picker"); tap("common_cancel") } else { note("no start date field in view") }
            }
        }
        // back to the front after the home screen
        XCUIDevice.shared.press(.home); Thread.sleep(forTimeInterval: 2); app.activate(); snap("resumed"); see("nav_alarms")
        XCUIDevice.shared.orientation = .landscapeLeft; snap("landscape")
        XCUIDevice.shared.orientation = .portrait
        tap("watch_back"); snap("back-to-list")
        app.terminate()
    }
}
