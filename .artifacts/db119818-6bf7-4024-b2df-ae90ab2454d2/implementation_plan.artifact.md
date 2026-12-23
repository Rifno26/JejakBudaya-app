# Sinkronisasi Skor Game "Pasangkan Budaya" ke Riwayat Skor Kuis

## Problem
Currently, the "Pasangkan Budaya" (card matching game) in `PasangkanBudayaFragment` saves scores only to local `SharedPreferences` (`pasangkan_budaya`), but does not submit them to the backend server via `simpan_hasil_kuis.php`. As a result, scores achieved in "Pasangkan Budaya" do not appear in `RiwayatKuisFragment` (Riwayat Skor Kuis).

## Proposed Changes

### `com.example.jejakbudaya.fragment`

#### [MODIFY] [PasangkanBudayaFragment.java](file:///C:/Users/LENOVO/AndroidStudioProjects/Jejakbudaya/app/src/main/java/com/example/jejakbudaya/fragment/PasangkanBudayaFragment.java)
- Add `SessionManager session;` and `boolean skorTerkirim;` fields.
- Initialize `session = new SessionManager(requireContext());` in `onViewCreated`.
- Reset `skorTerkirim = false;` in `mulaiPermainan()`.
- Add `kirimSkor()` method to send the score to `"simpan_hasil_kuis.php"` via `Api.post`, matching `KuisFragment.java`.
- Call `kirimSkor()` inside `selesaiGame(boolean menang)` when the game finishes.

## Verification Plan

### Automated Tests
- Build project using Gradle (`:app:assembleDebug`) to ensure no compilation errors.

### Manual Verification
- Play a round of "Pasangkan Budaya" until completion.
- Open "Riwayat Skor Kuis" to verify that the score achieved in "Pasangkan Budaya" is successfully listed in the history.
