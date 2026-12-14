# Nuvora Desktop: Linux startup diagnostics

Use this checklist when Nuvora opens to a blank/black window on Linux. A React error boundary can recover from render-time errors, but it cannot catch a WebKitGTK process crash, a failed native webview initialization, or every asset-loading failure. These steps collect evidence before changing system settings.

## 1. Launch from a terminal

For an AppImage:

```bash
chmod +x ./Nuvora*.AppImage
./Nuvora*.AppImage 2>&1 | tee nuvora-linux.log
```

For a Debian package, launch Nuvora from the desktop menu once, then inspect recent user logs:

```journalctl --user -b --no-pager | grep -iE 'nuvora|webkit|webview|gtk|tauri'```

If your installed binary has a different command name, use the executable installed by the package.

## 2. Record the environment

```bash
printf 'Session: %s\nDesktop: %s\n' "$XDG_SESSION_TYPE" "$XDG_CURRENT_DESKTOP"
uname -a
cat /etc/os-release
```

Also record whether the issue happens on Wayland, X11, or both, and whether the AppImage and DEB behave differently.

## 3. Isolate common WebKit compositing issues

As a diagnostic test only, run:

```bash
WEBKIT_DISABLE_COMPOSITING_MODE=1 ./Nuvora*.AppImage 2>&1 | tee nuvora-webkit-test.log
```

If this changes the behavior, attach both logs and the desktop/session details to a bug report. Do not treat this environment variable as a permanent app fix without reproducing and validating the cause.

## 4. Report useful evidence

Include the exact Nuvora version, distribution/version, desktop environment, session type, package format, steps to reproduce, and the relevant log excerpt. Remove personal paths or other private information before posting logs publicly.

## Current limitation

The in-app React error boundary only handles React render errors and provides a reload path. It does not identify the root cause of a native WebKitGTK or GPU/compositor failure. A real root-cause fix requires a reproducible failure and logs from an affected Linux system.
