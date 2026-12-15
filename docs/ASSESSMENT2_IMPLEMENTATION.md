# Roomly Assessment 2 implementation status

## Implemented on assessment-2-foundation
- Employee and Manager entry flows selected by role.
- Manager workspace: all seven rooms, booking overview, create booking, review pending requests, approve/reject, resolve cancellation requests.
- Employee: select date/time, see available rooms, submit requests, list own bookings, request cancellation.
- SQLite persistence for rooms/bookings, interval overlap prevention.
- COMP2000 documented user CRUD HTTP client and worker executor.
- Git commits are recorded on this branch.

## Important limitations to disclose
1. The supplied API PDF documents user CRUD only. It does not define room/booking endpoints, so booking CRUD is local SQLite.
2. The supplied API has no authentication/login endpoint. The current role selector is a coursework demonstration entry point, not secure production authentication. A real role must be verified against trusted credentials/authorisation.
3. The user API must be wired to the student ID and actual user IDs supplied for the coursework. The endpoint's read responses need parsing/mapping before being used as authenticated accounts.
4. No usability test results are included. The student will conduct the summative evaluation and add genuine participant evidence.

## Build and verify
Open the repository in Android Studio, sync Gradle, build the debug APK, and test employee/manager paths on emulator and physical device. Confirm the COMP2000 API host is reachable from the device/network. The endpoint uses HTTP; cleartext traffic is enabled for this coursework host only and should not be copied into production.
