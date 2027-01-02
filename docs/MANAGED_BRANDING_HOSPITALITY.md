# Managed branding and hospitality configuration

Status: implementation contract for the managed-branding feature.

## Goals

- Keep one Android player codebase for SoftwareInnova standard, hotel, and community deployments.
- Let an administrator assign branding to an organisation/site and optionally override it for one device.
- Change logos and presentation settings from the server without rebuilding or reinstalling the APK.
- Keep the player overlay passive: it must not consume touch, DPAD, keyboard, or accessibility focus and must not cover playback controls or subtitles.

## Scope and precedence

Branding is resolved for an authenticated, paired device using this precedence:

1. Device override.
2. Site / property configuration.
3. Organisation default.
4. Built-in SoftwareInnova fallback.

A device must belong to exactly one active site at a time. A site belongs to one organisation. An unpaired or revoked device receives only the built-in fallback and no tenant-specific data.

Supported deployment types: `standard`, `hotel`, `community`.

## Branding configuration

Versioned JSON fields:

- `schema_version`: integer, initially 1.
- `enabled`: boolean.
- `logo_url`: HTTPS URL on an approved platform asset host; nullable to use the built-in fallback.
- `logo_revision`: opaque revision/cache key.
- `position`: `top_end` (initial supported position).
- `opacity`: number in the inclusive range 0.20–0.80; default 0.55.
- `width_dp`: integer in the inclusive range 48–144; default 88.
- `margin_dp`: integer in the inclusive range 12–40; default 20.
- `show_in_live_tv`, `show_in_vod`: booleans.
- `show_in_pip`: false by default; PiP remains clear unless explicitly enabled later.
- `updated_at`: UTC ISO-8601 timestamp.

The Android client must reject invalid values, non-HTTPS URLs, URLs outside the approved asset host, oversized images, and unsupported schema versions. It must keep the last known-good configuration if a refresh fails.

## API contract

All endpoints require the paired device bearer token over HTTPS. Never use IPTV provider credentials as the identity of the device.

### Read effective configuration

`GET /iptv-manager/api/v1/device/branding.php`

Success response:

```json
{
  "ok": true,
  "branding": {
    "schema_version": 1,
    "enabled": true,
    "logo_url": "https://iptv.softwareinnova.website/iptv-manager/assets/branding/site-123.webp",
    "logo_revision": "rev-20270102-01",
    "position": "top_end",
    "opacity": 0.55,
    "width_dp": 88,
    "margin_dp": 20,
    "show_in_live_tv": true,
    "show_in_vod": true,
    "show_in_pip": false,
    "updated_at": "2027-01-02T00:00:00Z"
  }
}
```

Use ETag / If-None-Match or a revision field to avoid unnecessary downloads. The app should refresh on pairing, app start, and periodically with a conservative interval; never poll continuously during playback. Cache the last valid JSON and image locally.

### Admin management (server-side)

The Admin UI must provide organisation and site selectors, deployment type, logo upload/preview, enabled toggle, opacity, width, margin, position, Live TV/VOD visibility, and a device override/reset action. Uploads must be validated by MIME sniffing, dimensions and size, stored under a non-executable asset directory with random names, and served over HTTPS. Do not accept arbitrary remote image URLs in the first release.

The server must enforce role-based authorisation and tenant scoping on every read/write. A site admin may only manage their own site; a platform admin may manage all sites. Device overrides must not allow cross-tenant assignment.

## Database model (server implementation)

Additive tables only; do not alter existing IPTV tables in the first migration:

- `si_organisations`: organisation identity and deployment type.
- `si_sites`: organisation_id, site name, deployment type, active status.
- `si_device_assignments`: client_token_id, site_id, active status, paired/revoked timestamps; unique active assignment per device.
- `si_branding_profiles`: scope type/id, JSON configuration or normalised fields, revision, updated_by, timestamps.
- `si_branding_assets`: profile/site reference, random stored filename, MIME, byte size, dimensions, checksum, timestamps.

Use InnoDB, foreign keys, indexes on active device assignment and profile scope, and explicit migration rollback notes. Do not assume a `users` table; integrate with the existing Admin authentication model after inspecting its actual schema.

## Android overlay behaviour

- Render in the player root above the video surface and below any blocking dialogs/critical UI.
- Use a non-clickable, non-focusable Compose image layer; it must not intercept gestures or DPAD navigation.
- Default top-end placement with safe drawing insets and a conservative margin.
- Apply opacity to the image itself, not to a container that dims other UI.
- Hide when disabled, when the relevant content type is excluded, when the channel is locked, and in PiP unless explicitly enabled.
- Never draw over the subtitle safe area or existing top-right clock/stats overlays; resolve collisions by hiding or shifting within safe bounds.
- Load only validated HTTPS assets. Use an image cache and retain the last good image when offline.
- The built-in SoftwareInnova logo remains the fallback if the remote asset is unavailable.

## Rollout and acceptance

1. Implement additive server schema and tenant-scoped Admin CRUD/upload.
2. Implement the authenticated read endpoint and test it with paired, unpaired, expired, and revoked devices.
3. Implement the Android configuration model/cache and passive overlay.
4. Test Live TV, VOD, channel switching, subtitles, controls, accessibility/DPAD, rotation, PiP, offline mode, and logo replacement.
5. Ship only after Android unit tests and all relevant GitHub Actions checks pass. Do not merge this feature branch into `main` or deploy to the production server until reviewed and explicitly approved.

## Non-goals for the first release

- Per-room welcome screen, hotel guest portal, billing, and content entitlement management.
- Arbitrary HTML or script branding.
- Silent app updates or changes to IPTV provider credentials.
