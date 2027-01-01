# SoftwareInnova IPTV — Messaging Beta architecture

## Status and boundary

This is an architecture and implementation contract for the separate `beta/messaging` line. It is not an implemented messaging feature. The Android repository currently has no message inbox, message API client, or message push service. OpenTV's existing local notification features do not provide remote Admin-to-device messaging.

Do not merge this branch into `main` without Claudio's explicit approval. Do not change the stable IPTV player.

## Target user flow

1. An administrator/reception operator signs in to the SoftwareInnova administration system.
2. The operator sends a general announcement or a personal message to one registered app/device (later: a hotel guest/room).
3. The device receives a notification and synchronises the message with the SoftwareInnova API.
4. The app displays Inbox, message detail, received time and read/unread state.
5. Opening a message acknowledges it to the API. The admin can see delivery/read state.
6. Revoking a device disables future access. Local cached messages are cleared on logout/unpair or server-side revocation.

## Proposed components

- Android: `MessagingRepository`, authenticated API client, local Room cache, Inbox and Message Detail screens, notification channel, notification tap route.
- Server: authenticated admin endpoints, device enrolment/revocation, message storage, recipient resolution, unread/read receipts and notification dispatch.
- Admin: compose general/personal message, choose recipient/device, send, inspect delivery/read state.
- Push: FCM is the preferred wake-up channel. The message body should be fetched over the authenticated API; do not put sensitive message content in push payloads.

## Proposed API contract (version 1)

All endpoints use HTTPS and JSON. Device calls require a per-device bearer credential; admin calls require the existing admin authentication/session and role checks. Never reuse IPTV provider credentials as application identity.

- `POST /api/v1/devices/enrol`: authenticated pairing/enrolment; returns a device ID and revocable device credential.
- `POST /api/v1/devices/revoke`: admin revokes a device.
- `GET /api/v1/messages?cursor=...`: device inbox, paginated; returns message metadata/body and read state.
- `GET /api/v1/messages/{id}`: fetch one message.
- `POST /api/v1/messages/{id}/read`: idempotently mark a message read.
- `POST /api/v1/admin/messages`: create general or personal message with validated recipient IDs.
- `GET /api/v1/admin/messages/{id}/receipts`: delivery/read receipts.
- `POST /api/v1/devices/push-token`: register/rotate FCM token for an enrolled device.

Responses must include stable IDs, timestamps in UTC, pagination cursor, and explicit error codes. API must enforce recipient ownership and tenant isolation server-side.

## Minimum data model

- `messaging_devices`: id, public device label, credential hash, push token, status, created_at, last_seen_at, revoked_at.
- `messages`: id, sender_admin_id, scope (general/personal), subject, body, created_at, expires_at, status.
- `message_recipients`: message_id, device_id (or a future guest/user reference), delivered_at, read_at.
- Later hotel extension: tenant_id, hotel_id, guest_id, room_id, check_in_at, check_out_at. Hotel scoping must be enforced in every query and admin operation.

Store only a hash of device credentials. Support token rotation and revocation. Rate-limit enrolment and sending. Audit admin sends and revocations. Escape/sanitise message content before rendering. Do not allow a device to enumerate other devices or recipients.

## Decisions required before a working end-to-end build

The Android repository alone cannot supply a working service. The implementation must be deployed to the SoftwareInnova server and connected to the actual admin authentication system. Before wiring production endpoints, confirm:

- the server/repository and deployment root for the API;
- the existing admin login/session mechanism and role model;
- whether the first recipient identity is a paired device or a registered user (hotel room/guest comes later);
- FCM project credentials/configuration and whether push is available. Polling can be used for an initial test but is not a substitute for production push.

Until those are available, a local-only mock can test UI but must not be described as real Admin messaging.
