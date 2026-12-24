# Contributing

Bug reports, cosmetics, emotes and features are all welcome. Cats get reviewed first.

1. Fork, branch, and make your change. Small pull requests are easier to say yes to.
2. Run `.\gradlew.bat build`, then `.\gradlew.bat runSmoke`. The second one opens the real game, and `run/smoke-report.txt` should have no `FAIL`.
3. Add a screenshot if it changes how something looks.

**What gets in**
- Things that keep the game fair. No ESP, tracers, X-ray, aim help, auto clicking, or showing other players' health.
- Things that stay on your side. Cosmetics and effects never send anything to the server.
- Things that stay fast. If it draws every frame, say what it costs (`runSmoke -Pbench=client`).
- Loud or risky things, but off by default.
- Only art and code that you made or may share. No files from Minecraft or from other clients.

For a bug, please add your Whisker version, the other mods you have, and `logs/latest.log` from the instance. Look through the log first: it can hold your player name and the servers you joined.

What you send in is shared under the [MIT license](LICENSE).
