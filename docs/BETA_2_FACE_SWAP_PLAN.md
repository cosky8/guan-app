# GUAN Beta 2 — Live Face Swap

## Isolation
- Beta 2 lives on the `beta-2-face-swap` branch.
- Beta 1 / `main` remains pinned to the restored Build #150 baseline.
- Never merge this branch into `main` without explicit approval and successful device testing.

## Product goal
During a one-to-one GUAN video call, the user may optionally replace their own live camera face with a selected, consented face identity. The replacement must follow expressions and head movement and be transmitted as the outgoing video track. Voice, call signalling, remote video playback, and the unmodified camera path must continue to work.

## Required UX and safeguards
- Off by default; explicit per-call activation.
- Use only the user's own face or a source face whose subject has explicitly agreed to this use.
- Clearly label the outgoing feed as AI face-swapped for both call participants; never present it as an unmodified camera feed.
- Provide immediate one-tap return to the real camera and a clear off state.
- Process camera frames locally where feasible; do not upload face images or biometric embeddings.
- Do not save source images or identity embeddings by default; clear temporary data when the call ends.
- No face swap in voice calls, group calls, or recordings until separately designed and tested.

## Existing call integration point
The current web call obtains camera/microphone tracks in `addLocalCallMedia(video)`, then adds each track to `callPeer`. A safe implementation should preserve the original camera track and, only when the user enables the effect, replace the video sender track with a processed `MediaStreamTrack` using `RTCRtpSender.replaceTrack()`. Audio must remain untouched. Turning the effect off must restore the original camera track. The existing call path must remain usable if model loading or processing fails.

## Engineering phases
1. **License and model gate:** Identify a face-swap inference model and runtime whose code and model weights both permit GUAN's intended use, redistribution, and commercial use without recurring fees or hidden quotas. Audit each license separately. A free library does not imply free model weights.
2. **Device feasibility:** Benchmark on the actual Android target devices, including Android 10 / Galaxy Note 9 class hardware. Measure sustained FPS, end-to-end delay, memory, heat, and battery. Fall back cleanly when hardware acceleration is unavailable.
3. **Isolated prototype:** Build a standalone camera test page on this branch. No Supabase schema or production call changes are required for the first prototype.
4. **WebRTC integration:** Add an opt-in processed video track using `replaceTrack`, preserving audio and the original camera track for instant fallback.
5. **Call testing:** Test both caller and receiver, camera switching, poor network, app background/foreground, effect failure, and ending/restarting calls.
6. **Beta release:** Build a separate Android Beta 2 artifact and a separate web preview. Keep Beta 1 and production deployment untouched.

## Current model/licensing constraint
Do not integrate `browser-inswapper` or InsightFace `inswapper` / ArcFace weights into GUAN as the default solution: the surfaced project and model documentation state non-commercial or research-only restrictions, and GUAN's future commercial rights are not established. MediaPipe face landmarking alone detects/tracks a face; it is not a face-identity swapping model. A model is not approved until its model-weight license is verified for GUAN's intended distribution and use.

## Acceptance criteria
- Face swap is visibly real-time and tracks mouth, eyes, and head pose without obvious drift.
- The remote participant sees a persistent AI-generated/face-swapped disclosure.
- Audio quality and call connection behavior are unchanged.
- If processing drops below the minimum tested frame rate, overheats, or runs out of memory, the effect automatically disables and restores the camera.
- Beta 1 remains byte-for-byte and branch-head unchanged.


## Installing Beta 2 beside Beta 1
The current Android package ID remains `com.guan.messaging` because the Firebase Android registration is currently configured for that package. Installing this APK in the same Android user profile would replace the existing GUAN app. To keep both installed on a Samsung device, install Beta 2 inside Samsung Secure Folder (a separate Android profile), or use a second device. Do not install over Beta 1 in the normal profile. A future fully side-by-side package ID requires a separate Firebase Android app registration and its matching `google-services.json`.
