# GUAN Beta 2 — Test instructions

## Keep Beta 1 safe
The Beta 2 Android build currently uses the existing Firebase package registration `com.guan.messaging`. Installing it in the normal Android profile would replace Beta 1. To keep both versions on one Samsung device, install Beta 2 inside Samsung Secure Folder as a separate Android profile, or use a second device. Do not install it over Beta 1 in the normal profile.

## Open the lab
1. Install and open **GUAN Beta 2**.
2. Sign in with your GUAN account.
3. Open **Settings**.
4. Tap **Face Swap Lab · Beta 2**.
5. Tap **Load face tracker** and wait for the tracker to finish loading.
6. Choose a clear, front-facing reference photo. Use only your own face or a face whose owner has explicitly agreed.
7. Tap **Start camera**, grant camera permission, then tap **Enable face mapping**.

## What this build tests
- MediaPipe face landmark tracking on the device.
- Mapping a reference face texture onto a live camera face.
- Local canvas rendering and creation of a processed video track for later WebRTC integration.
- Explicit AI-altered disclosure in the processed preview.

## What is not in this build yet
This is a geometric landmark-mapping prototype, not the final photorealistic neural face swap. It is **not yet connected to live GUAN video calls**, so the other caller will not see the effect. The prototype is intended to test camera access, tracking stability and mobile performance before integrating a properly licensed neural model.

The tracker/model downloads the first time the lab is used. Camera frames and the selected reference image are processed in the browser tab and are not uploaded by this prototype. Keep the reference photo consent-based and do not use it to impersonate or mislead anyone.
