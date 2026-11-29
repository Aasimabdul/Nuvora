/// Environment overrides for WebKitGTK, applied before GTK/WebKit are initialised.
///
/// On many Linux setups (NVIDIA proprietary drivers, some Wayland sessions, virtual machines and
/// AppImages run against a newer system Mesa than they were built with) WebKitGTK's DMA-BUF renderer
/// fails to create a GPU buffer and the webview paints a black or blank window even though the
/// application itself is running. Disabling that renderer is the documented workaround. Anything the
/// user has already exported is left untouched, and `NUVORA_SAFE_RENDER=1` additionally turns off
/// accelerated compositing for machines where the first change is not enough.
#[cfg(target_os = "linux")]
fn configure_linux_webview() {
    fn set_default(key: &str, value: &str) {
        if std::env::var_os(key).is_none() {
            std::env::set_var(key, value);
        }
    }

    set_default("WEBKIT_DISABLE_DMABUF_RENDERER", "1");
    if std::env::var_os("NUVORA_SAFE_RENDER").is_some_and(|v| v != "0") {
        set_default("WEBKIT_DISABLE_COMPOSITING_MODE", "1");
    }
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    #[cfg(target_os = "linux")]
    configure_linux_webview();

    tauri::Builder::default()
        .run(tauri::generate_context!())
        .expect("error while running Nuvora Desktop");
}
